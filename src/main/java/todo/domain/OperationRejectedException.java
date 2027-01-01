package todo.domain;

/** ریشهٔ همهٔ ردشدن‌های قابل‌انتظار؛ متن آن برای نمایش به کاربر است و داده‌ها تغییری نکرده‌اند. */
public abstract class OperationRejectedException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    protected OperationRejectedException(String message) {
        super(message);
    }
}
