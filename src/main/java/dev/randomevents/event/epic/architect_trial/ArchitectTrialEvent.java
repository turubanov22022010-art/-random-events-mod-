package dev.randomevents.event.epic.architect_trial;

import dev.randomevents.core.EventManager;
import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEventsSavedData;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModItems;
import dev.randomevents.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.level.BlockEvent;

public final class ArchitectTrialEvent extends EpicEvent {
    private static final int REQUIRED_BLOCKS = 12;
    private static final double BUILD_RADIUS_SQUARED = 400.0D;

    public ArchitectTrialEvent() {
        super("architect_trial", 9000, () -> new ItemStack(ModItems.ARCHITECT_SEAL.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        var guardian = EventSupport.spawnMob(player, state, ModEntities.ARCHITECT.get(), player.getX() + 8.0D, player.getZ() + 6.0D);
        if (guardian != null) {
            guardian.setTarget(player);
            guardian.setCustomName(net.minecraft.network.chat.Component.translatable("entity.random_events.architect"));
            guardian.setCustomNameVisible(true);
        }
        BlockPos origin = player.blockPosition();
        state.data().putInt("origin_x", origin.getX());
        state.data().putInt("origin_y", origin.getY());
        state.data().putInt("origin_z", origin.getZ());
        state.data().putInt("placed", 0);
        player.displayClientMessage(Component.translatable(
                "event.random_events.architect_trial.instruction"), false);
    }

    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        RandomEventsSavedData saved = EventManager.data(player.serverLevel());
        if (!"architect_trial".equals(saved.activeId())) return;

        EventState state = EventState.load(saved.activeState());
        if (!player.serverLevel().dimension().location().toString()
                .equals(state.data().getString("originalDimension"))) return;

        BlockPos origin = new BlockPos(state.data().getInt("origin_x"),
                state.data().getInt("origin_y"), state.data().getInt("origin_z"));
        if (event.getPos().distSqr(origin) > BUILD_RADIUS_SQUARED
                || Math.abs(event.getPos().getY() - origin.getY()) > 12) return;

        int placed = Math.min(REQUIRED_BLOCKS, state.data().getInt("placed") + 1);
        state.data().putInt("placed", placed);
        saved.setActive(saved.activeId(), state.save());
        player.displayClientMessage(Component.translatable(
                "event.random_events.architect_trial.progress", placed, REQUIRED_BLOCKS), true);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int placed = Math.min(REQUIRED_BLOCKS, state.data().getInt("placed"));
        setBossProgress(placed / (float) REQUIRED_BLOCKS);
        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.architect_trial.progress",
                    placed, REQUIRED_BLOCKS), true);
            player.serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    3, 0.35D, 0.45D, 0.35D, 0.02D);
        }
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.architect_trial.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("placed") >= REQUIRED_BLOCKS;
    }
}