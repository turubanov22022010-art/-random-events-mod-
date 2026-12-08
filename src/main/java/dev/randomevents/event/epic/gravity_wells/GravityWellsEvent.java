package dev.randomevents.event.epic.gravity_wells;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Navigate three alternating gravity surges without dying or leaving the event area. */
public final class GravityWellsEvent extends EpicEvent {
    public GravityWellsEvent() { super("gravity_wells", 7200, new ItemStack(Items.SHULKER_SHELL, 2)); }

    @Override protected void onEpicStart(ServerPlayer player, EventState state) {
        state.data().putDouble("originX", player.getX());
        state.data().putDouble("originZ", player.getZ());
        state.data().putInt("stableTicks", 0);
        state.data().putInt("surges", 0);
    }

    @Override protected void onEpicTick(ServerPlayer player, EventState state) {
        int phase = state.elapsedTicks() / 400;
        int local = state.elapsedTicks() % 400;
        if (local < 160) {
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 30, phase % 2 == 0 ? 2 : 0, true, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, true, false, false));
        } else {
            player.removeEffect(MobEffects.JUMP);
            player.removeEffect(MobEffects.SLOW_FALLING);
            if (player.onGround()) state.data().putInt("stableTicks", state.data().getInt("stableTicks") + 1);
        }
        if (local == 0 && phase > 0) state.data().putInt("surges", state.data().getInt("surges") + 1);
        if (state.elapsedTicks() % 10 == 0) {
            player.serverLevel().sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1,
                    player.getZ(), 12, 0.7, 0.7, 0.7, 0.03);
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "event.random_events.gravity_wells.progress", state.data().getInt("surges"), 3), true);
        }
    }

    @Override protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.elapsedTicks() >= 3600 && state.data().getInt("stableTicks") >= 300;
    }

    @Override protected void onEpicCleanup(ServerPlayer player, EventState state) {
        player.removeEffect(MobEffects.JUMP);
        player.removeEffect(MobEffects.SLOW_FALLING);
    }
}