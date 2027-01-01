package todo.domain;

/**
 * خودِ دسترسی به داده‌ها شکست خورده است (مثلاً قطع ارتباط یا خرابی فایل).
 * این خطا هرگز به معنای «نتیجه‌ای پیدا نشد» نیست.
 */
public class DataAccessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
