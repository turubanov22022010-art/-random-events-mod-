package dev.randomevents.event.epic.sky_pirates;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.registry.ModItems;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.events.EventSupport;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class SkyPiratesEvent extends EpicEvent {
    private static final int REQUIRED_AIR_TICKS = 900;

    public SkyPiratesEvent() {
        super("sky_pirates", 7200, () -> new ItemStack(ModItems.SKY_PIRATE_COMPASS.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        var guardian = EventSupport.spawnMob(player, state, ModEntities.SKY_PIRATE_CAPTAIN.get(), player.getX() + 8.0D, player.getZ() + 6.0D);
        if (guardian != null) {
            guardian.setTarget(player);
            guardian.setCustomName(net.minecraft.network.chat.Component.translatable("entity.random_events.sky_pirate_captain"));
            guardian.setCustomNameVisible(true);
        }
        state.data().putDouble("height", player.getY());
        state.data().putInt("air", 0);
        state.data().putInt("raids", 0);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        if (player.getY() > state.data().getDouble("height") + 30.0D) {
            int airTicks = state.data().getInt("air") + 1;
            state.data().putInt("air", airTicks);

            if (airTicks % 300 == 0 && state.data().getInt("raids") < 3) {
                EventSupport.spawnMob(player, state, EntityType.PHANTOM,
                        player.getX() + 9.0D, player.getZ() + 9.0D);
                state.data().putInt("raids", state.data().getInt("raids") + 1);
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0));
            }
        }

        if (state.elapsedTicks() % 180 == 0 && state.elapsedTicks() > 0) {
            player.serverLevel().sendParticles(ParticleTypes.CLOUD,
                    player.getX(), player.getY() + 2.0D, player.getZ(),
                    18, 1.0D, 0.6D, 1.0D, 0.02D);
        }
        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "event.random_events.sky_pirates.progress",
                    state.data().getInt("air") / 20, REQUIRED_AIR_TICKS / 20), true);
        }
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("air") >= REQUIRED_AIR_TICKS;
    }

    @Override
    protected void onEpicCleanup(ServerPlayer player, EventState state) {
        player.removeEffect(MobEffects.SLOW_FALLING);
    }
}