package todo.domain;

/** عنوان کار: پس از حذف فاصله‌های ابتدا و انتها ۱ تا ۸۰ نویسه. */
public record TaskTitle(String value) {
    private static final int MAX_LENGTH = 80;

    public TaskTitle {
        value = Text.stripped(value, MAX_LENGTH, "عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.");
    }
}
