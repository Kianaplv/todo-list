package todo.cli.command;

import todo.cli.Command;
import todo.cli.Console;
import todo.domain.Username;
import todo.service.AuthService;

/** داستان ۱: ثبت‌نام. */
public final class RegisterCommand implements Command {
    private final AuthService authService;
    private final Console console;

    public RegisterCommand(AuthService authService, Console console) {
        this.authService = authService;
        this.console = console;
    }

    @Override
    public String key() {
        return "1";
    }

    @Override
    public String title() {
        return "ثبت‌نام";
    }

    @Override
    public Access access() {
        return Access.GUEST;
    }

    @Override
    public void execute() {
        String username = console.ask("نام کاربری");
        String password = console.ask("رمز عبور (دست‌کم ۸ نویسه)");
        Username registered = authService.register(username, password);
        console.println("حساب «" + registered.value() + "» ساخته شد؛ اکنون می‌توانید وارد شوید.");
    }
}
