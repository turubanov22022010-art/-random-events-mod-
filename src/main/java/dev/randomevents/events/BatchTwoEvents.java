package dev.randomevents.events;

import dev.randomevents.core.EventRegistry;
import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEvent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Second content batch. Each challenge owns its temporary entities and state,
 * has an explicit success/failure condition, and removes all spawned entities.
 */
public final class BatchTwoEvents {
    private BatchTwoEvents() {}

    public static void registerAll() {
        EventRegistry.register(new PhantomPursuit());
        EventRegistry.register(new NetherRelay());
        EventRegistry.register(new GolemDefense());
        EventRegistry.register(new IllusionerContract());
        EventRegistry.register(new BastionExtraction());
        EventRegistry.register(new SignalSequence());
        EventRegistry.register(new SoundHunter());
        EventRegistry.register(new CorruptionBloom());
        EventRegistry.register(new ObserverProtocol());
        EventRegistry.register(new CollapsingWorld());
    }

    private abstract static class Challenge implements RandomEvent {
        private final String id;
        private final int seconds;

        Challenge(String id, int seconds) {
            this.id = id;
            this.seconds = seconds;
        }

        @Override public final String id() { return id; }
        @Override public final String translationKey() { return "event.random_events." + id; }
        @Override public final int durationTicks() { return seconds * 20; }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            player.playNotifySound(SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.75F, 1.0F);
        }

        @Override
        public void onCleanup(ServerPlayer player, EventState state) {
            EventSupport.discardTracked(player, state);
        }

        protected void announce(ServerPlayer player, String key) {
            player.displayClientMessage(Component.translatable(key), false);
        }

