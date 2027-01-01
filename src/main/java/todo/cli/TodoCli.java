package todo.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.model.TodoList;
import todo.service.TodoException;
import todo.service.TodoService;

/** رابط خط فرمان؛ شمارهٔ هر گزینهٔ منو همان شمارهٔ داستان کاربری است. */
public class TodoCli {
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private final TodoService service;
    private final BufferedReader in;
    private final PrintStream out;

    public TodoCli(TodoService service, BufferedReader in, PrintStream out) {
        this.service = service;
        this.in = in;
        this.out = out;
    }

    public void run() {
        out.println("مدیریت کارهای روزانه");
        printMenu();
        while (true) {
            String choice = prompt("شمارهٔ عملیات");
            if (choice == null || latinDigits(choice).equals("0")) {
                out.println("به امید دیدار!");
                return;
            }
            try {
                execute(latinDigits(choice));
            } catch (TodoException e) {
                out.println("خطا: " + e.getMessage());
            }
        }
    }

    private void execute(String choice) {
        switch (choice) {
            case "1" -> register();
            case "2" -> login();
            case "3" -> logout();
            case "4" -> createList();
            case "5" -> showLists();
            case "6" -> deleteList();
            case "7" -> addTask();
            case "8" -> showTasks();
            case "9" -> editTask();
            case "10" -> changeStatus();
            case "11" -> deleteTask();
            case "12" -> showOverdueTasks();
            case "h" -> printMenu();
            default -> throw new TodoException("گزینه نامعتبر است؛ برای دیدن منو h را وارد کنید.");
        }
    }

    private void printMenu() {
        out.println("----------------------------------------");
        if (!service.isLoggedIn()) {
            out.println(" 1) ثبت‌نام");
            out.println(" 2) ورود");
        } else {
            out.println(" 3) خروج از حساب");
            out.println(" 4) ایجاد فهرست");
            out.println(" 5) مشاهدهٔ فهرست‌ها");
            out.println(" 6) حذف فهرست");
            out.println(" 7) افزودن کار");
            out.println(" 8) مشاهدهٔ کارهای یک فهرست");
            out.println(" 9) ویرایش کار");
            out.println("10) تغییر وضعیت کار");
            out.println("11) حذف کار");
            out.println("12) مشاهدهٔ کارهای عقب‌افتاده");
        }
        out.println(" h) نمایش منو");
        out.println(" 0) پایان برنامه");
        out.println("----------------------------------------");
    }

    private void register() {
        service.requireLoggedOut();
        String username = ask("نام کاربری");
        String password = ask("رمز عبور (دست‌کم ۸ نویسه)");
        String name = service.register(username, password);
        out.println("حساب «" + name + "» ساخته شد؛ اکنون می‌توانید وارد شوید.");
    }

    private void login() {
        service.requireLoggedOut();
        String username = ask("نام کاربری");
        String password = ask("رمز عبور");
        String name = service.login(username, password);
        out.println("خوش آمدید، " + name + "!");
        printMenu();
    }

    private void logout() {
        service.logout();
        out.println("از حساب خارج شدید.");
        printMenu();
    }

    private void createList() {
        service.requireLoggedIn();
        TodoList list = service.createList(ask("نام فهرست"));
        out.println("فهرست «" + list.getName() + "» با شناسهٔ " + list.getId() + " ساخته شد.");
    }

    private void showLists() {
        List<TodoList> lists = service.getLists();
        if (lists.isEmpty()) {
            out.println("هنوز فهرستی ندارید.");
            return;
        }
        for (TodoList list : lists) {
            out.println("[" + list.getId() + "] " + list.getName()
                    + " | کارهای انجام‌نشده: " + service.countPending(list.getId()));
        }
    }

    private void deleteList() {
        service.requireLoggedIn();
        service.deleteList(askId("شناسهٔ فهرست"));
        out.println("فهرست حذف شد.");
    }

    private void addTask() {
        service.requireLoggedIn();
        long listId = service.getList(askId("شناسهٔ فهرست")).getId();
        String title = ask("عنوان");
        String priority = ask("اولویت (1=کم، 2=متوسط، 3=زیاد)");
        String deadline = ask("مهلت YYYY-MM-DD (خالی = بدون مهلت)");
        Task task = service.addTask(listId, title, parsePriority(priority),
                deadline.isBlank() ? null : parseDate(deadline));
        out.println("کار با شناسهٔ " + task.getId() + " اضافه شد.");
    }

    private void showTasks() {
        service.requireLoggedIn();
        TodoList list = service.getList(askId("شناسهٔ فهرست"));
        List<Task> tasks = service.getTasks(list.getId());
        if (tasks.isEmpty()) {
            out.println("فهرست «" + list.getName() + "» کاری ندارد.");
            return;
        }
        out.println("کارهای فهرست «" + list.getName() + "»:");
        for (Task task : tasks) {
            out.println(format(task));
        }
    }

