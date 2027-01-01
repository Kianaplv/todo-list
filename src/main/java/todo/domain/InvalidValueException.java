package todo.domain;

/** مقدار واردشده قاعده‌های دامنه را ندارد. */
public class InvalidValueException extends OperationRejectedException {
    private static final long serialVersionUID = 1L;

    public InvalidValueException(String message) {
        super(message);
    }
}
