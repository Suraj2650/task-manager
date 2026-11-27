package repository;
import java.util.*;
import model.Task;

/** Thread-safe Singleton in-memory store. Its next id starts at 1. */
public final class InMemoryTaskRepository implements TaskRepository {
    private static final InMemoryTaskRepository INSTANCE = new InMemoryTaskRepository();
    private final Map<Integer, Task> tasks = new LinkedHashMap<>(); private int nextId = 1;
    private InMemoryTaskRepository() { }
    public static InMemoryTaskRepository getInstance() { return INSTANCE; }
    public synchronized Task save(Task task) {
        int id = task.getId() == 0 ? nextId++ : task.getId();
        Task stored = task.toBuilder().id(id).build(); tasks.put(id, stored); return stored;
    }
    public synchronized Task findById(int id) { return tasks.get(id); }
    public synchronized List<Task> findAll() { return new ArrayList<>(tasks.values()); }
    public synchronized void delete(int id) { tasks.remove(id); }
    public synchronized List<Task> findByParentId(int parentId) { List<Task> result=new ArrayList<>(); for(Task t:tasks.values()) if(t.getParentId()!=null && t.getParentId()==parentId) result.add(t); return result; }
    /** Useful for repeatable local tests; not an API operation. */
    public synchronized void clear() { tasks.clear(); nextId=1; }
}
