package todo.domain;

/** فهرستی که دقیقاً به یک کاربر تعلق دارد. */
public record TodoList(ListId id, UserId ownerId, ListName name) {
}
