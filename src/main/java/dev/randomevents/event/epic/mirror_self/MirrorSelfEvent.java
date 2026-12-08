package dev.randomevents.event.epic.mirror_self;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Defeat a hostile reflection that mirrors the player's current equipment tier. */
public final class MirrorSelfEvent extends EpicEvent {
    public MirrorSelfEvent() { super("mirror_self", 6000, new ItemStack(Items.ENDER_PEARL, 12)); }

    @Override protected void onEpicStart(ServerPlayer player, EventState state) {
        Mob reflection = EventSupport.spawnMob(player, state, EntityType.HUSK,
                player.getX() + 6, player.getZ() - 6);
        if (reflection != null) {
            reflection.setCustomName(net.minecraft.network.chat.Component.translatable("event.random_events.mirror_self.name"));
            reflection.setCustomNameVisible(true);
            reflection.setCanPickUpLoot(false);
            reflection.setTarget(player);
            reflection.setHealth(Math.max(24.0F, Math.min(80.0F, player.getMaxHealth() * 2.0F)));
            reflection.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH)
                    .setBaseValue(reflection.getHealth());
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

    @Override protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}