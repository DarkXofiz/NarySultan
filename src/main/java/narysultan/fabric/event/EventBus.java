package narysultan.fabric.event;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class EventBus {
    private static final Map<Class<?>, List<Listener>> REGISTRY = new ConcurrentHashMap<>();

    private static final class Listener {
        final Object owner;
        final Method method;
        final int priority;

        Listener(Object owner, Method method, int priority) {
            this.owner = owner;
            this.method = method;
            this.priority = priority;
        }
    }

    private EventBus() {}

    public static void register(Object target) {
        if (target == null) return;
        for (Method method : target.getClass().getDeclaredMethods()) {
            EventTarget ann = method.getAnnotation(EventTarget.class);
            if (ann == null || method.getParameterCount() != 1) continue;
            Class<?> eventType = method.getParameterTypes()[0];
            method.setAccessible(true);
            List<Listener> list = REGISTRY.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>());
            for (Listener l : list) {
                if (l.owner == target && l.method.equals(method)) return;
            }
            list.add(new Listener(target, method, ann.priority()));
            list.sort((a, b) -> Integer.compare(b.priority, a.priority));
        }
    }

    public static void unregister(Object target) {
        if (target == null) return;
        for (List<Listener> list : REGISTRY.values()) {
            list.removeIf(l -> l.owner == target);
        }
    }

    public static <T extends Event> T post(T event) {
        List<Listener> list = REGISTRY.get(event.getClass());
        if (list == null || list.isEmpty()) return event;
        for (Listener l : list) {
            try {
                l.method.invoke(l.owner, event);
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }
        return event;
    }
}
