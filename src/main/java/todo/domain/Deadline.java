package todo.domain;

import java.time.LocalDate;

/** مهلت میلادی یک کار. مهلتِ ثبت‌شده با گذر زمان می‌تواند به گذشته برود و همچنان معتبر است. */
public record Deadline(LocalDate date) implements Comparable<Deadline> {

    /** مهلت تازه می‌سازد؛ مهلت تازه باید امروز یا پس از آن باشد. */
    public static Deadline newDeadline(LocalDate date, LocalDate today) {
        if (date.isBefore(today)) {
            throw new InvalidValueException("مهلت نمی‌تواند پیش از امروز باشد.");
        }
        return new Deadline(date);
    }

    public boolean isBefore(LocalDate day) {
        return date.isBefore(day);
    }

    @Override
    public int compareTo(Deadline other) {
        return date.compareTo(other.date);
    }
}
