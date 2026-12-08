package dev.randomevents.event.epic.spore_blight;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.effect.MobEffectInstance;import net.minecraft.world.effect.MobEffects;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class SporeBlightEvent extends EpicEvent{
 public SporeBlightEvent(){super("spore_blight",7200,new ItemStack(Items.GOLDEN_CARROT,24));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("cleanse",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){int stage=(s.elapsedTicks()/300)%3;if(s.elapsedTicks()%300==0&&s.elapsedTicks()>0){if(stage==0)p.addEffect(new MobEffectInstance(MobEffects.POISON,100,0));else if(stage==1)p.addEffect(new MobEffectInstance(MobEffects.HUNGER,120,1));else p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,120,0));}if(p.getFoodData().getFoodLevel()>=18)s.data().putInt("cleanse",s.data().getInt("cleanse")+1);if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.spore_blight.progress",s.data().getInt("cleanse")/20,45),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.elapsedTicks()>=3600&&s.data().getInt("cleanse")>=900;}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.POISON);p.removeEffect(MobEffects.HUNGER);p.removeEffect(MobEffects.WEAKNESS);}
}