package dev.randomevents.event.epic.sky_pirates;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.effect.MobEffectInstance;import net.minecraft.world.effect.MobEffects;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class SkyPiratesEvent extends EpicEvent{
 public SkyPiratesEvent(){super("sky_pirates",7200,new ItemStack(Items.FIREWORK_ROCKET,64));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putDouble("height",p.getY());s.data().putInt("air",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(p.getY()>s.data().getDouble("height")+30)s.data().putInt("air",s.data().getInt("air")+1);if(s.elapsedTicks()%180==0&&s.elapsedTicks()>0){p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,120,0));p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,p.getX(),p.getY()+2,p.getZ(),30,1,1,1,0.02);}if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.sky_pirates.progress",s.data().getInt("air")/20,45),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("air")>=900;}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.SLOW_FALLING);}
}