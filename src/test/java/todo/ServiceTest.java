package todo;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import todo.domain.AuthenticationException;
import todo.domain.DataAccessException;
import todo.domain.Deadline;
import todo.domain.InvalidValueException;
import todo.domain.ListId;
import todo.domain.NotFoundException;
import todo.domain.PasswordHash;
import todo.domain.Priority;
import todo.domain.RawPassword;
import todo.domain.RuleViolationException;
import todo.domain.Task;
import todo.domain.TaskId;
import todo.domain.TaskStatus;
import todo.domain.TaskTitle;
import todo.domain.User;
import todo.domain.UserId;
import todo.domain.Username;
import todo.repository.TaskRepository;
import todo.repository.UserRepository;
import todo.repository.memory.InMemoryTaskRepository;
import todo.repository.memory.InMemoryTodoListRepository;
import todo.repository.memory.InMemoryUserRepository;
import todo.security.Pbkdf2PasswordHasher;
import todo.service.AuthService;
import todo.service.ListService;
import todo.service.PasswordHasher;
import todo.service.Session;
import todo.service.TaskEdit;
import todo.service.TaskService;

/** سرویس‌ها و قرارداد مخزن‌ها را بدون خط فرمان می‌سنجد. */
public final class ServiceTest {
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);
    private static final Clock CLOCK =
            Clock.fixed(TODAY.atTime(12, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    private static int checks;
    private static int failures;

    private ServiceTest() {
    }

    public static void main(String[] args) {
        passwordIsStoredAsSaltedHash();
        servicesRefuseGuests();
        otherUsersDataLooksMissing();
        invalidEditChangesNothing();
        oldDeadlineSurvivesUnrelatedEdit();
        emptyResultIsNotAnError();
        accessFailureIsNotAnEmptyResult();
        System.out.println(checks + " checks, " + failures + " failures");
        if (failures > 0) {
            System.exit(1);
        }
    }

    private static void passwordIsStoredAsSaltedHash() {
        PasswordHasher hasher = new Pbkdf2PasswordHasher();
        PasswordHash first = hasher.hash(new RawPassword("secret-123"));
        PasswordHash second = hasher.hash(new RawPassword("secret-123"));
        check("hash hides the password", !first.value().contains("secret-123"));
        check("same password gets different hashes", !first.equals(second));
        check("correct password matches", hasher.matches("secret-123", first));
        check("wrong password does not match", !hasher.matches("secret-124", first));
        check("raw password is not printable", !new RawPassword("secret-123").toString().contains("secret"));
    }

    private static void servicesRefuseGuests() {
        Fixture f = new Fixture(new InMemoryTaskRepository());
        rejects("guest cannot create a list", AuthenticationException.class, () -> f.lists.createList("a"));
        rejects("guest cannot see lists", AuthenticationException.class, f.lists::summaries);
        rejects("guest cannot delete a list", AuthenticationException.class, () -> f.lists.deleteList(1));
        rejects("guest cannot add a task", AuthenticationException.class,
                () -> f.tasks.addTask(1, "t", Priority.LOW, Optional.empty()));
        rejects("guest cannot see tasks", AuthenticationException.class, () -> f.tasks.tasksOf(1));
        rejects("guest cannot edit a task", AuthenticationException.class,
                () -> f.tasks.editTask(1, title("t")));
        rejects("guest cannot change status", AuthenticationException.class,
                () -> f.tasks.changeStatus(1, TaskStatus.DONE));
        rejects("guest cannot delete a task", AuthenticationException.class, () -> f.tasks.deleteTask(1));
        rejects("guest cannot see overdue tasks", AuthenticationException.class, f.tasks::overdueTasks);
    }

    private static void otherUsersDataLooksMissing() {
        Fixture f = new Fixture(new InMemoryTaskRepository());
        f.enter("kiana");
        long list = f.lists.createList("a").id().value();
        long task = f.tasks.addTask(list, "t", Priority.LOW, Optional.empty()).id().value();
        f.auth.logout();
        f.enter("sara");
        rejects("foreign list", NotFoundException.class, () -> f.lists.getList(list));
        rejects("foreign list deletion", NotFoundException.class, () -> f.lists.deleteList(list));
        rejects("foreign task", NotFoundException.class, () -> f.tasks.getTask(task));
        rejects("foreign task deletion", NotFoundException.class, () -> f.tasks.deleteTask(task));
        rejects("foreign task status", NotFoundException.class, () -> f.tasks.changeStatus(task, TaskStatus.DONE));
        check("foreign task is unchanged", f.taskRepository.findById(new TaskId(task)).orElseThrow().isPending());
    }

    private static void invalidEditChangesNothing() {
        Fixture f = new Fixture(new InMemoryTaskRepository());
        f.enter("kiana");
        long list = f.lists.createList("a").id().value();
        Task before = f.tasks.addTask(list, "old", Priority.LOW, Optional.of(TODAY));
        TaskEdit edit = new TaskEdit(Optional.of("new"), Optional.of(Priority.HIGH),
                new TaskEdit.SetDeadline(TODAY.minusDays(1)));
        rejects("past deadline", InvalidValueException.class, () -> f.tasks.editTask(before.id().value(), edit));
        Task after = f.tasks.getTask(before.id().value());
        check("title kept", after.title().value().equals("old"));
        check("priority kept", after.priority() == Priority.LOW);
        check("deadline kept", after.deadline().equals(before.deadline()));
        f.tasks.changeStatus(before.id().value(), TaskStatus.DONE);
        rejects("done task is not editable", RuleViolationException.class,
                () -> f.tasks.editTask(before.id().value(), title("x")));
    }

    private static void oldDeadlineSurvivesUnrelatedEdit() {
        InMemoryTaskRepository repository = new InMemoryTaskRepository();
        Fixture f = new Fixture(repository);
        f.enter("kiana");
        ListId list = f.lists.createList("a").id();
        Task overdue = Task.create(repository.nextId(), list, new TaskTitle("t"), Priority.LOW,
                Optional.of(new Deadline(TODAY.minusDays(3))));
        repository.save(overdue);
        check("task is overdue", f.tasks.overdueTasks().size() == 1);
        Task edited = f.tasks.editTask(overdue.id().value(), title("t2"));
        check("old deadline kept", edited.deadline().equals(overdue.deadline()));
    }

    private static void emptyResultIsNotAnError() {
        check("unknown username", new InMemoryUserRepository().findByUsername(new Username("x")).isEmpty());
        check("no lists", new InMemoryTodoListRepository().findAllByOwner(new UserId(1)).isEmpty());
        check("unknown task", new InMemoryTaskRepository().findById(new TaskId(1)).isEmpty());
        check("no tasks", new InMemoryTaskRepository().findAllByList(new ListId(1)).isEmpty());
    }

    private static void accessFailureIsNotAnEmptyResult() {
        Fixture f = new Fixture(new BrokenTaskRepository());
        f.enter("kiana");
        long list = f.lists.createList("a").id().value();
        rejects("viewing tasks reports the failure", DataAccessException.class, () -> f.tasks.tasksOf(list));
        rejects("missing task is not assumed", DataAccessException.class, () -> f.tasks.getTask(1));
        rejects("list is not deleted as if it were empty", DataAccessException.class, () -> f.lists.deleteList(list));
        check("list still exists", f.lists.getList(list).id().value() == list);

        AuthService auth = new AuthService(new BrokenUserRepository(), new PlainHasher(), new Session());
        rejects("login failure is not wrong credentials", DataAccessException.class,
                () -> auth.login("kiana", "secret-123"));
        check("user stays a guest", !auth.isLoggedIn());
    }

    private static TaskEdit title(String title) {
        return new TaskEdit(Optional.of(title), Optional.empty(), new TaskEdit.KeepDeadline());
    }

    private static void check(String name, boolean ok) {
        checks++;
        if (!ok) {
            failures++;
            System.out.println("FAIL " + name);
        }
    }

    private static void rejects(String name, Class<? extends RuntimeException> expected, Runnable action) {
        try {
            action.run();
            check(name + " (nothing was thrown)", false);
        } catch (RuntimeException e) {
            check(name + " (got " + e + ")", expected.isInstance(e));
        }
    }

    /** سرویس‌ها با مخزن‌های دلخواه؛ نشان می‌دهد پیاده‌سازی مخزن بدون تغییر سرویس عوض می‌شود. */
    private static final class Fixture {
        private final TaskRepository taskRepository;
        private final AuthService auth;
        private final ListService lists;
        private final TaskService tasks;

        Fixture(TaskRepository taskRepository) {
            this.taskRepository = taskRepository;
            Session session = new Session();
            InMemoryTodoListRepository listRepository = new InMemoryTodoListRepository();
            auth = new AuthService(new InMemoryUserRepository(), new PlainHasher(), session);
            lists = new ListService(listRepository, taskRepository, session);
            tasks = new TaskService(taskRepository, listRepository, session, CLOCK);
        }

        void enter(String username) {
            auth.register(username, "secret-123");
            auth.login(username, "secret-123");
        }
    }

    /** جایگزین سریع هش فقط برای آزمون. */
    private static final class PlainHasher implements PasswordHasher {
        @Override
        public PasswordHash hash(RawPassword password) {
            return new PasswordHash("#" + password.value());
        }

        @Override
        public boolean matches(String password, PasswordHash hash) {
            return hash.value().equals("#" + password);
        }
    }

    private static DataAccessException broken() {
        return new DataAccessException("storage is unavailable", null);
    }

    private static final class BrokenTaskRepository implements TaskRepository {
        @Override
        public TaskId nextId() {
            throw broken();
        }

        @Override
        public void save(Task task) {
            throw broken();
        }

        @Override
        public Optional<Task> findById(TaskId id) {
            throw broken();
        }

        @Override
        public List<Task> findAllByList(ListId listId) {
            throw broken();
        }

        @Override
        public void delete(TaskId id) {
            throw broken();
        }
    }

    private static final class BrokenUserRepository implements UserRepository {
        @Override
        public UserId nextId() {
            throw broken();
        }

        @Override
        public void save(User user) {
            throw broken();
        }

        @Override
        public Optional<User> findByUsername(Username username) {
            throw broken();
        }
    }
}
