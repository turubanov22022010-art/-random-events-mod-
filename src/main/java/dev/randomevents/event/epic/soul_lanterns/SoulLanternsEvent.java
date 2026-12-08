package dev.randomevents.event.epic.soul_lanterns;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class SoulLanternsEvent extends EpicEvent{
 public SoulLanternsEvent(){super("soul_lanterns",7200,new ItemStack(Items.SOUL_LANTERN,16));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("lights",0);s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){double dx=p.getX()-s.data().getDouble("x"),dz=p.getZ()-s.data().getDouble("z");if(dx*dx+dz*dz>196){s.data().putInt("lights",s.data().getInt("lights")+1);s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL,p.getX(),p.getY()+1,p.getZ(),20,0.8,0.8,0.8,0.02);}if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.soul_lanterns.progress",s.data().getInt("lights"),5),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("lights")>=5;}
}