package dev.randomevents.event.epic.ant_colony;

import dev.randomevents.core.BlockRollback;
import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AntColonyEvent extends EpicEvent {
    public AntColonyEvent() {
        super("ant_colony", 9000, () -> new ItemStack(ModItems.ANT_QUEEN_CROWN.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        state.data().putInt("wave", 0);
        for (int i = 0; i < 3; i++) {
            double angle = Math.PI * 2.0D * i / 3.0D;
            double radius = 8.0D + i * 2.0D;
            BlockPos nest = EventSupport.safeSurface(player.serverLevel(),
                    player.getX() + Math.cos(angle) * radius,
                    player.getZ() + Math.sin(angle) * radius);
            BlockRollback.snapshot(player.serverLevel(), state, nest);
            player.serverLevel().setBlock(nest, Blocks.HONEYCOMB_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
            state.data().putInt("nest_" + i + "_x", nest.getX());
            state.data().putInt("nest_" + i + "_y", nest.getY());
            state.data().putInt("nest_" + i + "_z", nest.getZ());
        }
        spawnColonyWave(player, state, 0);
    }

    private BlockPos nestPosition(EventState state, int index) {
        return new BlockPos(state.data().getInt("nest_" + index + "_x"),
                state.data().getInt("nest_" + index + "_y"),
                state.data().getInt("nest_" + index + "_z"));
    }

    private void spawnColonyWave(ServerPlayer player, EventState state, int wave) {
        BlockPos nest = nestPosition(state, wave);
        int silverfishCount = 5 + wave * 2;
        for (int i = 0; i < silverfishCount; i++) {
            double angle = Math.PI * 2.0D * i / silverfishCount;
            Mob ant = EventSupport.spawnMobAny(player, state, EntityType.SILVERFISH,
                    nest.getX() + Math.cos(angle) * 5.0D,
                    nest.getZ() + Math.sin(angle) * 5.0D);
            if (ant != null) {
                ant.setTarget(player);
                ant.setPersistenceRequired();
            }
        }

        if (wave == 2) {
            Mob broodmother = EventSupport.spawnMobAny(player, state, ModEntities.ANT_QUEEN.get(),
                    nest.getX() + 2.0D, nest.getZ() + 2.0D);
            if (broodmother != null) {
                broodmother.setCustomName(Component.translatable("entity.random_events.ant_queen"));
                broodmother.setCustomNameVisible(true);
                AttributeInstance health = broodmother.getAttribute(Attributes.MAX_HEALTH);
                AttributeInstance damage = broodmother.getAttribute(Attributes.ATTACK_DAMAGE);
                if (health != null) {
                    health.setBaseValue(40.0D);
                    broodmother.setHealth(40.0F);
                }
                if (damage != null) damage.setBaseValue(7.0D);
                broodmother.setTarget(player);
                broodmother.setPersistenceRequired();
            }
        }

        player.displayClientMessage(Component.translatable(
                "event.random_events.ant_colony.nest", wave + 1), false);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int wave = state.data().getInt("wave");
        BlockPos nest = nestPosition(state, wave);
        boolean nestDestroyed = !player.serverLevel().getBlockState(nest).is(Blocks.HONEYCOMB_BLOCK);
        int alive = EventSupport.aliveTracked(player, state, "mob");

        if (nestDestroyed && alive == 0 && wave < 2) {
            wave++;
            state.data().putInt("wave", wave);
            spawnColonyWave(player, state, wave);
            alive = EventSupport.aliveTracked(player, state, "mob");
        }

        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.ant_colony.progress",
                    Math.min(3, wave + 1), alive), true);
        }
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        int wave = state.data().getInt("wave");
        return wave == 2
                && !player.serverLevel().getBlockState(nestPosition(state, 2)).is(Blocks.HONEYCOMB_BLOCK)
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}
