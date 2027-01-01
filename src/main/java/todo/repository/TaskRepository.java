package todo.repository;

import java.util.List;
import java.util.Optional;
import todo.domain.DataAccessException;
import todo.domain.ListId;
import todo.domain.Task;
import todo.domain.TaskId;

/**
 * دسترسی به کارها. مالکیت کار از راه فهرست آن مشخص می‌شود و بررسی آن با سرویس است.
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
public interface TaskRepository {

    /**
     * شناسه‌ای تازه می‌دهد که پیش‌تر داده نشده و پس از حذف هم دوباره داده نمی‌شود.
     *
     * @throws DataAccessException اگر دسترسی به داده‌ها شکست بخورد
     */
    TaskId nextId();

    /**
     * کار را ذخیره می‌کند؛ اگر شناسه موجود باشد همهٔ مقدارهای آن یکجا جایگزین می‌شود.
     *
     * @throws DataAccessException اگر دسترسی به داده‌ها شکست بخورد
     */
    void save(Task task);

    /**
     * کار با این شناسه.
     *
     * @return کار، یا {@code Optional.empty()} اگر شناسه وجود نداشته باشد
     * @throws DataAccessException اگر جست‌وجو انجام نشود
     */
    Optional<Task> findById(TaskId id);

    /**
     * همهٔ کارهای یک فهرست، با هر وضعیتی، به ترتیب شناسهٔ صعودی.
     *
     * @return مجموعهٔ تغییرناپذیر؛ اگر فهرست کاری نداشته باشد یا وجود نداشته باشد خالی است
     * @throws DataAccessException اگر جست‌وجو انجام نشود
     */
    List<Task> findAllByList(ListId listId);

    /**
     * کار را حذف می‌کند؛ اگر شناسه وجود نداشته باشد کاری نمی‌کند.
     *
     * @throws DataAccessException اگر دسترسی به داده‌ها شکست بخورد
     */
    void delete(TaskId id);
}
