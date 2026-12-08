package dev.randomevents.event.epic;

import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEvent;
import dev.randomevents.events.EventSupport;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Shared lifecycle for large multi-stage events.
 *
 * Event subclasses provide their objective and may override the success/failure
 * hooks. The event state is persisted by EventManager after every server tick.
 */
public abstract class EpicEvent implements RandomEvent {
    private final String id;
    private final int durationTicks;
    private final ItemStack reward;
    private final ServerBossEvent bossBar;

    protected EpicEvent(String id, int durationTicks, ItemStack reward) {
        if (durationTicks < 3 * 60 * 20 || durationTicks > 10 * 60 * 20) {
            throw new IllegalArgumentException("Epic event duration must be between 3 and 10 minutes");
        }
        this.id = id;
        this.durationTicks = durationTicks;
        this.reward = reward.copy();
        this.bossBar = new ServerBossEvent(
                Component.translatable("event.random_events." + id),
                BossEvent.BossBarColor.PURPLE,
                BossEvent.BossBarOverlay.PROGRESS
        );
    }

    @Override
    public final String id() {
        return id;
    }

    @Override
    public final String translationKey() {
        return "event.random_events." + id;
    }

    @Override
    public final int durationTicks() {
        return durationTicks;
    }

    @Override
    public void onStart(ServerPlayer player, EventState state) {
        state.data().putInt("epic_stage", 0);
        state.data().putBoolean("epic_success", false);
        bossBar.setProgress(1.0F);
        bossBar.setName(stageTitle(0));
        bossBar.addPlayer(player);
        player.displayClientMessage(stageTitle(0), false);
        onEpicStart(player, state);
    }

    @Override
    public void onTick(ServerPlayer player, EventState state) {
        if (!bossBar.getPlayers().contains(player)) {
            bossBar.addPlayer(player);
        }

        int nextStage = Math.min(2, (int) ((long) state.elapsedTicks() * 3 / durationTicks));
        int previousStage = state.data().getInt("epic_stage");
        if (nextStage != previousStage) {
            state.data().putInt("epic_stage", nextStage);
            bossBar.setName(stageTitle(nextStage));
            player.displayClientMessage(stageTitle(nextStage), false);
            onStageChanged(player, state, previousStage, nextStage);
        }

        bossBar.setProgress(Math.max(0.0F,
                1.0F - (float) state.elapsedTicks() / (float) durationTicks));
        onEpicTick(player, state);
    }

    @Override
    public final boolean shouldFinish(ServerPlayer player, EventState state) {
        boolean complete = objectiveCompleted(player, state);
        if (complete) {
            state.data().putBoolean("epic_success", true);
        }
        return complete;
    }

    @Override
    public final void onEnd(ServerPlayer player, EventState state) {
        if (state.data().getBoolean("epic_success")) {
            ItemStack stack = reward.copy();
            if (!player.getInventory().add(stack) && !stack.isEmpty()) {
                player.drop(stack, false);
            }
            player.displayClientMessage(
                    Component.translatable("event.random_events.epic.success"), false);
            onEpicSuccess(player, state);
        } else {
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 20 * 30, 0, false, true));
            player.displayClientMessage(
                    Component.translatable("event.random_events.epic.failure"), false);
            onEpicFailure(player, state);
        }
    }

    @Override
    public void onCleanup(ServerPlayer player, EventState state) {
        bossBar.removePlayer(player);
        onEpicCleanup(player, state);
        // Every entity registered by an event is temporary unless the event explicitly
        // transfers it elsewhere. Remove tracked mobs, projectiles, nodes and item entities
        // on success, timeout, cancellation, logout, dimension change and failed startup.
        EventSupport.discardTracked(player, state);
    }

    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.epic.stage." + (stage + 1));
    }

    protected void onEpicStart(ServerPlayer player, EventState state) {}
    protected void onEpicTick(ServerPlayer player, EventState state) {}
    protected void onStageChanged(ServerPlayer player, EventState state, int oldStage, int newStage) {}
    protected void onEpicSuccess(ServerPlayer player, EventState state) {}
    protected void onEpicFailure(ServerPlayer player, EventState state) {}
    protected void onEpicCleanup(ServerPlayer player, EventState state) {}

    protected abstract boolean objectiveCompleted(ServerPlayer player, EventState state);
}
