package dev.randomevents.event.epic.living_dungeon;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The dungeon shifts its guardians between three stages; clear each wave to proceed. */
public final class LivingDungeonEvent extends EpicEvent {
    public LivingDungeonEvent() { super("living_dungeon", 9000, new ItemStack(Items.DIAMOND, 8)); }

    @Override protected void onEpicStart(ServerPlayer player, EventState state) {
        state.data().putInt("wave", 0);
        spawnWave(player, state, 0);
    }

    private void spawnWave(ServerPlayer player, EventState state, int wave) {
        int count = 2 + wave;
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0 * i / count;
            Mob guardian = EventSupport.spawnMobAny(player, state,
                    wave == 2 ? EntityType.STRAY : EntityType.ZOMBIE,
                    player.getX() + Math.cos(angle) * (8 + wave * 2),
                    player.getZ() + Math.sin(angle) * (8 + wave * 2));
            if (guardian != null) {
                guardian.setTarget(player);
                guardian.setCustomName(net.minecraft.network.chat.Component.translatable(
                        "event.random_events.living_dungeon.guardian", wave + 1));
                guardian.setCustomNameVisible(true);
            }
        }
    }

    @Override protected void onEpicTick(ServerPlayer player, EventState state) {
        int wave = state.data().getInt("wave");
        int alive = EventSupport.aliveTracked(player, state, "mob");
        if (alive == 0 && wave < 2) {
            state.data().putInt("wave", wave + 1);
            spawnWave(player, state, wave + 1);
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "event.random_events.living_dungeon.wave", wave + 2, 3), false);
        }
        if (state.elapsedTicks() % 40 == 0) {
            BlockPos pos = player.blockPosition();
            player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE,
                    pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 8, 1, 0.4, 1, 0.01);
        }
    }

    @Override protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("wave") == 2 && EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}