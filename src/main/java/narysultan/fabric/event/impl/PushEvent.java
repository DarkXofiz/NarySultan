package narysultan.fabric.event.impl;

import narysultan.fabric.event.Event;

public class PushEvent extends Event {
    public enum Type { ENTITY, WATER, BLOCK }

    private final Type type;

    public PushEvent(Type type) {
        this.type = type;
    }

    public Type getType() {
        return type;
    }
}
