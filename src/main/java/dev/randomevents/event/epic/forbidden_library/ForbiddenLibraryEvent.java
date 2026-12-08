package dev.randomevents.event.epic.forbidden_library;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.effect.MobEffectInstance;import net.minecraft.world.effect.MobEffects;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class ForbiddenLibraryEvent extends EpicEvent{
 public ForbiddenLibraryEvent(){super("forbidden_library",7200,new ItemStack(Items.ENCHANTED_BOOK,3));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("pages",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(s.elapsedTicks()%300==0&&s.elapsedTicks()>0){s.data().putInt("pages",s.data().getInt("pages")+1);p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,60,0));p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.ENCHANT,p.getX(),p.getY()+1,p.getZ(),40,1,1,1,0.02);}if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.forbidden_library.progress",s.data().getInt("pages"),3),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("pages")>=3&&p.isAlive();}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.BLINDNESS);}
}