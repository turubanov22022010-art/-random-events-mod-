package dev.randomevents.event.epic.ent_march;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class EntMarchEvent extends EpicEvent{
 public EntMarchEvent(){super("ent_march",7200,new ItemStack(Items.OAK_SAPLING,64));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());s.data().putInt("march",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){double dx=p.getX()-s.data().getDouble("x"),dz=p.getZ()-s.data().getDouble("z");int d=(int)Math.sqrt(dx*dx+dz*dz);if(d>0)s.data().putInt("march",s.data().getInt("march")+d);s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());if(s.elapsedTicks()%100==0)p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER,p.getX(),p.getY()+1,p.getZ(),12,1,1,1,0.02);if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.ent_march.progress",s.data().getInt("march"),1800),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("march")>=1800;}
}