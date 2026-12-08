package dev.randomevents.event.epic.ice_titan_thaw;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.effect.MobEffectInstance;import net.minecraft.world.effect.MobEffects;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class IceTitanThawEvent extends EpicEvent{
 public IceTitanThawEvent(){super("ice_titan_thaw",7200,new ItemStack(Items.BLUE_ICE,32));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("heat",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(p.isOnFire()||p.isInLava())s.data().putInt("heat",s.data().getInt("heat")+1);if(s.elapsedTicks()%200==0&&s.elapsedTicks()>0)p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,0));if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.ice_titan_thaw.progress",s.data().getInt("heat")/20,45),true);if(s.elapsedTicks()%40==0)p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE,p.getX(),p.getY()+1,p.getZ(),18,1,1,1,0.01);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("heat")>=900;}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);}
}