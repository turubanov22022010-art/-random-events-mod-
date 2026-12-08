package dev.randomevents.event.epic.mech_pilot;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.effect.MobEffectInstance;import net.minecraft.world.effect.MobEffects;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class MechPilotEvent extends EpicEvent{
 public MechPilotEvent(){super("mech_pilot",7200,new ItemStack(Items.IRON_BLOCK,32));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("flight",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(p.getAbilities().flying)s.data().putInt("flight",s.data().getInt("flight")+1);else if(s.elapsedTicks()%160==0)p.addEffect(new MobEffectInstance(MobEffects.JUMP,80,2));if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.mech_pilot.progress",s.data().getInt("flight")/20,30),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("flight")>=600;}
}