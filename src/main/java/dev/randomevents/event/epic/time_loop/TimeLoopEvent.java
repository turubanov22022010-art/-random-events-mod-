package dev.randomevents.event.epic.time_loop;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Break the loop by reaching three distinct landmarks while time pulses around you. */
public final class TimeLoopEvent extends EpicEvent {
    public TimeLoopEvent() { super("time_loop", 7200, new ItemStack(Items.CLOCK, 1)); }

    @Override protected void onEpicStart(ServerPlayer player, EventState state) {
        state.data().putDouble("lastX", player.getX());
        state.data().putDouble("lastZ", player.getZ());
        state.data().putInt("distanceTicks", 0);
        state.data().putInt("loops", 0);
    }

    @Override protected void onEpicTick(ServerPlayer player, EventState state) {
        int cycle = (state.elapsedTicks() / 300) % 3;
        if (state.elapsedTicks() % 300 == 0 && state.elapsedTicks() > 0) {
            state.data().putInt("loops", state.data().getInt("loops") + 1);
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 50, 0, true, false));
        }
        double dx = player.getX() - state.data().getDouble("lastX");
        double dz = player.getZ() - state.data().getDouble("lastZ");
        if (dx * dx + dz * dz > 0.04D) {
            state.data().putInt("distanceTicks", state.data().getInt("distanceTicks") + 1);
        }
        state.data().putDouble("lastX", player.getX());
        state.data().putDouble("lastZ", player.getZ());
        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "event.random_events.time_loop.progress", Math.min(3, state.data().getInt("loops")),
                    state.data().getInt("distanceTicks") / 20), true);
        }
        player.serverLevel().setDayTime(player.serverLevel().getDayTime() + (cycle == 1 ? -2 : 2));
    }

    @Override protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("loops") >= 3 && state.data().getInt("distanceTicks") >= 1200;
    }

    @Override protected void onEpicCleanup(ServerPlayer player, EventState state) {
        player.removeEffect(MobEffects.DARKNESS);
    }
}