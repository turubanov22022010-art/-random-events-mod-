package dev.randomevents.event.epic.clockwork_titan;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A three-phase titan encounter. The ravager is tracked and removed on every exit path. */
public final class ClockworkTitanEvent extends EpicEvent {
    public ClockworkTitanEvent() { super("clockwork_titan", 7200, new ItemStack(Items.NETHERITE_INGOT, 2)); }

    @Override protected void onEpicStart(ServerPlayer player, EventState state) {
        Mob titan = EventSupport.spawnMob(player, state, EntityType.RAVAGER,
                player.getX() + 8, player.getZ() + 8);
        if (titan != null) {
            titan.setCustomName(net.minecraft.network.chat.Component.translatable("event.random_events.clockwork_titan.boss"));
            titan.setCustomNameVisible(true);
            titan.setMaxHealth(180.0F);
            titan.setHealth(180.0F);
            titan.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(180.0D);
            titan.setTarget(player);
        }
        state.data().putInt("lastPhase", 0);
    }

    @Override protected void onEpicTick(ServerPlayer player, EventState state) {
        Entity titan = EventSupport.tracked(player, state, "mob", 0);
        if (titan instanceof Mob mob && mob.isAlive()) {
            int phase = mob.getHealth() <= mob.getMaxHealth() / 3.0F ? 2
                    : mob.getHealth() <= mob.getMaxHealth() * 2.0F / 3.0F ? 1 : 0;
            if (phase != state.data().getInt("lastPhase")) {
                state.data().putInt("lastPhase", phase);
                mob.setTarget(player);
                mob.setDeltaMovement(mob.getDeltaMovement().add(0, 0.18D, 0));
            }
        }
    }

    @Override protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}