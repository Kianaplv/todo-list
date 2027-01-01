package todo.domain;

/** نام کاربری بدون فاصلهٔ ابتدا و انتها؛ کوچکی و بزرگی حروف مهم است. */
public record Username(String value) {
    public Username {
        value = Text.stripped(value, Integer.MAX_VALUE, "نام کاربری الزامی است.");
    }
}
