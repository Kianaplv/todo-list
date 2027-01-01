package todo.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import todo.model.User;

/** همهٔ منطق برنامه و داده‌های درون‌حافظه‌ای نسخهٔ اولیه. */
public class TodoService {
    private static final int HASH_ITERATIONS = 600_000;

    private final Clock clock;
    private final Map<Long, User> users = new LinkedHashMap<>();
    private long nextUserId = 1;
    private User currentUser;

    public TodoService(Clock clock) {
        this.clock = clock;
    }

    public String register(String username, String password) {
        requireLoggedOut();
        String name = username.strip();
        if (name.isEmpty()) {
            throw new TodoException("نام کاربری الزامی است.");
        }
        if (password.isBlank()) {
            throw new TodoException("رمز عبور الزامی است.");
        }
        if (password.codePointCount(0, password.length()) < 8) {
            throw new TodoException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }
        if (findUser(name) != null) {
            throw new TodoException("این نام کاربری قبلاً ثبت شده است.");
        }
        User user = new User(nextUserId++, name, hash(password));
        users.put(user.getId(), user);
        return name;
    }

    public String login(String username, String password) {
        requireLoggedOut();
        User user = findUser(username.strip());
        if (user == null || !matches(password, user.getPasswordHash())) {
            throw new TodoException("نام کاربری یا رمز عبور نادرست است.");
        }
        currentUser = user;
        return user.getUsername();
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void requireLoggedOut() {
        if (currentUser != null) {
            throw new TodoException("ابتدا از حساب فعلی خارج شوید.");
        }
    }

    public void logout() {
        requireLoggedIn();
        currentUser = null;
    }

    public void requireLoggedIn() {
        if (currentUser == null) {
            throw new TodoException("برای این عملیات ابتدا وارد حساب خود شوید.");
        }
    }

    private User findUser(String username) {
        for (User user : users.values()) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    private static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt)
                + ":" + Base64.getEncoder().encodeToString(pbkdf2(password, salt));
    }

    private static boolean matches(String password, String stored) {
        String[] parts = stored.split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        return MessageDigest.isEqual(Base64.getDecoder().decode(parts[1]), pbkdf2(password, salt));
    }

    private static byte[] pbkdf2(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, HASH_ITERATIONS, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 is not available", e);
        }
    }
}
