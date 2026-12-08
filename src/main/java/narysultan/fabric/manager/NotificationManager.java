package narysultan.fabric.manager;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class NotificationManager {
    public static final class Notification {
        public final String title;
        public final String message;
        public final long createdAt;
        public final long durationMs;
        public final boolean enabled;

        public Notification(String title, String message, boolean enabled, long durationMs) {
            this.title = title;
            this.message = message;
            this.enabled = enabled;
            this.createdAt = System.currentTimeMillis();
            this.durationMs = durationMs;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() - createdAt > durationMs;
        }
    }

    private static final List<Notification> LIST = new CopyOnWriteArrayList<>();

    private NotificationManager() {}

    public static void push(String title, String message, boolean enabled) {
        LIST.add(new Notification(title, message, enabled, 2000L));
        if (LIST.size() > 6) LIST.remove(0);
    }

    public static List<Notification> getNotifications() {
        LIST.removeIf(Notification::isExpired);
        return LIST;
    }
}
