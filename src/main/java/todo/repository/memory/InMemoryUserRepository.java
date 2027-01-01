package todo.repository.memory;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import todo.domain.User;
import todo.domain.UserId;
import todo.domain.Username;
import todo.repository.UserRepository;

/** کاربران در حافظه؛ با پایان برنامه از بین می‌روند. */
public final class InMemoryUserRepository implements UserRepository {
    private final Map<UserId, User> users = new TreeMap<>();
    private long lastId;

    @Override
    public UserId nextId() {
        return new UserId(++lastId);
    }

    @Override
    public void save(User user) {
        users.put(user.id(), user);
    }

    @Override
    public Optional<User> findByUsername(Username username) {
        return users.values().stream().filter(user -> user.username().equals(username)).findFirst();
    }
}
