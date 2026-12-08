package dev.randomevents.event.epic.silent_apocalypse;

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
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class SilentApocalypseEvent extends EpicEvent {
    private static final int SHRINES = 3;
    private static final int QUIET_TICKS_REQUIRED = 100;

    public SilentApocalypseEvent() {
        super("silent_apocalypse", 9000, () -> new ItemStack(ModItems.SILENCE_CORE.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        EventSupport.captureEffect(player, state, MobEffects.DARKNESS, "apocalypse_darkness");
        EventSupport.captureEffect(player, state, MobEffects.WEAKNESS, "apocalypse_weakness");
        int[][] offsets = {{8, 0}, {-4, 7}, {-4, -7}};
        for (int i = 0; i < SHRINES; i++) {
            BlockPos pos = EventSupport.safeSurface(player.serverLevel(),
                    player.getX() + offsets[i][0], player.getZ() + offsets[i][1]);
            BlockRollback.snapshot(player.serverLevel(), state, pos);
            player.serverLevel().setBlock(pos, Blocks.SCULK_CATALYST.defaultBlockState(), Block.UPDATE_ALL);
            state.data().putInt("shrine_" + i + "_x", pos.getX());
            state.data().putInt("shrine_" + i + "_y", pos.getY());
            state.data().putInt("shrine_" + i + "_z", pos.getZ());
        }
        state.data().putInt("stage", 0);
        state.data().putInt("quiet_ticks", 0);
        state.data().putBoolean("wave_active", false);
        state.data().putBoolean("boss_spawned", false);
        state.data().putInt("boss_attack_ticks", 0);
        state.data().putDouble("last_x", player.getX());
        state.data().putDouble("last_y", player.getY());
        state.data().putDouble("last_z", player.getZ());
        player.displayClientMessage(Component.translatable(
                "event.random_events.silent_apocalypse.instruction"), false);
    }

    private BlockPos shrinePosition(EventState state, int index) {
        return new BlockPos(state.data().getInt("shrine_" + index + "_x"),
                state.data().getInt("shrine_" + index + "_y"),
                state.data().getInt("shrine_" + index + "_z"));
    }

    private void spawnWave(ServerPlayer player, EventState state, int stage) {
        EntityType<? extends Mob> type = switch (stage) {
            case 0 -> EntityType.ZOMBIE;
            case 1 -> EntityType.SKELETON;
            default -> EntityType.PHANTOM;
        };
        int count = 3 + stage * 2;
        BlockPos shrine = shrinePosition(state, stage);
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0D * i / count;
            Mob attacker = EventSupport.spawnMobAny(player, state, type,
                    shrine.getX() + Math.cos(angle) * 6.0D,
                    shrine.getZ() + Math.sin(angle) * 6.0D);
            if (attacker != null) {
                attacker.setTarget(player);
                attacker.setPersistenceRequired();
            }
        }
        player.serverLevel().sendParticles(ParticleTypes.SCULK_SOUL,
                shrine.getX() + 0.5D, shrine.getY() + 1.0D, shrine.getZ() + 0.5D,
                35 + stage * 15, 1.0D, 1.0D, 1.0D, 0.05D);
        player.playNotifySound(SoundEvents.SCULK_SHRIEKER_SHRIEK,
                SoundSource.AMBIENT, 0.9F, 0.65F + stage * 0.15F);
        player.displayClientMessage(Component.translatable(
                "event.random_events.silent_apocalypse.wave", stage + 1, SHRINES), false);
    }

    private void spawnWatcher(ServerPlayer player, EventState state) {
        Mob mob = EventSupport.spawnMob(player, state, ModEntities.SILENCE_HERALD.get(),
                player.getX() + 8.0D, player.getZ() + 6.0D);
        if (mob instanceof EpicGuardianEntity watcher) {
            watcher.setCustomName(Component.translatable("event.random_events.silent_apocalypse.boss"));
            watcher.setCustomNameVisible(true);
            watcher.setTarget(player);
        } else {
            state.data().putBoolean("spawn_failed", true);
        }
        if (mob != null) EventSupport.track(state, mob, "boss");
        state.data().putBoolean("boss_spawned", true);
        state.data().putInt("boss_attack_ticks", 0);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        double dx = player.getX() - state.data().getDouble("last_x");
        double dy = player.getY() - state.data().getDouble("last_y");
        double dz = player.getZ() - state.data().getDouble("last_z");
        boolean still = dx * dx + dy * dy + dz * dz < 0.0025D;
        state.data().putDouble("last_x", player.getX());
        state.data().putDouble("last_y", player.getY());
        state.data().putDouble("last_z", player.getZ());

        int stage = state.data().getInt("stage");
        boolean waveActive = state.data().getBoolean("wave_active");
        if (stage < SHRINES && !waveActive) {
            BlockPos shrine = shrinePosition(state, stage);
            boolean nearShrine = player.distanceToSqr(
                    shrine.getX() + 0.5D, shrine.getY(), shrine.getZ() + 0.5D) <= 20.25D;
            boolean silent = player.isCrouching() && still && nearShrine;
            state.data().putInt("quiet_ticks",
                    silent ? state.data().getInt("quiet_ticks") + 1 : 0);

            player.serverLevel().sendParticles(ParticleTypes.SCULK_SOUL,
                    shrine.getX() + 0.5D, shrine.getY() + 1.0D, shrine.getZ() + 0.5D,
                    state.elapsedTicks() % 12 == 0 ? 5 : 0, 0.25D, 0.4D, 0.25D, 0.015D);

            if (state.data().getInt("quiet_ticks") >= QUIET_TICKS_REQUIRED) {
                state.data().putInt("quiet_ticks", 0);
                state.data().putBoolean("wave_active", true);
                spawnWave(player, state, stage);
            }
        } else if (stage < SHRINES && waveActive
                && EventSupport.aliveTracked(player, state, "mob") == 0) {
            state.data().putBoolean("wave_active", false);
            state.data().putInt("stage", stage + 1);
            stage++;
            player.playNotifySound(SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.AMBIENT, 0.8F, 1.1F);
        }

        if (stage >= SHRINES && !state.data().getBoolean("boss_spawned")) {
            spawnWatcher(player, state);
        }

        if (state.data().getBoolean("boss_spawned")) {
            var entity = EventSupport.tracked(player, state, "boss", 0);
            if (entity instanceof EpicGuardianEntity watcher && watcher.isAlive()) {
                float health = watcher.getHealth() / watcher.getMaxHealth();
                int phase = health > 0.66F ? 0 : health > 0.33F ? 1 : 2;
                watcher.setPhase(phase);
                int ticks = state.data().getInt("boss_attack_ticks") + 1;
                state.data().putInt("boss_attack_ticks", ticks);
                int cooldown = phase == 0 ? 72 : phase == 1 ? 49 : 33;
                if (ticks >= cooldown) {
                    state.data().putInt("boss_attack_ticks", 0);
                    watcher.attackAnimation();
                    double radius = 3.8D + phase * 1.1D;
                    if (watcher.distanceToSqr(player) <= radius * radius) {
                        player.hurt(watcher.damageSources().mobAttack(watcher),
                                phase == 0 ? 8.0F : phase == 1 ? 11.0F : 14.0F);
                        player.knockback(0.8D + phase * 0.25D,
                                watcher.getX() - player.getX(), watcher.getZ() - player.getZ());
                    }
                }
                setBossProgress(health);
            }
        } else {
            setBossProgress(Math.min(1.0F, stage / (float) SHRINES));
        }

        if (state.elapsedTicks() > 0 && state.elapsedTicks() % 160 == 0) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    MobEffects.DARKNESS, 60, 0, false, true));
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    MobEffects.WEAKNESS, 80, 0, false, true));
            player.playNotifySound(SoundEvents.AMBIENT_CAVE.value(), SoundSource.AMBIENT, 0.7F, 0.55F);
        }

        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.silent_apocalypse.progress",
                    Math.min(SHRINES, stage),
                    Math.min(QUIET_TICKS_REQUIRED, state.data().getInt("quiet_ticks")) / 20,
                    EventSupport.aliveTracked(player, state, "mob")), true);
        }
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.silent_apocalypse.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("spawn_failed")
                && state.data().getInt("stage") >= SHRINES
                && state.data().getBoolean("boss_spawned")
                && EventSupport.aliveTracked(player, state, "boss") == 0;
    }

    @Override
    protected void onEpicCleanup(ServerPlayer player, EventState state) {
        EventSupport.restoreEffect(player, state, MobEffects.DARKNESS, "apocalypse_darkness");
        EventSupport.restoreEffect(player, state, MobEffects.WEAKNESS, "apocalypse_weakness");
        super.onEpicCleanup(player, state);
    }
}
