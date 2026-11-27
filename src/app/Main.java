package app;

import api.ApiResponse;
import api.TaskApi;
import event.AuditTrailListener;
import event.ConsoleLogListener;
import model.TaskQuery;
import model.TaskRequest;
import parser.RuleBasedTaskParser;
import repository.InMemoryTaskRepository;
import service.IdempotencyStore;
import service.RuleBasedBreakdownStrategy;
import service.TaskService;

/** Run this class for a small, offline, no-framework demonstration. */
public final class Main {
    public static void main(String[] args) {
        System.out.println("Task Manager started");
        InMemoryTaskRepository repository = InMemoryTaskRepository.getInstance();
        repository.clear();
        IdempotencyStore.getInstance().clear();

        TaskService service = new TaskService(repository);
        AuditTrailListener audit = new AuditTrailListener();
        service.addListener(new ConsoleLogListener());
        service.addListener(audit);
        TaskApi api = new TaskApi(service, new RuleBasedTaskParser(),
                new RuleBasedBreakdownStrategy(), IdempotencyStore.getInstance());

        print("Create parent", api.createTask(new TaskRequest("Job search", "Update resume, apply and prepare interview", "false", "2026-12-01", "HIGH"), "demo-create"));
        print("Idempotent replay", api.createTask(new TaskRequest("Job search", "Update resume, apply and prepare interview", "false", "2026-12-01", "HIGH"), "demo-create"));
        print("Get task", api.getTask(1));
        print("Update task", api.updateTask(1, new TaskRequest("Job search", "Update resume, apply and prepare interview", "true", "2026-12-01", "HIGH")));
        print("Create manual subtask", api.createSubtask(1, new TaskRequest("Update portfolio", "Publish latest project", "false", null, "MEDIUM")));
        print("List subtasks", api.listSubtasks(1));
        print("Validation error", api.createTask(new TaskRequest("", "", "yes", "2026-02-30", "URGENT"), null));
        print("Create from text", api.createTaskFromText("Remind me to call recruiter tomorrow", "demo-text"));
        print("Break down parent", api.breakDownTask(1, "demo-breakdown"));
        print("List tasks", api.listTasks(new TaskQuery.Builder().completed(false).search("resume").build()));
        print("List HIGH priority", api.listByPriority("HIGH"));
        print("Sorted task list", api.listTasks(new TaskQuery.Builder().sortBy("dueDate").order("asc").build()));
        int createdBeforeRemoval = audit.count("CREATED");
        service.removeListener(audit);
        print("Create after removing audit listener", api.createTask(new TaskRequest("Listener check", "Audit listener must not receive this event", "false", null, "LOW"), null));
        System.out.println("Audit CREATED before removal=" + createdBeforeRemoval + ", after removal=" + audit.count("CREATED"));
        print("Delete parent and subtasks", api.deleteTask(1));
        System.out.println("Audit counts: CREATED=" + audit.count("CREATED") + ", DELETED=" + audit.count("DELETED"));
    }

    private static void print(String label, ApiResponse response) {
        System.out.println("\n--- " + label + " ---");
        System.out.println(response);
    }
}
