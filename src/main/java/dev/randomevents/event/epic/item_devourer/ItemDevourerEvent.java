package dev.randomevents.event.epic.item_devourer;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ItemDevourerEvent extends EpicEvent {
    private static final int REQUIRED_MEALS = 6;

    public ItemDevourerEvent() {
        super("item_devourer", 9000, () -> new ItemStack(ModItems.MIMIC_FANG.get(), 12));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        Mob devourer = EventSupport.spawnMob(player, state, ModEntities.ITEM_DEVOURER.get(),
                player.getX() + 10, player.getZ() + 4);
        if (devourer != null) {
            devourer.setCustomName(Component.translatable("event.random_events.item_devourer.boss"));
            devourer.setCustomNameVisible(true);
            devourer.setTarget(player);
            devourer.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(210.0D);
            devourer.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).setBaseValue(8.0D);
            devourer.setHealth(210.0F);
            devourer.setInvulnerable(true);
        } else {
            state.data().putBoolean("boss_missing", true);
        }
        state.data().putInt("meals", 0);
        state.data().putInt("meal_timer", 0);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        Mob boss = EventSupport.tracked(player, state, "mob", 0) instanceof Mob mob ? mob : null;
        if (boss == null || !boss.isAlive()) return;

        int meals = state.data().getInt("meals");
        int timer = state.data().getInt("meal_timer") + 1;
        state.data().putInt("meal_timer", timer);
        if (timer >= 90 && meals < REQUIRED_MEALS) {
            state.data().putInt("meal_timer", 0);
            double angle = player.serverLevel().random.nextDouble() * Math.PI * 2.0D;
            double radius = 5.0D + player.serverLevel().random.nextDouble() * 3.0D;
            ItemEntity offering = new ItemEntity(player.serverLevel(),
                    player.getX() + Math.cos(angle) * radius, player.getY() + .2D,
                    player.getZ() + Math.sin(angle) * radius, new ItemStack(Items.GOLD_INGOT, 2));
            offering.setPickUpDelay(0);
            player.serverLevel().addFreshEntity(offering);
            EventSupport.track(state, offering, "item");
        }

        for (ItemEntity item : player.serverLevel().getEntitiesOfClass(ItemEntity.class, boss.getBoundingBox().inflate(4.0D))) {
            if (item.isAlive() && !item.getItem().isEmpty()) {
                item.discard();
                meals++;
                state.data().putInt("meals", meals);
                boss.heal(5.0F);
                player.serverLevel().sendParticles(ParticleTypes.PORTAL, boss.getX(), boss.getY() + 1, boss.getZ(), 18, .5, .6, .5, .08);
                if (meals >= REQUIRED_MEALS) {
                    boss.setInvulnerable(false);
                    boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).setBaseValue(16.0D);
                    boss.setCustomName(Component.translatable("event.random_events.item_devourer.enraged"));
                }
                break;
            }
        }
        setBossProgress(meals < REQUIRED_MEALS ? meals / (float) REQUIRED_MEALS : boss.getHealth() / boss.getMaxHealth());
        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable("event.random_events.item_devourer.progress", meals, REQUIRED_MEALS), true);
        }
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("boss_missing") && state.data().getInt("meals") >= REQUIRED_MEALS
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}