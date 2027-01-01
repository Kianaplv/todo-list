package todo.cli.command;

import todo.cli.Command;
import todo.cli.Console;
import todo.cli.InputParser;
import todo.cli.TaskFormatter;
import todo.domain.Task;
import todo.service.TaskService;

/** داستان ۱۱: حذف کار پس از تأیید کاربر. */
public final class DeleteTaskCommand implements Command {
    private final TaskService taskService;
    private final Console console;

    public DeleteTaskCommand(TaskService taskService, Console console) {
        this.taskService = taskService;
        this.console = console;
    }

    @Override
    public String key() {
        return "11";
    }

    @Override
    public String title() {
        return "حذف کار";
    }

    @Override
    public Access access() {
        return Access.MEMBER;
    }

    @Override
    public void execute() {
        Task task = taskService.getTask(console.askId("شناسهٔ کار"));
        console.println(TaskFormatter.format(task));
        if (!InputParser.isYes(console.ask("این کار حذف شود؟ (بله/خیر)"))) {
            console.println("حذف لغو شد.");
            return;
        }
        taskService.deleteTask(task.id().value());
        console.println("کار حذف شد.");
    }
}
