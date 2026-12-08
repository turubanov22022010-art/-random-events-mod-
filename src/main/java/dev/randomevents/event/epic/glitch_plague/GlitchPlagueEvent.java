package dev.randomevents.event.epic.glitch_plague;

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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Destroy the three infection nodes and defeat the Glitch Host while resisting escalating corruption. */
public final class GlitchPlagueEvent extends EpicEvent {
    private static final int NODES = 3;

    public GlitchPlagueEvent() {
        super("glitch_plague", 9000, () -> new ItemStack(ModItems.GLITCH_CURE.get(), 2));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        Mob mob = EventSupport.spawnMob(player, state, ModEntities.GLITCH_HOST.get(),
                player.getX() + 8, player.getZ() + 7);
        if (mob instanceof EpicGuardianEntity host) {
            host.setCustomName(Component.translatable("event.random_events.glitch_plague.host"));
            host.setCustomNameVisible(true);
            host.setTarget(player);
            host.setInvulnerable(true);
        } else {
            state.data().putBoolean("spawn_failed", true);
        }

        BlockPos center = player.blockPosition();
        BlockPos[] nodes = {
                center.offset(5, 1, 0), center.offset(-5, 1, 0), center.offset(0, 1, -5)
        };
        for (BlockPos pos : nodes) {
            BlockRollback.snapshot(player.serverLevel(), state, pos);
            player.serverLevel().setBlock(pos, ModBlocks.GLITCH_NODE.get().defaultBlockState(), 3);
        }
        state.data().putInt("nodes_destroyed", 0);
        state.data().putInt("phase", 0);
        state.data().putInt("attack_ticks", 0);
    }

    public static void onNodeBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)
                || !event.getState().is(ModBlocks.GLITCH_NODE.get())) return;
        RandomEventsSavedData saved = EventManager.data(player.serverLevel());
        if (!"glitch_plague".equals(saved.activeId())) return;
        EventState state = EventState.load(saved.activeState());
        int destroyed = Math.min(NODES, state.data().getInt("nodes_destroyed") + 1);
        state.data().putInt("nodes_destroyed", destroyed);
        saved.setActive(saved.activeId(), state.save());
        player.displayClientMessage(Component.translatable(
                "event.random_events.glitch_plague.nodes", destroyed, NODES), true);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        Entity entity = EventSupport.tracked(player, state, "mob", 0);
        if (!(entity instanceof EpicGuardianEntity host) || !host.isAlive()) return;

        int destroyed = state.data().getInt("nodes_destroyed");
        host.setInvulnerable(destroyed < NODES);
        if (destroyed < NODES) {
            setBossProgress(destroyed / (float) NODES);
            if (state.elapsedTicks() % 30 == 0) {
                player.serverLevel().sendParticles(ParticleTypes.CRIT,
                        host.getX(), host.getY() + 1, host.getZ(), 16, 1, 1, 1, 0.06);
            }
            return;
        }

        float health = host.getHealth() / host.getMaxHealth();
        int phase = health > 0.66F ? 0 : health > 0.33F ? 1 : 2;
        if (phase != state.data().getInt("phase")) {
            state.data().putInt("phase", phase);
            host.setPhase(phase);
            host.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.4F, 0.65F + phase * 0.25F);
            player.serverLevel().sendParticles(ParticleTypes.PORTAL,
                    host.getX(), host.getY() + 1, host.getZ(), 55 + phase * 18, 1.2, 1, 1.2, 0.12);
        }

        int corruptionPeriod = phase == 0 ? 180 : phase == 1 ? 130 : 90;
        if (state.elapsedTicks() % corruptionPeriod == 0) {
            if (phase == 0) player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 65, 0, false, true));
            else if (phase == 1) player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 55, 0, false, true));
            else {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 1, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 70, 0, false, true));
            }
            player.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL,
                    player.getX(), player.getY() + 0.8, player.getZ(), 24, 0.8, 0.6, 0.8, 0.08);
        }

        int ticks = state.data().getInt("attack_ticks") + 1;
        state.data().putInt("attack_ticks", ticks);
        int cooldown = phase == 0 ? 68 : phase == 1 ? 48 : 32;
        if (ticks >= cooldown) {
            state.data().putInt("attack_ticks", 0);
            host.attackAnimation();
            double radius = phase == 0 ? 3.5 : phase == 1 ? 4.8 : 6.0;
            if (host.distanceToSqr(player) <= radius * radius) {
                player.hurt(host.damageSources().mobAttack(host), phase == 0 ? 7.0F : phase == 1 ? 10.0F : 13.0F);
                player.knockback(0.7 + phase * 0.3, host.getX() - player.getX(), host.getZ() - player.getZ());
            }
        }
        setBossProgress(host.getHealth() / host.getMaxHealth());
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.glitch_plague.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("spawn_failed")
                && state.data().getInt("nodes_destroyed") >= NODES
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }

    @Override
    protected void onEpicCleanup(ServerPlayer player, EventState state) {
        player.removeEffect(MobEffects.CONFUSION);
        player.removeEffect(MobEffects.DARKNESS);
        player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        player.removeEffect(MobEffects.WEAKNESS);
        super.onEpicCleanup(player, state);
    }
}
