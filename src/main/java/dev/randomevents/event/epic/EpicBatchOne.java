package dev.randomevents.event.epic;

import dev.randomevents.core.EventRegistry;
import dev.randomevents.event.epic.clockwork_titan.ClockworkTitanEvent;
import dev.randomevents.event.epic.mirror_self.MirrorSelfEvent;
import dev.randomevents.event.epic.gravity_wells.GravityWellsEvent;
import dev.randomevents.event.epic.living_dungeon.LivingDungeonEvent;
import dev.randomevents.event.epic.time_loop.TimeLoopEvent;

public final class EpicBatchOne {
    private EpicBatchOne() {}

    public static void registerAll() {
        EventRegistry.register(new ClockworkTitanEvent());
        EventRegistry.register(new MirrorSelfEvent());
        EventRegistry.register(new GravityWellsEvent());
        EventRegistry.register(new LivingDungeonEvent());
        EventRegistry.register(new TimeLoopEvent());
    }
}
