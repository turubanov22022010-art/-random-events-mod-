package dev.randomevents.event.epic.elemental_shrines;

import dev.randomevents.core.BlockRollback;
import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.event.epic.guardian.EpicGuardianEntity;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModBlocks;
import dev.randomevents.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class ElementalShrinesEvent extends EpicEvent {
    private static final int SHRINE_COUNT = 3;
    private static final int[][] OFFSETS = {{10, 0}, {-5, 9}, {-5, -9}};

    public ElementalShrinesEvent() {
        super("elemental_shrines", 9000, () -> new ItemStack(ModItems.STAR_CORE.get(), 4));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        EventSupport.captureEffect(player, state, MobEffects.FIRE_RESISTANCE, "shrine_fire");
        EventSupport.captureEffect(player, state, MobEffects.WATER_BREATHING, "shrine_water");
        EventSupport.captureEffect(player, state, MobEffects.DAMAGE_RESISTANCE, "shrine_resistance");
        Mob avatar = EventSupport.spawnMob(player, state, ModEntities.ELEMENTAL_AVATAR.get(), player.getX() + 13, player.getZ() + 8);
        if (avatar instanceof EpicGuardianEntity boss) {
            boss.setCustomName(Component.translatable("event.random_events.elemental_shrines.avatar"));
            boss.setCustomNameVisible(true);
            boss.setTarget(player);
            boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(150.0D);
            boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).setBaseValue(12.0D);
            boss.setHealth(150.0F);
            boss.setInvulnerable(true);
        } else state.data().putBoolean("avatar_missing", true);
        state.data().putInt("shrines", 0);
        state.data().putInt("active_shrine", 0);
        Block[] shrineBlocks = {ModBlocks.STORM_TOTEM.get(), ModBlocks.FROZEN_CLOCK.get(), ModBlocks.SPORE_POD.get()};
        for (int i = 0; i < SHRINE_COUNT; i++) {
            BlockPos pos = player.blockPosition().offset(OFFSETS[i][0], 0, OFFSETS[i][1]);
            pos = player.serverLevel().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
            BlockPos shrine = pos;
            BlockRollback.snapshot(player.serverLevel(), state, shrine);
            player.serverLevel().setBlock(shrine, shrineBlocks[i].defaultBlockState(), Block.UPDATE_ALL);
            state.data().putInt("shrine_" + i + "_x", shrine.getX());
            state.data().putInt("shrine_" + i + "_y", shrine.getY());
            state.data().putInt("shrine_" + i + "_z", shrine.getZ());
        }
        player.displayClientMessage(Component.translatable("event.random_events.elemental_shrines.hint"), false);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int active = state.data().getInt("active_shrine");
        Mob avatar = EventSupport.tracked(player, state, "mob", 0) instanceof Mob mob ? mob : null;
        if (avatar != null && avatar.isAlive()) avatar.setInvulnerable(active < SHRINE_COUNT);
        if (active >= SHRINE_COUNT) return;
        BlockPos target = new BlockPos(state.data().getInt("shrine_" + active + "_x"),
                state.data().getInt("shrine_" + active + "_y"),
                state.data().getInt("shrine_" + active + "_z"));
        player.serverLevel().sendParticles(ParticleTypes.END_ROD, target.getX() + .5, target.getY() + 1,
                target.getZ() + .5, 2, .35, .4, .35, .01);
        if (player.blockPosition().distSqr(target) <= 16.0D) {
            state.data().putInt("active_shrine", active + 1);
            state.data().putInt("shrines", active + 1);
            switch (active) {
                case 0 -> player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 45, 0));
                case 1 -> player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 20 * 45, 0));
                case 2 -> player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 45, 0));
                default -> { }
            }
            player.serverLevel().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, target.getX() + .5,
                    target.getY() + 1, target.getZ() + .5, 35, .6, .8, .6, .08);
            player.displayClientMessage(Component.translatable("event.random_events.elemental_shrines.progress", active + 1, SHRINE_COUNT), false);
        }
        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable("event.random_events.elemental_shrines.progress",
                    state.data().getInt("shrines"), SHRINE_COUNT), true);
        }
    }

    @Override
    protected void onEpicCleanup(ServerPlayer player, EventState state) {
        EventSupport.restoreEffect(player, state, MobEffects.FIRE_RESISTANCE, "shrine_fire");
        EventSupport.restoreEffect(player, state, MobEffects.WATER_BREATHING, "shrine_water");
        EventSupport.restoreEffect(player, state, MobEffects.DAMAGE_RESISTANCE, "shrine_resistance");
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("avatar_missing") && state.data().getInt("shrines") >= SHRINE_COUNT
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}