package dev.randomevents.event.epic.honey_war;

import dev.randomevents.core.BlockRollback;
import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class HoneyWarEvent extends EpicEvent {
    private static final int WAVES = 3;
    private static final int BOTTLES_PER_WAVE = 2;

    public HoneyWarEvent() {
        super("honey_war", 9000, () -> new ItemStack(ModItems.HONEY_WARLORD_BADGE.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        int[][] offsets = {{7, 0}, {-4, 7}, {-4, -7}};
        for (int i = 0; i < offsets.length; i++) {
            BlockPos campfire = EventSupport.safeSurface(player.serverLevel(),
                    player.getX() + offsets[i][0], player.getZ() + offsets[i][1]);
            BlockPos nest = campfire.above();
            BlockRollback.snapshot(player.serverLevel(), state, campfire);
            BlockRollback.snapshot(player.serverLevel(), state, nest);
            player.serverLevel().setBlock(campfire, Blocks.CAMPFIRE.defaultBlockState(), Block.UPDATE_ALL);
            player.serverLevel().setBlock(nest,
                    Blocks.BEE_NEST.defaultBlockState().setValue(net.minecraft.world.level.block.BeehiveBlock.HONEY_LEVEL, 5),
                    Block.UPDATE_ALL);
            state.data().putInt("nest_" + i + "_x", nest.getX());
            state.data().putInt("nest_" + i + "_y", nest.getY());
            state.data().putInt("nest_" + i + "_z", nest.getZ());
        }
        state.data().putInt("starting_honey", player.getInventory().countItem(Items.HONEY_BOTTLE));
        state.data().putInt("wave", 0);
        state.data().putBoolean("complete", false);
        spawnWave(player, state, 0);
        player.displayClientMessage(Component.translatable(
                "event.random_events.honey_war.instruction"), false);
    }

    private void spawnWave(ServerPlayer player, EventState state, int wave) {
        int count = 3 + wave * 2;
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0D * i / count;
            Mob bee = EventSupport.spawnMobAny(player, state, EntityType.BEE,
                    player.getX() + Math.cos(angle) * (8.0D + wave),
                    player.getZ() + Math.sin(angle) * (8.0D + wave));
            if (bee != null) {
                bee.setTarget(player);
                bee.setPersistenceRequired();
            }
        }
        if (wave == 2) {
            Mob keeper = EventSupport.spawnMobAny(player, state, ModEntities.HONEY_WARLORD.get(),
                    player.getX() + 10.0D, player.getZ() - 8.0D);
            if (keeper != null) {
                keeper.setCustomName(Component.translatable("event.random_events.honey_war.keeper"));
                keeper.setCustomNameVisible(true);
                keeper.setTarget(player);
                keeper.setPersistenceRequired();
            }
        }
        player.serverLevel().sendParticles(ParticleTypes.FALLING_HONEY,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                28 + wave * 12, 1.2D, 1.0D, 1.2D, 0.025D);
        player.playNotifySound(SoundEvents.BEEHIVE_WORK, SoundSource.AMBIENT,
                1.0F, 0.7F + wave * 0.18F);
        player.displayClientMessage(Component.translatable(
                "event.random_events.honey_war.wave", wave + 1, WAVES), false);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int wave = state.data().getInt("wave");
        int collected = Math.max(0,
                player.getInventory().countItem(Items.HONEY_BOTTLE)
                        - state.data().getInt("starting_honey"));
        int alive = EventSupport.aliveTracked(player, state, "mob");

        if (alive == 0 && !state.data().getBoolean("complete")) {
            if (wave < WAVES - 1 && collected >= (wave + 1) * BOTTLES_PER_WAVE) {
                wave++;
                state.data().putInt("wave", wave);
                spawnWave(player, state, wave);
                alive = EventSupport.aliveTracked(player, state, "mob");
            } else if (wave == WAVES - 1 && collected >= WAVES * BOTTLES_PER_WAVE) {
                state.data().putBoolean("complete", true);
                player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8F, 1.3F);
            }
        }

        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.honey_war.progress",
                    Math.min(WAVES * BOTTLES_PER_WAVE, collected), WAVES * BOTTLES_PER_WAVE,
                    wave + 1, alive), true);
        }
        if (state.elapsedTicks() % 100 == 0) {
            player.serverLevel().sendParticles(ParticleTypes.FALLING_HONEY,
                    player.getX(), player.getY() + 1.0D, player.getZ(), 10,
                    0.8D, 0.8D, 0.8D, 0.01D);
        }
        setBossProgress(Math.min(1.0F,
                (collected + (WAVES - 1 - wave) * BOTTLES_PER_WAVE) / (float) (WAVES * BOTTLES_PER_WAVE)));
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.honey_war.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getBoolean("complete")
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}
