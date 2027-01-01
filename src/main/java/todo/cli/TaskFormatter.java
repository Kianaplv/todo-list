package todo.cli;

import todo.domain.Priority;
import todo.domain.Task;
import todo.domain.TaskStatus;

/** نمایش فارسی کار و مقدارهای آن. */
public final class TaskFormatter {
    private TaskFormatter() {
    }

    public static String format(Task task) {
        return "[" + task.id().value() + "] " + task.title().value()
                + " | اولویت: " + label(task.priority())
                + " | مهلت: " + task.deadline().map(d -> d.date().toString()).orElse("بدون مهلت")
                + " | وضعیت: " + label(task.status());
    }

    public static String label(Priority priority) {
        return switch (priority) {
            case LOW -> "کم";
            case MEDIUM -> "متوسط";
            case HIGH -> "زیاد";
        };
    }

    public static String label(TaskStatus status) {
        return status == TaskStatus.DONE ? "انجام‌شده" : "انجام‌نشده";
    }
}
