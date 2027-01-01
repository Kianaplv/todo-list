package todo.cli.command;

import todo.cli.Command;
import todo.cli.Console;
import todo.service.AuthService;

/** داستان ۳: خروج. */
public final class LogoutCommand implements Command {
    private final AuthService authService;
    private final Console console;

    public LogoutCommand(AuthService authService, Console console) {
        this.authService = authService;
        this.console = console;
    }

    @Override
    public String key() {
        return "3";
    }

    @Override
    public String title() {
        return "خروج از حساب";
    }

    @Override
    public Access access() {
        return Access.MEMBER;
    }

    @Override
    public void execute() {
        authService.logout();
        console.println("از حساب خارج شدید.");
    }
}
