package dev.randomevents.event.epic.mech_pilot;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A survival-friendly mech traversal trial based on powered jumps and controlled landings. */
public final class MechPilotEvent extends EpicEvent {
    public MechPilotEvent() {
        super("mech_pilot", 7200, new ItemStack(Items.IRON_BLOCK, 32));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        state.data().putBoolean("grounded", player.onGround());
        state.data().putBoolean("airborne", false);
        state.data().putInt("landings", 0);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        boolean wasGrounded = state.data().getBoolean("grounded");
        if (wasGrounded && !player.onGround()) {
            state.data().putBoolean("airborne", true);
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 40, 1, true, false));
        }
        if (state.data().getBoolean("airborne") && player.onGround()) {
            state.data().putInt("landings", state.data().getInt("landings") + 1);
            state.data().putBoolean("airborne", false);
        }
        state.data().putBoolean("grounded", player.onGround());
        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "event.random_events.mech_pilot.progress", state.data().getInt("landings"), 8), true);
        }
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("landings") >= 8;
    }
}