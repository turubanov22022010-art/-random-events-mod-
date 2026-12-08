package dev.randomevents.event.epic.silent_apocalypse;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.effect.MobEffectInstance;import net.minecraft.world.effect.MobEffects;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class SilentApocalypseEvent extends EpicEvent{
 public SilentApocalypseEvent(){super("silent_apocalypse",7200,new ItemStack(Items.TOTEM_OF_UNDYING,1));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("survival",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(s.elapsedTicks()%160==0&&s.elapsedTicks()>0){p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,80,0));p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,120,0));p.playNotifySound(net.minecraft.sounds.SoundEvents.AMBIENT_CAVE.value(),net.minecraft.sounds.SoundSource.AMBIENT,0.8F,0.6F);}if(p.isAlive())s.data().putInt("survival",s.data().getInt("survival")+1);if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.silent_apocalypse.progress",s.data().getInt("survival")/20,90),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("survival")>=1800;}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.DARKNESS);p.removeEffect(MobEffects.WEAKNESS);}
}