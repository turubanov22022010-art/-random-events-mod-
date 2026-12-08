package dev.randomevents.event.epic.blood_moon_hunt;
import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public final class BloodMoonHuntEvent extends EpicEvent {
 public BloodMoonHuntEvent(){super("blood_moon_hunt",7200,new ItemStack(Items.NETHERITE_SCRAP,4));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("wave",0);spawn(p,s,0);}
 private void spawn(ServerPlayer p,EventState s,int w){for(int i=0;i<3+w;i++){double a=i*Math.PI*2/(3+w);Mob m=EventSupport.spawnMobAny(p,s,w==2?EntityType.HUSK:EntityType.ZOMBIE,p.getX()+Math.cos(a)*12,p.getZ()+Math.sin(a)*12);if(m!=null)m.setTarget(p);}}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){int w=s.data().getInt("wave");if(EventSupport.aliveTracked(p,s,"mob")==0&&w<2){s.data().putInt("wave",w+1);spawn(p,s,w+1);p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.blood_moon_hunt.wave",w+2,3),false);}}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("wave")==2&&EventSupport.aliveTracked(p,s,"mob")==0;}
}