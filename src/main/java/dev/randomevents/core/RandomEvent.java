package dev.randomevents.core;

import net.minecraft.server.level.ServerPlayer;

public interface RandomEvent {
    String id();
    String translationKey();
    int durationTicks();

    default boolean canRun(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator();
    }

    void onStart(ServerPlayer player, EventState state);

    default void onTick(ServerPlayer player, EventState state) {}

    /**
     * Allows objective-based events to finish before their hard time limit.
     * Implementations must be deterministic and side-effect free.
     */
    default boolean shouldFinish(ServerPlayer player, EventState state) {
        return false;
    }

    default void onEnd(ServerPlayer player, EventState state) {}

    default void onCleanup(ServerPlayer player, EventState state) {}
}
