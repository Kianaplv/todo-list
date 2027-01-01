package todo.domain;

/** هش رمز عبور به همان شکلی که ذخیره می‌شود. */
public record PasswordHash(String value) {
    @Override
    public String toString() {
        return "PasswordHash[***]";
    }
}
