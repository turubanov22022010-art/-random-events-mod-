package dev.randomevents.event.epic.soul_lanterns;

import dev.randomevents.core.BlockRollback;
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
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class SoulLanternsEvent extends EpicEvent {
    private static final int LANTERNS = 5;

    public SoulLanternsEvent() {
        super("soul_lanterns", 9000, () -> new ItemStack(ModItems.SOUL_LANTERN.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        EventSupport.captureEffect(player, state, MobEffects.DARKNESS, "soul_darkness");
        int[][] offsets = {{10, 0}, {3, 10}, {-8, 6}, {-8, -6}, {3, -10}};
        for (int i = 0; i < LANTERNS; i++) {
            BlockPos pos = EventSupport.safeSurface(player.serverLevel(),
                    player.getX() + offsets[i][0], player.getZ() + offsets[i][1]);
            BlockRollback.snapshot(player.serverLevel(), state, pos);
            player.serverLevel().setBlock(pos, Blocks.SOUL_LANTERN.defaultBlockState(), Block.UPDATE_ALL);
            state.data().putInt("lantern_" + i + "_x", pos.getX());
            state.data().putInt("lantern_" + i + "_y", pos.getY());
            state.data().putInt("lantern_" + i + "_z", pos.getZ());
        }
        state.data().putInt("lantern_index", 0);
        state.data().putBoolean("wave_active", false);
        state.data().putBoolean("boss_spawned", false);
        state.data().putInt("boss_attack_ticks", 0);
        player.displayClientMessage(Component.translatable(
                "event.random_events.soul_lanterns.instruction"), false);
    }

    private BlockPos lanternPosition(EventState state, int index) {
        return new BlockPos(state.data().getInt("lantern_" + index + "_x"),
                state.data().getInt("lantern_" + index + "_y"),
                state.data().getInt("lantern_" + index + "_z"));
    }

    private void spawnLanternWave(ServerPlayer player, EventState state, int index) {
        EntityType<? extends Mob> type = switch (index) {
            case 0, 1 -> EntityType.SKELETON;
            case 2 -> EntityType.STRAY;
            case 3 -> EntityType.PHANTOM;
            default -> EntityType.WITHER_SKELETON;
        };
        int count = 2 + index;
        BlockPos lantern = lanternPosition(state, index);
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0D * i / count;
            Mob spirit = EventSupport.spawnMobAny(player, state, type,
                    lantern.getX() + Math.cos(angle) * 5.0D,
                    lantern.getZ() + Math.sin(angle) * 5.0D);
            if (spirit != null) {
                spirit.setTarget(player);
                spirit.setPersistenceRequired();
            }
        }
        player.serverLevel().sendParticles(ParticleTypes.SOUL,
                lantern.getX() + 0.5D, lantern.getY() + 1.0D, lantern.getZ() + 0.5D,
                35 + index * 8, 1.0D, 1.0D, 1.0D, 0.045D);
        player.playNotifySound(SoundEvents.SOUL_ESCAPE.value(),  net.minecraft.sounds.SoundSource.AMBIENT,
                0.9F, 0.65F + index * 0.12F);
        player.displayClientMessage(Component.translatable(
                "event.random_events.soul_lanterns.wave", index + 1, LANTERNS), false);
    }

    private void spawnConductor(ServerPlayer player, EventState state) {
        Mob mob = EventSupport.spawnMob(player, state, ModEntities.SOUL_LANTERN_KEEPER.get(),
                player.getX() + 8.0D, player.getZ() + 6.0D);
        if (mob instanceof EpicGuardianEntity conductor) {
            conductor.setCustomName(Component.translatable("event.random_events.soul_lanterns.boss"));
            conductor.setCustomNameVisible(true);
            conductor.setTarget(player);
            conductor.setPhase(0);
            EventSupport.track(state, conductor, "boss");
        } else {
            state.data().putBoolean("spawn_failed", true);
        }
        state.data().putBoolean("boss_spawned", true);
        state.data().putInt("boss_attack_ticks", 0);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int index = state.data().getInt("lantern_index");
        boolean active = state.data().getBoolean("wave_active");

        if (index < LANTERNS && !active) {
            BlockPos lantern = lanternPosition(state, index);
            double distance = player.distanceToSqr(
                    lantern.getX() + 0.5D, lantern.getY(), lantern.getZ() + 0.5D);
            if (distance <= 25.0D) {
                state.data().putBoolean("wave_active", true);
                spawnLanternWave(player, state, index);
            }
        } else if (index < LANTERNS && active
                && EventSupport.aliveTracked(player, state, "mob") == 0) {
            state.data().putBoolean("wave_active", false);
            state.data().putInt("lantern_index", index + 1);
            index++;
            if (index < LANTERNS) {
                player.displayClientMessage(Component.translatable(
                        "event.random_events.soul_lanterns.next"), false);
            }
        }

        if (index >= LANTERNS && !state.data().getBoolean("boss_spawned")) {
            spawnConductor(player, state);
        }

        if (state.data().getBoolean("boss_spawned")) {
            var entity = EventSupport.tracked(player, state, "boss", 0);
            if (entity instanceof EpicGuardianEntity conductor && conductor.isAlive()) {
                float health = conductor.getHealth() / conductor.getMaxHealth();
                int phase = health > 0.66F ? 0 : health > 0.33F ? 1 : 2;
                conductor.setPhase(phase);
                int ticks = state.data().getInt("boss_attack_ticks") + 1;
                state.data().putInt("boss_attack_ticks", ticks);
                int cooldown = phase == 0 ? 70 : phase == 1 ? 48 : 32;
                if (ticks >= cooldown) {
                    state.data().putInt("boss_attack_ticks", 0);
                    conductor.attackAnimation();
                    double radius = 3.8D + phase * 1.0D;
                    if (conductor.distanceToSqr(player) <= radius * radius) {
                        player.hurt(conductor.damageSources().mobAttack(conductor),
                                phase == 0 ? 8.0F : phase == 1 ? 11.0F : 14.0F);
                        player.knockback(0.8D + phase * 0.25D,
                                conductor.getX() - player.getX(), conductor.getZ() - player.getZ());
                    }
                }
                setBossProgress(health);
            }
        } else {
            setBossProgress(Math.min(1.0F, index / (float) LANTERNS));
        }

        if (state.elapsedTicks() > 0 && state.elapsedTicks() % 180 == 0) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    MobEffects.DARKNESS, 35, 0, false, true));
        }
        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.soul_lanterns.progress",
                    Math.min(LANTERNS, index), EventSupport.aliveTracked(player, state, "mob")), true);
        }
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.soul_lanterns.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("spawn_failed")
                && state.data().getInt("lantern_index") >= LANTERNS
                && state.data().getBoolean("boss_spawned")
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }

    @Override
    protected void onEpicCleanup(ServerPlayer player, EventState state) {
        EventSupport.restoreEffect(player, state, MobEffects.DARKNESS, "soul_darkness");
        super.onEpicCleanup(player, state);
    }
}
