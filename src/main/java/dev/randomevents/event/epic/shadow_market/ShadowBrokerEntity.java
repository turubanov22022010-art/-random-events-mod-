package dev.randomevents.event.epic.shadow_market;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;

public final class ShadowBrokerEntity extends Monster implements GeoEntity {
    private final AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);
    private int goldPaid;
    private boolean tradeOpen;

    public ShadowBrokerEntity(EntityType<? extends ShadowBrokerEntity> type, Level level) {
        super(type, level);
        xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void registerGoals() {
        // The broker is a stationary event NPC; it never attacks or wanders away.
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!tradeOpen || !held.is(Items.GOLD_INGOT) || goldPaid >= 12) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide) {
            if (!player.getAbilities().instabuild) held.shrink(1);
            goldPaid++;
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "event.random_events.shadow_market.paid", goldPaid, 12), true);
            playSound(net.minecraft.sounds.SoundEvents.VILLAGER_YES, 0.8F, 0.8F + goldPaid * 0.015F);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    public void setTradeOpen(boolean value) { tradeOpen = value; }
    public int getGoldPaid() { return goldPaid; }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GoldPaid", goldPaid);
        tag.putBoolean("TradeOpen", tradeOpen);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        goldPaid = Math.max(0, Math.min(12, tag.getInt("GoldPaid")));
        tradeOpen = tag.getBoolean("TradeOpen");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 4,
                state -> state.setAndContinue(state.isMoving()
                        ? RawAnimation.begin().thenLoop("animation.shadow_broker.walk")
                        : RawAnimation.begin().thenLoop("animation.shadow_broker.idle")))
                .triggerableAnim("attack", RawAnimation.begin().thenPlay("animation.shadow_broker.attack"))
                .triggerableAnim("phase_change", RawAnimation.begin().thenPlay("animation.shadow_broker.phase_change")));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
