package todo.cli.command;

import java.util.List;
import todo.cli.Command;
import todo.cli.Console;
import todo.service.ListService;
import todo.service.ListSummary;

/** داستان ۵: مشاهدهٔ فهرست‌ها. */
public final class ShowListsCommand implements Command {
    private final ListService listService;
    private final Console console;

    public ShowListsCommand(ListService listService, Console console) {
        this.listService = listService;
        this.console = console;
    }

    @Override
    public String key() {
        return "5";
    }

    @Override
    public String title() {
        return "مشاهدهٔ فهرست‌ها";
    }

    @Override
    public Access access() {
        return Access.MEMBER;
    }

    @Override
    public void execute() {
        List<ListSummary> summaries = listService.summaries();
        if (summaries.isEmpty()) {
            console.println("هنوز فهرستی ندارید.");
            return;
        }
        for (ListSummary summary : summaries) {
            console.println("[" + summary.list().id().value() + "] " + summary.list().name().value()
                    + " | کارهای انجام‌نشده: " + summary.pendingCount());
        }
    }
}
