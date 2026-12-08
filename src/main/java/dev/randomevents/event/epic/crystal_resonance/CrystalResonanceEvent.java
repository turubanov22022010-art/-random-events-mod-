package dev.randomevents.event.epic.crystal_resonance;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.registry.ModItems;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.events.EventSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CrystalResonanceEvent extends EpicEvent {
    private static final int REQUIRED_SHARDS = 3;

    public CrystalResonanceEvent() {
        super("crystal_resonance", 7200, () -> new ItemStack(ModItems.CRYSTAL_HEART.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        var guardian = EventSupport.spawnMob(player, state, ModEntities.CRYSTAL_GUARDIAN.get(), player.getX() + 8.0D, player.getZ() + 6.0D);
        if (guardian != null) {
            guardian.setTarget(player);
            guardian.setCustomName(net.minecraft.network.chat.Component.translatable("entity.random_events.crystal_guardian"));
            guardian.setCustomNameVisible(true);
        }
        state.data().putInt("initial_shards", player.getInventory().countItem(Items.AMETHYST_SHARD));
        state.data().putInt("shards", 0);

        for (int i = 0; i < REQUIRED_SHARDS; i++) {
            double angle = Math.PI * 2.0D * i / REQUIRED_SHARDS + Math.PI / 6.0D;
            BlockPos point = EventSupport.safeSurface(player.serverLevel(),
                    player.getX() + Math.cos(angle) * 7.0D,
                    player.getZ() + Math.sin(angle) * 7.0D);
            ItemEntity shard = new ItemEntity(player.serverLevel(),
                    point.getX() + 0.5D, point.getY() + 0.15D,
                    point.getZ() + 0.5D, new ItemStack(Items.AMETHYST_SHARD));
            shard.setPickUpDelay(10);
            shard.setUnlimitedLifetime();
            player.serverLevel().addFreshEntity(shard);
            EventSupport.track(state, shard, "item");
        }

        player.displayClientMessage(Component.translatable(
                "event.random_events.crystal_resonance.instruction"), false);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int collected = Math.max(0, player.getInventory().countItem(Items.AMETHYST_SHARD)
                - state.data().getInt("initial_shards"));
        state.data().putInt("shards", Math.min(REQUIRED_SHARDS, collected));

        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.crystal_resonance.progress",
                    state.data().getInt("shards"), REQUIRED_SHARDS), true);
            player.serverLevel().sendParticles(ParticleTypes.NOTE,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    5, 0.4D, 0.5D, 0.4D, 0.04D);
        }
        if (state.data().getInt("shards") > state.data().getInt("last_chime")) {
            state.data().putInt("last_chime", state.data().getInt("shards"));
            player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 0.9F, 0.7F + state.data().getInt("shards") * 0.25F);
        }
        setBossProgress(state.data().getInt("shards") / (float) REQUIRED_SHARDS);
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("shards") >= REQUIRED_SHARDS;
    }
}