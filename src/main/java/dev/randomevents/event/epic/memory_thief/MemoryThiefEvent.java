package dev.randomevents.event.epic.memory_thief;
import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public final class MemoryThiefEvent extends EpicEvent {
 public MemoryThiefEvent(){super("memory_thief",7200,new ItemStack(Items.EXPERIENCE_BOTTLE,24));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("xp",p.totalExperience);s.data().putInt("survived",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){
  int phase=(s.elapsedTicks()/240)%3;
  if(s.elapsedTicks()%240==0){p.addEffect(new MobEffectInstance(phase==0?MobEffects.BLINDNESS:phase==1?MobEffects.MINING_FATIGUE:MobEffects.WEAKNESS,100,0));}
  if(p.isAlive())s.data().putInt("survived",s.data().getInt("survived")+1);
  if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.memory_thief.progress",s.data().getInt("survived")/20,60),true);
 }
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("survived")>=1200;}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.BLINDNESS);p.removeEffect(MobEffects.MINING_FATIGUE);p.removeEffect(MobEffects.WEAKNESS);}
}