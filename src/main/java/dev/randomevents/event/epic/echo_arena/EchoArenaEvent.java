package dev.randomevents.event.epic.echo_arena;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import dev.randomevents.events.EventSupport;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.entity.EntityType;import net.minecraft.world.entity.Mob;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class EchoArenaEvent extends EpicEvent{
 public EchoArenaEvent(){super("echo_arena",9000,new ItemStack(Items.DIAMOND_SWORD,1));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("wave",0);spawn(p,s,0);}
 private void spawn(ServerPlayer p,EventState s,int w){int n=3+w;for(int i=0;i<n;i++){double a=Math.PI*2*i/n;Mob m=EventSupport.spawnMobAny(p,s,w==2?EntityType.STRAY:EntityType.SKELETON,p.getX()+Math.cos(a)*(9+w),p.getZ()+Math.sin(a)*(9+w));if(m!=null)m.setTarget(p);}}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){int w=s.data().getInt("wave");if(EventSupport.aliveTracked(p,s,"mob")==0&&w<2){s.data().putInt("wave",w+1);spawn(p,s,w+1);p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.echo_arena.wave",w+2,3),false);}}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("wave")==2&&EventSupport.aliveTracked(p,s,"mob")==0;}
}