package dev.randomevents.event.epic.wishing_well;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class WishingWellEvent extends EpicEvent{
 public WishingWellEvent(){super("wishing_well",7200,new ItemStack(Items.EMERALD,32));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("offerings",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){int count=p.getInventory().countItem(Items.GOLD_INGOT);if(count>=s.data().getInt("lastGold")+4){s.data().putInt("offerings",s.data().getInt("offerings")+1);s.data().putInt("lastGold",count);}if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.wishing_well.progress",s.data().getInt("offerings"),3),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("offerings")>=3;}
}