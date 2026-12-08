package dev.randomevents.event.epic.world_eater;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.registry.ModItems;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.event.epic.guardian.EpicGuardianEntity;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class WorldEaterEvent extends EpicEvent {
    private static final int FRAGMENTS = 3;

    public WorldEaterEvent() {
        super("world_eater", 9000, new ItemStack(ModItems.WORLD_EATER_CORE.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        EventSupport.captureEffect(player, state, MobEffects.DARKNESS, "world_eater_darkness");
        EventSupport.captureEffect(player, state, MobEffects.HUNGER, "world_eater_hunger");
        state.data().putInt("initial_fragments", player.getInventory().countItem(Items.ECHO_SHARD));
        state.data().putInt("fragments", 0);
        state.data().putInt("phase", -1);
        state.data().putInt("attack_ticks", 0);

        for (int i = 0; i < FRAGMENTS; i++) {
            double angle = Math.PI * 2.0D * i / FRAGMENTS + 0.35D;
            BlockPos point = EventSupport.safeSurface(player.serverLevel(),
                    player.getX() + Math.cos(angle) * (12.0D + i * 2.0D),
                    player.getZ() + Math.sin(angle) * (12.0D + i * 2.0D));
            ItemEntity fragment = new ItemEntity(player.serverLevel(),
                    point.getX() + 0.5D, point.getY() + 0.15D,
                    point.getZ() + 0.5D, new ItemStack(Items.ECHO_SHARD));
            fragment.setPickUpDelay(10);
            fragment.setUnlimitedLifetime();
            player.serverLevel().addFreshEntity(fragment);
            EventSupport.track(state, fragment, "item");
        }

        Mob mob = EventSupport.spawnMob(player, state, ModEntities.WORLD_EATER.get(),
                player.getX() + 10.0D, player.getZ() + 8.0D);
        if (mob instanceof EpicGuardianEntity eater) {
            eater.setCustomName(Component.translatable("event.random_events.world_eater.boss"));
            eater.setCustomNameVisible(true);
            eater.setTarget(player);
            eater.setInvulnerable(true);
        } else {
            state.data().putBoolean("spawn_failed", true);
        }
        if (mob != null) EventSupport.track(state, mob, "boss");
        player.displayClientMessage(Component.translatable(
                "event.random_events.world_eater.instruction"), false);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int fragments = Math.max(0, player.getInventory().countItem(Items.ECHO_SHARD)
                - state.data().getInt("initial_fragments"));
        fragments = Math.min(FRAGMENTS, fragments);
        state.data().putInt("fragments", fragments);

        var entity = EventSupport.tracked(player, state, "boss", 0);
        if (entity instanceof EpicGuardianEntity eater && eater.isAlive()) {
            eater.setInvulnerable(fragments < FRAGMENTS);
            if (fragments >= FRAGMENTS) {
                float health = eater.getHealth() / eater.getMaxHealth();
                int phase = health > 0.66F ? 0 : health > 0.33F ? 1 : 2;
                if (phase != state.data().getInt("phase")) {
                    state.data().putInt("phase", phase);
                    eater.setPhase(phase);
                    eater.playSound(SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(),
                            1.4F, 0.55F + phase * 0.22F);
                    player.serverLevel().sendParticles(ParticleTypes.LARGE_SMOKE,
                            eater.getX(), eater.getY() + 1.0D, eater.getZ(),
                            35 + phase * 15, 1.2D, 1.0D, 1.2D, 0.04D);
                }

                int ticks = state.data().getInt("attack_ticks") + 1;
                state.data().putInt("attack_ticks", ticks);
                int cooldown = phase == 0 ? 72 : phase == 1 ? 48 : 32;
                if (ticks >= cooldown) {
                    state.data().putInt("attack_ticks", 0);
                    eater.attackAnimation();
                    double radius = 4.0D + phase * 1.1D;
                    if (eater.distanceToSqr(player) <= radius * radius) {
                        player.hurt(eater.damageSources().mobAttack(eater),
                                phase == 0 ? 8.0F : phase == 1 ? 11.0F : 14.0F);
                        player.knockback(0.9D + phase * 0.2D,
                                eater.getX() - player.getX(), eater.getZ() - player.getZ());
                    }
                }
                setBossProgress(health);
            } else {
                setBossProgress(fragments / (float) FRAGMENTS);
                if (state.elapsedTicks() % 35 == 0) {
                    player.serverLevel().sendParticles(ParticleTypes.SMOKE,
                            eater.getX(), eater.getY() + 1.0D, eater.getZ(),
                            12, 0.7D, 0.8D, 0.7D, 0.02D);
                }
            }
        }

        if (fragments < FRAGMENTS && state.elapsedTicks() > 0
                && state.elapsedTicks() % 180 == 0) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    MobEffects.HUNGER, 100, 1, false, true));
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    MobEffects.DARKNESS, 55, 0, false, true));
        }

        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.world_eater.progress",
                    fragments, FRAGMENTS), true);
        }
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.world_eater.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("spawn_failed")
                && state.data().getInt("fragments") >= FRAGMENTS
                && EventSupport.aliveTracked(player, state, "boss") == 0;
    }

    @Override
    protected void onEpicCleanup(ServerPlayer player, EventState state) {
        EventSupport.restoreEffect(player, state, MobEffects.DARKNESS, "world_eater_darkness");
        EventSupport.restoreEffect(player, state, MobEffects.HUNGER, "world_eater_hunger");
        super.onEpicCleanup(player, state);
    }
}