package todo.cli;

import java.util.List;
import java.util.Optional;

/** نمایش منو و پیدا کردن گزینهٔ انتخاب‌شده. */
public final class Menu {
    private static final String LINE = "----------------------------------------";

    private final List<Command> commands;
    private final Console console;

    public Menu(List<Command> commands, Console console) {
        this.commands = List.copyOf(commands);
        this.console = console;
    }

    public void print(Command.Access access) {
        console.println(LINE);
        commands.stream().filter(command -> command.access() == access)
                .forEach(command -> printItem(command.key(), command.title()));
        printItem("h", "نمایش منو");
        printItem("0", "پایان برنامه");
        console.println(LINE);
    }

    public Optional<Command> find(String key) {
        return commands.stream().filter(command -> command.key().equals(key)).findFirst();
    }

    private void printItem(String key, String title) {
        console.println(String.format("%2s) %s", key, title));
    }
}
