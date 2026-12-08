package dev.randomevents.core;

import net.minecraft.server.level.ServerPlayer;

public interface RandomEvent {
    String id();
    String translationKey();
    int durationTicks();
    default boolean canRun(ServerPlayer player) { return player.isAlive() && !player.isSpectator(); }
    void onStart(ServerPlayer player, EventState state);
    default void onTick(ServerPlayer player, EventState state) {}
    default void onEnd(ServerPlayer player, EventState state) {}
    default void onCleanup(ServerPlayer player, EventState state) {}
}
