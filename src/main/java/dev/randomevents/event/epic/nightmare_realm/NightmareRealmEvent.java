package dev.randomevents.event.epic.nightmare_realm;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.effect.MobEffectInstance;import net.minecraft.world.effect.MobEffects;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class NightmareRealmEvent extends EpicEvent{
 public NightmareRealmEvent(){super("nightmare_realm",7200,new ItemStack(Items.ECHO_SHARD,16));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("resist",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){int phase=(s.elapsedTicks()/180)%3;if(s.elapsedTicks()%180==0){if(phase==0)p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,100,0));else if(phase==1)p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,60,0));else p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,120,1));}if(p.isAlive())s.data().putInt("resist",s.data().getInt("resist")+1);if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.nightmare_realm.progress",s.data().getInt("resist")/20,90),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("resist")>=1800;}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.DARKNESS);p.removeEffect(MobEffects.BLINDNESS);p.removeEffect(MobEffects.WEAKNESS);}
}