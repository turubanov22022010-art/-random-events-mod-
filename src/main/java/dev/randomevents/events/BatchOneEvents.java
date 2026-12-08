package dev.randomevents.events;

import dev.randomevents.core.EventRegistry;
import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class BatchOneEvents {
    private BatchOneEvents() {}

    public static void registerAll() {
        EventRegistry.register(new VillageSiege());
        EventRegistry.register(new CaravanEscort());
        EventRegistry.register(new SilentExpedition());
        EventRegistry.register(new FortressHunt());
        EventRegistry.register(new SunkenExpedition());
        EventRegistry.register(new RealityRift());
        EventRegistry.register(new ShadowDouble());
        EventRegistry.register(new TemporalDebt());
        EventRegistry.register(new Collector());
        EventRegistry.register(new LastSafeZone());
    }

    private abstract static class Challenge implements RandomEvent {
        private final String id;
        private final int durationSeconds;

        Challenge(String id, int durationSeconds) {
            this.id = id;
            this.durationSeconds = durationSeconds;
        }

        @Override public final String id() { return id; }
        @Override public final String translationKey() { return "event.random_events." + id; }
        @Override public final int durationTicks() { return durationSeconds * 20; }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            player.playNotifySound(SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7F, 1.1F);
        }

        @Override
        public void onCleanup(ServerPlayer player, EventState state) {
            EventSupport.discardTracked(player, state);
        }

        protected void announce(ServerPlayer player, String key) {
            player.displayClientMessage(Component.translatable(key), false);
        }
    }

    private static final class VillageSiege extends Challenge {
        VillageSiege() { super("village_siege", 150); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            ServerLevel level = player.serverLevel();
            BlockPos center = player.blockPosition();
            Villager villager = EntityType.VILLAGER.create(level);
            if (villager != null) {
                villager.moveTo(center.getX() + 2.5D, center.getY(), center.getZ() + 2.5D, 0, 0);
                villager.setNoAi(true);
                villager.setInvulnerable(true);
                villager.setCustomName(Component.translatable("event.random_events.village_siege.villager"));
                villager.setCustomNameVisible(true);
                villager.setPersistenceRequired();
                level.addFreshEntity(villager);
                EventSupport.track(state, villager, "npc");
            }
            state.data().putInt("wave", 0);
            spawnWave(player, state);
        }

        private void spawnWave(ServerPlayer player, EventState state) {
            int wave = state.data().getInt("wave") + 1;
            state.data().putInt("wave", wave);
            for (int i = 0; i < 2 + wave; i++) {
                double angle = (Math.PI * 2.0D * i) / (2 + wave);
                double x = player.getX() + Math.cos(angle) * 18.0D;
                double z = player.getZ() + Math.sin(angle) * 18.0D;
                EventSupport.spawnMob(player, state, EntityType.PILLAGER, x, z);
            }
            if (wave >= 2) {
                EventSupport.spawnMob(player, state, EntityType.VINDICATOR,
                        player.getX() + 20, player.getZ() - 8);
            }
            player.displayClientMessage(Component.translatable(
                    "event.random_events.village_siege.wave", wave, 3), false);
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            int wave = state.data().getInt("wave");
            if (wave < 3 && state.elapsedTicks() >= wave * 300
                    && EventSupport.aliveTracked(player, state, "mob") == 0) {
                spawnWave(player, state);
            }
            Villager villager = (Villager) EventSupport.tracked(player, state, "npc", 0);
            if (villager == null || !villager.isAlive()) state.data().putBoolean("failed", true);
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return state.data().getBoolean("failed")
                    || (state.data().getInt("wave") >= 3
                    && EventSupport.aliveTracked(player, state, "mob") == 0);
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            boolean success = !state.data().getBoolean("failed")
                    && state.data().getInt("wave") >= 3
                    && EventSupport.aliveTracked(player, state, "mob") == 0;
            announce(player, success
                    ? "event.random_events.village_siege.success"
                    : "event.random_events.village_siege.failed");
        }
    }

    private static final class CaravanEscort extends Challenge {
        CaravanEscort() { super("caravan_escort", 180); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            Vec3 forward = player.getLookAngle().normalize();
            double targetX = player.getX() + forward.x * 64.0D;
            double targetZ = player.getZ() + forward.z * 64.0D;
            state.data().putDouble("targetX", targetX);
            state.data().putDouble("targetZ", targetZ);

            WanderingTrader trader = EventSupport.spawnMob(player, state,
                    EntityType.WANDERING_TRADER, player.getX() - 3, player.getZ() - 3);
            if (trader != null) {
                EventSupport.track(state, trader, "npc");
                trader.setCustomName(Component.translatable("event.random_events.caravan_escort.trader"));
                trader.setCustomNameVisible(true);
                trader.getNavigation().moveTo(targetX, player.getY(), targetZ, 0.85D);
            }
            for (int i = 0; i < 2; i++) {
                Llama llama = EventSupport.spawnMob(player, state, EntityType.TRADER_LLAMA,
                        player.getX() - 5 - i * 2, player.getZ() - 4);
                if (llama != null) {
                    EventSupport.track(state, llama, "npc");
                    llama.setCustomName(Component.translatable("event.random_events.caravan_escort.llama"));
                }
            }
            if (trader != null) {
                for (int i = 0; i < 2; i++) {
                    Pillager raider = EventSupport.spawnMob(player, state, EntityType.PILLAGER,
                            player.getX() + forward.x * (18.0D + i * 12.0D) + forward.z * 5.0D,
                            player.getZ() + forward.z * (18.0D + i * 12.0D) - forward.x * 5.0D);
                    if (raider != null) raider.setTarget(trader);
                }
            }
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            Entity entity = EventSupport.tracked(player, state, "npc", 0);
            if (entity instanceof WanderingTrader trader && trader.isAlive()
                    && (state.elapsedTicks() % 40 == 0)) {
                trader.getNavigation().moveTo(state.data().getDouble("targetX"),
                        trader.getY(), state.data().getDouble("targetZ"), 0.9D);
            }
            if (entity == null || !entity.isAlive()) {
                state.data().putBoolean("failed", true);
            } else if (entity.distanceToSqr(state.data().getDouble("targetX"), entity.getY(),
                    state.data().getDouble("targetZ")) < 100.0D) {
                state.data().putBoolean("success", true);
            }
            if (entity instanceof WanderingTrader trader && trader.isAlive()) {
                for (int i = 1; i <= 2; i++) {
                    Entity companion = EventSupport.tracked(player, state, "npc", i);
                    if (companion instanceof Llama llama && llama.isAlive() && state.elapsedTicks() % 30 == 0) {
                        llama.getNavigation().moveTo(trader, 1.0D);
                    }
                }
            }
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return state.data().getBoolean("failed") || state.data().getBoolean("success");
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            announce(player, state.data().getBoolean("success")
                    ? "event.random_events.caravan_escort.success"
                    : "event.random_events.caravan_escort.failed");
        }
    }

    private static final class SilentExpedition extends Challenge {
        SilentExpedition() { super("silent_expedition", 120); }

        @Override
        public boolean canRun(ServerPlayer player) {
            return super.canRun(player) && player.serverLevel().getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL;
        }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            Vec3 direction = player.getLookAngle().normalize();
            state.data().putDouble("targetX", player.getX() + direction.x * 42.0D);
            state.data().putDouble("targetZ", player.getZ() + direction.z * 42.0D);
            Warden warden = EventSupport.spawnMob(player, state, EntityType.WARDEN,
                    player.getX() - direction.x * 22.0D, player.getZ() - direction.z * 22.0D);
            if (warden != null) warden.setCustomName(Component.translatable("event.random_events.silent_expedition.warden"));
            EventSupport.captureEffect(player, state, MobEffects.DARKNESS, "silent_darkness");
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0, true, false));
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            if (!player.isCrouching() || player.isSprinting()) {
                if (state.elapsedTicks() % 20 == 0) {
                    state.data().putInt("noise", state.data().getInt("noise") + 1);
                    player.displayClientMessage(Component.translatable(
                            "event.random_events.silent_expedition.noise",
                            Math.min(3, state.data().getInt("noise")), 3), true);
                }
            }
            if (state.data().getInt("noise") >= 3) state.data().putBoolean("failed", true);
            EventSupport.particles(player.serverLevel(), ParticleTypes.SCULK_SOUL,
                    state.data().getDouble("targetX"), player.getY() + 0.4D,
                    state.data().getDouble("targetZ"), 2, 0.3D, 0.3D, 0.3D, 0.01D);
            if (player.distanceToSqr(state.data().getDouble("targetX"), player.getY(),
                    state.data().getDouble("targetZ")) < 16.0D && player.isCrouching()) {
                state.data().putBoolean("success", true);
            }
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return state.data().getBoolean("failed") || state.data().getBoolean("success");
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            announce(player, state.data().getBoolean("success")
                    ? "event.random_events.silent_expedition.success"
                    : "event.random_events.silent_expedition.failed");
        }

        @Override
        public void onCleanup(ServerPlayer player, EventState state) {
            super.onCleanup(player, state);
            EventSupport.restoreEffect(player, state, MobEffects.DARKNESS, "silent_darkness");
        }
    }

    private static final class FortressHunt extends Challenge {
        FortressHunt() { super("fortress_hunt", 100); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            if (player.serverLevel().dimension() != Level.NETHER) {
                state.data().putBoolean("failed", true);
                return;
            }
            for (int i = 0; i < 3; i++) {
                double angle = i * (Math.PI * 2.0D / 3.0D);
                EventSupport.spawnMob(player, state, EntityType.WITHER_SKELETON,
                        player.getX() + Math.cos(angle) * 14, player.getZ() + Math.sin(angle) * 14);
            }
            for (int i = 0; i < 2; i++) {
                EventSupport.spawnMob(player, state, EntityType.BLAZE,
                        player.getX() + (i == 0 ? 12 : -12), player.getZ() + 8);
            }
        }

        @Override
        public boolean canRun(ServerPlayer player) {
            return super.canRun(player) && player.serverLevel().dimension() == Level.NETHER;
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return EventSupport.aliveTracked(player, state, "mob") == 0;
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            announce(player, EventSupport.aliveTracked(player, state, "mob") == 0
                    ? "event.random_events.fortress_hunt.complete"
                    : "event.random_events.fortress_hunt.failed");
        }
    }

    private static final class SunkenExpedition extends Challenge {
        SunkenExpedition() { super("sunken_expedition", 120); }

        @Override
        public boolean canRun(ServerPlayer player) {
            return super.canRun(player) && player.isInWater();
        }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            state.data().putInt("shardsBefore",
                    player.getInventory().countItem(Items.PRISMARINE_SHARD));
            EventSupport.captureEffect(player, state, MobEffects.WATER_BREATHING, "sunken_breathing");
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, durationTicks(), 0, true, false));
            for (int i = 0; i < 3; i++) {
                double angle = i * (Math.PI * 2.0D / 3.0D);
                EventSupport.spawnItem(player, state, new ItemStack(Items.PRISMARINE_SHARD),
                        player.getX() + Math.cos(angle) * 7.0D,
                        player.getY() - 2.0D,
                        player.getZ() + Math.sin(angle) * 7.0D);
            }
            player.displayClientMessage(Component.translatable(
                    "event.random_events.sunken_expedition.objective"), false);
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return player.getInventory().countItem(Items.PRISMARINE_SHARD)
                    >= state.data().getInt("shardsBefore") + 3;
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            announce(player, shouldFinish(player, state)
                    ? "event.random_events.sunken_expedition.success"
                    : "event.random_events.sunken_expedition.failed");
        }

        @Override
        public void onCleanup(ServerPlayer player, EventState state) {
            super.onCleanup(player, state);
            EventSupport.restoreEffect(player, state, MobEffects.WATER_BREATHING, "sunken_breathing");
        }
    }

    private static final class RealityRift extends Challenge {
        RealityRift() { super("reality_rift", 150); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            EventSupport.captureEffect(player, state, MobEffects.MOVEMENT_SLOWDOWN, "rift_slowdown");
            for (int i = 0; i < 3; i++) {
                double angle = i * (Math.PI * 2.0D / 3.0D);
                double x = player.getX() + Math.cos(angle) * 13.0D;
                double z = player.getZ() + Math.sin(angle) * 13.0D;
                state.data().putDouble("riftX_" + i, x);
                state.data().putDouble("riftY_" + i, player.getY() + 1.0D);
                state.data().putDouble("riftZ_" + i, z);
                AreaEffectCloud rift = EntityType.AREA_EFFECT_CLOUD.create(player.serverLevel());
                if (rift != null) {
                    rift.setPos(x, player.getY() + 1.0D, z);
                    rift.setRadius(3.0F);
                    rift.setDuration(durationTicks());
                    rift.setWaitTime(0);
                    rift.setParticle(ParticleTypes.REVERSE_PORTAL);
                    rift.setRadiusPerTick(-0.002F);
                    player.serverLevel().addFreshEntity(rift);
                    EventSupport.track(state, rift, "rift");
                }
            }
            state.data().putInt("closed", 0);
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            int closed = 0;
            for (int i = 0; i < 3; i++) {
                if (state.data().getBoolean("closed_" + i)) {
                    closed++;
                    continue;
                }
                double x = state.data().getDouble("riftX_" + i);
                double y = state.data().getDouble("riftY_" + i);
                double z = state.data().getDouble("riftZ_" + i);
                EventSupport.particles(player.serverLevel(), ParticleTypes.REVERSE_PORTAL,
                        x, y, z, 5, 0.5D, 0.7D, 0.5D, 0.02D);
                if (player.distanceToSqr(x, y, z) <= 12.25D) {
                    int progress = state.data().getInt("progress_" + i) + 1;
                    state.data().putInt("progress_" + i, progress);
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 0, true, false));
                    if (progress >= 50) {
                        state.data().putBoolean("closed_" + i, true);
                        player.playNotifySound(SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.8F, 1.2F);
                    }
                } else {
                    state.data().putInt("progress_" + i, 0);
                }
            }
            state.data().putInt("closed", closed);
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return state.data().getBoolean("closed_0") && state.data().getBoolean("closed_1")
                    && state.data().getBoolean("closed_2");
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            announce(player, shouldFinish(player, state)
                    ? "event.random_events.reality_rift.success"
                    : "event.random_events.reality_rift.failed");
        }

        @Override
        public void onCleanup(ServerPlayer player, EventState state) {
            super.onCleanup(player, state);
            EventSupport.restoreEffect(player, state, MobEffects.MOVEMENT_SLOWDOWN, "rift_slowdown");
        }
    }

    private static final class ShadowDouble extends Challenge {
        ShadowDouble() { super("shadow_double", 120); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            Vec3 look = player.getLookAngle().normalize();
            double x = player.getX() + look.x * 9.0D;
            double z = player.getZ() + look.z * 9.0D;
            var shadow = EventSupport.spawnMob(player, state, EntityType.ZOMBIE, x, z);
            if (shadow != null) {
                shadow.setCustomName(Component.translatable("event.random_events.shadow_double.name"));
                shadow.setCustomNameVisible(true);
                shadow.setCanPickUpLoot(false);
                shadow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0D);
                shadow.setHealth(40.0F);
                shadow.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.32D);
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    ItemStack stack = player.getItemBySlot(slot);
                    if (!stack.isEmpty()) shadow.setItemSlot(slot, stack.copy());
                }
                shadow.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, durationTicks(), 0));
            }
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return EventSupport.aliveTracked(player, state, "mob") == 0;
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            announce(player, EventSupport.aliveTracked(player, state, "mob") == 0
                    ? "event.random_events.shadow_double.complete"
                    : "event.random_events.shadow_double.failed");
        }
    }

    private static final class TemporalDebt extends Challenge {
        TemporalDebt() { super("temporal_debt", 130); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            state.data().putInt("echoCount", 0);
            player.displayClientMessage(Component.translatable(
                    "event.random_events.temporal_debt.warning"), false);
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            if (state.elapsedTicks() % 30 == 0 && state.data().getInt("echoCount") < 8) {
                int index = state.data().getInt("echoCount");
                state.data().putDouble("echoX_" + index, player.getX());
                state.data().putDouble("echoY_" + index, player.getY());
                state.data().putDouble("echoZ_" + index, player.getZ());
                state.data().putInt("echoTick_" + index, state.elapsedTicks());
                state.data().putInt("echoCount", index + 1);
            }
            int count = state.data().getInt("echoCount");
            for (int i = 0; i < count; i++) {
                if (state.data().getBoolean("echoUsed_" + i)
                        || state.elapsedTicks() < state.data().getInt("echoTick_" + i) + 70) continue;
                double x = state.data().getDouble("echoX_" + i);
                double y = state.data().getDouble("echoY_" + i);
                double z = state.data().getDouble("echoZ_" + i);
                EventSupport.particles(player.serverLevel(), ParticleTypes.REVERSE_PORTAL,
                        x, y + 0.2D, z, 3, 0.2D, 0.2D, 0.2D, 0.01D);
                if (player.distanceToSqr(x, y, z) <= 3.0D) {
                    player.hurt(player.damageSources().magic(), 3.0F);
                    state.data().putBoolean("echoUsed_" + i, true);
                    player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7F, 0.6F);
                }
            }
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            announce(player, player.isAlive() && state.elapsedTicks() >= durationTicks()
                    ? "event.random_events.temporal_debt.complete"
                    : "event.random_events.temporal_debt.failed");
        }
    }

    private static final class Collector extends Challenge {
        Collector() { super("the_collector", 120); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            EnderMan collector = EventSupport.spawnMob(player, state, EntityType.ENDERMAN,
                    player.getX() + 12.0D, player.getZ() + 12.0D);
            if (collector != null) {
                collector.setCustomName(Component.translatable("event.random_events.the_collector.name"));
                collector.setCustomNameVisible(true);
                collector.setCarriedBlock(net.minecraft.world.level.block.Blocks.DIAMOND_BLOCK.defaultBlockState());
                collector.getAttribute(Attributes.MAX_HEALTH).setBaseValue(50.0D);
                collector.setHealth(50.0F);
            }
            player.displayClientMessage(Component.translatable(
                    "event.random_events.the_collector.objective"), false);
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            Entity collector = EventSupport.tracked(player, state, "mob", 0);
            if (collector != null && !collector.isAlive()) state.data().putBoolean("defeated", true);
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return state.data().getBoolean("defeated");
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            if (state.data().getBoolean("defeated")) {
                if (!player.getInventory().add(new ItemStack(Items.DIAMOND))) {
                    player.drop(new ItemStack(Items.DIAMOND), false);
                }
                announce(player, "event.random_events.the_collector.complete");
            } else {
                announce(player, "event.random_events.the_collector.failed");
            }
        }
    }

    private static final class LastSafeZone extends Challenge {
        LastSafeZone() { super("last_safe_zone", 90); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            EventSupport.captureEffect(player, state, MobEffects.MOVEMENT_SLOWDOWN, "zone_slowdown");
            state.data().putDouble("centerX", player.getX());
            state.data().putDouble("centerZ", player.getZ());
            state.data().putDouble("startRadius", 22.0D);
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            double progress = Math.min(1.0D, (double) state.elapsedTicks() / durationTicks());
            double radius = 22.0D - 18.0D * progress;
            double x = state.data().getDouble("centerX");
            double z = state.data().getDouble("centerZ");
            double dx = player.getX() - x;
            double dz = player.getZ() - z;
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance > radius && state.elapsedTicks() % 20 == 0) {
                player.hurt(player.damageSources().magic(), 2.0F);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, true, false));
            }
            if (state.elapsedTicks() % 5 == 0) {
                for (int i = 0; i < 48; i++) {
                    double angle = (Math.PI * 2.0D * i) / 48.0D;
                    EventSupport.particles(player.serverLevel(), ParticleTypes.END_ROD,
                            x + Math.cos(angle) * radius, player.getY() + 0.2D,
                            z + Math.sin(angle) * radius, 1, 0.02D, 0.02D, 0.02D, 0.0D);
                }
            }
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            announce(player, player.isAlive() && state.elapsedTicks() >= durationTicks()
                    ? "event.random_events.last_safe_zone.survived"
                    : "event.random_events.last_safe_zone.failed");
        }

        @Override
        public void onCleanup(ServerPlayer player, EventState state) {
            super.onCleanup(player, state);
            EventSupport.restoreEffect(player, state, MobEffects.MOVEMENT_SLOWDOWN, "zone_slowdown");
        }
    }
}
