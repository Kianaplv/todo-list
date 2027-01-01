package todo.cli;

/** یک گزینهٔ منو؛ برای گزینهٔ تازه کافی است پیاده‌سازی تازه‌ای ثبت شود. */
public interface Command {
    /** گزینه در کدام وضعیت ورود نمایش داده و اجرا می‌شود. */
    enum Access {
        GUEST, MEMBER
    }

    /** آنچه کاربر برای انتخاب گزینه وارد می‌کند؛ همان شمارهٔ داستان کاربری. */
    String key();

    String title();

    Access access();

    void execute();
}
