package todo.domain;

import java.time.LocalDate;
import java.util.Optional;

/**
 * کاری که دقیقاً به یک فهرست تعلق دارد.
 *
 * <p>تغییرناپذیر است: هر عملیات نسخهٔ تازه‌ای برمی‌گرداند و تا وقتی آن نسخه در مخزن ذخیره نشود
 * دادهٔ ذخیره‌شده عوض نمی‌شود؛ پس عملیات ردشده اثری به جا نمی‌گذارد.
 */
public final class Task {
    private final TaskId id;
    private final ListId listId;
    private final TaskTitle title;
    private final Priority priority;
    private final Deadline deadline;
    private final TaskStatus status;

    private Task(TaskId id, ListId listId, TaskTitle title, Priority priority,
                 Deadline deadline, TaskStatus status) {
        this.id = id;
        this.listId = listId;
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
        this.status = status;
    }

    /** کار تازه؛ وضعیت اولیه همیشه «انجام‌نشده» است. */
    public static Task create(TaskId id, ListId listId, TaskTitle title, Priority priority,
                              Optional<Deadline> deadline) {
        return new Task(id, listId, title, priority, deadline.orElse(null), TaskStatus.PENDING);
    }

    /** @throws RuleViolationException اگر کار انجام شده باشد */
    public Task edit(TaskTitle newTitle, Priority newPriority, Optional<Deadline> newDeadline) {
        requireEditable();
        return new Task(id, listId, newTitle, newPriority, newDeadline.orElse(null), status);
    }

    /** @throws RuleViolationException اگر کار انجام شده باشد */
    public void requireEditable() {
        if (status == TaskStatus.DONE) {
            throw new RuleViolationException("فقط کار انجام‌نشده قابل ویرایش است.");
        }
    }

    /** @throws RuleViolationException اگر وضعیت درخواستی همان وضعیت فعلی باشد */
    public Task changeStatus(TaskStatus newStatus) {
        if (status == newStatus) {
            throw new RuleViolationException("وضعیت کار هم‌اکنون «"
                    + (status == TaskStatus.DONE ? "انجام‌شده" : "انجام‌نشده") + "» است.");
        }
        return new Task(id, listId, title, priority, deadline, newStatus);
    }

    public boolean isPending() {
        return status == TaskStatus.PENDING;
    }

    /** انجام‌نشده و با مهلتی پیش از امروز. */
    public boolean isOverdue(LocalDate today) {
        return isPending() && deadline != null && deadline.isBefore(today);
    }

    public TaskId id() {
        return id;
    }

    public ListId listId() {
        return listId;
    }

    public TaskTitle title() {
        return title;
    }

    public Priority priority() {
        return priority;
    }

    public Optional<Deadline> deadline() {
        return Optional.ofNullable(deadline);
    }

    public TaskStatus status() {
        return status;
    }
}
