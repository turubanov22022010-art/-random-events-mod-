package dev.randomevents.event.epic.mech_pilot;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModItems;
import dev.randomevents.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class MechPilotEvent extends EpicEvent {
    private static final int REQUIRED_LANDINGS = 8;
    private static final double REQUIRED_HEIGHT = 3.0D;

    public MechPilotEvent() {
        super("mech_pilot", 7200, () -> new ItemStack(ModItems.MECH_CORE.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        var guardian = EventSupport.spawnMob(player, state, ModEntities.MECH_PILOT.get(), player.getX() + 8.0D, player.getZ() + 6.0D);
        if (guardian != null) {
            guardian.setTarget(player);
            guardian.setCustomName(net.minecraft.network.chat.Component.translatable("entity.random_events.mech_pilot"));
            guardian.setCustomNameVisible(true);
        }
        state.data().putBoolean("grounded", player.onGround());
        state.data().putBoolean("airborne", false);
        state.data().putDouble("jump_start_y", player.getY());
        state.data().putDouble("peak_y", player.getY());
        state.data().putInt("landings", 0);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        boolean grounded = player.onGround();
        boolean wasGrounded = state.data().getBoolean("grounded");

        if (wasGrounded && !grounded) {
            state.data().putBoolean("airborne", true);
            state.data().putDouble("jump_start_y", player.getY());
            state.data().putDouble("peak_y", player.getY());
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 35, 1, true, false));
        }

        if (state.data().getBoolean("airborne")) {
            double peak = Math.max(state.data().getDouble("peak_y"), player.getY());
            state.data().putDouble("peak_y", peak);

            if (!wasGrounded && grounded) {
                double heightGained = peak - state.data().getDouble("jump_start_y");
                if (heightGained >= REQUIRED_HEIGHT) {
                    int landings = state.data().getInt("landings") + 1;
                    state.data().putInt("landings", landings);
                    player.serverLevel().sendParticles(ParticleTypes.CLOUD,
                            player.getX(), player.getY() + 0.1D, player.getZ(),
                            18, 0.55D, 0.08D, 0.55D, 0.02D);
                }
                state.data().putBoolean("airborne", false);
            }
        }

        state.data().putBoolean("grounded", grounded);
        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "event.random_events.mech_pilot.progress",
                    state.data().getInt("landings"), REQUIRED_LANDINGS), true);
        }
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("landings") >= REQUIRED_LANDINGS;
    }
}