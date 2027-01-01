package todo.cli.command;

import java.util.List;
import todo.cli.Command;
import todo.cli.Console;
import todo.cli.TaskFormatter;
import todo.service.OverdueTask;
import todo.service.TaskService;

/** داستان ۱۲: مشاهدهٔ کارهای عقب‌افتاده. */
public final class ShowOverdueTasksCommand implements Command {
    private final TaskService taskService;
    private final Console console;

    public ShowOverdueTasksCommand(TaskService taskService, Console console) {
        this.taskService = taskService;
        this.console = console;
    }

    @Override
    public String key() {
        return "12";
    }

    @Override
    public String title() {
        return "مشاهدهٔ کارهای عقب‌افتاده";
    }

    @Override
    public Access access() {
        return Access.MEMBER;
    }

    @Override
    public void execute() {
        List<OverdueTask> overdueTasks = taskService.overdueTasks();
        if (overdueTasks.isEmpty()) {
            console.println("کار عقب‌افتاده‌ای ندارید.");
            return;
        }
        for (OverdueTask overdue : overdueTasks) {
            console.println(TaskFormatter.format(overdue.task())
                    + " | فهرست: " + overdue.list().name().value());
        }
    }
}
