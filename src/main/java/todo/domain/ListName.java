package todo.domain;

/** نام فهرست: پس از حذف فاصله‌های ابتدا و انتها ۱ تا ۴۰ نویسه. */
public record ListName(String value) {
    private static final int MAX_LENGTH = 40;

    public ListName {
        value = Text.stripped(value, MAX_LENGTH, "نام فهرست باید بین ۱ تا ۴۰ نویسه باشد.");
    }
}
