package dev.randomevents.item;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
public final class GearHeartItem extends Item{
 public GearHeartItem(Properties p){super(p);}
 @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){ItemStack s=p.getItemInHand(h);if(!l.isClientSide){p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,900,1));if(!p.getAbilities().instabuild)s.shrink(1);}return InteractionResultHolder.sidedSuccess(s,l.isClientSide);}
 @Override public UseAnim getUseAnimation(ItemStack s){return UseAnim.DRINK;}
}