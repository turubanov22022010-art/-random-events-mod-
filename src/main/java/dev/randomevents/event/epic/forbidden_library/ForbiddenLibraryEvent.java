package dev.randomevents.event.epic.forbidden_library;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.registry.ModItems;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.events.EventSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ForbiddenLibraryEvent extends EpicEvent {
    private static final int REQUIRED_BOOKS = 3;

    public ForbiddenLibraryEvent() {
        super("forbidden_library", 7200, () -> new ItemStack(ModItems.FORBIDDEN_TOME.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        var guardian = EventSupport.spawnMob(player, state, ModEntities.FORBIDDEN_LIBRARIAN.get(), player.getX() + 8.0D, player.getZ() + 6.0D);
        if (guardian != null) {
            guardian.setTarget(player);
            guardian.setCustomName(net.minecraft.network.chat.Component.translatable("entity.random_events.forbidden_librarian"));
            guardian.setCustomNameVisible(true);
        }
        int initialBooks = player.getInventory().countItem(Items.WRITTEN_BOOK);
        state.data().putInt("initial_books", initialBooks);
        state.data().putInt("pages", 0);

        for (int i = 0; i < REQUIRED_BOOKS; i++) {
            double angle = Math.PI * 2.0D * i / REQUIRED_BOOKS;
            double x = player.getX() + Math.cos(angle) * 4.0D;
            double z = player.getZ() + Math.sin(angle) * 4.0D;
            BlockPos surface = EventSupport.safeSurface(player.serverLevel(), x, z);
            ItemEntity page = new ItemEntity(player.serverLevel(),
                    surface.getX() + 0.5D, surface.getY() + 0.15D,
                    surface.getZ() + 0.5D, new ItemStack(Items.WRITTEN_BOOK));
            page.setPickUpDelay(10);
            page.setUnlimitedLifetime();
            player.serverLevel().addFreshEntity(page);
            EventSupport.track(state, page, "item");
        }
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                "event.random_events.forbidden_library.instruction"), false);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int collected = Math.max(0,
                player.getInventory().countItem(Items.WRITTEN_BOOK)
                        - state.data().getInt("initial_books"));
        state.data().putInt("pages", Math.min(REQUIRED_BOOKS, collected));

        if (state.elapsedTicks() % 40 == 0) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "event.random_events.forbidden_library.progress",
                    state.data().getInt("pages"), REQUIRED_BOOKS), true);
            player.serverLevel().sendParticles(ParticleTypes.ENCHANT,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    8, 0.45D, 0.5D, 0.45D, 0.02D);
        }
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("pages") >= REQUIRED_BOOKS && player.isAlive();
    }
}