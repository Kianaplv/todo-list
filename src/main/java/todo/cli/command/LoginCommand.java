package todo.cli.command;

import todo.cli.Command;
import todo.cli.Console;
import todo.domain.Username;
import todo.service.AuthService;

/** داستان ۲: ورود. */
public final class LoginCommand implements Command {
    private final AuthService authService;
    private final Console console;

    public LoginCommand(AuthService authService, Console console) {
        this.authService = authService;
        this.console = console;
    }

    @Override
    public String key() {
        return "2";
    }

    @Override
    public String title() {
        return "ورود";
    }

    @Override
    public Access access() {
        return Access.GUEST;
    }

    @Override
    public void execute() {
        String username = console.ask("نام کاربری");
        String password = console.ask("رمز عبور");
        Username loggedIn = authService.login(username, password);
        console.println("خوش آمدید، " + loggedIn.value() + "!");
    }
}
