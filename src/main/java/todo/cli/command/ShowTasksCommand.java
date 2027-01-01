package todo.cli.command;

import java.util.List;
import todo.cli.Command;
import todo.cli.Console;
import todo.cli.TaskFormatter;
import todo.domain.Task;
import todo.domain.TodoList;
import todo.service.ListService;
import todo.service.TaskService;

/** داستان ۸: مشاهدهٔ کارهای یک فهرست. */
public final class ShowTasksCommand implements Command {
    private final ListService listService;
    private final TaskService taskService;
    private final Console console;

    public ShowTasksCommand(ListService listService, TaskService taskService, Console console) {
        this.listService = listService;
        this.taskService = taskService;
        this.console = console;
    }

    @Override
    public String key() {
        return "8";
    }

    @Override
    public String title() {
        return "مشاهدهٔ کارهای یک فهرست";
    }

    @Override
    public Access access() {
        return Access.MEMBER;
    }

    @Override
    public void execute() {
        TodoList list = listService.getList(console.askId("شناسهٔ فهرست"));
        List<Task> tasks = taskService.tasksOf(list.id().value());
        if (tasks.isEmpty()) {
            console.println("فهرست «" + list.name().value() + "» کاری ندارد.");
            return;
        }
        console.println("کارهای فهرست «" + list.name().value() + "»:");
        tasks.forEach(task -> console.println(TaskFormatter.format(task)));
    }
}
