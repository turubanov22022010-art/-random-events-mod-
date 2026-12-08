package dev.randomevents.event.epic.portal_chase;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.event.epic.guardian.EpicGuardianEntity;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class PortalChaseEvent extends EpicEvent {
    private static final int CHECKPOINTS = 5;

    public PortalChaseEvent() {
        super("portal_chase", 9000, () -> new ItemStack(ModItems.PORTAL_COMPASS.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        EventSupport.captureEffect(player, state, MobEffects.MOVEMENT_SPEED, "portal_speed");
        double originX = player.getX();
        double originZ = player.getZ();
        for (int i = 0; i < CHECKPOINTS; i++) {
            double angle = player.serverLevel().random.nextDouble() * Math.PI * 2.0D;
            double radius = 20.0D + i * 4.0D;
            BlockPos point = EventSupport.safeSurface(player.serverLevel(),
                    originX + Math.cos(angle) * radius,
                    originZ + Math.sin(angle) * radius);
            state.data().putInt("portal_" + i + "_x", point.getX());
            state.data().putInt("portal_" + i + "_y", point.getY());
            state.data().putInt("portal_" + i + "_z", point.getZ());
        }
        state.data().putInt("checkpoint", 0);
        state.data().putBoolean("wave_active", false);
        state.data().putBoolean("boss_spawned", false);
        state.data().putInt("boss_attack_ticks", 0);
        player.displayClientMessage(Component.translatable(
                "event.random_events.portal_chase.instruction"), false);
    }

    private BlockPos checkpointPosition(EventState state, int index) {
        return new BlockPos(state.data().getInt("portal_" + index + "_x"),
                state.data().getInt("portal_" + index + "_y"),
                state.data().getInt("portal_" + index + "_z"));
    }

    private void spawnCheckpointWave(ServerPlayer player, EventState state, int index) {
        BlockPos point = checkpointPosition(state, index);
        int count = 2 + index;
        EntityType<? extends Mob> type = index < 3 ? EntityType.ENDERMITE : EntityType.PHANTOM;
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0D * i / count;
            Mob pursuer = EventSupport.spawnMobAny(player, state, type,
                    point.getX() + Math.cos(angle) * 5.0D,
                    point.getZ() + Math.sin(angle) * 5.0D);
            if (pursuer != null) {
                pursuer.setTarget(player);
                pursuer.setPersistenceRequired();
            }
        }
        player.serverLevel().sendParticles(ParticleTypes.PORTAL,
                point.getX() + 0.5D, point.getY() + 1.0D, point.getZ() + 0.5D,
                60 + index * 12, 1.2D, 1.0D, 1.2D, 0.12D);
        player.playNotifySound(SoundEvents.PORTAL_TRAVEL, SoundSource.AMBIENT,
                0.8F, 0.7F + index * 0.12F);
        player.displayClientMessage(Component.translatable(
                "event.random_events.portal_chase.checkpoint", index + 1, CHECKPOINTS), false);
    }

    private void spawnRiftStalker(ServerPlayer player, EventState state) {
        Mob mob = EventSupport.spawnMob(player, state, ModEntities.PORTAL_STALKER.get(),
                player.getX() + 8.0D, player.getZ() + 6.0D);
        if (mob instanceof EpicGuardianEntity stalker) {
            stalker.setCustomName(Component.translatable("event.random_events.portal_chase.boss"));
            stalker.setCustomNameVisible(true);
            stalker.setTarget(player);
        } else {
            state.data().putBoolean("spawn_failed", true);
        }
        if (mob != null) EventSupport.track(state, mob, "boss");
        state.data().putBoolean("boss_spawned", true);
        state.data().putInt("boss_attack_ticks", 0);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int checkpoint = state.data().getInt("checkpoint");
        boolean active = state.data().getBoolean("wave_active");

        if (checkpoint < CHECKPOINTS && !active) {
            BlockPos point = checkpointPosition(state, checkpoint);
            player.serverLevel().sendParticles(ParticleTypes.PORTAL,
                    point.getX() + 0.5D, point.getY() + 0.8D, point.getZ() + 0.5D,
                    state.elapsedTicks() % 10 == 0 ? 8 : 0, 0.35D, 0.5D, 0.35D, 0.04D);
            if (player.distanceToSqr(point.getX() + 0.5D, point.getY(), point.getZ() + 0.5D) <= 25.0D) {
                state.data().putBoolean("wave_active", true);
                spawnCheckpointWave(player, state, checkpoint);
            }
        } else if (checkpoint < CHECKPOINTS && active
                && EventSupport.aliveTracked(player, state, "mob") == 0) {
            state.data().putBoolean("wave_active", false);
            state.data().putInt("checkpoint", checkpoint + 1);
            player.playNotifySound(SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.2F);
            checkpoint++;
        }

        if (checkpoint >= CHECKPOINTS && !state.data().getBoolean("boss_spawned")) {
            spawnRiftStalker(player, state);
        }

        if (state.data().getBoolean("boss_spawned")) {
            var entity = EventSupport.tracked(player, state, "boss", 0);
            if (entity instanceof EpicGuardianEntity stalker && stalker.isAlive()) {
                float health = stalker.getHealth() / stalker.getMaxHealth();
                int phase = health > 0.66F ? 0 : health > 0.33F ? 1 : 2;
                stalker.setPhase(phase);
                int ticks = state.data().getInt("boss_attack_ticks") + 1;
                state.data().putInt("boss_attack_ticks", ticks);
                int cooldown = phase == 0 ? 66 : phase == 1 ? 45 : 30;
                if (ticks >= cooldown) {
                    state.data().putInt("boss_attack_ticks", 0);
                    stalker.attackAnimation();
                    double radius = 3.8D + phase * 1.1D;
                    if (stalker.distanceToSqr(player) <= radius * radius) {
                        player.hurt(stalker.damageSources().mobAttack(stalker),
                                phase == 0 ? 8.0F : phase == 1 ? 11.0F : 14.0F);
                        player.knockback(0.85D + phase * 0.25D,
                                stalker.getX() - player.getX(), stalker.getZ() - player.getZ());
                    }
                }
                setBossProgress(health);
            }
        } else {
            setBossProgress(Math.min(1.0F, checkpoint / (float) CHECKPOINTS));
        }

        if (state.elapsedTicks() > 0 && state.elapsedTicks() % 160 == 0) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    MobEffects.MOVEMENT_SPEED, 100, 1, false, true));
        }
        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.portal_chase.progress",
                    Math.min(CHECKPOINTS, checkpoint),
                    EventSupport.aliveTracked(player, state, "mob")), true);
        }
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.portal_chase.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("spawn_failed")
                && state.data().getInt("checkpoint") >= CHECKPOINTS
                && state.data().getBoolean("boss_spawned")
                && EventSupport.aliveTracked(player, state, "boss") == 0;
    }

    @Override
    protected void onEpicCleanup(ServerPlayer player, EventState state) {
        EventSupport.restoreEffect(player, state, MobEffects.MOVEMENT_SPEED, "portal_speed");
        super.onEpicCleanup(player, state);
    }
}
