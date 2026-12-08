package dev.randomevents.event.epic.ant_colony;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import dev.randomevents.events.EventSupport;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.entity.EntityType;import net.minecraft.world.entity.Mob;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class AntColonyEvent extends EpicEvent{
 public AntColonyEvent(){super("ant_colony",9000,new ItemStack(Items.HONEYCOMB_BLOCK,12));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("wave",0);spawn(p,s,0);}
 private void spawn(ServerPlayer p,EventState s,int w){for(int i=0;i<4+w*2;i++){double a=i*Math.PI*2/(4+w*2);Mob ant=EventSupport.spawnMob(p,s,EntityType.SILVERFISH,p.getX()+Math.cos(a)*(8+w),p.getZ()+Math.sin(a)*(8+w));if(ant!=null)ant.setTarget(p);}}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){int w=s.data().getInt("wave");if(EventSupport.aliveTracked(p,s,"mob")==0&&w<2){s.data().putInt("wave",w+1);spawn(p,s,w+1);}}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("wave")==2&&EventSupport.aliveTracked(p,s,"mob")==0;}
}