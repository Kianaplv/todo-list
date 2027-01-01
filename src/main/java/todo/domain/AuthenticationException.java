package todo.domain;

/** وضعیت ورود یا مشخصات ورود برای این عملیات درست نیست. */
public class AuthenticationException extends OperationRejectedException {
    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super(message);
    }
}
