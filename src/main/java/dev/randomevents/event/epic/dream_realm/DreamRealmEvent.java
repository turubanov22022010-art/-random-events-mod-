package dev.randomevents.event.epic.dream_realm;
import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public final class DreamRealmEvent extends EpicEvent {
 public DreamRealmEvent(){super("dream_realm",7200,new ItemStack(Items.AMETHYST_SHARD,24));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());s.data().putInt("dreamSteps",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){
  if(s.elapsedTicks()%240==0&&s.elapsedTicks()>0){s.data().putInt("dreamSteps",s.data().getInt("dreamSteps")+1);p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,160,0));}
  if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.dream_realm.progress",s.data().getInt("dreamSteps"),3),true);
  if(s.elapsedTicks()%40==0)p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,p.getX(),p.getY()+1,p.getZ(),8,0.6,0.6,0.6,0.01);
 }
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("dreamSteps")>=3&&p.isAlive();}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.SLOW_FALLING);}
}