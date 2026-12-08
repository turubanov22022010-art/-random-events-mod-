package dev.randomevents.event.epic.sandworm;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.event.epic.guardian.EpicGuardianEntity;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class SandwormEvent extends EpicEvent {
    public SandwormEvent() {
        super("sandworm", 9000, () -> new ItemStack(ModItems.TIDAL_CORE.get(), 8));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        Mob worm = EventSupport.spawnMob(player, state, ModEntities.SANDWORM.get(),
                player.getX() + 14, player.getZ() + 10);
        if (worm instanceof EpicGuardianEntity boss) {
            boss.setCustomName(Component.translatable("event.random_events.sandworm.name"));
            boss.setCustomNameVisible(true);
            boss.setTarget(player);
            boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(240.0D);
            boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).setBaseValue(17.0D);
            boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(.38D);
            boss.setHealth(240.0F);
        } else {
            state.data().putBoolean("boss_missing", true);
        }
        state.data().putInt("burrow_timer", 0);
        state.data().putBoolean("burrowed", false);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        Mob worm = EventSupport.tracked(player, state, "mob", 0) instanceof Mob mob ? mob : null;
        if (worm == null || !worm.isAlive()) return;
        int timer = state.data().getInt("burrow_timer") + 1;
        state.data().putInt("burrow_timer", timer);
        if (timer >= 100 && !state.data().getBoolean("burrowed")) {
            state.data().putBoolean("burrowed", true);
            state.data().putInt("burrow_timer", 0);
            worm.setInvisible(true);
            worm.setNoAi(true);
            player.serverLevel().sendParticles(ParticleTypes.POOF, worm.getX(), worm.getY(), worm.getZ(), 35, 1, .2, 1, .08);
        } else if (timer >= 35 && state.data().getBoolean("burrowed")) {
            state.data().putBoolean("burrowed", false);
            state.data().putInt("burrow_timer", 0);
            double angle = player.serverLevel().random.nextDouble() * Math.PI * 2.0D;
            worm.teleportTo(player.getX() + Math.cos(angle) * 3.0D, player.getY(),
                    player.getZ() + Math.sin(angle) * 3.0D);
            worm.setNoAi(false);
            worm.setInvisible(false);
            worm.setTarget(player);
            player.serverLevel().sendParticles(ParticleTypes.POOF,
                    worm.getX(), worm.getY() + .2, worm.getZ(), 45, .8, .3, .8, .12);
            if (worm.distanceToSqr(player) < 16.0D) player.hurt(player.damageSources().mobAttack(worm), 8.0F);
        }
        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable("event.random_events.sandworm.progress",
                    Math.max(0, (int) worm.getHealth()), (int) worm.getMaxHealth()), true);
        }
        setBossProgress(worm.getHealth() / worm.getMaxHealth());
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("boss_missing") && EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}