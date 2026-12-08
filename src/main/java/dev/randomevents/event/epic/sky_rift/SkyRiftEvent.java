package dev.randomevents.event.epic.sky_rift;
import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public final class SkyRiftEvent extends EpicEvent {
 public SkyRiftEvent(){super("sky_rift",7200,new ItemStack(Items.END_CRYSTAL,2));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("anchors",0);s.data().putDouble("baseY",p.getY());}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(s.elapsedTicks()%300==0&&s.elapsedTicks()>0){s.data().putInt("anchors",s.data().getInt("anchors")+1);p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL,p.getX(),p.getY()+4,p.getZ(),80,2,2,2,0.12);p.playNotifySound(net.minecraft.sounds.SoundEvents.END_PORTAL_FRAME_FILL,net.minecraft.sounds.SoundSource.PLAYERS,0.8F,1.0F);}if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.sky_rift.progress",s.data().getInt("anchors"),3),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("anchors")>=3&&p.getY()>s.data().getDouble("baseY")+8;}
}