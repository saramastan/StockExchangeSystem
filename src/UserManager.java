import java.security.InvalidParameterException;
import java.util.TreeMap;

public class UserManager {
    private static final UserManager INSTANCE = new UserManager();
    private final TreeMap<String, User> users = new TreeMap<>();

    private UserManager() {}

    public static UserManager getInstance() {
        return INSTANCE;
    }

    public void init(String[] usersIn) {
        if (usersIn == null) {
            throw new InvalidParameterException("usersIn is null");
        }
        users.clear();
        for (String id : usersIn) {
            if (id == null) continue;
            String trimmed = id.trim();
            if (trimmed.isEmpty()) continue;

            try {
                User u = new User(trimmed);
                users.putIfAbsent(u.getUserId(), u);
            } catch (InvalidParameterException ex) {
            }
        }
    }

    public void updateTradable(String userId, TradableDTO o) {
        if (userId == null) {
            throw new InvalidParameterException("userId is null");
        }
        if (o == null) {
            throw new InvalidParameterException("TradableDTO is null");
        }
        User u = users.get(userId);
        if (u == null) {
            throw new InvalidParameterException("No such user: " + userId);
        }
        u.updateTradable(o);
    }

    public User getUser(String userId) {
        User u = users.get(userId);
        if (u == null) throw new InvalidParameterException("No user: " + userId);
        return u;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (User u : users.values()) {
            sb.append(u.toString()).append("\n");
        }
        return sb.toString();
    }
}

