package dev.randomevents.event.epic.puppet_master;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.event.epic.guardian.EpicGuardianEntity;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class PuppetMasterEvent extends EpicEvent {
    public PuppetMasterEvent() {
        super("puppet_master", 9000, () -> new ItemStack(ModItems.PAPER_CROWN.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        Mob master = EventSupport.spawnMob(player, state, ModEntities.PUPPET_MASTER.get(),
                player.getX() + 9, player.getZ() + 7);
        if (master instanceof EpicGuardianEntity boss) {
            boss.setCustomName(Component.translatable("event.random_events.puppet_master.boss"));
            boss.setCustomNameVisible(true);
            boss.setTarget(player);
            boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(180.0D);
            boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).setBaseValue(13.0D);
            boss.setHealth(180.0F);
            boss.setInvulnerable(true);
        } else {
            state.data().putBoolean("boss_missing", true);
        }

        for (int i = 0; i < 3; i++) {
            double angle = i * Math.PI * 2.0D / 3.0D;
            Mob puppet = EventSupport.spawnMob(player, state, EntityType.STRAY,
                    player.getX() + Math.cos(angle) * 13.0D,
                    player.getZ() + Math.sin(angle) * 13.0D);
            if (puppet != null) {
                puppet.setCustomName(Component.translatable("event.random_events.puppet_master.puppet"));
                puppet.setCustomNameVisible(true);
                puppet.setTarget(player);
                EventSupport.track(state, puppet, "puppet");
            }
        }
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        Mob boss = EventSupport.tracked(player, state, "mob", 0) instanceof Mob mob ? mob : null;
        int remaining = EventSupport.aliveTracked(player, state, "puppet");
        if (boss != null && boss.isAlive()) {
            boss.setInvulnerable(remaining > 0);
            setBossProgress(remaining > 0 ? 1.0F - remaining / 4.0F : boss.getHealth() / boss.getMaxHealth());
        }
        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable("event.random_events.puppet_master.progress", remaining, 3), true);
        }
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("boss_missing")
                && EventSupport.aliveTracked(player, state, "puppet") == 0
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}