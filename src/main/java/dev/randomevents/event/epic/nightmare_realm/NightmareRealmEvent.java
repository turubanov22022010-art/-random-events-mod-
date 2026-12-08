package dev.randomevents.event.epic.nightmare_realm;

import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.registry.ModItems;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.events.EventSupport;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class NightmareRealmEvent extends EpicEvent {
    private static final int WAVES = 3;

    public NightmareRealmEvent() {
        super("nightmare_realm", 9000, () -> new ItemStack(ModItems.NIGHTMARE_ESSENCE.get(), 1));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        EventSupport.captureEffect(player, state, MobEffects.DARKNESS, "nightmare_darkness");
        EventSupport.captureEffect(player, state, MobEffects.BLINDNESS, "nightmare_blindness");
        EventSupport.captureEffect(player, state, MobEffects.WEAKNESS, "nightmare_weakness");
        var guardian = EventSupport.spawnMob(player, state, ModEntities.NIGHTMARE_STALKER.get(), player.getX() + 8.0D, player.getZ() + 6.0D);
        if (guardian != null) {
            guardian.setTarget(player);
            guardian.setCustomName(net.minecraft.network.chat.Component.translatable("entity.random_events.nightmare_stalker"));
            guardian.setCustomNameVisible(true);
        }
        state.data().putInt("wave", 0);
        state.data().putBoolean("wave_spawned", true);
        spawnWave(player, state, 0);
        player.displayClientMessage(Component.translatable(
                "event.random_events.nightmare_realm.instruction"), false);
    }

    private void spawnWave(ServerPlayer player, EventState state, int wave) {
        EntityType<? extends Mob> primary = switch (wave) {
            case 0 -> EntityType.PHANTOM;
            case 1 -> EntityType.WITCH;
            default -> EntityType.ENDERMAN;
        };
        int count = 3 + wave * 2;
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0D * i / count;
            double radius = 9.0D + (i % 2) * 2.0D;
            Mob nightmare = EventSupport.spawnMobAny(player, state, primary,
                    player.getX() + Math.cos(angle) * radius,
                    player.getZ() + Math.sin(angle) * radius);
            if (nightmare != null) {
                nightmare.setTarget(player);
                nightmare.setPersistenceRequired();
            }
        }
        if (wave == 2) {
            for (int i = 0; i < 2; i++) {
                Mob support = EventSupport.spawnMob(player, state, EntityType.SKELETON,
                        player.getX() + (i == 0 ? -7.0D : 7.0D),
                        player.getZ() + 10.0D);
                if (support != null) support.setTarget(player);
            }
        }
        player.serverLevel().sendParticles(ParticleTypes.SOUL,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                35 + wave * 20, 1.4D, 1.0D, 1.4D, 0.06D);
        player.playNotifySound(SoundEvents.SCULK_SHRIEKER_SHRIEK,
                SoundSource.AMBIENT, 0.9F, 0.65F + wave * 0.2F);
        player.displayClientMessage(Component.translatable(
                "event.random_events.nightmare_realm.wave", wave + 1, WAVES), false);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int wave = state.data().getInt("wave");
        int alive = EventSupport.aliveTracked(player, state, "mob");

        if (alive == 0 && wave < WAVES - 1) {
            wave++;
            state.data().putInt("wave", wave);
            spawnWave(player, state, wave);
            alive = EventSupport.aliveTracked(player, state, "mob");
        }

        if (state.elapsedTicks() > 0 && state.elapsedTicks() % 160 == 0) {
            int pulse = (int) (state.elapsedTicks() / 160L) % 3;
            if (pulse == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 90, 0, false, true));
            } else if (pulse == 1) {
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 45, 0, false, true));
            } else {
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1, false, true));
            }
            player.serverLevel().sendParticles(ParticleTypes.ASH,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    24, 0.8D, 0.8D, 0.8D, 0.025D);
        }

        setBossProgress(Math.min(1.0F, (wave + (alive == 0 ? 1.0F : 0.0F)) / WAVES));
        if (state.elapsedTicks() % 20 == 0) {
            player.displayClientMessage(Component.translatable(
                    "event.random_events.nightmare_realm.progress",
                    Math.min(WAVES, wave + (alive == 0 ? 1 : 0)), WAVES), true);
        }
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.nightmare_realm.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return state.data().getInt("wave") >= WAVES - 1
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }

    @Override
    protected void onEpicCleanup(ServerPlayer player, EventState state) {
        EventSupport.restoreEffect(player, state, MobEffects.DARKNESS, "nightmare_darkness");
        EventSupport.restoreEffect(player, state, MobEffects.BLINDNESS, "nightmare_blindness");
        EventSupport.restoreEffect(player, state, MobEffects.WEAKNESS, "nightmare_weakness");
        super.onEpicCleanup(player, state);
    }
}