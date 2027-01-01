package todo.service;

import todo.domain.Task;
import todo.domain.TodoList;

/** کار عقب‌افتاده همراه با فهرست آن (داستان ۱۲). */
public record OverdueTask(Task task, TodoList list) {
}
