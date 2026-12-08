package dev.randomevents.event.epic.time_loop;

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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Break three time anchors, survive three rewind pulses and defeat the Chronophage. */
public final class TimeLoopEvent extends EpicEvent {
    private static final int ANCHORS = 3;
    private static final int LOOPS = 3;

    public TimeLoopEvent() {
        super("time_loop", 7200, () -> new ItemStack(ModItems.CHRONO_SHARD.get(), 3));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        BlockPos center = player.blockPosition();
        BlockPos[] anchors = {
                center.offset(5, 1, 0), center.offset(-5, 1, 0), center.offset(0, 1, -5)
        };
        for (BlockPos pos : anchors) {
            BlockRollback.snapshot(player.serverLevel(), state, pos);
            player.serverLevel().setBlock(pos, ModBlocks.TIME_ANCHOR.get().defaultBlockState(), 3);
        }

        Mob mob = EventSupport.spawnMob(player, state, ModEntities.CHRONOPHAGE.get(),
                player.getX() + 8, player.getZ() + 7);
        if (mob instanceof EpicGuardianEntity chronophage) {
            chronophage.setCustomName(Component.translatable("event.random_events.time_loop.chronophage"));
            chronophage.setCustomNameVisible(true);
            chronophage.setTarget(player);
            chronophage.setInvulnerable(true);
        } else {
            state.data().putBoolean("spawn_failed", true);
        }
        state.data().putInt("anchors_broken", 0);
        state.data().putInt("loops", 0);
        state.data().putInt("phase", 0);
        state.data().putInt("attack_ticks", 0);
        state.data().putDouble("checkpoint_x", player.getX());
        state.data().putDouble("checkpoint_y", player.getY());
        state.data().putDouble("checkpoint_z", player.getZ());
    }

    public static void onAnchorBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)
                || !event.getState().is(ModBlocks.TIME_ANCHOR.get())) return;
        RandomEventsSavedData saved = EventManager.data(player.serverLevel());
        if (!"time_loop".equals(saved.activeId())) return;
        EventState state = EventState.load(saved.activeState());
        int broken = Math.min(ANCHORS, state.data().getInt("anchors_broken") + 1);
        state.data().putInt("anchors_broken", broken);
        saved.setActive(saved.activeId(), state.save());
        player.displayClientMessage(Component.translatable(
                "event.random_events.time_loop.anchors", broken, ANCHORS), true);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int broken = state.data().getInt("anchors_broken");
        Entity entity = EventSupport.tracked(player, state, "mob", 0);
        if (broken < ANCHORS) {
            if (entity instanceof Mob mob) mob.setInvulnerable(true);
            setBossProgress(broken / (float) ANCHORS);
            return;
        }

        int loops = state.data().getInt("loops");
        if (state.elapsedTicks() % 180 == 0 && loops < LOOPS) {
            double oldX = state.data().getDouble("checkpoint_x");
            double oldY = state.data().getDouble("checkpoint_y");
            double oldZ = state.data().getDouble("checkpoint_z");
            double currentX = player.getX();
            double currentY = player.getY();
            double currentZ = player.getZ();
            BlockPos destination = BlockPos.containing(oldX, oldY, oldZ);
            AABB movedBox = player.getBoundingBox().move(oldX - currentX, oldY - currentY, oldZ - currentZ);
            if (player.serverLevel().hasChunkAt(destination) && player.serverLevel().noCollision(player, movedBox)) {
                player.teleportTo(oldX, oldY, oldZ);
                state.data().putInt("loops", loops + 1);
                player.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL,
                        oldX, oldY + 1, oldZ, 48, 1.1, 1, 1.1, 0.06);
                player.playSound(SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 0.8F, 0.65F + loops * 0.2F);
                player.displayClientMessage(Component.translatable(
                        "event.random_events.time_loop.progress", loops + 1, LOOPS), true);
            }
            state.data().putDouble("checkpoint_x", currentX);
            state.data().putDouble("checkpoint_y", currentY);
            state.data().putDouble("checkpoint_z", currentZ);
        }

        if (!(entity instanceof EpicGuardianEntity chronophage) || !chronophage.isAlive()) return;
        chronophage.setInvulnerable(false);
        float health = chronophage.getHealth() / chronophage.getMaxHealth();
        int phase = health > 0.66F ? 0 : health > 0.33F ? 1 : 2;
        if (phase != state.data().getInt("phase")) {
            state.data().putInt("phase", phase);
            chronophage.setPhase(phase);
            chronophage.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.3F, 0.7F + phase * 0.2F);
            player.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL,
                    chronophage.getX(), chronophage.getY() + 1, chronophage.getZ(), 40 + phase * 12, 1, 1, 1, 0.07);
        }

        int ticks = state.data().getInt("attack_ticks") + 1;
        state.data().putInt("attack_ticks", ticks);
        int cooldown = phase == 0 ? 70 : phase == 1 ? 50 : 34;
        if (ticks >= cooldown) {
            state.data().putInt("attack_ticks", 0);
            chronophage.attackAnimation();
            double radius = phase == 0 ? 3.5 : phase == 1 ? 4.8 : 6.0;
            if (chronophage.distanceToSqr(player) <= radius * radius) {
                player.hurt(chronophage.damageSources().mobAttack(chronophage), phase == 0 ? 7.0F : phase == 1 ? 10.0F : 13.0F);
                player.knockback(0.7 + phase * 0.3, chronophage.getX() - player.getX(), chronophage.getZ() - player.getZ());
            }
        }
        setBossProgress(((LOOPS - Math.min(LOOPS, loops)) + health) / (LOOPS + 1.0F));
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.time_loop.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("spawn_failed")
                && state.data().getInt("anchors_broken") >= ANCHORS
                && state.data().getInt("loops") >= LOOPS
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}
