package service;
import java.util.Comparator; import model.Task;
public final class CreatedAtSort implements SortStrategy { public Comparator<Task> comparator(){return Comparator.comparingLong(Task::getCreatedAt);} }
