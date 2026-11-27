package service;

import exception.ApiException;
import exception.ModelUnavailableException;
import exception.ServiceUnavailableException;
import java.util.ArrayList;
import java.util.List;
import model.Task;
import model.TaskRequest;
import parser.LlmClient;

/**
 * LLM strategy. The model must return one subtask per line as title|description.
 * Any malformed reply becomes a 502 and TaskService saves no subtasks.
 */
public final class LlmBreakdownStrategy implements BreakdownStrategy {
    private final LlmClient client;
    private final boolean requireApiKey;

    public LlmBreakdownStrategy(LlmClient client) {
        this(client, true);
    }

    /** The second constructor is a local test seam; production code uses the one-argument constructor. */
    public LlmBreakdownStrategy(LlmClient client, boolean requireApiKey) {
        this.client = client;
        this.requireApiKey = requireApiKey;
    }

    @Override
    public List<TaskRequest> breakdown(Task parent) {
        String key = System.getenv("LLM_API_KEY");
        if (requireApiKey && (key == null || key.trim().isEmpty())) {
            throw new ServiceUnavailableException("LLM_API_KEY is not configured");
        }
        try {
            String prompt = "Break this task into concise subtasks. Return only one subtask per line "
                    + "in exactly this format: title|description. Task title: " + parent.getTitle()
                    + ". Task description: " + parent.getDescription();
            return parseReply(client.complete(prompt));
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ModelUnavailableException("LLM request failed");
        }
    }

    private List<TaskRequest> parseReply(String reply) {
        if (reply == null || reply.trim().isEmpty()) {
            throw new ModelUnavailableException("LLM returned an empty breakdown");
        }
        List<TaskRequest> requests = new ArrayList<>();
        for (String line : reply.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            int separator = trimmed.indexOf('|');
            if (separator <= 0 || separator != trimmed.lastIndexOf('|')
                    || separator == trimmed.length() - 1) {
                throw new ModelUnavailableException("LLM returned malformed breakdown output");
            }
            String title = trimmed.substring(0, separator).trim();
            String description = trimmed.substring(separator + 1).trim();
            if (title.isEmpty() || description.isEmpty()) {
                throw new ModelUnavailableException("LLM returned malformed breakdown output");
            }
            requests.add(new TaskRequest(title, description, "false", null, "MEDIUM"));
        }
        if (requests.isEmpty()) {
            throw new ModelUnavailableException("LLM returned an empty breakdown");
        }
        return requests;
    }
}
