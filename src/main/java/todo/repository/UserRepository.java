package todo.repository;

import java.util.Optional;
import todo.domain.DataAccessException;
import todo.domain.User;
import todo.domain.UserId;
import todo.domain.Username;

/**
 * دسترسی به حساب‌های کاربری.
 *
 * <p>قرارداد مشترک همهٔ متدها:
 * <ul>
 *   <li>آرگومان‌ها نباید null باشند و هیچ متدی null برنمی‌گرداند.</li>
 *   <li>پیدا نشدن، خطا نیست: {@code Optional.empty()} یا فهرست خالی برمی‌گردد.</li>
 *   <li>شکست در دسترسی به داده‌ها فقط با {@link DataAccessException} اعلام می‌شود و هرگز به شکل
 *       نتیجهٔ خالی پنهان نمی‌شود.</li>
 *   <li>اگر متدی خطا بدهد، داده‌های ذخیره‌شده تغییری نکرده‌اند.</li>
 * </ul>
 */
public interface UserRepository {

    /**
     * شناسه‌ای تازه می‌دهد که پیش‌تر داده نشده و بعداً هم داده نمی‌شود.
     *
     * @throws DataAccessException اگر دسترسی به داده‌ها شکست بخورد
     */
    UserId nextId();

    /**
     * کاربر را ذخیره می‌کند؛ اگر شناسه موجود باشد جایگزین می‌شود.
     * یکتایی نام کاربری پیش‌شرط است و سرویس آن را بررسی می‌کند.
     *
     * @throws DataAccessException اگر دسترسی به داده‌ها شکست بخورد
     */
    void save(User user);

    /**
     * کاربر با همین نام کاربری (با تطابق کامل حروف).
     *
     * @return کاربر، یا {@code Optional.empty()} اگر چنین نامی ثبت نشده باشد
     * @throws DataAccessException اگر جست‌وجو انجام نشود؛ در این حالت بود و نبود کاربر نامعلوم است
     */
    Optional<User> findByUsername(Username username);
}
