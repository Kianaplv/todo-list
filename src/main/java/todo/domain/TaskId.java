package todo.domain;

/** شناسهٔ کار؛ نوع جداگانه مانع جابه‌جا فرستادن شناسه‌ها می‌شود. */
public record TaskId(long value) implements Comparable<TaskId> {
    @Override
    public int compareTo(TaskId other) {
        return Long.compare(value, other.value);
    }
}
