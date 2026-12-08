package dev.randomevents.event.epic.gravity_wells;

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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Break three gravity anchors, then defeat the Warden while surviving its shifting pull fields. */
public final class GravityWellsEvent extends EpicEvent {
    private static final int ANCHORS = 3;

    public GravityWellsEvent() {
        super("gravity_wells", 7200, () -> new ItemStack(ModItems.GRAVITY_CORE.get(), 2));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        Mob mob = EventSupport.spawnMob(player, state, ModEntities.GRAVITY_WARDEN.get(),
                player.getX() + 8, player.getZ() + 8);
        if (!(mob instanceof EpicGuardianEntity warden)) {
            state.data().putBoolean("spawn_failed", true);
            return;
        }
        warden.setCustomName(Component.translatable("event.random_events.gravity_wells.warden"));
        warden.setCustomNameVisible(true);
        warden.setTarget(player);
        warden.setInvulnerable(true);

        BlockPos center = BlockPos.containing(player.getX(), player.getY(), player.getZ());
        BlockPos[] anchors = {
                center.offset(5, 1, 0), center.offset(-5, 1, 0), center.offset(0, 1, 5)
        };
        for (BlockPos pos : anchors) {
            BlockRollback.snapshot(player.serverLevel(), state, pos);
            player.serverLevel().setBlock(pos, ModBlocks.GRAVITY_ANCHOR.get().defaultBlockState(), 3);
        }
        state.data().putInt("anchors_broken", 0);
        state.data().putInt("warden_phase", 0);
        state.data().putInt("field_ticks", 0);
        state.data().putInt("attack_ticks", 0);
    }

    public static void onAnchorBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)
                || !event.getState().is(ModBlocks.GRAVITY_ANCHOR.get())) return;
        RandomEventsSavedData saved = EventManager.data(player.serverLevel());
        if (!"gravity_wells".equals(saved.activeId())) return;
        EventState state = EventState.load(saved.activeState());
        int broken = Math.min(ANCHORS, state.data().getInt("anchors_broken") + 1);
        state.data().putInt("anchors_broken", broken);
        saved.setActive(saved.activeId(), state.save());
        player.displayClientMessage(Component.translatable(
                "event.random_events.gravity_wells.anchors", broken, ANCHORS), true);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        Entity entity = EventSupport.tracked(player, state, "mob", 0);
        if (!(entity instanceof EpicGuardianEntity warden) || !warden.isAlive()) return;

        int broken = state.data().getInt("anchors_broken");
        warden.setInvulnerable(broken < ANCHORS);
        if (broken < ANCHORS) {
            setBossProgress(broken / (float) ANCHORS);
            if (state.elapsedTicks() % 30 == 0) {
                player.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL,
                        warden.getX(), warden.getY() + 1, warden.getZ(), 18, 1, 1, 1, 0.04);
            }
            return;
        }

        float health = warden.getHealth() / warden.getMaxHealth();
        int phase = health > 0.66F ? 0 : health > 0.33F ? 1 : 2;
        if (phase != state.data().getInt("warden_phase")) {
            state.data().putInt("warden_phase", phase);
            warden.setPhase(phase);
            warden.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.2F, 0.65F + phase * 0.25F);
            player.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL,
                    warden.getX(), warden.getY() + 1, warden.getZ(), 45 + phase * 15, 1.2, 1, 1.2, 0.08);
        }

        int fieldTicks = state.data().getInt("field_ticks") + 1;
        state.data().putInt("field_ticks", fieldTicks);
        int period = phase == 0 ? 100 : phase == 1 ? 75 : 55;
        if (fieldTicks % period == 0) {
            Vec3 delta = new Vec3(warden.getX() - player.getX(), 0.12, warden.getZ() - player.getZ());
            if (delta.lengthSqr() > 0.01) {
                Vec3 impulse = delta.normalize().scale(phase == 2 ? 1.35 : 0.85);
                player.setDeltaMovement(player.getDeltaMovement().add(impulse));
                player.hurtMarked = true;
            }
            player.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL,
                    player.getX(), player.getY() + 0.5, player.getZ(), 36, 1.8, 0.8, 1.8, 0.06);
            player.displayClientMessage(Component.translatable(
                    "event.random_events.gravity_wells.surge", phase + 1), true);
        }

        int attackTicks = state.data().getInt("attack_ticks") + 1;
        state.data().putInt("attack_ticks", attackTicks);
        int cooldown = phase == 0 ? 65 : phase == 1 ? 48 : 34;
        if (attackTicks >= cooldown) {
            state.data().putInt("attack_ticks", 0);
            warden.attackAnimation();
            double radius = phase == 0 ? 3.2 : phase == 1 ? 4.5 : 5.8;
            if (warden.distanceToSqr(player) <= radius * radius) {
                player.hurt(warden.damageSources().mobAttack(warden), phase == 0 ? 7.0F : phase == 1 ? 10.0F : 13.0F);
                player.knockback(0.65 + phase * 0.3, warden.getX() - player.getX(), warden.getZ() - player.getZ());
            }
        }
        setBossProgress(health);
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.gravity_wells.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("spawn_failed")
                && state.data().getInt("anchors_broken") >= ANCHORS
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}
