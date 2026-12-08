package dev.randomevents.event.epic.architect_trial;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class ArchitectTrialEvent extends EpicEvent{
 public ArchitectTrialEvent(){super("architect_trial",9000,new ItemStack(Items.DIAMOND_BLOCK,8));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("materials",0);s.data().putInt("placed",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){int blocks=0;for(ItemStack stack:p.getInventory().items){if(stack.is(Items.COBBLESTONE)||stack.is(Items.OAK_PLANKS)||stack.is(Items.STONE_BRICKS))blocks+=stack.getCount();}s.data().putInt("materials",blocks);if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.architect_trial.progress",blocks,48),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("materials")>=48;}
}