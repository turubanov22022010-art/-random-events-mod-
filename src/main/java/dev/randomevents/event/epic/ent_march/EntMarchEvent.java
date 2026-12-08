package dev.randomevents.event.epic.ent_march;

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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class EntMarchEvent extends EpicEvent {
    private static final int GROVES = 3;

    public EntMarchEvent() {
        super("ent_march", 9000, () -> new ItemStack(ModItems.ENT_SEED.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        var guardian = EventSupport.spawnMob(player, state, ModEntities.ANCIENT_ENT.get(), player.getX() + 8.0D, player.getZ() + 6.0D);
        if (guardian != null) {
            guardian.setTarget(player);
            guardian.setCustomName(net.minecraft.network.chat.Component.translatable("entity.random_events.ancient_ent"));
            guardian.setCustomNameVisible(true);
        }
        double forward = Math.toRadians(player.getYRot());
        for (int i = 0; i < GROVES; i++) {
            double distance = 15.0D + i * 13.0D;
            BlockPos point = EventSupport.safeSurface(player.serverLevel(),
                    player.getX() - Math.sin(forward) * distance,
                    player.getZ() + Math.cos(forward) * distance);
            state.data().putInt("grove_" + i + "_x", point.getX());
            state.data().putInt("grove_" + i + "_y", point.getY());
            state.data().putInt("grove_" + i + "_z", point.getZ());
        }
        state.data().putInt("grove", 0);
        state.data().putBoolean("guardians_active", false);
        player.displayClientMessage(Component.translatable(
                "event.random_events.ent_march.instruction"), false);
    }

    private BlockPos grovePosition(EventState state, int index) {
        return new BlockPos(state.data().getInt("grove_" + index + "_x"),
                state.data().getInt("grove_" + index + "_y"),
                state.data().getInt("grove_" + index + "_z"));
    }

    private void awakenBlight(ServerPlayer player, EventState state, int grove) {
        EntityType<? extends Mob> type = switch (grove) {
            case 0 -> EntityType.ZOMBIE;
            case 1 -> EntityType.SPIDER;
            default -> EntityType.VINDICATOR;
        };
        int count = 2 + grove * 2;
        BlockPos point = grovePosition(state, grove);
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0D * i / count;
            Mob blight = EventSupport.spawnMobAny(player, state, type,
                    point.getX() + Math.cos(angle) * 6.0D,
                    point.getZ() + Math.sin(angle) * 6.0D);
            if (blight != null) {
                blight.setTarget(player);
                blight.setPersistenceRequired();
            }
        }
        player.serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER,
                point.getX() + 0.5D, point.getY() + 1.0D, point.getZ() + 0.5D,
                35 + grove * 15, 1.2D, 1.0D, 1.2D, 0.04D);
        player.playNotifySound(SoundEvents.ROOTED_DIRT_BREAK,
                SoundSource.AMBIENT, 0.9F, 0.75F + grove * 0.18F);
        player.displayClientMessage(Component.translatable(
                "event.random_events.ent_march.grove", grove + 1, GROVES), false);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int grove = state.data().getInt("grove");
        boolean active = state.data().getBoolean("guardians_active");

        if (grove < GROVES && !active) {
            BlockPos point = grovePosition(state, grove);
            player.serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    point.getX() + 0.5D, point.getY() + 1.0D, point.getZ() + 0.5D,
                    state.elapsedTicks() % 10 == 0 ? 8 : 0,
                    0.55D, 0.8D, 0.55D, 0.015D);
            if (player.distanceToSqr(point.getX() + 0.5D, point.getY(), point.getZ() + 0.5D) <= 25.0D) {
                state.data().putBoolean("guardians_active", true);
                awakenBlight(player, state, grove);
            }
        } else if (grove < GROVES && active
                && EventSupport.aliveTracked(player, state, "mob") == 0) {
            state.data().putBoolean("guardians_active", false);
            state.data().putInt("grove", grove + 1);
            player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 0.8F, 1.1F);
            grove++;
        }

        setBossProgress(Math.min(1.0F, (grove
                + (state.data().getBoolean("guardians_active") ? 0.35F : 0.0F)) / GROVES));
        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.ent_march.progress",
                    Math.min(GROVES, grove), GROVES), true);
        }
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.ent_march.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("grove") >= GROVES
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}