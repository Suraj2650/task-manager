package service;
import java.util.Comparator; import model.Task;
public final class DueDateSort implements SortStrategy { public Comparator<Task> comparator(){return Comparator.comparing(t -> t.getDueDate()==null ? "9999-12-31" : t.getDueDate());} }
