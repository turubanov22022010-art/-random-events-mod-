package dev.randomevents.core;

import dev.randomevents.config.EventConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockRollback {

    private static final String SNAPSHOTS_KEY = "block_rollback_snapshots";

    private static final String DIMENSION_KEY = "Dimension";
    private static final String X_KEY = "X";
    private static final String Y_KEY = "Y";
    private static final String Z_KEY = "Z";
    private static final String STATE_KEY = "State";

    private BlockRollback() {
    }

    /**
     * Captures a block's original state before an event modifies it.
     * Each position is captured once per event and dimension.
     *
     * @return true when a new snapshot was recorded.
     */
    public static boolean snapshot(
            ServerLevel level,
            EventState eventState,
            BlockPos position
    ) {
        if (level == null || eventState == null || position == null) {
            return false;
        }

        if (!EventConfig.WORLD_DAMAGE_REVERSIBLE.get() || !level.hasChunkAt(position)
                || level.isOutsideBuildHeight(position)) {
            return false;
        }

        ListTag snapshots = getSnapshots(eventState);
        String dimensionId = level.dimension().location().toString();

        for (int i = 0; i < snapshots.size(); i++) {
            CompoundTag existing = snapshots.getCompound(i);

            if (existing.getString(DIMENSION_KEY).equals(dimensionId)
                    && existing.getInt(X_KEY) == position.getX()
                    && existing.getInt(Y_KEY) == position.getY()
                    && existing.getInt(Z_KEY) == position.getZ()) {
                return false;
            }
        }

        CompoundTag snapshot = new CompoundTag();
        snapshot.putString(DIMENSION_KEY, dimensionId);
        snapshot.putInt(X_KEY, position.getX());
        snapshot.putInt(Y_KEY, position.getY());
        snapshot.putInt(Z_KEY, position.getZ());
        snapshot.put(STATE_KEY, NbtUtils.writeBlockState(level.getBlockState(position)));

        snapshots.add(snapshot);
        eventState.data().put(SNAPSHOTS_KEY, snapshots);

        return true;
    }

    /**
     * Captures a cuboid region, refusing regions larger than maximumBlocks.
     *
     * @return number of newly captured positions.
     */
    public static int snapshotArea(
            ServerLevel level,
            EventState eventState,
            BlockPos first,
            BlockPos second,
            int maximumBlocks
    ) {
        if (level == null || eventState == null || first == null || second == null) {
            return 0;
        }

        if (!EventConfig.WORLD_DAMAGE_REVERSIBLE.get()) {
            return 0;
        }

        if (maximumBlocks <= 0) {
            throw new IllegalArgumentException("maximumBlocks must be positive");
        }

        int minX = Math.min(first.getX(), second.getX());
        int minY = Math.min(first.getY(), second.getY());
        int minZ = Math.min(first.getZ(), second.getZ());

        int maxX = Math.max(first.getX(), second.getX());
        int maxY = Math.max(first.getY(), second.getY());
        int maxZ = Math.max(first.getZ(), second.getZ());

        long volume = (long) (maxX - minX + 1)
                * (maxY - minY + 1)
                * (maxZ - minZ + 1);

        if (volume > maximumBlocks) {
            throw new IllegalArgumentException(
                    "Rollback area contains " + volume
                            + " blocks; limit is " + maximumBlocks
            );
        }

        int captured = 0;

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (snapshot(level, eventState, new BlockPos(x, y, z))) {
                        captured++;
                    }
                }
            }
        }

        return captured;
    }

    /**
     * Restores all snapshots belonging to the specified dimension.
     * The snapshot list remains intact so a caller can retry failed restores.
     */
    public static int restore(
            ServerLevel level,
            EventState eventState
    ) {
        if (level == null || eventState == null) {
            return 0;
        }

        ListTag snapshots = getSnapshots(eventState);

        if (!EventConfig.WORLD_DAMAGE_REVERSIBLE.get()) {
            return 0;
        }

        String dimensionId = level.dimension().location().toString();
        HolderLookup<Block> blockLookup =
                level.registryAccess().lookupOrThrow(Registries.BLOCK);

        int restored = 0;

        for (int i = snapshots.size() - 1; i >= 0; i--) {
            CompoundTag snapshot = snapshots.getCompound(i);

            if (!snapshot.getString(DIMENSION_KEY).equals(dimensionId)) {
                continue;
            }

            BlockPos position = new BlockPos(
                    snapshot.getInt(X_KEY),
                    snapshot.getInt(Y_KEY),
                    snapshot.getInt(Z_KEY)
            );

            if (level.isOutsideBuildHeight(position)) {
                continue;
            }

            try {
                level.getChunkAt(position);
                BlockState originalState = NbtUtils.readBlockState(
                        blockLookup,
                        snapshot.getCompound(STATE_KEY)
                );

                if (level.setBlock(position, originalState, Block.UPDATE_ALL)) {
                    restored++;
                }
            } catch (RuntimeException exception) {
                // Preserve invalid snapshots so they can be inspected or retried.
            }
        }

        return restored;
    }

    /**
     * Restores snapshots in dimensions currently available on the server.
     * Unavailable dimensions remain stored for a later retry.
     */
    public static int restoreAll(
            MinecraftServer server,
            EventState eventState
    ) {
        if (server == null || eventState == null) {
            return 0;
        }

        ListTag snapshots = getSnapshots(eventState);

        if (!EventConfig.WORLD_DAMAGE_REVERSIBLE.get()) {
            eventState.data().remove(SNAPSHOTS_KEY);
            return 0;
        }

        int restored = 0;

        for (int i = snapshots.size() - 1; i >= 0; i--) {
            CompoundTag snapshot = snapshots.getCompound(i);

            try {
                ResourceLocation location = ResourceLocation.parse(
                        snapshot.getString(DIMENSION_KEY)
                );

                ResourceKey<Level> dimensionKey =
                        ResourceKey.create(Registries.DIMENSION, location);

                ServerLevel level = server.getLevel(dimensionKey);

                if (level == null) {
                    continue;
                }

                BlockPos position = new BlockPos(
                        snapshot.getInt(X_KEY),
                        snapshot.getInt(Y_KEY),
                        snapshot.getInt(Z_KEY)
                );

                if (level.isOutsideBuildHeight(position)) {
                    continue;
                }

                level.getChunkAt(position);

                HolderLookup<Block> blockLookup =
                        level.registryAccess().lookupOrThrow(Registries.BLOCK);

                BlockState originalState = NbtUtils.readBlockState(
                        blockLookup,
                        snapshot.getCompound(STATE_KEY)
                );

                boolean alreadyRestored = level.getBlockState(position).equals(originalState);
                boolean changed = alreadyRestored
                        || level.setBlock(position, originalState, Block.UPDATE_ALL);

                if (changed) {
                    snapshots.remove(i);
                    restored++;
                }
            } catch (RuntimeException exception) {
                // Keep snapshots that cannot currently be decoded or restored.
            }
        }

        if (snapshots.isEmpty()) {
            eventState.data().remove(SNAPSHOTS_KEY);
        } else {
            eventState.data().put(SNAPSHOTS_KEY, snapshots);
        }

        return restored;
    }

    public static void discard(EventState eventState) {
        if (eventState != null) {
            eventState.data().remove(SNAPSHOTS_KEY);
        }
    }

    public static int snapshotCount(EventState eventState) {
        return eventState == null ? 0 : getSnapshots(eventState).size();
    }

    /**
     * Returns a copy of the snapshot list. EventState.save() also persists
     * the same list because it is stored in EventState.data().
     */
    public static ListTag save(EventState eventState) {
        return eventState == null
                ? new ListTag()
                : getSnapshots(eventState).copy();
    }

    public static void load(
            EventState eventState,
            ListTag savedSnapshots
    ) {
        if (eventState == null) {
            return;
        }

        if (savedSnapshots == null) {
            eventState.data().remove(SNAPSHOTS_KEY);
        } else {
            eventState.data().put(SNAPSHOTS_KEY, savedSnapshots.copy());
        }
    }

    private static ListTag getSnapshots(EventState eventState) {
        Tag existing = eventState.data().get(SNAPSHOTS_KEY);

        if (existing instanceof ListTag listTag) {
            return listTag;
        }

        ListTag snapshots = new ListTag();
        eventState.data().put(SNAPSHOTS_KEY, snapshots);
        return snapshots;
    }
}
