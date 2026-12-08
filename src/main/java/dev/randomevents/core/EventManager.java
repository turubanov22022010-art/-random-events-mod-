package dev.randomevents.core;

import dev.randomevents.RandomEvents;
import dev.randomevents.config.EventConfig;
import dev.randomevents.network.TimerSyncPayload;
import dev.randomevents.network.EventIntroPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.world.level.Level;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class EventManager {
    private EventManager() {}

    private static final Set<String> OVERWORLD_ONLY = Set.of("nightfall", "sunrise", "thunderstorm", "clear_skies");
    private static int syncTicker;

    private static boolean dimensionAllows(ServerPlayer player, String id) {
        return !OVERWORLD_ONLY.contains(id) || player.serverLevel().dimension() == Level.OVERWORLD;
    }

    private static void syncTimer(ServerPlayer player, RandomEventsSavedData saved) {
        if (++syncTicker < 5) return;
        syncTicker = 0;
        TimerSyncPayload payload;
        if (!EventConfig.ENABLED.get() || !saved.running()) {
            payload = new TimerSyncPayload(TimerSyncPayload.HIDDEN, false, 0L, 1L, "", 0, 1);
        } else if (!saved.activeId().isEmpty()) {
            EventState state = EventState.load(saved.activeState());
            payload = new TimerSyncPayload(TimerSyncPayload.ACTIVE, saved.paused(), 0L, 1L,
                    saved.activeId(), state.elapsedTicks(), state.durationTicks());
        } else {
            payload = new TimerSyncPayload(saved.paused() ? TimerSyncPayload.PAUSED : TimerSyncPayload.COUNTDOWN,
                    saved.paused(), saved.remaining(), saved.timerTotal(), "", 0, 1);
        }
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static RandomEventsSavedData data(ServerLevel level) {
        RandomEventsSavedData saved = level.getServer().overworld().getDataStorage()
                .computeIfAbsent(RandomEventsSavedData.FACTORY, "random_events");
        saved.initializeDefaults(EventConfig.INTERVAL_TICKS.get());
        return saved;
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            cancelActive(player, data(player.serverLevel()));
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            cancelActive(player, data(player.serverLevel()));
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            cancelActive(player, data(player.serverLevel()));
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server == null) return;
        ServerPlayer player = server.getPlayerList().getPlayers().stream()
                .filter(ServerPlayer::isAlive).findFirst().orElse(null);
        if (player == null) return;

        RandomEventsSavedData saved = data(server.overworld());
        syncTimer(player, saved);
        if (!EventConfig.ENABLED.get()) {
            if (!saved.activeId().isEmpty()) cancelActive(player, saved);
            return;
        }
        if (!saved.running() || saved.paused()) return;

        if (!saved.activeId().isEmpty()) {
            RandomEvent active = EventRegistry.get(saved.activeId());
            if (active == null) {
                saved.clearActive();
                return;
            }

            EventState state = EventState.load(saved.activeState());
            try {
                active.onTick(player, state);
                state.advance();
                boolean completed = active.shouldFinish(player, state);
                if (state.finished() || completed) {
                    active.onEnd(player, state);
                    active.onCleanup(player, state);
                    saved.clearActive();
                    resetTimer(saved);
                } else {
                    // Persist the live event state every tick so a restart cannot rewind temporary mechanics.
                    saved.setActive(active.id(), state.save());
                }
            } catch (Throwable error) {
                RandomEvents.LOGGER.error("Event {} failed; cleaning up", active.id(), error);
                safeCleanup(active, player, state);
                saved.clearActive();
                resetTimer(saved);
            }
            return;
        }

        saved.tickTimer();
        if (saved.remaining() <= 0) triggerRandom(player, saved);
    }

    public static boolean triggerRandom(ServerPlayer player, RandomEventsSavedData saved) {
        List<RandomEvent> candidates = new ArrayList<>();
        long totalWeight = 0L;
        for (RandomEvent candidate : EventRegistry.all()) {
            if (saved.history().contains(candidate.id()) || !saved.eventEnabled(candidate.id())
                    || !dimensionAllows(player, candidate.id())) continue;
            int weight = saved.eventWeight(candidate.id());
            if (weight <= 0) continue;
            try {
                if (candidate.canRun(player)) { candidates.add(candidate); totalWeight += weight; }
            } catch (Throwable error) {
                RandomEvents.LOGGER.error("canRun failed for {}", candidate.id(), error);
            }
        }
        if (candidates.isEmpty() || totalWeight <= 0L) {
            saved.startTimer(saved.interval());
            player.displayClientMessage(Component.translatable("message.random_events.no_events"), false);
            return false;
        }
        long roll = ThreadLocalRandom.current().nextLong(totalWeight);
        for (RandomEvent candidate : candidates) {
            roll -= saved.eventWeight(candidate.id());
            if (roll < 0L) return trigger(player, saved, candidate.id());
        }
        return false;
    }

    public static boolean trigger(ServerPlayer player, RandomEventsSavedData saved, String id) {
        RandomEvent event = EventRegistry.get(id);
        if (event == null || !saved.eventEnabled(id) || !saved.activeId().isEmpty()
                || !dimensionAllows(player, id)) return false;
        EventState state = new EventState(id, event.durationTicks());
        state.data().putString("originalDimension", player.serverLevel().dimension().location().toString());
        try {
            if (!event.canRun(player)) return false;
            event.onStart(player, state);
            saved.setActive(id, state.save());
            if (EventConfig.HUD_INTRO_ENABLED.get()) PacketDistributor.sendToPlayer(player, new EventIntroPayload(id));
            saved.addHistory(id);
            player.displayClientMessage(Component.translatable("message.random_events.started",
                    Component.translatable(event.translationKey())), false);
            player.playNotifySound(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.MASTER, 0.8F, 1.0F);
            resetTimer(saved);
            return true;
        } catch (Throwable error) {
            RandomEvents.LOGGER.error("Unable to start event {}", id, error);
            safeCleanup(event, player, state);
            resetTimer(saved);
            return false;
        }
    }

    private static void safeCleanup(RandomEvent event, ServerPlayer player, EventState state) {
        try {
            event.onCleanup(player, state);
        } catch (Throwable error) {
            RandomEvents.LOGGER.error("Cleanup failed for {}", event.id(), error);
        }
    }

    public static void cancelActive(ServerPlayer player, RandomEventsSavedData saved) {
        if (saved.activeId().isEmpty()) return;
        RandomEvent event = EventRegistry.get(saved.activeId());
        if (event != null) {
            EventState state = EventState.load(saved.activeState());
            safeCleanup(event, player, state);
        }
        saved.clearActive();
    }

    public static void endActive(ServerPlayer player, RandomEventsSavedData saved) {
        if (saved.activeId().isEmpty()) return;
        RandomEvent event = EventRegistry.get(saved.activeId());
        if (event != null) {
            EventState state = EventState.load(saved.activeState());
            try {
                event.onEnd(player, state);
            } catch (Throwable error) {
                RandomEvents.LOGGER.error("End failed for {}", event.id(), error);
            } finally {
                safeCleanup(event, player, state);
            }
        }
        saved.clearActive();
    }

    public static void resetTimer(RandomEventsSavedData saved) {
        long ticks = saved.randomInterval()
                ? ThreadLocalRandom.current().nextLong(saved.minTicks(), saved.maxTicks() + 1)
                : saved.interval();
        saved.startTimer(ticks);
    }
}
