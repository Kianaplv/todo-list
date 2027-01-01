package todo.domain;

/** حساب کاربری. */
public record User(UserId id, Username username, PasswordHash passwordHash) {
}
