package todo.cli.command;

import todo.cli.Command;
import todo.cli.Console;
import todo.domain.TodoList;
import todo.service.ListService;

/** داستان ۴: ایجاد فهرست. */
public final class CreateListCommand implements Command {
    private final ListService listService;
    private final Console console;

    public CreateListCommand(ListService listService, Console console) {
        this.listService = listService;
        this.console = console;
    }

    @Override
    public String key() {
        return "4";
    }

    @Override
    public String title() {
        return "ایجاد فهرست";
    }

    @Override
    public Access access() {
        return Access.MEMBER;
    }

    @Override
    public void execute() {
        TodoList list = listService.createList(console.ask("نام فهرست"));
        console.println("فهرست «" + list.name().value() + "» با شناسهٔ " + list.id().value() + " ساخته شد.");
    }
}
