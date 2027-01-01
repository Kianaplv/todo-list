package todo.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import todo.domain.Deadline;
import todo.domain.ListId;
import todo.domain.NotFoundException;
import todo.domain.Priority;
import todo.domain.Task;
import todo.domain.TaskId;
import todo.domain.TaskStatus;
import todo.domain.TaskTitle;
import todo.domain.TodoList;
import todo.domain.UserId;
import todo.repository.TaskRepository;
import todo.repository.TodoListRepository;

/** داستان‌های ۷ تا ۱۲: مدیریت کارها. */
public final class TaskService {
    private final TaskRepository tasks;
    private final TodoListRepository lists;
    private final CurrentUser currentUser;
    private final Clock clock;

    public TaskService(TaskRepository tasks, TodoListRepository lists, CurrentUser currentUser, Clock clock) {
        this.tasks = tasks;
        this.lists = lists;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    public Task addTask(long listId, String title, Priority priority, Optional<LocalDate> deadline) {
        TodoList list = ownList(new ListId(listId));
        TaskTitle validTitle = new TaskTitle(title);
        Optional<Deadline> validDeadline = deadline.map(date -> Deadline.newDeadline(date, today()));
        Task task = Task.create(tasks.nextId(), list.id(), validTitle, priority, validDeadline);
        tasks.save(task);
        return task;
    }

    /** به ترتیب شناسه؛ برای فهرست خالی نتیجه خالی است. */
    public List<Task> tasksOf(long listId) {
        return tasks.findAllByList(ownList(new ListId(listId)).id());
    }

    /** @throws NotFoundException اگر کار وجود نداشته باشد یا متعلق به فرد دیگری باشد */
    public Task getTask(long taskId) {
        UserId owner = currentUser.requireId();
        return tasks.findById(new TaskId(taskId))
                .filter(task -> lists.findByIdAndOwner(task.listId(), owner).isPresent())
                .orElseThrow(NotFoundException::new);
    }

    /** کاری را برمی‌گرداند که هم‌اکنون قابل ویرایش است. */
    public Task getEditableTask(long taskId) {
        Task task = getTask(taskId);
        task.requireEditable();
        return task;
    }

    /** همهٔ مقدارها پیش از ذخیره بررسی می‌شوند؛ با یک مقدار نامعتبر هیچ تغییری ثبت نمی‌شود. */
    public Task editTask(long taskId, TaskEdit edit) {
        Task task = getEditableTask(taskId);
        TaskTitle title = edit.title().map(TaskTitle::new).orElse(task.title());
        Priority priority = edit.priority().orElse(task.priority());
        Task edited = task.edit(title, priority, newDeadline(task, edit.deadline()));
        tasks.save(edited);
        return edited;
    }

    public Task changeStatus(long taskId, TaskStatus status) {
        Task changed = getTask(taskId).changeStatus(status);
        tasks.save(changed);
        return changed;
    }

    public void deleteTask(long taskId) {
        tasks.delete(getTask(taskId).id());
    }

    /** از قدیمی‌ترین مهلت به جدیدترین و برای مهلت برابر به ترتیب شناسه. */
    public List<OverdueTask> overdueTasks() {
        LocalDate today = today();
        return lists.findAllByOwner(currentUser.requireId()).stream()
                .flatMap(list -> tasks.findAllByList(list.id()).stream()
                        .filter(task -> task.isOverdue(today))
                        .map(task -> new OverdueTask(task, list)))
                .sorted(Comparator
                        .comparing((OverdueTask overdue) -> overdue.task().deadline().orElseThrow())
                        .thenComparing(overdue -> overdue.task().id()))
                .toList();
    }

    private Optional<Deadline> newDeadline(Task task, TaskEdit.DeadlineChange change) {
        if (change instanceof TaskEdit.SetDeadline set) {
            return Optional.of(Deadline.newDeadline(set.date(), today()));
        }
        return change instanceof TaskEdit.RemoveDeadline ? Optional.empty() : task.deadline();
    }

    private TodoList ownList(ListId listId) {
        return lists.findByIdAndOwner(listId, currentUser.requireId()).orElseThrow(NotFoundException::new);
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
