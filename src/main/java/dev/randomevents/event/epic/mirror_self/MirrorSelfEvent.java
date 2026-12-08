package dev.randomevents.event.epic.mirror_self;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import dev.randomevents.event.epic.guardian.EpicGuardianEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Defeat a hostile reflection that mirrors the player's current equipment tier. */
public final class MirrorSelfEvent extends EpicEvent {
    public MirrorSelfEvent() { super("mirror_self", 6000, () -> new ItemStack(ModItems.MIRROR_TOKEN.get(), 1)); }

    @Override protected void onEpicStart(ServerPlayer player, EventState state) {
        Mob reflection = EventSupport.spawnMob(player, state, ModEntities.MIRROR_SELF.get(),
                player.getX() + 6, player.getZ() - 6);
        if (reflection != null) {
            reflection.setCustomName(net.minecraft.network.chat.Component.translatable("event.random_events.mirror_self.guardian"));
            reflection.setCustomNameVisible(true);
            reflection.setCanPickUpLoot(false);
            reflection.setTarget(player);
            float mirroredHealth = Math.max(60.0F, Math.min(120.0F, player.getMaxHealth() * 5.0F));
            reflection.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(mirroredHealth);
            reflection.setHealth(mirroredHealth);
            reflection.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
                    player.getMainHandItem().copy());
            reflection.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,
                    player.getInventory().getArmor(3).copy());
            reflection.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST,
                    player.getInventory().getArmor(2).copy());
            reflection.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS,
                    player.getInventory().getArmor(1).copy());
            reflection.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET,
                    player.getInventory().getArmor(0).copy());
        }
    }

    @Override protected void onEpicTick(ServerPlayer player, EventState state) {
        net.minecraft.world.entity.Entity entity = EventSupport.tracked(player, state, "mob", 0);
        if (entity instanceof EpicGuardianEntity mirror && mirror.isAlive()) {
            float ratio = mirror.getHealth() / mirror.getMaxHealth();
            int phase = ratio > 0.66F ? 0 : ratio > 0.33F ? 1 : 2;
            if (phase != state.data().getInt("mirror_phase")) {
                state.data().putInt("mirror_phase", phase);
                mirror.setPhase(phase);
                player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL,
                        mirror.getX(), mirror.getY() + 1, mirror.getZ(), 28 + phase * 12, 0.8, 1, 0.8, 0.05);
            }
            int cooldown = phase == 0 ? 70 : phase == 1 ? 48 : 30;
            int ticks = state.data().getInt("mirror_attack_ticks") + 1;
            state.data().putInt("mirror_attack_ticks", ticks);
            if (ticks >= cooldown) {
                state.data().putInt("mirror_attack_ticks", 0);
                mirror.attackAnimation();
                double radius = phase == 0 ? 2.8 : phase == 1 ? 4.0 : 5.2;
                if (mirror.distanceToSqr(player) <= radius * radius) {
                    player.hurt(mirror.damageSources().mobAttack(mirror), phase == 0 ? 7.0F : phase == 1 ? 10.0F : 13.0F);
                    player.knockback(0.8 + phase * 0.25, mirror.getX() - player.getX(), mirror.getZ() - player.getZ());
                }
            }
        }
    }

    @Override protected net.minecraft.network.chat.Component stageTitle(int stage) {
        return net.minecraft.network.chat.Component.translatable("event.random_events.mirror_self.stage." + (stage + 1));
    }

    @Override protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}