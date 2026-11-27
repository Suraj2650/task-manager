package service;
import java.util.Comparator; import model.Task;
public interface SortStrategy { Comparator<Task> comparator(); }
