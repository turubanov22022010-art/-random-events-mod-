package dev.randomevents.event.epic.puppet_master;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import dev.randomevents.events.EventSupport;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.entity.EntityType;import net.minecraft.world.entity.Mob;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class PuppetMasterEvent extends EpicEvent{
 public PuppetMasterEvent(){super("puppet_master",7200,new ItemStack(Items.STRING,48));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){for(int i=0;i<3;i++){double a=i*Math.PI*2/3;Mob puppet=EventSupport.spawnMob(p,s,EntityType.STRAY,p.getX()+Math.cos(a)*13,p.getZ()+Math.sin(a)*13);if(puppet!=null){puppet.setCustomName(net.minecraft.network.chat.Component.translatable("event.random_events.puppet_master.puppet"));puppet.setCustomNameVisible(true);puppet.setTarget(p);}}}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.puppet_master.progress",3-EventSupport.aliveTracked(p,s,"mob"),3),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
}