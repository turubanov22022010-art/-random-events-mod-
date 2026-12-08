package dev.randomevents.event.epic.starfall;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class StarfallEvent extends EpicEvent{
 public StarfallEvent(){super("starfall",7200,new ItemStack(Items.NETHER_STAR,1));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("fragments",0);s.data().putDouble("originX",p.getX());s.data().putDouble("originZ",p.getZ());}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(s.elapsedTicks()%120==0&&s.elapsedTicks()>0){int n=s.data().getInt("fragments")+1;s.data().putInt("fragments",n);double a=n*2.399963D;double x=p.getX()+Math.cos(a)*7,z=p.getZ()+Math.sin(a)*7;p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.FIREWORK,p.getX(),p.getY()+12,p.getZ(),30,2,2,2,0.05);p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,x,p.getY()+0.5,z,20,0.8,0.5,0.8,0.03);}if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.starfall.progress",s.data().getInt("fragments"),6),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("fragments")>=6&&p.isAlive();}
}