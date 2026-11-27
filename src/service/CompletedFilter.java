package service;
import model.Task;
public final class CompletedFilter implements TaskFilter { private final boolean completed; public CompletedFilter(boolean completed){this.completed=completed;} public boolean matches(Task t){return t.isCompleted()==completed;} }
