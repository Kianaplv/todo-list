package todo.domain;

/** رمز عبور خامی که شرط ثبت‌نام را دارد؛ هرگز ذخیره یا چاپ نمی‌شود. */
public record RawPassword(String value) {
    private static final int MIN_LENGTH = 8;

    public RawPassword {
        if (value.isBlank()) {
            throw new InvalidValueException("رمز عبور الزامی است.");
        }
        if (Text.length(value) < MIN_LENGTH) {
            throw new InvalidValueException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }
    }

    @Override
    public String toString() {
        return "RawPassword[***]";
    }
}
