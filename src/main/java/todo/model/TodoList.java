package todo.model;

/** فهرستی که کارهای یک موضوع را کنار هم نگه می‌دارد. */
public class TodoList {
    private final long id;
    private final long ownerId;
    private final String name;

    public TodoList(long id, long ownerId, String name) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public long getOwnerId() {
        return ownerId;
    }

    public String getName() {
        return name;
    }
}
