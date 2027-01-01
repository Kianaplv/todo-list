package todo.domain;

/** مقدارها درست‌اند ولی وضعیت فعلی داده‌ها اجازهٔ عملیات را نمی‌دهد. */
public class RuleViolationException extends OperationRejectedException {
    private static final long serialVersionUID = 1L;

    public RuleViolationException(String message) {
        super(message);
    }
}
