package todo.service;

import java.util.List;
import todo.domain.ListId;
import todo.domain.ListName;
import todo.domain.NotFoundException;
import todo.domain.RuleViolationException;
import todo.domain.Task;
import todo.domain.TodoList;
import todo.domain.UserId;
import todo.repository.TaskRepository;
import todo.repository.TodoListRepository;

/** داستان‌های ۴ تا ۶: ایجاد، مشاهده و حذف فهرست. */
public final class ListService {
    private final TodoListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUser currentUser;

    public ListService(TodoListRepository lists, TaskRepository tasks, CurrentUser currentUser) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
    }

    public TodoList createList(String rawName) {
        UserId owner = currentUser.requireId();
        ListName name = new ListName(rawName);
        if (lists.findByOwnerAndName(owner, name).isPresent()) {
            throw new RuleViolationException("فهرستی با این نام دارید.");
        }
        TodoList list = new TodoList(lists.nextId(), owner, name);
        lists.save(list);
        return list;
    }

    /** به ترتیب شناسه؛ اگر کاربر فهرستی نداشته باشد نتیجه خالی است. */
    public List<ListSummary> summaries() {
        return lists.findAllByOwner(currentUser.requireId()).stream()
                .map(list -> new ListSummary(list, countPending(list)))
                .toList();
    }

    /** @throws NotFoundException اگر فهرست وجود نداشته باشد یا متعلق به فرد دیگری باشد */
    public TodoList getList(long listId) {
        return lists.findByIdAndOwner(new ListId(listId), currentUser.requireId())
                .orElseThrow(NotFoundException::new);
    }

    /** @throws RuleViolationException اگر فهرست حتی یک کار (با هر وضعیتی) داشته باشد */
    public void deleteList(long listId) {
        TodoList list = getList(listId);
        int count = tasks.findAllByList(list.id()).size();
        if (count > 0) {
            throw new RuleViolationException(
                    "فقط فهرست خالی قابل حذف است؛ این فهرست " + count + " کار دارد.");
        }
        lists.delete(list.id());
    }

    private long countPending(TodoList list) {
        return tasks.findAllByList(list.id()).stream().filter(Task::isPending).count();
    }
}
