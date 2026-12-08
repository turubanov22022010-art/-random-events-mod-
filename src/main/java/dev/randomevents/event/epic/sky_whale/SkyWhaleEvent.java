package dev.randomevents.event.epic.sky_whale;

import dev.randomevents.core.BlockRollback;
import dev.randomevents.core.EventManager;
import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEventsSavedData;
import dev.randomevents.event.epic.EpicEvent;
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
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Disable the three wind pylons and bring down the colossal Sky Whale. */
public final class SkyWhaleEvent extends EpicEvent {
    private static final int PYLONS = 3;

    public SkyWhaleEvent() {
        super("sky_whale", 9000, () -> new ItemStack(ModItems.WHALE_SONG.get(), 2));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        SkyWhaleEntity whale = EventSupport.spawnMob(player, state, ModEntities.SKY_WHALE.get(),
                player.getX() + 10, player.getZ() + 8);
        if (whale == null) {
            state.data().putBoolean("spawn_failed", true);
            return;
        }
        whale.setCustomName(Component.translatable("event.random_events.sky_whale.boss"));
        whale.setCustomNameVisible(true);
        whale.setTarget(player);
        whale.setNoGravity(true);
        whale.setInvulnerable(true);

        BlockPos center = player.blockPosition();
        BlockPos[] pylons = {
                center.offset(7, 1, 0), center.offset(-7, 1, 0), center.offset(0, 1, 7)
        };
        for (BlockPos pos : pylons) {
            BlockRollback.snapshot(player.serverLevel(), state, pos);
            player.serverLevel().setBlock(pos, ModBlocks.WIND_PYLON.get().defaultBlockState(), 3);
        }
        state.data().putInt("pylons_disabled", 0);
        state.data().putInt("phase", 0);
        state.data().putInt("attack_ticks", 0);
    }

    public static void onPylonBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)
                || !event.getState().is(ModBlocks.WIND_PYLON.get())) return;
        RandomEventsSavedData saved = EventManager.data(player.serverLevel());
        if (!"sky_whale".equals(saved.activeId())) return;
        EventState state = EventState.load(saved.activeState());
        int disabled = Math.min(PYLONS, state.data().getInt("pylons_disabled") + 1);
        state.data().putInt("pylons_disabled", disabled);
        saved.setActive(saved.activeId(), state.save());
        player.displayClientMessage(Component.translatable(
                "event.random_events.sky_whale.pylons", disabled, PYLONS), true);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        Entity entity = EventSupport.tracked(player, state, "mob", 0);
        if (!(entity instanceof SkyWhaleEntity whale) || !whale.isAlive()) return;

        int disabled = state.data().getInt("pylons_disabled");
        whale.setInvulnerable(disabled < PYLONS);
        if (disabled < PYLONS) {
            setBossProgress(disabled / (float) PYLONS);
            whale.setDeltaMovement(whale.getDeltaMovement().x, Math.sin(state.elapsedTicks() * 0.08) * 0.035,
                    whale.getDeltaMovement().z);
            whale.hasImpulse = true;
            if (state.elapsedTicks() % 30 == 0) {
                player.serverLevel().sendParticles(ParticleTypes.CLOUD,
                        whale.getX(), whale.getY() + 1.5, whale.getZ(), 18, 1.8, 0.5, 1.8, 0.02);
            }
            return;
        }

        float health = whale.getHealth() / whale.getMaxHealth();
        int phase = health > 0.66F ? 0 : health > 0.33F ? 1 : 2;
        if (phase != state.data().getInt("phase")) {
            state.data().putInt("phase", phase);
            whale.setPhase(phase);
            whale.playSound(SoundEvents.DOLPHIN_PLAY, 1.6F, 0.65F + phase * 0.25F);
            player.serverLevel().sendParticles(ParticleTypes.CLOUD,
                    whale.getX(), whale.getY() + 1, whale.getZ(), 45 + phase * 15, 2.2, 1.1, 2.2, 0.06);
            player.serverLevel().sendParticles(ParticleTypes.SPLASH,
                    whale.getX(), whale.getY(), whale.getZ(), 20 + phase * 10, 1.5, 0.6, 1.5, 0.08);
        }

        int ticks = state.data().getInt("attack_ticks") + 1;
        state.data().putInt("attack_ticks", ticks);
        int cooldown = phase == 0 ? 72 : phase == 1 ? 52 : 36;
        if (ticks >= cooldown) {
            state.data().putInt("attack_ticks", 0);
            whale.attackAnimation();
            double radius = phase == 0 ? 4.0 : phase == 1 ? 5.5 : 7.0;
            if (whale.distanceToSqr(player) <= radius * radius) {
                player.hurt(whale.damageSources().mobAttack(whale), phase == 0 ? 8.0F : phase == 1 ? 11.0F : 14.0F);
                player.knockback(0.9 + phase * 0.35, whale.getX() - player.getX(), whale.getZ() - player.getZ());
            }
            player.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK,
                    whale.getX(), whale.getY(), whale.getZ(), 24 + phase * 12, radius * 0.35, 0.25, radius * 0.35, 0);
        }
        whale.setDeltaMovement(whale.getDeltaMovement().x, Math.sin(state.elapsedTicks() * 0.06) * 0.045,
                whale.getDeltaMovement().z);
        whale.hasImpulse = true;
        setBossProgress(health);
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.sky_whale.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("spawn_failed")
                && state.data().getInt("pylons_disabled") >= PYLONS
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}
