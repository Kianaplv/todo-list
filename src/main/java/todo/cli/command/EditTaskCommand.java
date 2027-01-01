package todo.cli.command;

import java.util.Optional;
import todo.cli.Command;
import todo.cli.Console;
import todo.cli.InputParser;
import todo.cli.TaskFormatter;
import todo.domain.Task;
import todo.service.TaskEdit;
import todo.service.TaskService;

/** داستان ۹: ویرایش کار. */
public final class EditTaskCommand implements Command {
    private final TaskService taskService;
    private final Console console;

    public EditTaskCommand(TaskService taskService, Console console) {
        this.taskService = taskService;
        this.console = console;
    }

    @Override
    public String key() {
        return "9";
    }

    @Override
    public String title() {
        return "ویرایش کار";
    }

    @Override
    public Access access() {
        return Access.MEMBER;
    }

    @Override
    public void execute() {
        Task task = taskService.getEditableTask(console.askId("شناسهٔ کار"));
        console.println(TaskFormatter.format(task));
        String title = console.ask("عنوان جدید (خالی = بدون تغییر)");
        String priority = console.ask("اولویت جدید (1=کم، 2=متوسط، 3=زیاد، خالی = بدون تغییر)");
        String deadline = console.ask("مهلت جدید YYYY-MM-DD (خالی = بدون تغییر، - = حذف مهلت)");
        if (title.isEmpty() && priority.isEmpty() && deadline.isEmpty()) {
            console.println("تغییری وارد نشد.");
            return;
        }
        TaskEdit edit = new TaskEdit(
                given(title),
                given(priority).map(InputParser::parsePriority),
                parseDeadlineChange(deadline));
        Task edited = taskService.editTask(task.id().value(), edit);
        console.println("کار ویرایش شد.");
        console.println(TaskFormatter.format(edited));
    }

    private static Optional<String> given(String text) {
        return text.isEmpty() ? Optional.empty() : Optional.of(text);
    }

    private static TaskEdit.DeadlineChange parseDeadlineChange(String text) {
        if (text.isEmpty()) {
            return new TaskEdit.KeepDeadline();
        }
        if (text.strip().equals("-")) {
            return new TaskEdit.RemoveDeadline();
        }
        return new TaskEdit.SetDeadline(InputParser.parseDate(text));
    }
}
