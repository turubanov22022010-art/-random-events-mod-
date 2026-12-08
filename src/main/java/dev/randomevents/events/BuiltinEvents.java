package dev.randomevents.events;

import dev.randomevents.core.EventRegistry;
import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.List;
import java.util.function.Supplier;

/**
 * First two content batches: ten world/player events per batch.
 * All temporary effects are explicitly removed and world state is restored.
 */
public final class BuiltinEvents {
    private BuiltinEvents() {}

    private enum Mechanic {
        SPEED, SLOW, JUMP, MOON_GRAVITY, DARKNESS, GLOWING,
        NIGHTFALL, SUNRISE, STORM, CLEAR,
        POISON, REGENERATION, FIREPROOF, WATER_BREATHING,
        MINING, FRAGILE, HUNGER, NAUSEA, WEAKNESS, SLOW_FALLING
    }

    private record Definition(String id, int seconds, Mechanic mechanic,
                              Supplier<net.minecraft.core.Holder<MobEffect>> effect,
                              int amplifier, String translation) {}

    private static final List<Definition> DEFINITIONS = List.of(
        new Definition("speed_surge", 35, Mechanic.SPEED, () -> MobEffects.MOVEMENT_SPEED, 2, "event.random_events.speed_surge"),
        new Definition("slow_motion", 30, Mechanic.SLOW, () -> MobEffects.MOVEMENT_SLOWDOWN, 1, "event.random_events.slow_motion"),
        new Definition("super_jump", 35, Mechanic.JUMP, () -> MobEffects.JUMP, 3, "event.random_events.super_jump"),
        new Definition("moon_gravity", 40, Mechanic.MOON_GRAVITY, () -> MobEffects.SLOW_FALLING, 0, "event.random_events.moon_gravity"),
        new Definition("darkness", 25, Mechanic.DARKNESS, () -> MobEffects.DARKNESS, 0, "event.random_events.darkness"),
        new Definition("glowing_player", 35, Mechanic.GLOWING, () -> MobEffects.GLOWING, 0, "event.random_events.glowing_player"),
        new Definition("nightfall", 45, Mechanic.NIGHTFALL, null, 0, "event.random_events.nightfall"),
        new Definition("sunrise", 45, Mechanic.SUNRISE, null, 0, "event.random_events.sunrise"),
        new Definition("thunderstorm", 50, Mechanic.STORM, null, 0, "event.random_events.thunderstorm"),
        new Definition("clear_skies", 45, Mechanic.CLEAR, null, 0, "event.random_events.clear_skies"),

        new Definition("poison_air", 25, Mechanic.POISON, () -> MobEffects.POISON, 0, "event.random_events.poison_air"),
        new Definition("regeneration_wave", 35, Mechanic.REGENERATION, () -> MobEffects.REGENERATION, 1, "event.random_events.regeneration_wave"),
        new Definition("fireproof", 45, Mechanic.FIREPROOF, () -> MobEffects.FIRE_RESISTANCE, 0, "event.random_events.fireproof"),
        new Definition("deep_breath", 45, Mechanic.WATER_BREATHING, () -> MobEffects.WATER_BREATHING, 0, "event.random_events.deep_breath"),
        new Definition("mining_frenzy", 40, Mechanic.MINING, () -> MobEffects.DIG_SPEED, 2, "event.random_events.mining_frenzy"),
        new Definition("fragile_bones", 35, Mechanic.FRAGILE, () -> MobEffects.WEAKNESS, 1, "event.random_events.fragile_bones"),
        new Definition("hunger_strike", 30, Mechanic.HUNGER, () -> MobEffects.HUNGER, 1, "event.random_events.hunger_strike"),
        new Definition("disorientation", 25, Mechanic.NAUSEA, () -> MobEffects.CONFUSION, 0, "event.random_events.disorientation"),
        new Definition("weakness_aura", 35, Mechanic.WEAKNESS, () -> MobEffects.WEAKNESS, 2, "event.random_events.weakness_aura"),
        new Definition("featherfall", 40, Mechanic.SLOW_FALLING, () -> MobEffects.SLOW_FALLING, 0, "event.random_events.featherfall")
    );

    public static void registerAll() {
        for (Definition definition : DEFINITIONS) {
            EventRegistry.register(new BuiltinEvent(definition));
        }
    }

    private static final class BuiltinEvent implements RandomEvent {
        private final Definition definition;

        private BuiltinEvent(Definition definition) {
            this.definition = definition;
        }

        @Override public String id() { return definition.id(); }
        @Override public String translationKey() { return definition.translation(); }
        @Override public int durationTicks() { return definition.seconds() * 20; }