    private void editTask() {
        service.requireLoggedIn();
        Task task = service.getEditableTask(askId("شناسهٔ کار"));
        out.println(format(task));
        String title = ask("عنوان جدید (خالی = بدون تغییر)");
        String priority = ask("اولویت جدید (1=کم، 2=متوسط، 3=زیاد، خالی = بدون تغییر)");
        String deadline = ask("مهلت جدید YYYY-MM-DD (خالی = بدون تغییر، - = حذف مهلت)");
        if (title.isEmpty() && priority.isEmpty() && deadline.isEmpty()) {
            out.println("تغییری وارد نشد.");
            return;
        }
        service.editTask(task.getId(),
                title.isEmpty() ? null : title,
                priority.isEmpty() ? null : parsePriority(priority),
                !deadline.isEmpty(),
                deadline.isEmpty() || deadline.strip().equals("-") ? null : parseDate(deadline));
        out.println("کار ویرایش شد.");
        out.println(format(service.getTask(task.getId())));
    }

    private void changeStatus() {
        service.requireLoggedIn();
        Task task = service.getTask(askId("شناسهٔ کار"));
        out.println(format(task));
        TaskStatus status = parseStatus(ask("وضعیت جدید (1=انجام‌شده، 2=انجام‌نشده)"));
        service.changeStatus(task.getId(), status);
        out.println("وضعیت کار به «" + label(status) + "» تغییر کرد.");
    }

    private void deleteTask() {
        service.requireLoggedIn();
        Task task = service.getTask(askId("شناسهٔ کار"));
        out.println(format(task));
        String answer = ask("این کار حذف شود؟ (بله/خیر)").strip();
        if (!answer.equals("بله") && !answer.equalsIgnoreCase("y")) {
            out.println("حذف لغو شد.");
            return;
        }
        service.deleteTask(task.getId());
        out.println("کار حذف شد.");
    }

    private void showOverdueTasks() {
        List<Task> tasks = service.getOverdueTasks();
        if (tasks.isEmpty()) {
            out.println("کار عقب‌افتاده‌ای ندارید.");
            return;
        }
        for (Task task : tasks) {
            out.println(format(task) + " | فهرست: " + service.getList(task.getListId()).getName());
        }
    }

    private String format(Task task) {
        return "[" + task.getId() + "] " + task.getTitle()
                + " | اولویت: " + label(task.getPriority())
                + " | مهلت: " + (task.getDeadline() == null ? "بدون مهلت" : DATE.format(task.getDeadline()))
                + " | وضعیت: " + label(task.getStatus());
    }

    private String label(Priority priority) {
        return switch (priority) {
            case LOW -> "کم";
            case MEDIUM -> "متوسط";
            case HIGH -> "زیاد";
        };
    }

    private String label(TaskStatus status) {
        return status == TaskStatus.DONE ? "انجام‌شده" : "انجام‌نشده";
    }

    private Priority parsePriority(String text) {
        return switch (latinDigits(text)) {
            case "1", "کم" -> Priority.LOW;
            case "2", "متوسط" -> Priority.MEDIUM;
            case "3", "زیاد" -> Priority.HIGH;
            default -> throw new TodoException("اولویت باید کم، متوسط یا زیاد باشد.");
        };
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(latinDigits(text), DATE);
        } catch (DateTimeParseException e) {
            throw new TodoException("مهلت باید تاریخ میلادی معتبر با قالب YYYY-MM-DD باشد.");
        }
    }

    private TaskStatus parseStatus(String text) {
        return switch (latinDigits(text)) {
            case "1", "انجام‌شده" -> TaskStatus.DONE;
            case "2", "انجام‌نشده" -> TaskStatus.PENDING;
            default -> throw new TodoException("وضعیت باید انجام‌شده یا انجام‌نشده باشد.");
        };
    }

    private long askId(String label) {
        try {
            return Long.parseLong(latinDigits(ask(label)));
        } catch (NumberFormatException e) {
            throw new TodoException("شناسه باید عدد باشد.");
        }
    }

    /** رقم‌های فارسی را به لاتین تبدیل می‌کند تا ورودی با صفحه‌کلید فارسی هم پذیرفته شود. */
    private static String latinDigits(String text) {
        StringBuilder result = new StringBuilder();
        for (char c : text.strip().toCharArray()) {
            result.append(Character.isDigit(c) ? (char) ('0' + Character.digit(c, 10)) : c);
        }
        return result.toString();
    }

    private String ask(String label) {
        String line = prompt(label);
        if (line == null) {
            throw new TodoException("ورودی پایان یافت.");
        }
        return line;
    }

    private String prompt(String label) {
        out.print(label + ": ");
        out.flush();
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
