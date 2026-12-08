package dev.randomevents.event.epic.shadow_market;

import dev.randomevents.core.BlockRollback;
import dev.randomevents.core.EventManager;
import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEventsSavedData;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModBlocks;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Unlock the shadow stall and pay the broker twelve gold ingots for its sealed contract. */
public final class ShadowMarketEvent extends EpicEvent {
    private static final int SIGILS = 3;
    private static final int PRICE = 12;

    public ShadowMarketEvent() {
        super("shadow_market", 9000, () -> new ItemStack(ModItems.SHADOW_SEAL.get(), 2));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        Mob mob = EventSupport.spawnMob(player, state, ModEntities.SHADOW_BROKER.get(),
                player.getX() + 4, player.getZ() + 4);
        if (mob instanceof ShadowBrokerEntity broker) {
            broker.setCustomName(Component.translatable("event.random_events.shadow_market.broker"));
            broker.setCustomNameVisible(true);
            broker.setInvulnerable(true);
            broker.setNoAi(true);
        } else {
            state.data().putBoolean("spawn_failed", true);
        }

        BlockPos center = player.blockPosition();
        BlockPos[] sigils = {
                center.offset(5, 1, 0), center.offset(-5, 1, 0), center.offset(0, 1, -5)
        };
        for (BlockPos pos : sigils) {
            BlockRollback.snapshot(player.serverLevel(), state, pos);
            player.serverLevel().setBlock(pos, ModBlocks.MARKET_SIGIL.get().defaultBlockState(), 3);
        }
        state.data().putInt("sigils_broken", 0);
    }

    public static void onSigilBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)
                || !event.getState().is(ModBlocks.MARKET_SIGIL.get())) return;
        RandomEventsSavedData saved = EventManager.data(player.serverLevel());
        if (!"shadow_market".equals(saved.activeId())) return;
        EventState state = EventState.load(saved.activeState());
        int broken = Math.min(SIGILS, state.data().getInt("sigils_broken") + 1);
        state.data().putInt("sigils_broken", broken);
        saved.setActive(saved.activeId(), state.save());
        player.displayClientMessage(Component.translatable(
                "event.random_events.shadow_market.sigils", broken, SIGILS), true);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        Mob mob = (Mob) EventSupport.tracked(player, state, "mob", 0);
        if (!(mob instanceof ShadowBrokerEntity broker) || !broker.isAlive()) return;

        int broken = state.data().getInt("sigils_broken");
        broker.setTradeOpen(broken >= SIGILS);
        int paid = broker.getGoldPaid();
        setBossProgress((broken + paid / (float) PRICE) / 4.0F);

        if (broken >= SIGILS && state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.shadow_market.progress", paid, PRICE), true);
            player.serverLevel().sendParticles(ParticleTypes.WITCH,
                    broker.getX(), broker.getY() + 1, broker.getZ(), 4, 0.35, 0.5, 0.35, 0.01);
        }
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.shadow_market.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        Mob mob = (Mob) EventSupport.tracked(player, state, "mob", 0);
        return !state.data().getBoolean("spawn_failed")
                && state.data().getInt("sigils_broken") >= SIGILS
                && mob instanceof ShadowBrokerEntity broker
                && broker.getGoldPaid() >= PRICE;
    }
}
