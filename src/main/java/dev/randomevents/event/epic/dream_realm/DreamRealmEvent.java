package dev.randomevents.event.epic.dream_realm;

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

/** Break the dream anchors and defeat the Dream Warden while navigating its shifting dream states. */
public final class DreamRealmEvent extends EpicEvent {
    private static final int ANCHORS = 3;

    public DreamRealmEvent() {
        super("dream_realm", 9000, () -> new ItemStack(ModItems.DREAM_FEATHER.get(), 2));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        Mob mob = EventSupport.spawnMob(player, state, ModEntities.DREAM_WARDEN.get(),
                player.getX() + 8, player.getZ() + 7);
        if (mob instanceof EpicGuardianEntity warden) {
            warden.setCustomName(Component.translatable("event.random_events.dream_realm.warden"));
            warden.setCustomNameVisible(true);
            warden.setTarget(player);
            warden.setInvulnerable(true);
        } else {
            state.data().putBoolean("spawn_failed", true);
        }

        BlockPos center = player.blockPosition();
        BlockPos[] anchors = {
                center.offset(5, 1, 0), center.offset(-5, 1, 0), center.offset(0, 1, 5)
        };
        for (BlockPos pos : anchors) {
            BlockRollback.snapshot(player.serverLevel(), state, pos);
            player.serverLevel().setBlock(pos, ModBlocks.DREAM_ANCHOR.get().defaultBlockState(), 3);
        }
        state.data().putInt("anchors_broken", 0);
        state.data().putInt("phase", 0);
        state.data().putInt("attack_ticks", 0);
    }

    public static void onAnchorBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)
                || !event.getState().is(ModBlocks.DREAM_ANCHOR.get())) return;
        RandomEventsSavedData saved = EventManager.data(player.serverLevel());
        if (!"dream_realm".equals(saved.activeId())) return;
        EventState state = EventState.load(saved.activeState());
        int broken = Math.min(ANCHORS, state.data().getInt("anchors_broken") + 1);
        state.data().putInt("anchors_broken", broken);
        saved.setActive(saved.activeId(), state.save());
        player.displayClientMessage(Component.translatable(
                "event.random_events.dream_realm.anchors", broken, ANCHORS), true);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        Entity entity = EventSupport.tracked(player, state, "mob", 0);
        if (!(entity instanceof EpicGuardianEntity warden) || !warden.isAlive()) return;

        int broken = state.data().getInt("anchors_broken");
        warden.setInvulnerable(broken < ANCHORS);
        if (broken < ANCHORS) {
            setBossProgress(broken / (float) ANCHORS);
            if (state.elapsedTicks() % 28 == 0) {
                player.serverLevel().sendParticles(ParticleTypes.END_ROD,
                        warden.getX(), warden.getY() + 1, warden.getZ(), 12, 0.9, 1, 0.9, 0.025);
            }
            return;
        }

        float health = warden.getHealth() / warden.getMaxHealth();
        int phase = health > 0.66F ? 0 : health > 0.33F ? 1 : 2;
        if (phase != state.data().getInt("phase")) {
            state.data().putInt("phase", phase);
            warden.setPhase(phase);
            warden.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, 0.55F + phase * 0.25F);
            player.serverLevel().sendParticles(ParticleTypes.DRAGON_BREATH,
                    warden.getX(), warden.getY() + 1, warden.getZ(), 45 + phase * 15, 1.1, 1, 1.1, 0.04);
        }

        int dreamPeriod = phase == 0 ? 180 : phase == 1 ? 125 : 85;
        if (state.elapsedTicks() % dreamPeriod == 0) {
            if (phase == 0) player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 65, 0, false, true));
            else if (phase == 1) player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 45, 0, false, true));
            else {
                player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 32, 0, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 50, 0, false, true));
            }
            player.serverLevel().sendParticles(ParticleTypes.PORTAL,
                    player.getX(), player.getY() + 0.6, player.getZ(), 35, 0.9, 0.7, 0.9, 0.08);
        }

        int ticks = state.data().getInt("attack_ticks") + 1;
        state.data().putInt("attack_ticks", ticks);
        int cooldown = phase == 0 ? 70 : phase == 1 ? 49 : 34;
        if (ticks >= cooldown) {
            state.data().putInt("attack_ticks", 0);
            warden.attackAnimation();
            double radius = phase == 0 ? 3.5 : phase == 1 ? 4.8 : 6.0;
            if (warden.distanceToSqr(player) <= radius * radius) {
                player.hurt(warden.damageSources().mobAttack(warden), phase == 0 ? 7.0F : phase == 1 ? 10.0F : 13.0F);
                player.knockback(0.7 + phase * 0.3, warden.getX() - player.getX(), warden.getZ() - player.getZ());
            }
        }
        setBossProgress(health);
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.dream_realm.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("spawn_failed")
                && state.data().getInt("anchors_broken") >= ANCHORS
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }

    @Override
    protected void onEpicCleanup(ServerPlayer player, EventState state) {
        player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        player.removeEffect(MobEffects.BLINDNESS);
        player.removeEffect(MobEffects.LEVITATION);
        player.removeEffect(MobEffects.DARKNESS);
        super.onEpicCleanup(player, state);
    }
}
