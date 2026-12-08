package dev.randomevents.event.epic.sky_whale;
import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public final class SkyWhaleEvent extends EpicEvent {
 public SkyWhaleEvent(){super("sky_whale",7200,new ItemStack(Items.PHANTOM_MEMBRANE,12));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putDouble("startY",p.getY());s.data().putInt("highTicks",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){
  if(p.getY()>=Math.max(120.0D,s.data().getDouble("startY")+48.0D))s.data().putInt("highTicks",s.data().getInt("highTicks")+1);
  if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.sky_whale.progress",s.data().getInt("highTicks")/20,30),true);
  if(s.elapsedTicks()%40==0)p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,p.getX(),p.getY()+5,p.getZ(),16,2,1,2,0.01);
 }
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("highTicks")>=600;}
}