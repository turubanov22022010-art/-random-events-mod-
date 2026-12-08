package dev.randomevents.events;

import dev.randomevents.core.EventState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class EventSupport {
    private EventSupport() {}

    public static void captureEffect(ServerPlayer player, EventState state, Holder<MobEffect> effect, String key) {
        MobEffectInstance current = player.getEffect(effect);
        state.data().putBoolean(key + "Present", current != null);
        if (current == null) return;
        state.data().putInt(key + "Duration", current.getDuration());
        state.data().putInt(key + "Amplifier", current.getAmplifier());
        state.data().putBoolean(key + "Ambient", current.isAmbient());
        state.data().putBoolean(key + "Visible", current.isVisible());
        state.data().putBoolean(key + "ShowIcon", current.showIcon());
    }

    public static void restoreEffect(ServerPlayer player, EventState state, Holder<MobEffect> effect, String key) {
        player.removeEffect(effect);
        if (!state.data().getBoolean(key + "Present")) return;
        int remaining = state.data().getInt(key + "Duration") - state.elapsedTicks();
        if (remaining <= 0) return;
        player.addEffect(new MobEffectInstance(effect, remaining, state.data().getInt(key + "Amplifier"),
                state.data().getBoolean(key + "Ambient"), state.data().getBoolean(key + "Visible"),
                state.data().getBoolean(key + "ShowIcon")));
    }

    public static BlockPos safeSurface(ServerLevel level, double x, double z) {
        int blockX = (int) Math.floor(x);
        int blockZ = (int) Math.floor(z);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockX, blockZ);
        return new BlockPos(blockX, y, blockZ);
    }

    public static <T extends Mob> T spawnMob(ServerPlayer player, EventState state,
                                      EntityType<T> type, double x, double z) {
        ServerLevel level = player.serverLevel();
        T mob = type.create(level);
        if (mob == null) return null;
        BlockPos pos = safeSurface(level, x, z);
        mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.random.nextFloat() * 360.0F, 0.0F);
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
        track(state, mob, "mob");
        return mob;
    }

    /** Spawns one of several different mob types selected at runtime. */
    public static Mob spawnMobAny(ServerPlayer player, EventState state,
                                  EntityType<? extends Mob> type, double x, double z) {
        ServerLevel level = player.serverLevel();
        Mob mob = type.create(level);
        if (mob == null) return null;
        BlockPos pos = safeSurface(level, x, z);
        mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.random.nextFloat() * 360.0F, 0.0F);
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
        track(state, mob, "mob");
        return mob;
    }

    static ItemEntity spawnItem(ServerPlayer player, EventState state, ItemStack stack,
                                double x, double y, double z) {
        ItemEntity item = new ItemEntity(player.serverLevel(), x, y, z, stack);
        item.setPickUpDelay(0);
        player.serverLevel().addFreshEntity(item);
        track(state, item, "item");
        return item;
    }

    public static void track(EventState state, Entity entity, String group) {
        int index = state.data().getInt(group + "Count");
        state.data().putUUID(group + "_" + index, entity.getUUID());
        state.data().putInt(group + "Count", index + 1);
    }

    public static Entity tracked(ServerPlayer player, EventState state, String group, int index) {
        String key = group + "_" + index;
        if (!state.data().hasUUID(key)) return null;
        UUID uuid = state.data().getUUID(key);
        for (ServerLevel level : player.server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity != null) return entity;
        }
        return null;
    }

    public static int aliveTracked(ServerPlayer player, EventState state, String group) {
        int count = state.data().getInt(group + "Count");
        int alive = 0;
        for (int i = 0; i < count; i++) {
            Entity entity = tracked(player, state, group, i);
            if (entity != null && entity.isAlive()) alive++;
        }
        return alive;
    }

    public static void discardTracked(ServerPlayer player, EventState state) {
        for (String group : List.of("mob", "npc", "item", "rift", "boss", "node", "watcher")) {
            int count = state.data().getInt(group + "Count");
            for (int i = 0; i < count; i++) {
                Entity entity = tracked(player, state, group, i);
                if (entity != null) entity.discard();
            }
        }
    }

    public static void particles(ServerLevel level, ParticleOptions particle,
                          double x, double y, double z, int count,
                          double spreadX, double spreadY, double spreadZ, double speed) {
        level.sendParticles(particle, x, y, z, count, spreadX, spreadY, spreadZ, speed);
    }

    public static double distanceSquared(double x1, double y1, double z1,
                                  double x2, double y2, double z2) {
        double dx = x1 - x2;
        double dy = y1 - y2;
        double dz = z1 - z2;
        return dx * dx + dy * dy + dz * dz;
    }

    public static List<ServerLevel> levels(ServerPlayer player) {
        List<ServerLevel> result = new ArrayList<>();
        player.server.getAllLevels().forEach(result::add);
        return result;
    }
}
