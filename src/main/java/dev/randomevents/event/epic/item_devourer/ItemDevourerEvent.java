package dev.randomevents.event.epic.item_devourer;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class ItemDevourerEvent extends EpicEvent{
 public ItemDevourerEvent(){super("item_devourer",7200,new ItemStack(Items.DIAMOND,12));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("blocks",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(p.getMainHandItem().isEmpty())s.data().putInt("blocks",s.data().getInt("blocks")+1);if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.item_devourer.progress",s.data().getInt("blocks")/20,45),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("blocks")>=900;}
}