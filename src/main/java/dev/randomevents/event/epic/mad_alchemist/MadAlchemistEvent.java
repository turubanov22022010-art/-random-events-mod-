package dev.randomevents.event.epic.mad_alchemist;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModItems;
import dev.randomevents.registry.ModEntities;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.Holder;

public final class MadAlchemistEvent extends EpicEvent {
    public MadAlchemistEvent() {
        super("mad_alchemist", 7200, () -> new ItemStack(ModItems.ALCHEMIST_VIAL.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        state.data().putInt("wave", 0);
        EventSupport.captureEffect(player, state, MobEffects.MOVEMENT_SPEED, "alchemist_speed");
        EventSupport.captureEffect(player, state, MobEffects.JUMP, "alchemist_jump");
        EventSupport.captureEffect(player, state, MobEffects.CONFUSION, "alchemist_nausea");
        EventSupport.captureEffect(player, state, MobEffects.GLOWING, "alchemist_glowing");
        spawnExperiment(player, state, 0);
    }

    private void spawnExperiment(ServerPlayer player, EventState state, int wave) {
        EntityType<? extends Mob> type = switch (wave) {
            case 0 -> ModEntities.MAD_ALCHEMIST.get();
            case 1 -> EntityType.CAVE_SPIDER;
            default -> EntityType.HUSK;
        };
        int count = switch (wave) {
            case 0 -> 2;
            case 1 -> 5;
            default -> 6;
        };
        double radius = 11.0D + wave * 2.0D;
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0D * i / count;
            Mob subject = EventSupport.spawnMobAny(player, state, type,
                    player.getX() + Math.cos(angle) * radius,
                    player.getZ() + Math.sin(angle) * radius);
            if (subject != null) {
                if (wave == 0) { subject.setCustomName(Component.translatable("entity.random_events.mad_alchemist")); subject.setCustomNameVisible(true); subject.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100.0D); subject.setHealth(100.0F); }
                subject.setTarget(player);
                subject.setPersistenceRequired();
            }
        }
        player.displayClientMessage(Component.translatable(
                "event.random_events.mad_alchemist.experiment", wave + 1), false);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int wave = state.data().getInt("wave");
        int alive = EventSupport.aliveTracked(player, state, "mob");

        if (alive == 0 && wave < 2) {
            wave++;
            state.data().putInt("wave", wave);
            spawnExperiment(player, state, wave);
        }

        if (state.elapsedTicks() > 0 && state.elapsedTicks() % 200 == 0) {
            Holder<MobEffect> effect = switch ((state.elapsedTicks() / 200) % 4) {
                case 0 -> MobEffects.MOVEMENT_SPEED;
                case 1 -> MobEffects.JUMP;
                case 2 -> MobEffects.CONFUSION;
                default -> MobEffects.GLOWING;
            };
            player.addEffect(new MobEffectInstance(effect, 160, 0, false, true, true));
        }

        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.mad_alchemist.progress",
                    Math.min(3, wave + 1), alive), true);
        }
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("wave") == 2
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }

    @Override
    protected void onEpicCleanup(ServerPlayer player, EventState state) {
        EventSupport.restoreEffect(player, state, MobEffects.MOVEMENT_SPEED, "alchemist_speed");
        EventSupport.restoreEffect(player, state, MobEffects.JUMP, "alchemist_jump");
        EventSupport.restoreEffect(player, state, MobEffects.CONFUSION, "alchemist_nausea");
        EventSupport.restoreEffect(player, state, MobEffects.GLOWING, "alchemist_glowing");
    }
}
