package todo.service;

import java.time.LocalDate;
import java.util.Optional;
import todo.domain.Priority;

/**
 * درخواست ویرایش کار؛ {@code Optional.empty()} برای عنوان و اولویت یعنی «بدون تغییر».
 *
 * @param deadline تغییر مهلت: نگه‌داشتن، حذف یا مقدار تازه
 */
public record TaskEdit(Optional<String> title, Optional<Priority> priority, DeadlineChange deadline) {

    /** سه حالت مهلت را آشکار می‌کند تا «بدون تغییر» با «حذف» اشتباه نشود. */
    public sealed interface DeadlineChange {
    }

    public record KeepDeadline() implements DeadlineChange {
    }

    public record RemoveDeadline() implements DeadlineChange {
    }

    public record SetDeadline(LocalDate date) implements DeadlineChange {
    }
}
