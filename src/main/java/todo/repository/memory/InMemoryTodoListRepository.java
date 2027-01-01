package todo.repository.memory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import todo.domain.ListId;
import todo.domain.ListName;
import todo.domain.TodoList;
import todo.domain.UserId;
import todo.repository.TodoListRepository;

/** فهرست‌ها در حافظه، مرتب بر پایهٔ شناسه. */
public final class InMemoryTodoListRepository implements TodoListRepository {
    private final Map<ListId, TodoList> lists = new TreeMap<>();
    private long lastId;

    @Override
    public ListId nextId() {
        return new ListId(++lastId);
    }

    @Override
    public void save(TodoList list) {
        lists.put(list.id(), list);
    }

    @Override
    public Optional<TodoList> findByIdAndOwner(ListId id, UserId ownerId) {
        return Optional.ofNullable(lists.get(id)).filter(list -> list.ownerId().equals(ownerId));
    }

    @Override
    public Optional<TodoList> findByOwnerAndName(UserId ownerId, ListName name) {
        return findAllByOwner(ownerId).stream().filter(list -> list.name().equals(name)).findFirst();
    }

    @Override
    public List<TodoList> findAllByOwner(UserId ownerId) {
        return lists.values().stream().filter(list -> list.ownerId().equals(ownerId)).toList();
    }

    @Override
    public void delete(ListId id) {
        lists.remove(id);
    }
}
