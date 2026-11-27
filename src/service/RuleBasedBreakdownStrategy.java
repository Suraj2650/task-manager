package service;

import java.util.ArrayList;
import java.util.List;
import model.Task;
import model.TaskRequest;

/** Offline strategy: split the parent description on commas or the word "and". */
public final class RuleBasedBreakdownStrategy implements BreakdownStrategy {
    @Override
    public List<TaskRequest> breakdown(Task parent) {
        String source = parent.getDescription() == null ? parent.getTitle() : parent.getDescription();
        List<TaskRequest> result = new ArrayList<>();
        for (String piece : source.split("(?i),|\\s+and\\s+")) {
            String text = piece.trim();
            if (!text.isEmpty()) {
                result.add(new TaskRequest(text, text, "false", null, "MEDIUM"));
            }
        }
        return result;
    }
}
