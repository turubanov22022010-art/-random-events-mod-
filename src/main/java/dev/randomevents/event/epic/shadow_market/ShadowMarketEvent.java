package dev.randomevents.event.epic.shadow_market;
import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public final class ShadowMarketEvent extends EpicEvent {
 public ShadowMarketEvent(){super("shadow_market",6000,new ItemStack(Items.EMERALD,20));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("goldStart",count(p));}
 private int count(ServerPlayer p){int n=0;for(ItemStack x:p.getInventory().items)if(x.is(Items.GOLD_INGOT))n+=x.getCount();return n;}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){int paid=Math.max(0,s.data().getInt("goldStart")-count(p));if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.shadow_market.progress",paid,12),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("goldStart")-count(p)>=12;}
}