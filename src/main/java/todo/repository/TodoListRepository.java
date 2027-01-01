package todo.repository;

import java.util.List;
import java.util.Optional;
import todo.domain.DataAccessException;
import todo.domain.ListId;
import todo.domain.ListName;
import todo.domain.TodoList;
import todo.domain.UserId;

/**
 * دسترسی به فهرست‌ها. همهٔ جست‌وجوها مالک را می‌گیرند تا فهرست فرد دیگر هرگز برنگردد.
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
public interface TodoListRepository {

    /**
     * شناسه‌ای تازه می‌دهد که پیش‌تر داده نشده و پس از حذف هم دوباره داده نمی‌شود.
     *
     * @throws DataAccessException اگر دسترسی به داده‌ها شکست بخورد
     */
    ListId nextId();

    /**
     * فهرست را ذخیره می‌کند؛ اگر شناسه موجود باشد جایگزین می‌شود.
     * یکتایی نام برای هر مالک پیش‌شرط است و سرویس آن را بررسی می‌کند.
     *
     * @throws DataAccessException اگر دسترسی به داده‌ها شکست بخورد
     */
    void save(TodoList list);

    /**
     * فهرستی با این شناسه که به این مالک تعلق دارد.
     *
     * @return فهرست، یا {@code Optional.empty()} اگر شناسه وجود نداشته باشد یا مالک آن فرد دیگری باشد
     * @throws DataAccessException اگر جست‌وجو انجام نشود
     */
    Optional<TodoList> findByIdAndOwner(ListId id, UserId ownerId);

    /**
     * فهرستی با این نام میان فهرست‌های این مالک.
     *
     * @return فهرست، یا {@code Optional.empty()} اگر این مالک چنین نامی نداشته باشد
     * @throws DataAccessException اگر جست‌وجو انجام نشود
     */
    Optional<TodoList> findByOwnerAndName(UserId ownerId, ListName name);

    /**
     * همهٔ فهرست‌های این مالک به ترتیب شناسهٔ صعودی.
     *
     * @return مجموعهٔ تغییرناپذیر؛ اگر مالک فهرستی نداشته باشد خالی است
     * @throws DataAccessException اگر جست‌وجو انجام نشود
     */
    List<TodoList> findAllByOwner(UserId ownerId);

    /**
     * فهرست را حذف می‌کند؛ اگر شناسه وجود نداشته باشد کاری نمی‌کند.
     * خالی بودن فهرست پیش‌شرط است و سرویس آن را بررسی می‌کند.
     *
     * @throws DataAccessException اگر دسترسی به داده‌ها شکست بخورد
     */
    void delete(ListId id);
}
