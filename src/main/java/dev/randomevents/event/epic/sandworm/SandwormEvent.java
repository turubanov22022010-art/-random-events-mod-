package dev.randomevents.event.epic.sandworm;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import dev.randomevents.events.EventSupport;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.entity.EntityType;import net.minecraft.world.entity.Mob;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class SandwormEvent extends EpicEvent{
 public SandwormEvent(){super("sandworm",7200,new ItemStack(Items.TURTLE_SCUTE,8));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){Mob worm=EventSupport.spawnMob(p,s,EntityType.HOGLIN,p.getX()+10,p.getZ()+10);if(worm!=null){worm.setCustomName(net.minecraft.network.chat.Component.translatable("event.random_events.sandworm.name"));worm.setCustomNameVisible(true);worm.setTarget(p);worm.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(120);worm.setHealth(120);}}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
}