package dev.randomevents.event.epic.phantom_orchestra;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class PhantomOrchestraEvent extends EpicEvent {
    private static final int ACT_TICKS = 400;

    public PhantomOrchestraEvent() {
        super("phantom_orchestra", 7200, () -> new ItemStack(ModItems.ORCHESTRA_BATON.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        state.data().putInt("act", 0);
        state.data().putInt("quiet", 0);
        state.data().putDouble("center_x", player.getX());
        state.data().putDouble("center_z", player.getZ());
        state.data().putDouble("last_x", player.getX());
        state.data().putDouble("last_z", player.getZ());
        spawnSoloist(player, state, 0);
        player.displayClientMessage(Component.translatable(
                "event.random_events.phantom_orchestra.instruction"), false);
    }

    private void spawnSoloist(ServerPlayer player, EventState state, int act) {
        double angle = player.serverLevel().random.nextDouble() * Math.PI * 2.0D;
        double radius = 14.0D + act * 2.0D;
        Mob phantom = EventSupport.spawnMobAny(player, state, ModEntities.PHANTOM_ORCHESTRA.get(),
                player.getX() + Math.cos(angle) * radius,
                player.getZ() + Math.sin(angle) * radius);
        if (phantom != null) {
            phantom.setCustomName(Component.translatable("entity.random_events.phantom_orchestra"));
            phantom.setCustomNameVisible(true);
            phantom.setTarget(player);
            phantom.setPersistenceRequired();
        }
        player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, 0.8F, 0.65F + act * 0.18F);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        double dx = player.getX() - state.data().getDouble("last_x");
        double dz = player.getZ() - state.data().getDouble("last_z");
        double fromCenterX = player.getX() - state.data().getDouble("center_x");
        double fromCenterZ = player.getZ() - state.data().getDouble("center_z");
        boolean still = dx * dx + dz * dz < 0.0004D;
        boolean insideCircle = fromCenterX * fromCenterX + fromCenterZ * fromCenterZ <= 16.0D;
        boolean silent = player.isCrouching() && still && insideCircle;

        state.data().putInt("quiet", silent ? state.data().getInt("quiet") + 1 : 0);
        state.data().putDouble("last_x", player.getX());
        state.data().putDouble("last_z", player.getZ());

        if (state.data().getInt("quiet") >= ACT_TICKS) {
            int completedActs = state.data().getInt("act") + 1;
            state.data().putInt("act", completedActs);
            state.data().putInt("quiet", 0);
            if (completedActs < 3) {
                EventSupport.discardTracked(player, state);
                spawnSoloist(player, state, completedActs);
            } else {
                player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.PLAYERS, 1.0F, 1.35F);
            }
        }

        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.phantom_orchestra.progress",
                    Math.min(3, state.data().getInt("act") + 1),
                    state.data().getInt("quiet") / 20), true);
        }
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("act") >= 3;
    }
}
