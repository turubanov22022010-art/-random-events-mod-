package dev.randomevents.event.epic;

import dev.randomevents.core.BlockRollback;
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
import java.util.function.Supplier;

/**
 * Common lifecycle for large multi-stage events.
 *
 * Concrete events implement their objective and may override lifecycle hooks.
 * EventManager persists EventState, including BlockRollback's NBT snapshots.
 */
public abstract class EpicEvent implements RandomEvent {

    private static final int STAGE_COUNT = 3;
    private static final int MIN_DURATION_TICKS = 3 * 60 * 20;
    private static final int MAX_DURATION_TICKS = 10 * 60 * 20;

    private final String id;
    private final int durationTicks;
    private final Supplier<ItemStack> reward;
    private final ServerBossEvent bossBar;

    protected EpicEvent(
            String id,
            int durationTicks,
            ItemStack reward
    ) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Epic event ID cannot be empty.");
        }

        if (durationTicks < MIN_DURATION_TICKS
                || durationTicks > MAX_DURATION_TICKS) {
            throw new IllegalArgumentException(
                    "Epic event duration must be between 3 and 10 minutes."
            );
        }

        this(id, durationTicks, () -> reward == null ? ItemStack.EMPTY : reward.copy());
    }

    protected EpicEvent(String id, int durationTicks, Supplier<ItemStack> reward) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Epic event ID cannot be empty.");
        }
        if (durationTicks < MIN_DURATION_TICKS || durationTicks > MAX_DURATION_TICKS) {
            throw new IllegalArgumentException("Epic event duration must be between 3 and 10 minutes.");
        }
        if (reward == null) {
            throw new IllegalArgumentException("Epic event reward supplier cannot be null.");
        }
        this.id = id;
        this.durationTicks = durationTicks;
        this.reward = reward;

        this.bossBar = new ServerBossEvent(
                Component.translatable("event.random_events." + id),
                BossEvent.BossBarColor.PURPLE,
                BossEvent.BossBarOverlay.PROGRESS
        );

        this.bossBar.setVisible(true);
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
        state.data().putBoolean("epic_started", true);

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

        updateStage(player, state);
        updateBossBar(state);
        onEpicTick(player, state);
    }

    private void updateStage(ServerPlayer player, EventState state) {
        int nextStage = Math.min(
                STAGE_COUNT - 1,
                (int) ((long) state.elapsedTicks() * STAGE_COUNT / durationTicks)
        );

        int previousStage = state.data().getInt("epic_stage");

        if (nextStage == previousStage) {
            return;
        }

        state.data().putInt("epic_stage", nextStage);

        Component title = stageTitle(nextStage);

        bossBar.setName(title);
        player.displayClientMessage(title, false);

        onStageChanged(
                player,
                state,
                previousStage,
                nextStage
        );
    }

    private void updateBossBar(EventState state) {
        float progress = 1.0F
                - (float) state.elapsedTicks() / (float) durationTicks;

        bossBar.setProgress(
                Math.max(0.0F, Math.min(1.0F, progress))
        );
    }

    @Override
    public final boolean shouldFinish(
            ServerPlayer player,
            EventState state
    ) {
        boolean completed = objectiveCompleted(player, state);

        if (completed) {
            state.data().putBoolean("epic_success", true);
        }

        return completed;
    }

    @Override
    public final void onEnd(
            ServerPlayer player,
            EventState state
    ) {
        if (state.data().getBoolean("epic_success")) {
            giveReward(player);

            player.displayClientMessage(
                    Component.translatable("event.random_events.epic.success"),
                    false
            );

            onEpicSuccess(player, state);
        } else {
            applyFailureConsequence(player);

            player.displayClientMessage(
                    Component.translatable("event.random_events.epic.failure"),
                    false
            );

            onEpicFailure(player, state);
        }
    }

    private void giveReward(ServerPlayer player) {
        ItemStack stack = reward.get().copy();

        if (stack.isEmpty()) {
            return;
        }

        if (!player.getInventory().add(stack) && !stack.isEmpty()) {
            player.drop(stack, false);
        }
    }

    private void applyFailureConsequence(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(
                MobEffects.WEAKNESS,
                20 * 30,
                0,
                false,
                true
        ));
    }

    @Override
    public void onCleanup(
            ServerPlayer player,
            EventState state
    ) {
        bossBar.removePlayer(player);

        try {
            onEpicCleanup(player, state);
        } finally {
            try {
                if (player.getServer() != null) {
                    BlockRollback.restoreAll(player.getServer(), state);
                }
            } finally {
                EventSupport.discardTracked(player, state);
            }
        }
    }

    protected void setBossProgress(float progress) { bossBar.setProgress(Math.max(0.0F, Math.min(1.0F, progress))); }

    protected Component stageTitle(int stage) {
        int safeStage = Math.max(0, Math.min(STAGE_COUNT - 1, stage));

        return Component.translatable(
                "event.random_events.epic.stage." + (safeStage + 1)
        );
    }

    protected void onEpicStart(
            ServerPlayer player,
            EventState state
    ) {
    }

    protected void onEpicTick(
            ServerPlayer player,
            EventState state
    ) {
    }

    protected void onStageChanged(
            ServerPlayer player,
            EventState state,
            int oldStage,
            int newStage
    ) {
    }

    protected void onEpicSuccess(
            ServerPlayer player,
            EventState state
    ) {
    }

    protected void onEpicFailure(
            ServerPlayer player,
            EventState state
    ) {
    }

    protected void onEpicCleanup(
            ServerPlayer player,
            EventState state
    ) {
    }

    protected abstract boolean objectiveCompleted(
            ServerPlayer player,
            EventState state
    );
}
