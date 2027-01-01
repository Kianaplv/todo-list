package todo.cli.command;

import java.time.LocalDate;
import java.util.Optional;
import todo.cli.Command;
import todo.cli.Console;
import todo.cli.InputParser;
import todo.domain.Priority;
import todo.domain.Task;
import todo.service.ListService;
import todo.service.TaskService;

/** داستان ۷: افزودن کار. */
public final class AddTaskCommand implements Command {
    private final ListService listService;
    private final TaskService taskService;
    private final Console console;

    public AddTaskCommand(ListService listService, TaskService taskService, Console console) {
        this.listService = listService;
        this.taskService = taskService;
        this.console = console;
    }

    @Override
    public String key() {
        return "7";
    }

    @Override
    public String title() {
        return "افزودن کار";
    }

    @Override
    public Access access() {
        return Access.MEMBER;
    }

    @Override
    public void execute() {
        long listId = listService.getList(console.askId("شناسهٔ فهرست")).id().value();
        String title = console.ask("عنوان");
        String priorityText = console.ask("اولویت (1=کم، 2=متوسط، 3=زیاد)");
        String deadlineText = console.ask("مهلت YYYY-MM-DD (خالی = بدون مهلت)");
        Priority priority = InputParser.parsePriority(priorityText);
        Optional<LocalDate> deadline = deadlineText.isBlank()
                ? Optional.empty() : Optional.of(InputParser.parseDate(deadlineText));
        Task task = taskService.addTask(listId, title, priority, deadline);
        console.println("کار با شناسهٔ " + task.id().value() + " اضافه شد.");
    }
}
