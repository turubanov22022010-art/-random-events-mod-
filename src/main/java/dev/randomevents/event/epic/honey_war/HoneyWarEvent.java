package dev.randomevents.event.epic.honey_war;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class HoneyWarEvent extends EpicEvent{
 public HoneyWarEvent(){super("honey_war",7200,new ItemStack(Items.HONEY_BLOCK,16));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("honey",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(p.getInventory().countItem(Items.HONEY_BOTTLE)>0)s.data().putInt("honey",Math.max(s.data().getInt("honey"),p.getInventory().countItem(Items.HONEY_BOTTLE)));if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.honey_war.progress",s.data().getInt("honey"),8),true);if(s.elapsedTicks()%100==0)p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.FALLING_HONEY,p.getX(),p.getY()+1,p.getZ(),12,1,1,1,0.01);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("honey")>=8;}
}