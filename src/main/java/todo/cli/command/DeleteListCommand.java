package todo.cli.command;

import todo.cli.Command;
import todo.cli.Console;
import todo.service.ListService;

/** داستان ۶: حذف فهرست. */
public final class DeleteListCommand implements Command {
    private final ListService listService;
    private final Console console;

    public DeleteListCommand(ListService listService, Console console) {
        this.listService = listService;
        this.console = console;
    }

    @Override
    public String key() {
        return "6";
    }

    @Override
    public String title() {
        return "حذف فهرست";
    }

    @Override
    public Access access() {
        return Access.MEMBER;
    }

    @Override
    public void execute() {
        listService.deleteList(console.askId("شناسهٔ فهرست"));
        console.println("فهرست حذف شد.");
    }
}
