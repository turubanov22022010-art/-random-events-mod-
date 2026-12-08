package dev.randomevents.core;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class EventRegistry {
    private static final Map<String, RandomEvent> EVENTS = new LinkedHashMap<>();
    private static boolean initialized;

    private EventRegistry() {}

    public static void register(RandomEvent event) {
        if (initialized) throw new IllegalStateException("Event registry is frozen");
        if (event == null || event.id() == null || !event.id().matches("[a-z0-9_]+"))
            throw new IllegalArgumentException("Invalid event ID");
        if (EVENTS.putIfAbsent(event.id(), event) != null)
            throw new IllegalStateException("Duplicate event ID: " + event.id());
    }

    public static void registerAll() {
        if (initialized) return;
        dev.randomevents.events.BuiltinEvents.registerAll();
        initialized = true;
    }

    public static RandomEvent get(String id) { return EVENTS.get(id); }
    public static boolean contains(String id) { return EVENTS.containsKey(id); }
    public static Collection<RandomEvent> all() { return Collections.unmodifiableCollection(EVENTS.values()); }
    public static int size() { return EVENTS.size(); }
}
