package service;

import java.util.List;
import model.Task;
import model.TaskRequest;

/** Produces untrusted subtask requests for one parent task. */
public interface BreakdownStrategy {
    List<TaskRequest> breakdown(Task parent);
}
