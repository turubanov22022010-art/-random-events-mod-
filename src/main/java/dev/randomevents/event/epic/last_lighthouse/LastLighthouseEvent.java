package dev.randomevents.event.epic.last_lighthouse;

import dev.randomevents.core.BlockRollback;
import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class LastLighthouseEvent extends EpicEvent {
    public LastLighthouseEvent() {
        super("last_lighthouse", 7200, () -> new ItemStack(ModItems.LIGHTHOUSE_LENS.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        BlockPos site = EventSupport.safeSurface(player.serverLevel(),
                player.getX() + 6.0D, player.getZ() + 4.0D);
        if (site.getY() + 2 >= player.serverLevel().getMaxBuildHeight()) {
            site = site.below(3);
        }

        boolean built = buildLighthouse(player, state, site);
        state.data().putBoolean("beacon_built", built);
        state.data().putInt("wave", 0);
        state.data().putInt("beacon_x", site.getX());
        state.data().putInt("beacon_y", site.getY() + 1);
        state.data().putInt("beacon_z", site.getZ());

        if (built) {
            spawnWave(player, state, 0, site.getX(), site.getZ());
        } else {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.last_lighthouse.build_failed"), false);
        }
    }

    private boolean buildLighthouse(ServerPlayer player, EventState state, BlockPos site) {
        var level = player.serverLevel();
        if (site.getY() < level.getMinBuildHeight()
                || site.getY() + 2 >= level.getMaxBuildHeight()) {
            return false;
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos floor = site.offset(dx, 0, dz);
                BlockRollback.snapshot(level, state, floor);
                level.setBlock(floor, Blocks.IRON_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
            }
        }

        BlockPos beacon = site.above();
        BlockRollback.snapshot(level, state, beacon);
        level.setBlock(beacon, Blocks.BEACON.defaultBlockState(), Block.UPDATE_ALL);

        for (BlockPos lamp : new BlockPos[] {
                site.offset(-1, 1, -1), site.offset(-1, 1, 1),
                site.offset(1, 1, -1), site.offset(1, 1, 1) }) {
            BlockRollback.snapshot(level, state, lamp);
            level.setBlock(lamp, Blocks.SEA_LANTERN.defaultBlockState(), Block.UPDATE_ALL);
        }
        return level.getBlockState(beacon).is(Blocks.BEACON);
    }

    private void spawnWave(ServerPlayer player, EventState state, int wave, double x, double z) {
        EntityType<? extends Mob> type = switch (wave) {
            case 0 -> ModEntities.LIGHTHOUSE_KEEPER.get();
            case 1 -> EntityType.VEX;
            default -> EntityType.WITCH;
        };
        int count = switch (wave) {
            case 0 -> 3;
            case 1 -> 4;
            default -> 2;
        };
        double radius = 13.0D + wave * 2.0D;
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0D * i / count;
            Mob attacker = EventSupport.spawnMobAny(player, state, type,
                    x + Math.cos(angle) * radius,
                    z + Math.sin(angle) * radius);
            if (attacker != null) {
                if (wave == 0) { attacker.setCustomName(Component.translatable("entity.random_events.lighthouse_keeper")); attacker.setCustomNameVisible(true); attacker.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(120.0D); attacker.setHealth(120.0F); }
                attacker.setTarget(player);
                attacker.setPersistenceRequired();
            }
        }
        player.displayClientMessage(Component.translatable(
                "event.random_events.last_lighthouse.wave", wave + 1), false);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        if (!state.data().getBoolean("beacon_built")) return;

        int wave = state.data().getInt("wave");
        int alive = EventSupport.aliveTracked(player, state, "mob");
        BlockPos beacon = new BlockPos(state.data().getInt("beacon_x"),
                state.data().getInt("beacon_y"), state.data().getInt("beacon_z"));
        boolean intact = player.serverLevel().getBlockState(beacon).is(Blocks.BEACON);
        state.data().putBoolean("beacon_intact", intact);

        if (intact && alive == 0 && wave < 2) {
            wave++;
            state.data().putInt("wave", wave);
            spawnWave(player, state, wave, beacon.getX(), beacon.getZ());
            alive = EventSupport.aliveTracked(player, state, "mob");
        }

        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.last_lighthouse.progress",
                    Math.min(3, wave + 1), alive), true);
        }
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        if (!state.data().getBoolean("beacon_built")
                || !state.data().getBoolean("beacon_intact")
                || state.data().getInt("wave") != 2
                || EventSupport.aliveTracked(player, state, "mob") != 0) {
            return false;
        }
        BlockPos beacon = new BlockPos(state.data().getInt("beacon_x"),
                state.data().getInt("beacon_y"), state.data().getInt("beacon_z"));
        return player.distanceToSqr(beacon.getX() + 0.5D, beacon.getY(), beacon.getZ() + 0.5D) <= 1024.0D;
    }
}
