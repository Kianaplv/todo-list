package todo.domain;

/** شناسهٔ کاربر؛ نوع جداگانه مانع جابه‌جا فرستادن شناسه‌ها می‌شود. */
public record UserId(long value) implements Comparable<UserId> {
    @Override
    public int compareTo(UserId other) {
        return Long.compare(value, other.value);
    }
}
