package service;
import model.*;
public final class PriorityFilter implements TaskFilter { private final Priority priority; public PriorityFilter(Priority priority){this.priority=priority;} public boolean matches(Task t){return t.getPriority()==priority;} }
