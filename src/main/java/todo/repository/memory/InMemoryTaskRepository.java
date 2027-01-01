package todo.repository.memory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import todo.domain.ListId;
import todo.domain.Task;
import todo.domain.TaskId;
import todo.repository.TaskRepository;

/** کارها در حافظه، مرتب بر پایهٔ شناسه. */
public final class InMemoryTaskRepository implements TaskRepository {
    private final Map<TaskId, Task> tasks = new TreeMap<>();
    private long lastId;

    @Override
    public TaskId nextId() {
        return new TaskId(++lastId);
    }

    @Override
    public void save(Task task) {
        tasks.put(task.id(), task);
    }

    @Override
    public Optional<Task> findById(TaskId id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findAllByList(ListId listId) {
        return tasks.values().stream().filter(task -> task.listId().equals(listId)).toList();
    }

    @Override
    public void delete(TaskId id) {
        tasks.remove(id);
    }
}
