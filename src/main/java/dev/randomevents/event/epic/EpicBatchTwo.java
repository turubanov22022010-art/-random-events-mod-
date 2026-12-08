package dev.randomevents.event.epic;

import dev.randomevents.core.EventRegistry;
import dev.randomevents.event.epic.sky_whale.SkyWhaleEvent;
import dev.randomevents.event.epic.shadow_market.ShadowMarketEvent;
import dev.randomevents.event.epic.glitch_plague.GlitchPlagueEvent;
import dev.randomevents.event.epic.dream_realm.DreamRealmEvent;
import dev.randomevents.event.epic.memory_thief.MemoryThiefEvent;

public final class EpicBatchTwo {
    private EpicBatchTwo() {}
    public static void registerAll() {
        EventRegistry.register(new SkyWhaleEvent());
        EventRegistry.register(new ShadowMarketEvent());
        EventRegistry.register(new GlitchPlagueEvent());
        EventRegistry.register(new DreamRealmEvent());
        EventRegistry.register(new MemoryThiefEvent());
    }
}
