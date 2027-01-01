package todo.service;

import todo.domain.TodoList;

/** یک فهرست همراه با شمار کارهای انجام‌نشده‌اش (داستان ۵). */
public record ListSummary(TodoList list, long pendingCount) {
}
