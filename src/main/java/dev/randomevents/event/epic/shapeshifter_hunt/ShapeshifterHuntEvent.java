package dev.randomevents.event.epic.shapeshifter_hunt;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.effect.MobEffectInstance;import net.minecraft.world.effect.MobEffects;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class ShapeshifterHuntEvent extends EpicEvent{
 public ShapeshifterHuntEvent(){super("shapeshifter_hunt",7200,new ItemStack(Items.PHANTOM_MEMBRANE,16));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("forms",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(s.elapsedTicks()>0&&s.elapsedTicks()%240==0){int n=s.data().getInt("forms")+1;s.data().putInt("forms",n);if(n%3==0)p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,80,0));else if(n%3==1)p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,120,1));else p.addEffect(new MobEffectInstance(MobEffects.JUMP,120,1));}if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.shapeshifter_hunt.progress",s.data().getInt("forms"),5),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("forms")>=5&&p.isAlive();}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.INVISIBILITY);p.removeEffect(MobEffects.MOVEMENT_SPEED);p.removeEffect(MobEffects.JUMP);}
}