package dev.randomevents.core;

import dev.randomevents.events.BuiltinEvents;
import dev.randomevents.event.epic.EpicBatchOne;
import dev.randomevents.event.epic.EpicBatchTwo;
import dev.randomevents.event.epic.EpicBatchThree;
import dev.randomevents.event.epic.EpicBatchFour;
import dev.randomevents.event.epic.EpicBatchFive;
import dev.randomevents.event.epic.EpicBatchSix;
import dev.randomevents.event.epic.EpicBatchSeven;
import dev.randomevents.event.epic.EpicBatchEight;
import dev.randomevents.event.epic.EpicBatchNine;
import dev.randomevents.event.epic.EpicBatchTen;
import dev.randomevents.events.BatchOneEvents;
import dev.randomevents.events.BatchTwoEvents;
import dev.randomevents.events.BatchThreeEvents;
import dev.randomevents.events.BatchFourEvents;
import dev.randomevents.events.BatchFiveEvents;
import dev.randomevents.events.BatchSixEvents;
import dev.randomevents.events.BatchSevenEvents;
import dev.randomevents.events.BatchEightEvents;
import dev.randomevents.events.BatchNineEvents;
import dev.randomevents.events.BatchTenEvents;
import dev.randomevents.events.BatchElevenEvents;
import dev.randomevents.events.BatchTwelveEvents;
import dev.randomevents.events.BatchThirteenEvents;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class EventRegistry {
    private static final Map<String, RandomEvent> EVENTS = new LinkedHashMap<>();
    private static boolean frozen;

    private EventRegistry() {}

    public static void register(RandomEvent event) {
        if (frozen) throw new IllegalStateException("Event registry is frozen");
        if (event == null || event.id() == null || event.id().isBlank()) {
            throw new IllegalArgumentException("Event and event id must be valid");
        }
        if (event.durationTicks() <= 0) throw new IllegalArgumentException("Event duration must be positive");
        if (EVENTS.putIfAbsent(event.id(), event) != null) {
            throw new IllegalStateException("Duplicate event id: " + event.id());
        }
    }

    public static void registerAll() {
        BuiltinEvents.registerAll();
        BatchOneEvents.registerAll();
        BatchTwoEvents.registerAll();
        BatchThreeEvents.registerAll();
        BatchFourEvents.registerAll();
        BatchFiveEvents.registerAll();
        BatchSixEvents.registerAll();
        BatchSevenEvents.registerAll();
        BatchEightEvents.registerAll();
        BatchNineEvents.registerAll();
        BatchTenEvents.registerAll();
        BatchElevenEvents.registerAll();
        BatchTwelveEvents.registerAll();
        BatchThirteenEvents.registerAll();
        EpicBatchOne.registerAll();
        EpicBatchTwo.registerAll();
        EpicBatchThree.registerAll();
        EpicBatchFour.registerAll();
        EpicBatchFive.registerAll();
        EpicBatchSix.registerAll();
        EpicBatchSeven.registerAll();
        EpicBatchEight.registerAll();
        EpicBatchNine.registerAll();
        EpicBatchTen.registerAll();
        frozen = true;
    }

    public static RandomEvent get(String id) { return EVENTS.get(id); }
    public static Collection<RandomEvent> all() { return Collections.unmodifiableCollection(EVENTS.values()); }
    public static int size() { return EVENTS.size(); }
}
