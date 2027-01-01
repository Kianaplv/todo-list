package todo.service;

import todo.domain.PasswordHash;
import todo.domain.RawPassword;

/** هش کردن رمز عبور؛ سرویس به الگوریتم مشخصی وابسته نیست. */
public interface PasswordHasher {
    PasswordHash hash(RawPassword password);

    /** رمز واردشده هنگام ورود ممکن است هر متنی باشد، پس {@link RawPassword} نیست. */
    boolean matches(String password, PasswordHash hash);
}
