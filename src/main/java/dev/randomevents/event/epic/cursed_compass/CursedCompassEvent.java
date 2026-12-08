package dev.randomevents.event.epic.cursed_compass;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class CursedCompassEvent extends EpicEvent{
 public CursedCompassEvent(){super("cursed_compass",7200,new ItemStack(Items.COMPASS,1));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());s.data().putInt("checkpoints",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){double dx=p.getX()-s.data().getDouble("x"),dz=p.getZ()-s.data().getDouble("z");if(dx*dx+dz*dz>625){s.data().putInt("checkpoints",s.data().getInt("checkpoints")+1);s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());}if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.cursed_compass.progress",s.data().getInt("checkpoints"),4),true);if(s.elapsedTicks()%100==0)p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.WITCH,p.getX(),p.getY()+1,p.getZ(),16,1,1,1,0.02);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("checkpoints")>=4;}
}