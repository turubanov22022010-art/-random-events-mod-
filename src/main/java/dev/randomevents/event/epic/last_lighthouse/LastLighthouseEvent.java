package dev.randomevents.event.epic.last_lighthouse;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class LastLighthouseEvent extends EpicEvent{
 public LastLighthouseEvent(){super("last_lighthouse",7200,new ItemStack(Items.BEACON,1));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putDouble("height",p.getY());s.data().putInt("watch",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(p.getY()>=Math.max(100,s.data().getDouble("height")+20))s.data().putInt("watch",s.data().getInt("watch")+1);if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.last_lighthouse.progress",s.data().getInt("watch")/20,60),true);if(s.elapsedTicks()%100==0)p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,p.getX(),p.getY()+3,p.getZ(),30,1,1,1,0.02);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("watch")>=1200;}
}