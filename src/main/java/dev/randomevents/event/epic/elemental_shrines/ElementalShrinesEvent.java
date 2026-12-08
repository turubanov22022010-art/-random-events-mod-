package dev.randomevents.event.epic.elemental_shrines;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.effect.MobEffectInstance;import net.minecraft.world.effect.MobEffects;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class ElementalShrinesEvent extends EpicEvent{
 public ElementalShrinesEvent(){super("elemental_shrines",9000,new ItemStack(Items.ECHO_SHARD,8));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("shrines",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){int stage=Math.min(3,s.elapsedTicks()/450);if(stage>s.data().getInt("shrines")){s.data().putInt("shrines",stage);if(stage==1)p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,300,0));else if(stage==2)p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,300,0));else if(stage==3)p.addEffect(new MobEffectInstance(MobEffects.JUMP,300,1));}if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.elemental_shrines.progress",s.data().getInt("shrines"),3),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("shrines")>=3&&p.isAlive();}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.FIRE_RESISTANCE);p.removeEffect(MobEffects.WATER_BREATHING);p.removeEffect(MobEffects.JUMP);}
}