package todo.domain;

/** شناسهٔ فهرست؛ نوع جداگانه مانع جابه‌جا فرستادن شناسه‌ها می‌شود. */
public record ListId(long value) implements Comparable<ListId> {
    @Override
    public int compareTo(ListId other) {
        return Long.compare(value, other.value);
    }
}
