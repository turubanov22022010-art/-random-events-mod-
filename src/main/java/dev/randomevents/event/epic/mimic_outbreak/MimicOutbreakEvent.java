package dev.randomevents.event.epic.mimic_outbreak;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import dev.randomevents.events.EventSupport;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.entity.EntityType;import net.minecraft.world.entity.Mob;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class MimicOutbreakEvent extends EpicEvent{
 public MimicOutbreakEvent(){super("mimic_outbreak",7200,new ItemStack(Items.CHEST,8));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){for(int i=0;i<6;i++){double a=i*Math.PI/3;Mob mimic=EventSupport.spawnMob(p,s,EntityType.SILVERFISH,p.getX()+Math.cos(a)*10,p.getZ()+Math.sin(a)*10);if(mimic!=null){mimic.setCustomName(net.minecraft.network.chat.Component.translatable("event.random_events.mimic_outbreak.mimic"));mimic.setCustomNameVisible(true);mimic.setTarget(p);}}}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
}