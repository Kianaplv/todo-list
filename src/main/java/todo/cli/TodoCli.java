package todo.cli;

import java.util.Optional;
import todo.domain.DataAccessException;
import todo.domain.InvalidValueException;
import todo.domain.OperationRejectedException;
import todo.service.AuthService;

/** حلقهٔ اصلی خط فرمان: گزینه را می‌گیرد، دسترسی را بررسی و فرمان را اجرا می‌کند. */
public final class TodoCli {
    private final AuthService auth;
    private final Menu menu;
    private final Console console;

    public TodoCli(AuthService auth, Menu menu, Console console) {
        this.auth = auth;
        this.menu = menu;
        this.console = console;
    }

    public void run() {
        console.println("مدیریت کارهای روزانه");
        menu.print(currentAccess());
        while (true) {
            Optional<String> choice = console.prompt("شمارهٔ عملیات").map(InputParser::normalize);
            if (choice.isEmpty() || choice.get().equals("0")) {
                console.println("به امید دیدار!");
                return;
            }
            handle(choice.get());
        }
    }

    private void handle(String choice) {
        Command.Access before = currentAccess();
        try {
            if (choice.equals("h")) {
                menu.print(before);
                return;
            }
            Command command = menu.find(choice).orElseThrow(() -> new InvalidValueException(
                    "گزینه نامعتبر است؛ برای دیدن منو h را وارد کنید."));
            requireAccess(command.access());
            command.execute();
            if (currentAccess() != before) {
                menu.print(currentAccess());
            }
        } catch (OperationRejectedException e) {
            console.printError(e.getMessage());
        } catch (DataAccessException e) {
            console.printError("دسترسی به داده‌ها ممکن نشد؛ دوباره تلاش کنید.");
        }
    }

    private void requireAccess(Command.Access access) {
        if (access == Command.Access.MEMBER) {
            auth.requireLoggedIn();
        } else {
            auth.requireLoggedOut();
        }
    }

    private Command.Access currentAccess() {
        return auth.isLoggedIn() ? Command.Access.MEMBER : Command.Access.GUEST;
    }
}
