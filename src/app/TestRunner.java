package app;

import api.ApiResponse;
import api.TaskApi;
import event.AuditTrailListener;
import model.TaskQuery;
import model.TaskRequest;
import parser.LlmClient;
import parser.LlmTaskParser;
import parser.RuleBasedTaskParser;
import repository.InMemoryTaskRepository;
import service.IdempotencyStore;
import service.LlmBreakdownStrategy;
import service.RuleBasedBreakdownStrategy;
import service.TaskService;

/** Lightweight JDK-only checks. No network connection or API key is required. */
public final class TestRunner {
    private static int passed;

    public static void main(String[] arguments) {
        InMemoryTaskRepository repository = InMemoryTaskRepository.getInstance();
        repository.clear();
        IdempotencyStore store = IdempotencyStore.getInstance();
        store.clear();
        TaskService service = new TaskService(repository);
        AuditTrailListener audit = new AuditTrailListener();
        service.addListener(audit);
        TaskApi api = new TaskApi(service, new RuleBasedTaskParser(), new RuleBasedBreakdownStrategy(), store);

        ApiResponse first = api.createTask(new TaskRequest("Write tests", "Validate service", "false", "2026-02-28", "HIGH"), "same");
        check(first.getStatus() == 201, "creates a task");
        ApiResponse replay = api.createTask(new TaskRequest("Write tests", "Validate service", "false", "2026-02-28", "HIGH"), "same");
        check(replay.getBody().equals(first.getBody()), "replays the same idempotency key");
        check(api.createTask(new TaskRequest("Different", "x", "false", null, "LOW"), "same").getStatus() == 422, "rejects changed request with reused key");

        ApiResponse invalid = api.createTask(new TaskRequest("", "", "yes", "2026-02-30", "URGENT"), null);
        check(invalid.getStatus() == 400 && invalid.getBody().contains("VALIDATION_ERROR") && invalid.getBody().contains("dueDate"), "reports multiple validation issues");
        check(api.createTask(new TaskRequest("Missing boolean", "x", null, null, "LOW"), null).getStatus() == 400, "requires completed input");
        check(api.getTask(999).getStatus() == 404, "returns not found");

        ApiResponse parent = api.createTask(new TaskRequest("Prepare application", "Update resume, apply and practise interview", "false", null, "MEDIUM"), null);
        check(parent.getStatus() == 201, "creates a parent task");
        check(api.breakDownTask(2, "breakdown-key").getStatus() == 201, "creates offline subtasks");
        check(api.listSubtasks(2).getBody().contains("\"parentId\":2"), "lists parent subtasks");
        check(api.createSubtask(3, new TaskRequest("Nested", "x", "false", null, "LOW")).getStatus() == 400, "prevents a subtask from having subtasks");

        check(api.listByPriority("MEDIUM").getStatus() == 200, "lists by priority");
        check(api.listByPriority("URGENT").getStatus() == 400, "rejects invalid list priority");
        check(api.listTasks(new TaskQuery.Builder().search("APPLICATION").build()).getStatus() == 200, "searches case-insensitively");
        check(api.listTasks(new TaskQuery.Builder().page(99).pageSize(10).build()).getBody().equals("[]"), "returns empty list beyond final page");
        check(api.listTasks(new TaskQuery.Builder().order("down").build()).getStatus() == 400, "validates sort order");

        check(api.deleteTask(2).getStatus() == 200 && api.listSubtasks(2).getStatus() == 404, "deletes a parent and its subtasks");
        check(audit.count("CREATED") >= 4 && audit.count("DELETED") >= 4, "notifies event listeners");
        check(api.createTaskFromText("Remind me to prepare interview tomorrow", null).getStatus() == 201, "creates from offline text parser through validation");
        check(api.createTaskFromText("Remind me to pay rent on the 1st of every month", null).getBody().contains("dueDate"), "handles monthly first-date text offline");

        if (System.getenv("LLM_API_KEY") == null || System.getenv("LLM_API_KEY").trim().isEmpty()) {
            TaskApi missingKeyApi = new TaskApi(service, new LlmTaskParser(new CountingLlmClient("{}")), new RuleBasedBreakdownStrategy(), store);
            check(missingKeyApi.createTaskFromText("requires key", null).getStatus() == 503, "returns 503 when LLM key is missing");
        }

        CountingLlmClient validClient = new CountingLlmClient("{\"title\":\"AI task\",\"description\":\"Created by fake client\",\"dueDate\":null,\"recurrence\":null}");
        TaskApi fakeLlmApi = new TaskApi(service, new LlmTaskParser(validClient, false), new RuleBasedBreakdownStrategy(), store);
        ApiResponse aiFirst = fakeLlmApi.createTaskFromText("create an AI task", "ai-once");
        ApiResponse aiReplay = fakeLlmApi.createTaskFromText("create an AI task", "ai-once");
        check(aiFirst.getStatus() == 201 && aiReplay.getBody().equals(aiFirst.getBody()) && validClient.calls == 1, "does not call fake LLM twice for idempotent retry");

        int beforeBadParser = repository.findAll().size();
        TaskApi malformedLlmApi = new TaskApi(service, new LlmTaskParser(new CountingLlmClient("not JSON"), false), new RuleBasedBreakdownStrategy(), store);
        check(malformedLlmApi.createTaskFromText("bad model reply", null).getStatus() == 502 && repository.findAll().size() == beforeBadParser, "rejects malformed LLM task output without saving");
        TaskApi invalidLlmApi = new TaskApi(service, new LlmTaskParser(new CountingLlmClient("{\"title\":\"\",\"description\":\"bad output\",\"dueDate\":\"2026-02-30\"}"), false), new RuleBasedBreakdownStrategy(), store);
        check(invalidLlmApi.createTaskFromText("invalid model values", null).getStatus() == 502 && repository.findAll().size() == beforeBadParser, "converts invalid model values to 502 without saving");
        TaskApi failedLlmApi = new TaskApi(service, new LlmTaskParser(new ThrowingLlmClient(), false), new RuleBasedBreakdownStrategy(), store);
        check(failedLlmApi.createTaskFromText("failed model call", null).getStatus() == 502 && repository.findAll().size() == beforeBadParser, "returns 502 when fake LLM throws");

        ApiResponse llmParent = api.createTask(new TaskRequest("AI breakdown parent", "Plan, implement", "false", null, "MEDIUM"), null);
        check(llmParent.getStatus() == 201, "creates parent for LLM breakdown test");
        int parentId = repository.findAll().get(repository.findAll().size() - 1).getId();
        TaskApi badBreakdownApi = new TaskApi(service, new RuleBasedTaskParser(), new LlmBreakdownStrategy(new CountingLlmClient("missing separator"), false), store);
        check(badBreakdownApi.breakDownTask(parentId, null).getStatus() == 502 && badBreakdownApi.listSubtasks(parentId).getBody().equals("[]"), "rejects malformed breakdown without partial subtasks");

        System.out.println("PASS: " + passed + " checks");
    }

    private static void check(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError("FAIL: " + label);
        }
        passed++;
        System.out.println("PASS: " + label);
    }

    private static final class CountingLlmClient implements LlmClient {
        private final String reply;
        private int calls;

        private CountingLlmClient(String reply) {
            this.reply = reply;
        }

        @Override
        public String complete(String prompt) {
            calls++;
            return reply;
        }
    }

    private static final class ThrowingLlmClient implements LlmClient {
        @Override
        public String complete(String prompt) throws Exception {
            throw new Exception("simulated timeout");
        }
    }
}
