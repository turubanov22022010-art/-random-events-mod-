package dev.randomevents.event.epic.storm_caller;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class StormCallerEvent extends EpicEvent{
 public StormCallerEvent(){super("storm_caller",7200,new ItemStack(Items.LIGHTNING_ROD,8));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("stormTicks",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(p.serverLevel().isRaining())s.data().putInt("stormTicks",s.data().getInt("stormTicks")+1);if(s.elapsedTicks()%20==0){p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.storm_caller.progress",s.data().getInt("stormTicks")/20,90),true);if(s.data().getInt("stormTicks")%400==0)p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,p.getX(),p.getY()+1,p.getZ(),24,2,1,2,0.08);}}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("stormTicks")>=1800;}
}