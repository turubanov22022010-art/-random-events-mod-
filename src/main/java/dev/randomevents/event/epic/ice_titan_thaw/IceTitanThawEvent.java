package dev.randomevents.event.epic.ice_titan_thaw;

import dev.randomevents.core.BlockRollback;
import dev.randomevents.core.EventManager;
import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEventsSavedData;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.level.BlockEvent;

public final class IceTitanThawEvent extends EpicEvent {
    private static final int CORES = 3;

    public IceTitanThawEvent() {
        super("ice_titan_thaw", 9000, () -> new ItemStack(ModItems.FROST_RELIC.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        EventSupport.captureEffect(player, state, MobEffects.MOVEMENT_SLOWDOWN, "ice_slowness");
        Mob mob = EventSupport.spawnMob(player, state, ModEntities.ICE_TITAN.get(),
                player.getX() + 9.0D, player.getZ() + 7.0D);
        if (mob instanceof EpicGuardianEntity titan) {
            titan.setCustomName(Component.translatable("event.random_events.ice_titan_thaw.boss"));
            titan.setCustomNameVisible(true);
            titan.setTarget(player);
            titan.setInvulnerable(true);
        } else {
            state.data().putBoolean("spawn_failed", true);
        }

        BlockPos center = player.blockPosition();
        BlockPos[] cores = {
                EventSupport.safeSurface(player.serverLevel(), center.getX() + 6.0D, center.getZ()),
                EventSupport.safeSurface(player.serverLevel(), center.getX() - 6.0D, center.getZ()),
                EventSupport.safeSurface(player.serverLevel(), center.getX(), center.getZ() + 6.0D)
        };
        for (int i = 0; i < cores.length; i++) {
            BlockPos pos = cores[i];
            BlockRollback.snapshot(player.serverLevel(), state, pos);
            player.serverLevel().setBlock(pos, Blocks.BLUE_ICE.defaultBlockState(), Block.UPDATE_ALL);
            state.data().putInt("core_" + i + "_x", pos.getX());
            state.data().putInt("core_" + i + "_y", pos.getY());
            state.data().putInt("core_" + i + "_z", pos.getZ());
        }
        state.data().putInt("cores_broken", 0);
        state.data().putInt("phase", 0);
        state.data().putInt("attack_ticks", 0);
        player.displayClientMessage(Component.translatable(
                "event.random_events.ice_titan_thaw.instruction"), false);
    }

    public static void onCoreBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)
                || !event.getState().is(Blocks.BLUE_ICE)) return;
        RandomEventsSavedData saved = EventManager.data(player.serverLevel());
        if (!"ice_titan_thaw".equals(saved.activeId())) return;

        EventState state = EventState.load(saved.activeState());
        for (int i = 0; i < CORES; i++) {
            if (state.data().getInt("core_" + i + "_x") == event.getPos().getX()
                    && state.data().getInt("core_" + i + "_y") == event.getPos().getY()
                    && state.data().getInt("core_" + i + "_z") == event.getPos().getZ()
                    && !state.data().getBoolean("core_" + i + "_broken")) {
                state.data().putBoolean("core_" + i + "_broken", true);
                int broken = Math.min(CORES, state.data().getInt("cores_broken") + 1);
                state.data().putInt("cores_broken", broken);
                saved.setActive(saved.activeId(), state.save());
                player.displayClientMessage(Component.translatable(
                        "event.random_events.ice_titan_thaw.cores", broken, CORES), true);
                return;
            }
        }
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        Entity entity = EventSupport.tracked(player, state, "mob", 0);
        if (!(entity instanceof EpicGuardianEntity titan) || !titan.isAlive()) return;

        int broken = state.data().getInt("cores_broken");
        titan.setInvulnerable(broken < CORES);
        if (broken < CORES) {
            setBossProgress(broken / (float) CORES);
            if (state.elapsedTicks() % 30 == 0) {
                player.serverLevel().sendParticles(ParticleTypes.SNOWFLAKE,
                        titan.getX(), titan.getY() + 1.0D, titan.getZ(), 16, 1.0D, 1.0D, 1.0D, 0.035D);
            }
            return;
        }

        float health = titan.getHealth() / titan.getMaxHealth();
        int phase = health > 0.66F ? 0 : health > 0.33F ? 1 : 2;
        if (phase != state.data().getInt("phase")) {
            state.data().putInt("phase", phase);
            titan.setPhase(phase);
            titan.playSound(SoundEvents.GLASS_BREAK, 1.5F, 0.55F + phase * 0.25F);
            player.serverLevel().sendParticles(ParticleTypes.SNOWFLAKE,
                    titan.getX(), titan.getY() + 1.0D, titan.getZ(), 45 + phase * 15,
                    1.1D, 1.0D, 1.1D, 0.06D);
        }

        if (state.elapsedTicks() % (phase == 0 ? 150 : phase == 1 ? 105 : 70) == 0) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN, 45, phase == 2 ? 1 : 0, false, true));
        }

        int ticks = state.data().getInt("attack_ticks") + 1;
        state.data().putInt("attack_ticks", ticks);
        int cooldown = phase == 0 ? 68 : phase == 1 ? 46 : 31;
        if (ticks >= cooldown) {
            state.data().putInt("attack_ticks", 0);
            titan.attackAnimation();
            double radius = phase == 0 ? 3.6D : phase == 1 ? 4.8D : 6.2D;
            if (titan.distanceToSqr(player) <= radius * radius) {
                player.hurt(titan.damageSources().mobAttack(titan), phase == 0 ? 8.0F : phase == 1 ? 11.0F : 14.0F);
                player.knockback(0.8D + phase * 0.25D,
                        titan.getX() - player.getX(), titan.getZ() - player.getZ());
            }
        }
        setBossProgress(health);
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.ice_titan_thaw.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("spawn_failed")
                && state.data().getInt("cores_broken") >= CORES
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }

    @Override
    protected void onEpicCleanup(ServerPlayer player, EventState state) {
        EventSupport.restoreEffect(player, state, MobEffects.MOVEMENT_SLOWDOWN, "ice_slowness");
        super.onEpicCleanup(player, state);
    }
}
