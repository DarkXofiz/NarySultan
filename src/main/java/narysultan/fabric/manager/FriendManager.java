package narysultan.fabric.manager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public final class FriendManager {
    private static final FriendManager INSTANCE = new FriendManager();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private final Map<String, String> friends = new LinkedHashMap<>();

    private FriendManager() {}

    public static FriendManager getInstance() {
        return INSTANCE;
    }

    public boolean add(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        String key = name.trim();
        for (String existing : friends.keySet()) {
            if (existing.equalsIgnoreCase(key)) return false;
        }
        friends.put(key, LocalDateTime.now().format(FMT));
        return true;
    }

    public boolean remove(String name) {
        if (name == null) return false;
        Iterator<String> it = friends.keySet().iterator();
        while (it.hasNext()) {
            if (it.next().equalsIgnoreCase(name.trim())) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public void clear() {
        friends.clear();
    }

    public void toggle(String name) {
        if (isFriend(name)) remove(name);
        else add(name);
    }

    public boolean isFriend(String name) {
        if (name == null) return false;
        for (String existing : friends.keySet()) {
            if (existing.equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    public Set<String> getFriends() {
        return Collections.unmodifiableSet(friends.keySet());
    }

    public Map<String, String> getFriendsWithDate() {
        return Collections.unmodifiableMap(friends);
    }
}
