package todo;

import java.io.BufferedReader;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.List;
import todo.cli.Command;
import todo.cli.Console;
import todo.cli.Menu;
import todo.cli.TodoCli;
import todo.cli.command.AddTaskCommand;
import todo.cli.command.ChangeStatusCommand;
import todo.cli.command.CreateListCommand;
import todo.cli.command.DeleteListCommand;
import todo.cli.command.DeleteTaskCommand;
import todo.cli.command.EditTaskCommand;
import todo.cli.command.LoginCommand;
import todo.cli.command.LogoutCommand;
import todo.cli.command.RegisterCommand;
import todo.cli.command.ShowListsCommand;
import todo.cli.command.ShowOverdueTasksCommand;
import todo.cli.command.ShowTasksCommand;
import todo.repository.TaskRepository;
import todo.repository.TodoListRepository;
import todo.repository.UserRepository;
import todo.repository.memory.InMemoryTaskRepository;
import todo.repository.memory.InMemoryTodoListRepository;
import todo.repository.memory.InMemoryUserRepository;
import todo.security.Pbkdf2PasswordHasher;
import todo.service.AuthService;
import todo.service.ListService;
import todo.service.Session;
import todo.service.TaskService;

/** نقطهٔ راه‌اندازی؛ تنها جایی که پیاده‌سازی‌های مشخص انتخاب و به هم وصل می‌شوند. */
public final class App {
    private App() {
    }

    public static void main(String[] args) {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        run(in, out, Clock.systemDefaultZone());
    }

    /** سرهم‌کردن اجزا؛ آزمون‌ها ورودی، خروجی و ساعت را از بیرون می‌دهند. */
    public static void run(BufferedReader in, PrintStream out, Clock clock) {
        UserRepository userRepository = new InMemoryUserRepository();
        TodoListRepository listRepository = new InMemoryTodoListRepository();
        TaskRepository taskRepository = new InMemoryTaskRepository();

        Session session = new Session();
        AuthService auth = new AuthService(userRepository, new Pbkdf2PasswordHasher(), session);
        ListService lists = new ListService(listRepository, taskRepository, session);
        TaskService tasks = new TaskService(taskRepository, listRepository, session, clock);

        Console console = new Console(in, out);
        List<Command> commands = List.of(
                new RegisterCommand(auth, console),
                new LoginCommand(auth, console),
                new LogoutCommand(auth, console),
                new CreateListCommand(lists, console),
                new ShowListsCommand(lists, console),
                new DeleteListCommand(lists, console),
                new AddTaskCommand(lists, tasks, console),
                new ShowTasksCommand(lists, tasks, console),
                new EditTaskCommand(tasks, console),
                new ChangeStatusCommand(tasks, console),
                new DeleteTaskCommand(tasks, console),
                new ShowOverdueTasksCommand(tasks, console));
        new TodoCli(auth, new Menu(commands, console), console).run();
    }
}
