package dev.randomevents.event.epic.cursed_compass;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CursedCompassEvent extends EpicEvent {
    private static final int CHECKPOINTS = 4;
    private static final double STEP = 28.0D;

    public CursedCompassEvent() {
        super("cursed_compass", 7200, () -> new ItemStack(ModItems.CHRONO_SHARD.get(), 8));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        state.data().putDouble("origin_x", player.getX());
        state.data().putDouble("origin_z", player.getZ());
        state.data().putInt("checkpoint", 0);
        state.data().putInt("direction", player.serverLevel().random.nextInt(4));
        Mob wraith = EventSupport.spawnMob(player, state, ModEntities.CURSED_COMPASS_WRAITH.get(),
                player.getX() + 12, player.getZ() + 12);
        if (wraith != null) {
            wraith.setCustomName(Component.translatable("event.random_events.cursed_compass.wraith"));
            wraith.setCustomNameVisible(true);
            wraith.setTarget(player);
            wraith.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(70.0D);
            wraith.setHealth(70.0F);
        } else {
            state.data().putBoolean("wraith_missing", true);
        }
        player.getInventory().add(new ItemStack(Items.COMPASS));
        player.displayClientMessage(Component.translatable("event.random_events.cursed_compass.hint"), false);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int checkpoint = state.data().getInt("checkpoint");
        if (checkpoint < CHECKPOINTS) {
            double angle = (state.data().getInt("direction") + checkpoint) * Math.PI / 2.0D;
            double targetX = state.data().getDouble("origin_x") + Math.cos(angle) * STEP * (checkpoint + 1);
            double targetZ = state.data().getDouble("origin_z") + Math.sin(angle) * STEP * (checkpoint + 1);
            double dx = player.getX() - targetX;
            double dz = player.getZ() - targetZ;
            player.serverLevel().sendParticles(ParticleTypes.WITCH, targetX, player.getY(), targetZ, 3, .7, .8, .7, .01);
            if (dx * dx + dz * dz <= 36.0D) {
                state.data().putInt("checkpoint", checkpoint + 1);
                player.serverLevel().sendParticles(ParticleTypes.PORTAL, targetX, player.getY() + 1, targetZ, 45, 1, 1, 1, .08);
                player.displayClientMessage(Component.translatable("event.random_events.cursed_compass.checkpoint", checkpoint + 1, CHECKPOINTS), false);
            }
        }
        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable("event.random_events.cursed_compass.progress",
                    state.data().getInt("checkpoint"), CHECKPOINTS), true);
        }
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("checkpoint") >= CHECKPOINTS;
    }
}