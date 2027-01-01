package todo.domain;

/** قواعد مشترک متن در اشیای مقداری. */
final class Text {
    private Text() {
    }

    /** فاصله‌های ابتدا و انتها را حذف می‌کند و طول را به نویسه (نه واحد UTF-16) می‌سنجد. */
    static String stripped(String raw, int maxLength, String errorMessage) {
        String value = raw.strip();
        if (value.isEmpty() || length(value) > maxLength) {
            throw new InvalidValueException(errorMessage);
        }
        return value;
    }

    static int length(String value) {
        return value.codePointCount(0, value.length());
    }
}
