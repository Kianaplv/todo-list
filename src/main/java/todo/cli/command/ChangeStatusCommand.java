package todo.cli.command;

import todo.cli.Command;
import todo.cli.Console;
import todo.cli.InputParser;
import todo.cli.TaskFormatter;
import todo.domain.Task;
import todo.domain.TaskStatus;
import todo.service.TaskService;

/** داستان ۱۰: تغییر وضعیت کار. */
public final class ChangeStatusCommand implements Command {
    private final TaskService taskService;
    private final Console console;

    public ChangeStatusCommand(TaskService taskService, Console console) {
        this.taskService = taskService;
        this.console = console;
    }

    @Override
    public String key() {
        return "10";
    }

    @Override
    public String title() {
        return "تغییر وضعیت کار";
    }

    @Override
    public Access access() {
        return Access.MEMBER;
    }

    @Override
    public void execute() {
        Task task = taskService.getTask(console.askId("شناسهٔ کار"));
        console.println(TaskFormatter.format(task));
        TaskStatus status = InputParser.parseStatus(console.ask("وضعیت جدید (1=انجام‌شده، 2=انجام‌نشده)"));
        Task changed = taskService.changeStatus(task.id().value(), status);
        console.println("وضعیت کار به «" + TaskFormatter.label(changed.status()) + "» تغییر کرد.");
    }
}
