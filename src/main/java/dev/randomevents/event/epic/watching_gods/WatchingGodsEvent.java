package dev.randomevents.event.epic.watching_gods;
import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public final class WatchingGodsEvent extends EpicEvent {
 public WatchingGodsEvent(){super("watching_gods",7200,new ItemStack(Items.TOTEM_OF_UNDYING,1));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("travel",0);s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(s.elapsedTicks()%200==0&&s.elapsedTicks()>0)p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,60,0));double dx=p.getX()-s.data().getDouble("x"),dz=p.getZ()-s.data().getDouble("z");if(dx*dx+dz*dz>144){s.data().putInt("travel",s.data().getInt("travel")+1);s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());}if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.watching_gods.progress",s.data().getInt("travel"),4),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("travel")>=4&&p.isAlive();}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.DARKNESS);}
}