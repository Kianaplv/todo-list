package todo.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import todo.domain.PasswordHash;
import todo.domain.RawPassword;
import todo.service.PasswordHasher;

/** PBKDF2-HMAC-SHA256 با نمک تصادفی برای هر رمز؛ قالب ذخیره: {@code salt:hash} به Base64. */
public final class Pbkdf2PasswordHasher implements PasswordHasher {
    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;

    private final SecureRandom random = new SecureRandom();

    @Override
    public PasswordHash hash(RawPassword password) {
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        Base64.Encoder encoder = Base64.getEncoder();
        return new PasswordHash(encoder.encodeToString(salt)
                + ":" + encoder.encodeToString(derive(password.value(), salt)));
    }

    @Override
    public boolean matches(String password, PasswordHash hash) {
        String[] parts = hash.value().split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        return MessageDigest.isEqual(Base64.getDecoder().decode(parts[1]), derive(password, salt));
    }

    private static byte[] derive(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 is not available", e);
        }
    }
}
