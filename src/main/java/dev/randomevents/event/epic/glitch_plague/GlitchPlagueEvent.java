package dev.randomevents.event.epic.glitch_plague;
import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public final class GlitchPlagueEvent extends EpicEvent {
 public GlitchPlagueEvent(){super("glitch_plague",7200,new ItemStack(Items.GOLDEN_APPLE,6));}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){
  int pulse=(s.elapsedTicks()/160)%3;
  if(s.elapsedTicks()%160==0){if(pulse==0)p.addEffect(new MobEffectInstance(MobEffects.CONFUSION,100,0));else if(pulse==1)p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,80,0));else p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,1));}
  if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.glitch_plague.progress",Math.min(3,s.elapsedTicks()/160),3),true);
 }
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.elapsedTicks()>=3600&&p.isAlive();}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.CONFUSION);p.removeEffect(MobEffects.DARKNESS);p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);}
}