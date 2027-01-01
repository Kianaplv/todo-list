package todo.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.model.TodoList;
import todo.model.User;

/** همهٔ منطق برنامه و داده‌های درون‌حافظه‌ای نسخهٔ اولیه. */
public class TodoService {
    private static final int HASH_ITERATIONS = 600_000;

    private final Clock clock;
    private final Map<Long, User> users = new LinkedHashMap<>();
    private final Map<Long, TodoList> lists = new LinkedHashMap<>();
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long nextUserId = 1;
    private long nextListId = 1;
    private long nextTaskId = 1;
    private User currentUser;

    public TodoService(Clock clock) {
        this.clock = clock;
    }

    public String register(String username, String password) {
        requireLoggedOut();
        String name = username.strip();
        if (name.isEmpty()) {
            throw new TodoException("نام کاربری الزامی است.");
        }
        if (password.isBlank()) {
            throw new TodoException("رمز عبور الزامی است.");
        }
        if (password.codePointCount(0, password.length()) < 8) {
            throw new TodoException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }
        if (findUser(name) != null) {
            throw new TodoException("این نام کاربری قبلاً ثبت شده است.");
        }
        User user = new User(nextUserId++, name, hash(password));
        users.put(user.getId(), user);
        return name;
    }

    public String login(String username, String password) {
        requireLoggedOut();
        User user = findUser(username.strip());
        if (user == null || !matches(password, user.getPasswordHash())) {
            throw new TodoException("نام کاربری یا رمز عبور نادرست است.");
        }
        currentUser = user;
        return user.getUsername();
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void requireLoggedOut() {
        if (currentUser != null) {
            throw new TodoException("ابتدا از حساب فعلی خارج شوید.");
        }
    }

    public void logout() {
        requireLoggedIn();
        currentUser = null;
    }

    public void requireLoggedIn() {
        if (currentUser == null) {
            throw new TodoException("برای این عملیات ابتدا وارد حساب خود شوید.");
        }
    }

    public TodoList createList(String rawName) {
        requireLoggedIn();
        String name = rawName.strip();
        int length = name.codePointCount(0, name.length());
        if (length < 1 || length > 40) {
            throw new TodoException("نام فهرست باید بین ۱ تا ۴۰ نویسه باشد.");
        }
        for (TodoList list : myLists()) {
            if (list.getName().equals(name)) {
                throw new TodoException("فهرستی با این نام دارید.");
            }
        }
        TodoList list = new TodoList(nextListId++, currentUser.getId(), name);
        lists.put(list.getId(), list);
        return list;
    }

    public List<TodoList> getLists() {
        requireLoggedIn();
        return myLists();
    }

    public int countPending(long listId) {
        int count = 0;
        for (Task task : tasksOf(getList(listId))) {
            if (task.getStatus() == TaskStatus.PENDING) {
                count++;
            }
        }
        return count;
    }

    public TodoList getList(long listId) {
        requireLoggedIn();
        TodoList list = lists.get(listId);
        if (list == null || list.getOwnerId() != currentUser.getId()) {
            throw new TodoException("مورد یافت نشد");
        }
        return list;
    }

    public void deleteList(long listId) {
        TodoList list = getList(listId);
        int count = tasksOf(list).size();
        if (count > 0) {
            throw new TodoException("فقط فهرست خالی قابل حذف است؛ این فهرست " + count + " کار دارد.");
        }
        lists.remove(list.getId());
    }

    public Task addTask(long listId, String rawTitle, Priority priority, LocalDate deadline) {
        TodoList list = getList(listId);
        String title = validTitle(rawTitle);
        checkDeadline(deadline);
        Task task = new Task(nextTaskId++, list.getId(), title, priority, deadline);
        tasks.put(task.getId(), task);
        return task;
    }

    public List<Task> getTasks(long listId) {
        return tasksOf(getList(listId));
    }

    public Task getTask(long taskId) {
        requireLoggedIn();
        Task task = tasks.get(taskId);
        if (task == null || lists.get(task.getListId()).getOwnerId() != currentUser.getId()) {
            throw new TodoException("مورد یافت نشد");
        }
        return task;
    }

    public Task getEditableTask(long taskId) {
        Task task = getTask(taskId);
        if (task.getStatus() == TaskStatus.DONE) {
            throw new TodoException("فقط کار انجام‌نشده قابل ویرایش است.");
        }
        return task;
    }

    /** مقدار null برای عنوان یا اولویت یعنی «بدون تغییر»؛ مهلت فقط با changeDeadline عوض می‌شود. */
    public void editTask(long taskId, String rawTitle, Priority priority,
                         boolean changeDeadline, LocalDate deadline) {
        Task task = getEditableTask(taskId);
        String title = rawTitle == null ? task.getTitle() : validTitle(rawTitle);
        if (changeDeadline) {
            checkDeadline(deadline);
        }
        task.setTitle(title);
        if (priority != null) {
            task.setPriority(priority);
        }
        if (changeDeadline) {
            task.setDeadline(deadline);
        }
    }

    public void changeStatus(long taskId, TaskStatus status) {
        Task task = getTask(taskId);
        if (task.getStatus() == status) {
            throw new TodoException("وضعیت کار هم‌اکنون «"
                    + (status == TaskStatus.DONE ? "انجام‌شده" : "انجام‌نشده") + "» است.");
        }
        task.setStatus(status);
    }

    public void deleteTask(long taskId) {
        tasks.remove(getTask(taskId).getId());
    }

    public List<Task> getOverdueTasks() {
        requireLoggedIn();
        LocalDate today = LocalDate.now(clock);
        List<Task> result = new ArrayList<>();
        for (TodoList list : myLists()) {
            for (Task task : tasksOf(list)) {
                if (task.getStatus() == TaskStatus.PENDING
                        && task.getDeadline() != null && task.getDeadline().isBefore(today)) {
                    result.add(task);
                }
            }
        }
        result.sort(Comparator.comparing(Task::getDeadline).thenComparing(Task::getId));
        return result;
    }

    private User findUser(String username) {
        for (User user : users.values()) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    private List<TodoList> myLists() {
        List<TodoList> result = new ArrayList<>();
        for (TodoList list : lists.values()) {
            if (list.getOwnerId() == currentUser.getId()) {
                result.add(list);
            }
        }
        return result;
    }

    private List<Task> tasksOf(TodoList list) {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.getListId() == list.getId()) {
                result.add(task);
            }
        }
        return result;
    }

    private String validTitle(String rawTitle) {
        String title = rawTitle.strip();
        int length = title.codePointCount(0, title.length());
        if (length < 1 || length > 80) {
            throw new TodoException("عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.");
        }
        return title;
    }

    private void checkDeadline(LocalDate deadline) {
        if (deadline != null && deadline.isBefore(LocalDate.now(clock))) {
            throw new TodoException("مهلت نمی‌تواند پیش از امروز باشد.");
        }
    }

    private static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt)
                + ":" + Base64.getEncoder().encodeToString(pbkdf2(password, salt));
    }

    private static boolean matches(String password, String stored) {
        String[] parts = stored.split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        return MessageDigest.isEqual(Base64.getDecoder().decode(parts[1]), pbkdf2(password, salt));
    }

    private static byte[] pbkdf2(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, HASH_ITERATIONS, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 is not available", e);
        }
    }
}
