package dev.randomevents.event.epic.wishing_well;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModItems;
import dev.randomevents.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class WishingWellEvent extends EpicEvent {
    private static final int REQUIRED_OFFERINGS = 3;
    private static final int GOLD_PER_OFFERING = 4;

    public WishingWellEvent() {
        super("wishing_well", 7200, () -> new ItemStack(ModItems.WISH_COIN.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        var guardian = EventSupport.spawnMob(player, state, ModEntities.WISH_WRAITH.get(), player.getX() + 8.0D, player.getZ() + 6.0D);
        if (guardian != null) {
            guardian.setTarget(player);
            guardian.setCustomName(net.minecraft.network.chat.Component.translatable("entity.random_events.wish_wraith"));
            guardian.setCustomNameVisible(true);
        }
        state.data().putInt("offerings", 0);
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                "event.random_events.wishing_well.instruction"), false);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int offerings = state.data().getInt("offerings");
        if (offerings < REQUIRED_OFFERINGS
                && player.getInventory().countItem(Items.GOLD_INGOT) >= GOLD_PER_OFFERING) {
            if (!consumeGold(player)) {
                return;
            }
            offerings++;
            state.data().putInt("offerings", offerings);
            player.serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    24, 0.7D, 0.7D, 0.7D, 0.04D);
            player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.AMBIENT,
                    0.8F, 0.8F + offerings * 0.2F);
        }

        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "event.random_events.wishing_well.progress",
                    offerings, REQUIRED_OFFERINGS), true);
        }
    }

    private static boolean consumeGold(ServerPlayer player) {
        int remaining = GOLD_PER_OFFERING;
        for (int slot = 0; slot < player.getInventory().getContainerSize() && remaining > 0; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.is(Items.GOLD_INGOT)) {
                continue;
            }
            int consumed = Math.min(remaining, stack.getCount());
            stack.shrink(consumed);
            remaining -= consumed;
        }
        return remaining == 0;
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("offerings") >= REQUIRED_OFFERINGS;
    }
}