        protected void reward(ServerPlayer player, ItemStack stack) {
            if (!player.getInventory().add(stack)) player.drop(stack, false);
        }
    }

    /** Two escalating waves of phantoms; the second wave only begins after the first is cleared. */
    private static final class PhantomPursuit extends Challenge {
        PhantomPursuit() { super("phantom_pursuit", 115); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            state.data().putInt("wave", 1);
            spawnWave(player, state, 1);
        }

        private void spawnWave(ServerPlayer player, EventState state, int wave) {
            int amount = wave == 1 ? 3 : 4;
            ServerLevel level = player.serverLevel();
            for (int i = 0; i < amount; i++) {
                double angle = Math.PI * 2.0D * i / amount;
                Phantom phantom = EntityType.PHANTOM.create(level);
                if (phantom == null) continue;
                phantom.moveTo(player.getX() + Math.cos(angle) * 13.0D,
                        player.getY() + 12.0D + (i % 2) * 3.0D,
                        player.getZ() + Math.sin(angle) * 13.0D,
                        level.random.nextFloat() * 360.0F, 0.0F);
                phantom.setTarget(player);
                phantom.setPersistenceRequired();
                level.addFreshEntity(phantom);
                EventSupport.track(state, phantom, "mob");
            }
            player.displayClientMessage(Component.translatable(
                    "event.random_events.phantom_pursuit.wave", wave, 2), false);
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            if (state.data().getInt("wave") == 1
                    && EventSupport.aliveTracked(player, state, "mob") == 0) {
                state.data().putInt("wave", 2);
                spawnWave(player, state, 2);
            }
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return state.data().getInt("wave") == 2
                    && EventSupport.aliveTracked(player, state, "mob") == 0;
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            boolean success = shouldFinish(player, state);
            announce(player, success ? "event.random_events.phantom_pursuit.success"
                    : "event.random_events.phantom_pursuit.failed");
            if (success) reward(player, new ItemStack(Items.PHANTOM_MEMBRANE, 2));
        }
    }

    /** A three-leg route with a hostile encounter at every checkpoint. */
    private static final class NetherRelay extends Challenge {
        NetherRelay() { super("nether_relay", 150); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            Vec3 forward = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
            if (forward.lengthSqr() < 0.01D) forward = new Vec3(0, 0, 1);
            forward = forward.normalize();
            state.data().putDouble("dirX", forward.x);
            state.data().putDouble("dirZ", forward.z);
            state.data().putInt("checkpoint", 0);
            setCheckpoint(player, state, 0);
        }

        private void setCheckpoint(ServerPlayer player, EventState state, int index) {
            double distance = 18.0D + index * 15.0D;
            double x = player.getX() + state.data().getDouble("dirX") * distance;
            double z = player.getZ() + state.data().getDouble("dirZ") * distance;
            state.data().putDouble("pointX", x);
            state.data().putDouble("pointY", player.getY());
            state.data().putDouble("pointZ", z);
            ServerLevel level = player.serverLevel();
            EventSupport.particles(level, ParticleTypes.SOUL_FIRE_FLAME,
                    x, player.getY() + 1.0D, z, 28, 1.2D, 1.0D, 1.2D, 0.015D);
            Mob guard = EventSupport.spawnMob(player, state, EntityType.BLAZE, x + 5.0D, z + 4.0D);
            if (guard != null) guard.setTarget(player);
            player.displayClientMessage(Component.translatable(
                    "event.random_events.nether_relay.checkpoint", index + 1, 3), false);
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            double x = state.data().getDouble("pointX");
            double y = state.data().getDouble("pointY");
            double z = state.data().getDouble("pointZ");
            EventSupport.particles(player.serverLevel(), ParticleTypes.SOUL_FIRE_FLAME,
                    x, y + 1.0D, z, 3, 0.55D, 0.8D, 0.55D, 0.005D);
            if (EventSupport.distanceSquared(player.getX(), player.getY(), player.getZ(),
                    x, y, z) <= 16.0D) {
                int next = state.data().getInt("checkpoint") + 1;
                state.data().putInt("checkpoint", next);
                if (next < 3) setCheckpoint(player, state, next);
            }
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return state.data().getInt("checkpoint") >= 3;
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            boolean success = shouldFinish(player, state);
            announce(player, success ? "event.random_events.nether_relay.success"
                    : "event.random_events.nether_relay.failed");
            if (success) reward(player, new ItemStack(Items.GOLD_INGOT, 4));
        }
    }

    /** Protect a summoned golem through three increasingly dangerous raider waves. */
    private static final class GolemDefense extends Challenge {
        GolemDefense() { super("golem_defense", 155); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            Mob golem = EntityType.IRON_GOLEM.create(player.serverLevel());
            if (golem != null) {
                var spawn = EventSupport.safeSurface(player.serverLevel(),
                        player.getX() + 3.0D, player.getZ() + 3.0D);
                golem.moveTo(spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D, 0.0F, 0.0F);
                golem.setPersistenceRequired();
                golem.setCustomName(Component.translatable("event.random_events.golem_defense.golem"));
                golem.setCustomNameVisible(true);
                player.serverLevel().addFreshEntity(golem);
                EventSupport.track(state, golem, "npc");
            }
            state.data().putInt("wave", 1);
            spawnWave(player, state, 1);
        }

        private void spawnWave(ServerPlayer player, EventState state, int wave) {
            Mob golem = (Mob) EventSupport.tracked(player, state, "npc", 0);
            int count = 2 + wave;
            for (int i = 0; i < count; i++) {
                double angle = Math.PI * 2.0D * i / count;
                Mob raider = EventSupport.spawnMob(player, state, EntityType.PILLAGER,
                        player.getX() + Math.cos(angle) * (15.0D + wave * 2.0D),
                        player.getZ() + Math.sin(angle) * (15.0D + wave * 2.0D));
                if (raider != null && golem != null) raider.setTarget(golem);
            }
            if (wave >= 2) {
                Mob brute = EventSupport.spawnMob(player, state, EntityType.VINDICATOR,
                        player.getX() - 17.0D, player.getZ() + 12.0D);
                if (brute != null && golem != null) brute.setTarget(golem);
            }
            player.displayClientMessage(Component.translatable(
                    "event.random_events.golem_defense.wave", wave, 3), false);
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            Entity golem = EventSupport.tracked(player, state, "npc", 0);
            if (golem == null || !golem.isAlive()) {
                state.data().putBoolean("failed", true);
                return;
            }
            int wave = state.data().getInt("wave");
            if (wave < 3 && EventSupport.aliveTracked(player, state, "mob") == 0) {
                state.data().putInt("wave", wave + 1);
                spawnWave(player, state, wave + 1);
            }
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return state.data().getBoolean("failed")
                    || (state.data().getInt("wave") == 3
                    && EventSupport.aliveTracked(player, state, "mob") == 0);
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            boolean success = !state.data().getBoolean("failed")
                    && shouldFinish(player, state);
            announce(player, success ? "event.random_events.golem_defense.success"
                    : "event.random_events.golem_defense.failed");
            if (success) reward(player, new ItemStack(Items.IRON_INGOT, 6));
        }
    }

    /** A spellcasting boss with bodyguards; victory is tied to the named target, not add cleanup. */
    private static final class IllusionerContract extends Challenge {
        IllusionerContract() { super("illusioner_contract", 130); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            Mob boss = EventSupport.spawnMob(player, state, EntityType.ILLUSIONER,
                    player.getX() + 18.0D, player.getZ() - 8.0D);
            if (boss != null) {
                boss.setTarget(player);
                boss.setCustomName(Component.translatable("event.random_events.illusioner_contract.boss"));
                boss.setCustomNameVisible(true);
                EventSupport.track(state, boss, "boss");
            } else {
                state.data().putBoolean("spawnFailed", true);
            }
            for (int i = 0; i < 2; i++) {
                Mob guard = EventSupport.spawnMob(player, state, EntityType.PILLAGER,
                        player.getX() - 15.0D, player.getZ() + 7.0D + i * 4.0D);
                if (guard != null) guard.setTarget(player);
            }
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            Entity boss = EventSupport.tracked(player, state, "boss", 0);
            if (!state.data().getBoolean("spawnFailed") && (boss == null || !boss.isAlive())) {
                state.data().putBoolean("defeated", true);
            }
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return state.data().getBoolean("defeated");
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            boolean success = state.data().getBoolean("defeated")
                    && !state.data().getBoolean("spawnFailed");
            announce(player, success ? "event.random_events.illusioner_contract.success"
                    : "event.random_events.illusioner_contract.failed");
            if (success) reward(player, new ItemStack(Items.EMERALD, 5));
        }
    }

    /** A vanilla-style recovery run through a dangerous bastion perimeter. */
    private static final class BastionExtraction extends Challenge {
        BastionExtraction() { super("bastion_extraction", 145); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            state.data().putInt("cores", 0);
            state.data().putInt("goldBaseline", player.getInventory().countItem(Items.GOLD_BLOCK));
            for (int i = 0; i < 3; i++) {
                double angle = Math.PI * 2.0D * i / 3.0D;
                Mob guard = EventSupport.spawnMob(player, state, EntityType.PIGLIN_BRUTE,
                        player.getX() + Math.cos(angle) * 17.0D,
                        player.getZ() + Math.sin(angle) * 17.0D);
                if (guard != null) guard.setTarget(player);
                EventSupport.spawnItem(player, state, new ItemStack(Items.GOLD_BLOCK),
                        player.getX() + Math.cos(angle) * 12.0D,
                        player.getY() + 1.0D,
                        player.getZ() + Math.sin(angle) * 12.0D);
            }
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return state.data().getInt("cores") >= 3;
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            int count = player.getInventory().countItem(Items.GOLD_BLOCK);
            int baseline = state.data().getInt("goldBaseline");
            state.data().putInt("cores", Math.max(state.data().getInt("cores"), count - baseline));
            player.displayClientMessage(Component.translatable(
                    "event.random_events.bastion_extraction.progress",
                    Math.min(3, state.data().getInt("cores")), 3), true);
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            boolean success = shouldFinish(player, state);
            announce(player, success ? "event.random_events.bastion_extraction.success"
                    : "event.random_events.bastion_extraction.failed");
            if (success) reward(player, new ItemStack(Items.ANCIENT_DEBRIS));
        }
    }

    /** A four-node spatial memory route. Nodes activate only in the displayed sequence. */
    private static final class SignalSequence extends Challenge {
        SignalSequence() { super("signal_sequence", 115); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            state.data().putInt("step", 0);
            for (int i = 0; i < 4; i++) {
                double angle = (Math.PI * 2.0D * i / 4.0D) + player.getYRot() * Math.PI / 180.0D;
                double radius = 10.0D + player.serverLevel().random.nextDouble() * 5.0D;
                state.data().putDouble("x" + i, player.getX() + Math.cos(angle) * radius);
                state.data().putDouble("z" + i, player.getZ() + Math.sin(angle) * radius);
            }
            announce(player, "event.random_events.signal_sequence.begin");
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            int step = state.data().getInt("step");
            if (step >= 4) return;
            double x = state.data().getDouble("x" + step);
            double z = state.data().getDouble("z" + step);
            EventSupport.particles(player.serverLevel(), ParticleTypes.END_ROD,
                    x, player.getY() + 1.0D, z, 6, 0.45D, 0.8D, 0.45D, 0.01D);
            if (EventSupport.distanceSquared(player.getX(), player.getY(), player.getZ(),
                    x, player.getY(), z) <= 9.0D) {
                state.data().putInt("step", step + 1);
                player.playNotifySound(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.8F, 1.0F + step * 0.15F);
                player.displayClientMessage(Component.translatable(
                        "event.random_events.signal_sequence.progress", step + 1, 4), true);
            }
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return state.data().getInt("step") >= 4;
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            boolean success = shouldFinish(player, state);
            announce(player, success ? "event.random_events.signal_sequence.success"
                    : "event.random_events.signal_sequence.failed");
            if (success) reward(player, new ItemStack(Items.AMETHYST_SHARD, 8));
        }
    }

    /** Stay deliberate: sprinting and jumping build noise while the Warden closes in. */
    private static final class SoundHunter extends Challenge {
        SoundHunter() { super("sound_hunter", 90); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            state.data().putDouble("lastX", player.getX());
            state.data().putDouble("lastZ", player.getZ());
            state.data().putInt("noise", 0);
            Warden warden = EntityType.WARDEN.create(player.serverLevel());
            if (warden != null) {
                warden.moveTo(player.getX() + 17.0D, player.getY(), player.getZ() + 17.0D,
                        player.serverLevel().random.nextFloat() * 360.0F, 0.0F);
                warden.setPersistenceRequired();
                warden.setCustomName(Component.translatable("event.random_events.sound_hunter.warden"));
                warden.setCustomNameVisible(true);
                player.serverLevel().addFreshEntity(warden);
                EventSupport.track(state, warden, "mob");
            }
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            double dx = player.getX() - state.data().getDouble("lastX");
            double dz = player.getZ() - state.data().getDouble("lastZ");
            double moved = Math.sqrt(dx * dx + dz * dz);
            int noise = state.data().getInt("noise");
            if (player.isSprinting()) noise += 5;
            else if (moved > 0.08D) noise += 2;
            else noise = Math.max(0, noise - 1);
            if (player.isShiftKeyDown()) noise = Math.max(0, noise - 2);
            if (player.onGround() && player.getDeltaMovement().y > 0.15D) noise += 3;
            state.data().putInt("noise", noise);
            state.data().putDouble("lastX", player.getX());
            state.data().putDouble("lastZ", player.getZ());
            if (state.elapsedTicks() % 10 == 0) {
                player.displayClientMessage(Component.translatable(
                        "event.random_events.sound_hunter.noise", noise, 100), true);
            }
            if (noise >= 100) state.data().putBoolean("failed", true);
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return state.data().getBoolean("failed");
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            boolean success = !state.data().getBoolean("failed")
                    && state.elapsedTicks() >= durationTicks();
            announce(player, success ? "event.random_events.sound_hunter.success"
                    : "event.random_events.sound_hunter.failed");
            if (success) reward(player, new ItemStack(Items.SCULK, 4));
        }
    }

    /** Destroy three corruption nodes, then retrieve the cores they release. */
    private static final class CorruptionBloom extends Challenge {
        CorruptionBloom() { super("corruption_bloom", 135); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            state.data().putInt("shardsBaseline", player.getInventory().countItem(Items.AMETHYST_SHARD));
            for (int i = 0; i < 3; i++) {
                double angle = Math.PI * 2.0D * i / 3.0D;
                double x = player.getX() + Math.cos(angle) * 14.0D;
                double z = player.getZ() + Math.sin(angle) * 14.0D;
                Endermite node = EntityType.ENDERMITE.create(player.serverLevel());
                if (node == null) continue;
                node.moveTo(x, player.getY(), z, 0.0F, 0.0F);
                node.setPersistenceRequired();
                node.setCustomName(Component.translatable("event.random_events.corruption_bloom.node"));
                node.setCustomNameVisible(true);
                player.serverLevel().addFreshEntity(node);
                EventSupport.track(state, node, "node");
                state.data().putDouble("nodeX" + i, x);
                state.data().putDouble("nodeY" + i, player.getY() + 0.5D);
                state.data().putDouble("nodeZ" + i, z);
            }
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            for (int i = 0; i < 3; i++) {
                if (state.data().getBoolean("released" + i)) continue;
                Entity node = EventSupport.tracked(player, state, "node", i);
                if (node == null || !node.isAlive()) {
                    state.data().putBoolean("released" + i, true);
                    EventSupport.spawnItem(player, state, new ItemStack(Items.AMETHYST_SHARD),
                            state.data().getDouble("nodeX" + i),
                            state.data().getDouble("nodeY" + i),
                            state.data().getDouble("nodeZ" + i));
                } else {
                    EventSupport.particles(player.serverLevel(), ParticleTypes.WITCH,
                            node.getX(), node.getY() + 0.6D, node.getZ(), 2, 0.2D, 0.3D, 0.2D, 0.01D);
                }
            }
            int collected = player.getInventory().countItem(Items.AMETHYST_SHARD)
                    - state.data().getInt("shardsBaseline");
            state.data().putInt("collected", Math.max(0, collected));
            player.displayClientMessage(Component.translatable(
                    "event.random_events.corruption_bloom.progress",
                    Math.min(3, state.data().getInt("collected")), 3), true);
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return state.data().getInt("collected") >= 3;
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            boolean success = shouldFinish(player, state);
            announce(player, success ? "event.random_events.corruption_bloom.success"
                    : "event.random_events.corruption_bloom.failed");
            if (success) reward(player, new ItemStack(Items.DIAMOND, 1));
        }
    }

    /** A gaze-and-focus trial: hold the crosshair on three watchers in the required order. */
    private static final class ObserverProtocol extends Challenge {
        ObserverProtocol() { super("observer_protocol", 105); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            state.data().putInt("target", 0);
            state.data().putInt("focus", 0);
            for (int i = 0; i < 3; i++) {
                double angle = Math.PI * 2.0D * i / 3.0D;
                Endermite watcher = EntityType.ENDERMITE.create(player.serverLevel());
                if (watcher == null) continue;
                watcher.moveTo(player.getX() + Math.cos(angle) * 9.0D,
                        player.getY() + 1.0D, player.getZ() + Math.sin(angle) * 9.0D, 0, 0);
                watcher.setNoAi(true);
                watcher.setInvulnerable(true);
                watcher.setPersistenceRequired();
                watcher.setCustomName(Component.translatable("event.random_events.observer_protocol.watcher"));
                watcher.setCustomNameVisible(true);
                player.serverLevel().addFreshEntity(watcher);
                EventSupport.track(state, watcher, "watcher");
            }
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            int targetIndex = state.data().getInt("target");
            if (targetIndex >= 3) return;
            Entity target = EventSupport.tracked(player, state, "watcher", targetIndex);
            if (target == null) {
                state.data().putBoolean("failed", true);
                return;
            }
            Vec3 toTarget = target.getEyePosition().subtract(player.getEyePosition()).normalize();
            boolean focused = player.getLookAngle().normalize().dot(toTarget) >= 0.985D
                    && player.hasLineOfSight(target);
            int focus = focused ? state.data().getInt("focus") + 1 : 0;
            state.data().putInt("focus", focus);
            EventSupport.particles(player.serverLevel(), ParticleTypes.END_ROD,
                    target.getX(), target.getY() + 0.8D, target.getZ(), 2, 0.1D, 0.1D, 0.1D, 0.005D);
            if (focus >= 40) {
                state.data().putInt("target", targetIndex + 1);
                state.data().putInt("focus", 0);
                player.playNotifySound(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.7F, 1.25F);
                player.displayClientMessage(Component.translatable(
                        "event.random_events.observer_protocol.progress", targetIndex + 1, 3), true);
            }
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return state.data().getBoolean("failed") || state.data().getInt("target") >= 3;
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            boolean success = !state.data().getBoolean("failed") && state.data().getInt("target") >= 3;
            announce(player, success ? "event.random_events.observer_protocol.success"
                    : "event.random_events.observer_protocol.failed");
            if (success) reward(player, new ItemStack(Items.ECHO_SHARD, 2));
        }
    }

    /** The safe radius contracts in stages; the player must reposition and survive the final circle. */
    private static final class CollapsingWorld extends Challenge {
        CollapsingWorld() { super("collapsing_world", 120); }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            super.onStart(player, state);
            state.data().putDouble("centerX", player.getX());
            state.data().putDouble("centerZ", player.getZ());
            state.data().putInt("stage", 0);
            state.data().putDouble("radius", 28.0D);
        }

        @Override
        public void onTick(ServerPlayer player, EventState state) {
            int stage = Math.min(4, state.elapsedTicks() / 400);
            double radius = Math.max(5.0D, 28.0D - stage * 5.75D);
            state.data().putInt("stage", stage);
            state.data().putDouble("radius", radius);
            double cx = state.data().getDouble("centerX");
            double cz = state.data().getDouble("centerZ");
            if (state.elapsedTicks() % 10 == 0) {
                for (int i = 0; i < 24; i++) {
                    double angle = Math.PI * 2.0D * i / 24.0D;
                    EventSupport.particles(player.serverLevel(), ParticleTypes.REVERSE_PORTAL,
                            cx + Math.cos(angle) * radius, player.getY() + 0.25D,
                            cz + Math.sin(angle) * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
                player.displayClientMessage(Component.translatable(
                        "event.random_events.collapsing_world.radius", (int) radius), true);
            }
            double distance = Math.sqrt(EventSupport.distanceSquared(
                    player.getX(), 0, player.getZ(), cx, 0, cz));
            if (distance > radius && state.elapsedTicks() % 20 == 0) {
                player.hurt(player.damageSources().magic(), 1.0F);
            }
        }

        @Override
        public boolean shouldFinish(ServerPlayer player, EventState state) {
            return !player.isAlive();
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            boolean success = player.isAlive() && state.elapsedTicks() >= durationTicks();
            announce(player, success ? "event.random_events.collapsing_world.success"
                    : "event.random_events.collapsing_world.failed");
        }

        @Override
        public void onCleanup(ServerPlayer player, EventState state) {
            super.onCleanup(player, state);
        }
    }
}