        @Override
        public void onStart(ServerPlayer player, EventState state) {
            ServerLevel level = player.serverLevel();
            switch (definition.mechanic()) {
                case NIGHTFALL, SUNRISE -> {
                    state.data().putLong("originalTime", level.getDayTime());
                    level.setDayTime(definition.mechanic() == Mechanic.NIGHTFALL ? 18000L : 0L);
                }
                case STORM, CLEAR -> {
                    state.data().putBoolean("wasRaining", level.isRaining());
                    state.data().putBoolean("wasThundering", level.isThundering());
                    if (definition.mechanic() == Mechanic.STORM) {
                        level.setWeatherParameters(0, durationTicks(), true, true);
                    } else {
                        level.setWeatherParameters(durationTicks(), 0, false, false);
                    }
                }
                case MOON_GRAVITY -> {
                    captureEffect(player, state, MobEffects.SLOW_FALLING, "slow_falling");
                    captureEffect(player, state, MobEffects.JUMP, "jump");
                    apply(player, MobEffects.SLOW_FALLING, durationTicks() + 40, 0);
                    apply(player, MobEffects.JUMP, durationTicks() + 40, 2);
                }
                default -> {
                    if (definition.effect() != null) {
                        captureEffect(player, state, definition.effect().get(), "primary");
                        apply(player, definition.effect().get(), durationTicks() + 40, definition.amplifier());
                    }
                }
            }
            player.playNotifySound(SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.PLAYERS, 0.75F, 0.8F);
        }

        @Override
        public void onEnd(ServerPlayer player, EventState state) {
            // Restoration is centralized in onCleanup to avoid applying it twice.
        }

        @Override
        public void onCleanup(ServerPlayer player, EventState state) {
            if (definition.mechanic() == Mechanic.MOON_GRAVITY) {
                restoreEffect(player, state, MobEffects.JUMP, "jump");
                restoreEffect(player, state, MobEffects.SLOW_FALLING, "slow_falling");
            } else if (definition.effect() != null) {
                restoreEffect(player, state, definition.effect().get(), "primary");
            }
            restoreWorld(originalLevel(player, state), state);
        }

        private ServerLevel originalLevel(ServerPlayer player, EventState state) {
            String dimension = state.data().getString("originalDimension");
            ResourceLocation location = ResourceLocation.tryParse(dimension);
            if (location != null) {
                ServerLevel original = player.server.getLevel(ResourceKey.create(Registries.DIMENSION, location));
                if (original != null) return original;
            }
            return player.serverLevel();
        }

        private void restoreWorld(ServerLevel level, EventState state) {
            switch (definition.mechanic()) {
                case NIGHTFALL, SUNRISE -> {
                    if (state.data().contains("originalTime")) {
                        level.setDayTime(state.data().getLong("originalTime"));
                    }
                }
                case STORM, CLEAR -> {
                    if (state.data().contains("wasRaining")) {
                        boolean rain = state.data().getBoolean("wasRaining");
                        boolean thunder = state.data().getBoolean("wasThundering");
                        level.setWeatherParameters(0, 0, rain, thunder);
                    }
                }
                default -> { }
            }
        }

        private static void captureEffect(ServerPlayer player, EventState state,
                                           Holder<MobEffect> effect, String key) {
            MobEffectInstance current = player.getEffect(effect);
            state.data().putBoolean(key + "Present", current != null);
            if (current == null) return;
            state.data().putInt(key + "Duration", current.getDuration());
            state.data().putInt(key + "Amplifier", current.getAmplifier());
            state.data().putBoolean(key + "Ambient", current.isAmbient());
            state.data().putBoolean(key + "Visible", current.isVisible());
            state.data().putBoolean(key + "ShowIcon", current.showIcon());
        }

        private static void restoreEffect(ServerPlayer player, EventState state,
                                          Holder<MobEffect> effect, String key) {
            player.removeEffect(effect);
            if (!state.data().getBoolean(key + "Present")) return;
            int remaining = state.data().getInt(key + "Duration") - state.elapsedTicks();
            if (remaining <= 0) return;
            player.addEffect(new MobEffectInstance(effect, remaining,
                    state.data().getInt(key + "Amplifier"),
                    state.data().getBoolean(key + "Ambient"),
                    state.data().getBoolean(key + "Visible"),
                    state.data().getBoolean(key + "ShowIcon")));
        }

        private static void apply(ServerPlayer player,
                                  Holder<MobEffect> effect,
                                  int duration, int amplifier) {
            player.addEffect(new MobEffectInstance(effect, duration, amplifier,
                    false, true, true));
        }
    }
}
