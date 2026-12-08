package dev.randomevents.event.epic.tidal_wave;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.effect.MobEffectInstance;import net.minecraft.world.effect.MobEffects;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class TidalWaveEvent extends EpicEvent{
 public TidalWaveEvent(){super("tidal_wave",7200,new ItemStack(Items.HEART_OF_THE_SEA,1));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("swim",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(p.isInWaterOrBubble())s.data().putInt("swim",s.data().getInt("swim")+1);if(s.elapsedTicks()%180==0&&s.elapsedTicks()>0)p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE,100,0));if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.tidal_wave.progress",s.data().getInt("swim")/20,90),true);if(s.elapsedTicks()%40==0)p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.BUBBLE,p.getX(),p.getY()+1,p.getZ(),16,1,1,1,0.02);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("swim")>=1800;}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.DOLPHINS_GRACE);}
}