package todo.service;

import java.util.Optional;
import todo.domain.AuthenticationException;
import todo.domain.UserId;

/** نشست جاری برنامه؛ حداکثر یک کاربر واردشده دارد. */
public final class Session implements CurrentUser {
    private UserId userId;

    @Override
    public UserId requireId() {
        return Optional.ofNullable(userId).orElseThrow(
                () -> new AuthenticationException("برای این عملیات ابتدا وارد حساب خود شوید."));
    }

    boolean isOpen() {
        return userId != null;
    }

    void open(UserId id) {
        userId = id;
    }

    void close() {
        userId = null;
    }
}
