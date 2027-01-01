package todo.service;

import todo.domain.AuthenticationException;
import todo.domain.PasswordHash;
import todo.domain.RawPassword;
import todo.domain.RuleViolationException;
import todo.domain.User;
import todo.domain.Username;
import todo.repository.UserRepository;

/** داستان‌های ۱ تا ۳: ثبت‌نام، ورود و خروج. */
public final class AuthService {
    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Session session;

    public AuthService(UserRepository users, PasswordHasher hasher, Session session) {
        this.users = users;
        this.hasher = hasher;
        this.session = session;
    }

    /** حساب می‌سازد ولی وارد آن نمی‌شود. */
    public Username register(String rawUsername, String rawPassword) {
        requireLoggedOut();
        Username username = new Username(rawUsername);
        RawPassword password = new RawPassword(rawPassword);
        if (users.findByUsername(username).isPresent()) {
            throw new RuleViolationException("این نام کاربری قبلاً ثبت شده است.");
        }
        PasswordHash hash = hasher.hash(password);
        users.save(new User(users.nextId(), username, hash));
        return username;
    }

    /** پیام خطا یکسان است تا وجود یا نبود یک نام کاربری لو نرود. */
    public Username login(String rawUsername, String password) {
        requireLoggedOut();
        if (rawUsername.isBlank()) {
            throw wrongCredentials();
        }
        User user = users.findByUsername(new Username(rawUsername))
                .filter(found -> hasher.matches(password, found.passwordHash()))
                .orElseThrow(AuthService::wrongCredentials);
        session.open(user.id());
        return user.username();
    }

    public void logout() {
        requireLoggedIn();
        session.close();
    }

    public boolean isLoggedIn() {
        return session.isOpen();
    }

    public void requireLoggedIn() {
        session.requireId();
    }

    public void requireLoggedOut() {
        if (session.isOpen()) {
            throw new AuthenticationException("ابتدا از حساب فعلی خارج شوید.");
        }
    }

    private static AuthenticationException wrongCredentials() {
        return new AuthenticationException("نام کاربری یا رمز عبور نادرست است.");
    }
}
