package dev.randomevents.event.epic.neon_city;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.effect.MobEffectInstance;import net.minecraft.world.effect.MobEffects;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class NeonCityEvent extends EpicEvent{
 public NeonCityEvent(){super("neon_city",7200,new ItemStack(Items.GLOW_INK_SAC,32));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("night",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(!p.serverLevel().isDay())s.data().putInt("night",s.data().getInt("night")+1);if(s.elapsedTicks()%200==0&&s.elapsedTicks()>0){p.addEffect(new MobEffectInstance(MobEffects.GLOWING,100,0));p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.GLOW,p.getX(),p.getY()+1,p.getZ(),24,1,1,1,0.02);}if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.neon_city.progress",s.data().getInt("night")/20,90),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("night")>=1800;}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.GLOWING);}
}