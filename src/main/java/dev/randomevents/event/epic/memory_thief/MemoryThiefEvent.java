package dev.randomevents.event.epic.memory_thief;

import dev.randomevents.core.BlockRollback;
import dev.randomevents.core.EventManager;
import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEventsSavedData;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.event.epic.guardian.EpicGuardianEntity;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModBlocks;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Recover the three stolen memory fragments and defeat the Memory Thief before it erases the trail. */
public final class MemoryThiefEvent extends EpicEvent {
    private static final int FRAGMENTS = 3;

    public MemoryThiefEvent() {
        super("memory_thief", 9000, () -> new ItemStack(ModItems.MEMORY_SHARD.get(), 3));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        Mob mob = EventSupport.spawnMob(player, state, ModEntities.MEMORY_THIEF.get(),
                player.getX() + 8, player.getZ() + 7);
        if (mob instanceof EpicGuardianEntity thief) {
            thief.setCustomName(Component.translatable("event.random_events.memory_thief.boss"));
            thief.setCustomNameVisible(true);
            thief.setTarget(player);
            thief.setInvulnerable(true);
        } else {
            state.data().putBoolean("spawn_failed", true);
        }

        BlockPos center = player.blockPosition();
        BlockPos[] fragments = {
                center.offset(5, 1, 0), center.offset(-5, 1, 0), center.offset(0, 1, 5)
        };
        for (BlockPos pos : fragments) {
            BlockRollback.snapshot(player.serverLevel(), state, pos);
            player.serverLevel().setBlock(pos, ModBlocks.MEMORY_FRAGMENT.get().defaultBlockState(), 3);
        }
        state.data().putInt("fragments_recovered", 0);
        state.data().putInt("phase", 0);
        state.data().putInt("attack_ticks", 0);
        state.data().putInt("memory_pulses", 0);
    }

    public static void onFragmentBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)
                || !event.getState().is(ModBlocks.MEMORY_FRAGMENT.get())) return;
        RandomEventsSavedData saved = EventManager.data(player.serverLevel());
        if (!"memory_thief".equals(saved.activeId())) return;
        EventState state = EventState.load(saved.activeState());
        int recovered = Math.min(FRAGMENTS, state.data().getInt("fragments_recovered") + 1);
        state.data().putInt("fragments_recovered", recovered);
        saved.setActive(saved.activeId(), state.save());
        player.displayClientMessage(Component.translatable(
                "event.random_events.memory_thief.fragments", recovered, FRAGMENTS), true);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        Entity entity = EventSupport.tracked(player, state, "mob", 0);
        if (!(entity instanceof EpicGuardianEntity thief) || !thief.isAlive()) return;

        int recovered = state.data().getInt("fragments_recovered");
        thief.setInvulnerable(recovered < FRAGMENTS);
        if (recovered < FRAGMENTS) {
            setBossProgress(recovered / (float) FRAGMENTS);
            if (state.elapsedTicks() % 35 == 0) {
                player.serverLevel().sendParticles(ParticleTypes.SOUL,
                        thief.getX(), thief.getY() + 1, thief.getZ(), 16, 1, 1, 1, 0.04);
            }
            return;
        }

        float health = thief.getHealth() / thief.getMaxHealth();
        int phase = health > 0.66F ? 0 : health > 0.33F ? 1 : 2;
        if (phase != state.data().getInt("phase")) {
            state.data().putInt("phase", phase);
            thief.setPhase(phase);
            thief.playSound(SoundEvents.SOUL_ESCAPE.value(), 1.4F, 0.6F + phase * 0.2F);
            player.serverLevel().sendParticles(ParticleTypes.SOUL,
                    thief.getX(), thief.getY() + 1, thief.getZ(), 50 + phase * 15, 1.1, 1, 1.1, 0.05);
        }

        int pulsePeriod = phase == 0 ? 190 : phase == 1 ? 135 : 90;
        if (state.elapsedTicks() % pulsePeriod == 0) {
            state.data().putInt("memory_pulses", state.data().getInt("memory_pulses") + 1);
            if (phase == 0) player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 75, 0, false, true));
            else if (phase == 1) {
                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 70, 0, false, true));
            } else {
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 45, 0, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 65, 1, false, true));
            }
            player.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    player.getX(), player.getY() + 0.7, player.getZ(), 28, 0.8, 0.6, 0.8, 0.04);
            player.displayClientMessage(Component.translatable(
                    "event.random_events.memory_thief.pulse",
                    state.data().getInt("memory_pulses")), true);
        }

        int ticks = state.data().getInt("attack_ticks") + 1;
        state.data().putInt("attack_ticks", ticks);
        int cooldown = phase == 0 ? 72 : phase == 1 ? 50 : 34;
        if (ticks >= cooldown) {
            state.data().putInt("attack_ticks", 0);
            thief.attackAnimation();
            double radius = phase == 0 ? 3.5 : phase == 1 ? 4.8 : 6.0;
            if (thief.distanceToSqr(player) <= radius * radius) {
                player.hurt(thief.damageSources().mobAttack(thief), phase == 0 ? 7.0F : phase == 1 ? 10.0F : 13.0F);
                player.knockback(0.7 + phase * 0.3, thief.getX() - player.getX(), thief.getZ() - player.getZ());
            }
        }
        setBossProgress(health);
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.memory_thief.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("spawn_failed")
                && state.data().getInt("fragments_recovered") >= FRAGMENTS
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }

    @Override
    protected void onEpicCleanup(ServerPlayer player, EventState state) {
        player.removeEffect(MobEffects.CONFUSION);
        player.removeEffect(MobEffects.DARKNESS);
        player.removeEffect(MobEffects.WEAKNESS);
        player.removeEffect(MobEffects.BLINDNESS);
        player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        super.onEpicCleanup(player, state);
    }
}
