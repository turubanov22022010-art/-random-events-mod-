package dev.randomevents.event.epic.bone_garden;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import dev.randomevents.events.EventSupport;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.entity.EntityType;import net.minecraft.world.entity.Mob;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class BoneGardenEvent extends EpicEvent{
 public BoneGardenEvent(){super("bone_garden",7200,new ItemStack(Items.BONE_BLOCK,16));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("wave",0);spawn(p,s,0);}
 private void spawn(ServerPlayer p,EventState s,int w){for(int i=0;i<2+w;i++){double a=i*Math.PI*2/(2+w);Mob m=EventSupport.spawnMob(p,s,EntityType.SKELETON,p.getX()+Math.cos(a)*11,p.getZ()+Math.sin(a)*11);if(m!=null)m.setTarget(p);}}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){int w=s.data().getInt("wave");if(EventSupport.aliveTracked(p,s,"mob")==0&&w<2){s.data().putInt("wave",w+1);spawn(p,s,w+1);}}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("wave")==2&&EventSupport.aliveTracked(p,s,"mob")==0;}
}