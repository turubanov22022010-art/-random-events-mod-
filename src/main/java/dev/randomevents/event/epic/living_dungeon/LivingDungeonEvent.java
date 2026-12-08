package dev.randomevents.event.epic.living_dungeon;

import dev.randomevents.core.BlockRollback;
import dev.randomevents.core.EventManager;
import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEventsSavedData;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.event.epic.guardian.EpicGuardianEntity;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.ModBlocks;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Break the three dungeon seals and defeat its sentinel through three escalating waves. */
public final class LivingDungeonEvent extends EpicEvent {
    private static final int SEALS = 3;
    private static final int WAVES = 3;

    public LivingDungeonEvent() {
        super("living_dungeon", 9000, () -> new ItemStack(ModItems.DUNGEON_KEY.get(), 2));
    }

    @Override
    protected void onEpicStart(ServerPlayer player, EventState state) {
        BlockPos center = player.blockPosition();
        BlockPos[] seals = {
                center.offset(6, 1, 0), center.offset(-6, 1, 0), center.offset(0, 1, 6)
        };
        for (BlockPos pos : seals) {
            BlockRollback.snapshot(player.serverLevel(), state, pos);
            player.serverLevel().setBlock(pos, ModBlocks.DUNGEON_SEAL.get().defaultBlockState(), 3);
        }
        state.data().putInt("seals_broken", 0);
        state.data().putInt("wave", 0);
        state.data().putInt("attack_ticks", 0);
        spawnWave(player, state, 0);
    }

    private void spawnWave(ServerPlayer player, EventState state, int wave) {
        Mob mob = EventSupport.spawnMob(player, state, ModEntities.DUNGEON_SENTINEL.get(),
                player.getX() + 8 + wave * 2, player.getZ() - 7);
        if (!(mob instanceof EpicGuardianEntity sentinel)) {
            state.data().putBoolean("spawn_failed", true);
            return;
        }
        double maxHealth = 90 + wave * 45;
        sentinel.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
        sentinel.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(9 + wave * 4);
        sentinel.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.28 + wave * 0.035);
        sentinel.setHealth((float) maxHealth);
        sentinel.setInvulnerable(true);
        sentinel.setTarget(player);
        sentinel.setPhase(wave);
        sentinel.setCustomName(Component.translatable("event.random_events.living_dungeon.guardian", wave + 1));
        sentinel.setCustomNameVisible(true);
        state.data().putInt("current_mob_index", state.data().getInt("mobCount") - 1);
        state.data().putInt("attack_ticks", 0);
        player.serverLevel().sendParticles(ParticleTypes.POOF,
                sentinel.getX(), sentinel.getY() + 1, sentinel.getZ(), 28 + wave * 12, 0.8, 1, 0.8, 0.04);
        sentinel.playSound(SoundEvents.DEEPSLATE_BREAK, 1.4F, 0.55F + wave * 0.2F);
    }

    public static void onSealBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)
                || !event.getState().is(ModBlocks.DUNGEON_SEAL.get())) return;
        RandomEventsSavedData saved = EventManager.data(player.serverLevel());
        if (!"living_dungeon".equals(saved.activeId())) return;
        EventState state = EventState.load(saved.activeState());
        int broken = Math.min(SEALS, state.data().getInt("seals_broken") + 1);
        state.data().putInt("seals_broken", broken);
        saved.setActive(saved.activeId(), state.save());
        player.displayClientMessage(Component.translatable(
                "event.random_events.living_dungeon.seals", broken, SEALS), true);
    }

    @Override
    protected void onEpicTick(ServerPlayer player, EventState state) {
        int sealsBroken = state.data().getInt("seals_broken");
        Entity current = EventSupport.tracked(player, state, "mob", state.data().getInt("current_mob_index"));

        if (sealsBroken < SEALS) {
            if (current instanceof Mob mob) mob.setInvulnerable(true);
            setBossProgress(sealsBroken / (float) SEALS);
            if (state.elapsedTicks() % 30 == 0) {
                BlockPos pos = player.blockPosition();
                player.serverLevel().sendParticles(ParticleTypes.SMOKE,
                        pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 10, 1.2, 0.5, 1.2, 0.01);
            }
            return;
        }

        if (current instanceof Mob mob && mob.isAlive()) {
            mob.setInvulnerable(false);
            if (current instanceof EpicGuardianEntity sentinel) {
                int wave = state.data().getInt("wave");
                int ticks = state.data().getInt("attack_ticks") + 1;
                state.data().putInt("attack_ticks", ticks);
                int cooldown = 72 - wave * 16;
                if (ticks >= cooldown) {
                    state.data().putInt("attack_ticks", 0);
                    sentinel.attackAnimation();
                    double radius = 3.2 + wave * 1.1;
                    if (sentinel.distanceToSqr(player) <= radius * radius) {
                        player.hurt(sentinel.damageSources().mobAttack(sentinel), 8.0F + wave * 3.5F);
                        player.knockback(0.75 + wave * 0.25, sentinel.getX() - player.getX(), sentinel.getZ() - player.getZ());
                    }
                    player.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK,
                            sentinel.getX(), sentinel.getY() + 0.5, sentinel.getZ(),
                            14 + wave * 8, radius * 0.3, 0.15, radius * 0.3, 0);
                }
                setBossProgress(((WAVES - 1 - wave) + sentinel.getHealth() / sentinel.getMaxHealth()) / WAVES);
            }
            return;
        }

        int wave = state.data().getInt("wave");
        if (wave < WAVES - 1) {
            int next = wave + 1;
            state.data().putInt("wave", next);
            spawnWave(player, state, next);
            player.displayClientMessage(Component.translatable(
                    "event.random_events.living_dungeon.wave", next + 1, WAVES), false);
        }
    }

    @Override
    protected Component stageTitle(int stage) {
        return Component.translatable("event.random_events.living_dungeon.stage." + (stage + 1));
    }

    @Override
    protected boolean objectiveCompleted(ServerPlayer player, EventState state) {
        return !state.data().getBoolean("spawn_failed")
                && state.data().getInt("seals_broken") >= SEALS
                && state.data().getInt("wave") == WAVES - 1
                && EventSupport.aliveTracked(player, state, "mob") == 0;
    }
}
