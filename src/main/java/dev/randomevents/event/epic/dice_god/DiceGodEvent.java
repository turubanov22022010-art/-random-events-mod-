package dev.randomevents.event.epic.dice_god;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.Mob;

public final class DiceGodEvent extends EpicEvent {
    private static final int ROLL_LIMIT = 5;
    private static final int TRIAL_TIMEOUT = 500;

    public DiceGodEvent() {
        super("dice_god", 7200, () -> new ItemStack(ModItems.DICE_GOD_TOKEN.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        state.data().putInt("resolved", 0);
        state.data().putInt("successes", 0);
        captureEffects(player, state);
        Mob god = EventSupport.spawnMobAny(player, state, ModEntities.DICE_GOD.get(), player.getX() + 8.0D, player.getZ() + 6.0D);
        if (god != null) { god.setCustomName(Component.translatable("entity.random_events.dice_god")); god.setCustomNameVisible(true); god.setTarget(player); god.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(160.0D); god.setHealth(160.0F); god.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).setBaseValue(8.0D); }
        beginRoll(player, state);
    }

    private void captureEffects(ServerPlayer player, EventState state) {
        EventSupport.captureEffect(player, state, MobEffects.MOVEMENT_SPEED, "dice_speed");
        EventSupport.captureEffect(player, state, MobEffects.WATER_BREATHING, "dice_water");
        EventSupport.captureEffect(player, state, MobEffects.NIGHT_VISION, "dice_vision");
        EventSupport.captureEffect(player, state, MobEffects.JUMP, "dice_jump");
        EventSupport.captureEffect(player, state, MobEffects.REGENERATION, "dice_regen");
        EventSupport.captureEffect(player, state, MobEffects.DAMAGE_RESISTANCE, "dice_resistance");
        EventSupport.captureEffect(player, state, MobEffects.WEAKNESS, "dice_weakness");
        EventSupport.captureEffect(player, state, MobEffects.MOVEMENT_SLOWDOWN, "dice_slowness");
    }

    private void beginRoll(ServerPlayer player, EventState state) {
        int roll = player.serverLevel().random.nextInt(6);
        state.data().putInt("roll", roll);
        state.data().putInt("roll_ticks", 0);
        state.data().putInt("progress", 0);
        state.data().putDouble("distance", 0.0D);
        state.data().putDouble("last_x", player.getX());
        state.data().putDouble("last_z", player.getZ());
        state.data().putBoolean("airborne", false);
        state.data().putBoolean("grounded", player.onGround());
        state.data().putBoolean("active", true);
        player.displayClientMessage(Component.translatable(
                "event.random_events.dice_god.trial." + roll), false);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        if (!state.data().getBoolean("active")) {
            if (state.data().getInt("resolved") < ROLL_LIMIT
                    && state.elapsedTicks() >= state.data().getInt("next_roll")) {
                beginRoll(player, state);
            }
            return;
        }

        int roll = state.data().getInt("roll");
        int ticks = state.data().getInt("roll_ticks") + 1;
        state.data().putInt("roll_ticks", ticks);
        boolean success = false;

        switch (roll) {
            case 0 -> {
                updateTimedProgress(state, player.isCrouching());
                success = state.data().getInt("progress") >= 100;
            }
            case 1 -> {
                updateTimedProgress(state, player.isInWater());
                success = state.data().getInt("progress") >= 100;
            }
            case 2 -> {
                updateTimedProgress(state, player.getLookAngle().y > 0.65D);
                success = state.data().getInt("progress") >= 100;
            }
            case 3 -> {
                double dx = player.getX() - state.data().getDouble("last_x");
                double dz = player.getZ() - state.data().getDouble("last_z");
                state.data().putDouble("distance",
                        state.data().getDouble("distance") + Math.sqrt(dx * dx + dz * dz));
                state.data().putDouble("last_x", player.getX());
                state.data().putDouble("last_z", player.getZ());
                success = state.data().getDouble("distance") >= 12.0D;
            }
            case 4 -> {
                boolean wasGrounded = state.data().getBoolean("grounded");
                if (wasGrounded && !player.onGround()) state.data().putBoolean("airborne", true);
                if (state.data().getBoolean("airborne") && player.onGround()) {
                    state.data().putInt("progress", state.data().getInt("progress") + 1);
                    state.data().putBoolean("airborne", false);
                }
                state.data().putBoolean("grounded", player.onGround());
                success = state.data().getInt("progress") >= 5;
            }
            default -> {
                updateTimedProgress(state, player.getFoodData().getFoodLevel() >= 18);
                success = state.data().getInt("progress") >= 100;
            }
        }

        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.dice_god.progress",
                    state.data().getInt("resolved"), state.data().getInt("successes")), true);
        }

        if (success) {
            resolveRoll(player, state, true);
        } else if (ticks >= TRIAL_TIMEOUT) {
            resolveRoll(player, state, false);
        }
    }

    private void updateTimedProgress(EventState state, boolean condition) {
        state.data().putInt("progress", condition ? state.data().getInt("progress") + 1 : 0);
    }

    private void resolveRoll(ServerPlayer player, EventState state, boolean success) {
        int roll = state.data().getInt("roll");
        int resolved = state.data().getInt("resolved") + 1;
        state.data().putInt("resolved", resolved);
        state.data().putBoolean("active", false);
        state.data().putInt("next_roll", state.elapsedTicks() + 100);

        if (success) {
            state.data().putInt("successes", state.data().getInt("successes") + 1);
            Holder<MobEffect> reward = switch (roll) {
                case 0 -> MobEffects.MOVEMENT_SPEED;
                case 1 -> MobEffects.WATER_BREATHING;
                case 2 -> MobEffects.NIGHT_VISION;
                case 3 -> MobEffects.JUMP;
                case 4 -> MobEffects.REGENERATION;
                default -> MobEffects.DAMAGE_RESISTANCE;
            };
            player.addEffect(new MobEffectInstance(reward, 240, 1, false, true, true));
            player.displayClientMessage(Component.translatable(
                    "event.random_events.dice_god.roll_success", resolved), false);
        } else {
            Holder<MobEffect> penalty = roll % 2 == 0
                    ? MobEffects.WEAKNESS : MobEffects.MOVEMENT_SLOWDOWN;
            player.addEffect(new MobEffectInstance(penalty, 220, 0, false, true, true));
            player.displayClientMessage(Component.translatable(
                    "event.random_events.dice_god.roll_failed", resolved), false);
        }
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("resolved") >= ROLL_LIMIT
                && state.data().getInt("successes") >= 3;
    }

    @Override
    protected void onEpicCleanup(ServerPlayer player, EventState state) {
        EventSupport.restoreEffect(player, state, MobEffects.MOVEMENT_SPEED, "dice_speed");
        EventSupport.restoreEffect(player, state, MobEffects.WATER_BREATHING, "dice_water");
        EventSupport.restoreEffect(player, state, MobEffects.NIGHT_VISION, "dice_vision");
        EventSupport.restoreEffect(player, state, MobEffects.JUMP, "dice_jump");
        EventSupport.restoreEffect(player, state, MobEffects.REGENERATION, "dice_regen");
        EventSupport.restoreEffect(player, state, MobEffects.DAMAGE_RESISTANCE, "dice_resistance");
        EventSupport.restoreEffect(player, state, MobEffects.WEAKNESS, "dice_weakness");
        EventSupport.restoreEffect(player, state, MobEffects.MOVEMENT_SLOWDOWN, "dice_slowness");
    }
}
