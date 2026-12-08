package dev.randomevents.event.epic.shapeshifter_hunt;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.registry.ModItems;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.events.EventSupport;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ShapeshifterHuntEvent extends EpicEvent {
    private static final int REQUIRED_FORMS = 5;

    public ShapeshifterHuntEvent() {
        super("shapeshifter_hunt", 7200, () -> new ItemStack(ModItems.SHAPESHIFTER_ESSENCE.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        state.data().putInt("forms", 0);
        state.data().putInt("next_wave_tick", 40);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int forms = state.data().getInt("forms");
        if (forms < REQUIRED_FORMS
                && EventSupport.aliveTracked(player, state, "mob") == 0
                && state.elapsedTicks() >= state.data().getInt("next_wave_tick")) {
            double angle = player.serverLevel().random.nextDouble() * Math.PI * 2.0D;
            double x = player.getX() + Math.cos(angle) * 7.0D;
            double z = player.getZ() + Math.sin(angle) * 7.0D;
            Mob hunter = switch (forms) {
                case 0 -> EventSupport.spawnMob(player, state, ModEntities.SHAPESHIFTER.get(), x, z);
                case 1 -> EventSupport.spawnMob(player, state, ModEntities.SHAPESHIFTER.get(), x, z);
                case 2 -> EventSupport.spawnMob(player, state, ModEntities.SHAPESHIFTER.get(), x, z);
                case 3 -> EventSupport.spawnMob(player, state, ModEntities.SHAPESHIFTER.get(), x, z);
                default -> EventSupport.spawnMob(player, state, ModEntities.SHAPESHIFTER.get(), x, z);
            };
            if (hunter != null) {
                hunter.setCustomName(net.minecraft.network.chat.Component.translatable(
                        "event.random_events.shapeshifter_hunt.form", forms + 1));
                hunter.setCustomNameVisible(true);
                state.data().putInt("forms", forms + 1);
                state.data().putInt("next_wave_tick", (int) state.elapsedTicks() + 100);
                if (forms % 2 == 0) {
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0));
                } else {
                    player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 50, 0));
                }
            }
        }

        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "event.random_events.shapeshifter_hunt.progress",
                    forms, REQUIRED_FORMS), true);
        }
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("forms") >= REQUIRED_FORMS
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }

    @Override
    protected void onEpicCleanup(ServerPlayer player, EventState state) {
        player.removeEffect(MobEffects.MOVEMENT_SPEED);
        player.removeEffect(MobEffects.DARKNESS);
    }
}