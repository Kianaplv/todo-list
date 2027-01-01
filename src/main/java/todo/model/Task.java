package todo.model;

import java.time.LocalDate;

/** یک کار در یک فهرست؛ مهلت می‌تواند null باشد (بدون مهلت). */
public class Task {
    private final long id;
    private final long listId;
    private String title;
    private Priority priority;
    private LocalDate deadline;
    private TaskStatus status = TaskStatus.PENDING;

    public Task(long id, long listId, String title, Priority priority, LocalDate deadline) {
        this.id = id;
        this.listId = listId;
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
    }

    public long getId() {
        return id;
    }

    public long getListId() {
        return listId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
