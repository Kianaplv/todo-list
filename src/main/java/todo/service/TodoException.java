package todo.service;

/** رد شدن یک عملیات؛ متن خطا برای نمایش به کاربر است. */
public class TodoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public TodoException(String message) {
        super(message);
    }
}
