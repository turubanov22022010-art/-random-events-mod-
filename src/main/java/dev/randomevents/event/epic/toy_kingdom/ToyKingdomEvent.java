package dev.randomevents.event.epic.toy_kingdom;
import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public final class ToyKingdomEvent extends EpicEvent {
 public ToyKingdomEvent(){super("toy_kingdom",7200,new ItemStack(Items.RABBIT_FOOT,16));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){for(int i=0;i<5;i++){double a=i*Math.PI*2/5;Mob toy=EventSupport.spawnMob(p,s,EntityType.RABBIT,p.getX()+Math.cos(a)*10,p.getZ()+Math.sin(a)*10);if(toy!=null){toy.setCustomName(net.minecraft.network.chat.Component.translatable("event.random_events.toy_kingdom.toy"));toy.setCustomNameVisible(true);toy.setTarget(p);}}}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.toy_kingdom.progress",5-EventSupport.aliveTracked(p,s,"mob"),5),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
}