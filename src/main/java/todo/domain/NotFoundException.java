package todo.domain;

/** شناسه وجود ندارد یا متعلق به فرد دیگری است؛ عمداً این دو حالت از هم جدا گزارش نمی‌شوند. */
public class NotFoundException extends OperationRejectedException {
    private static final long serialVersionUID = 1L;

    public NotFoundException() {
        super("مورد یافت نشد");
    }
}
