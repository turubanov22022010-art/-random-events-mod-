package dev.randomevents.event.epic.crystal_resonance;
import dev.randomevents.core.EventState;import dev.randomevents.event.epic.EpicEvent;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;
public final class CrystalResonanceEvent extends EpicEvent{
 public CrystalResonanceEvent(){super("crystal_resonance",7200,new ItemStack(Items.AMETHYST_BLOCK,24));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("tones",0);}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){if(s.elapsedTicks()>0&&s.elapsedTicks()%300==0){s.data().putInt("tones",s.data().getInt("tones")+1);p.playNotifySound(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,net.minecraft.sounds.SoundSource.PLAYERS,1.0F,0.5F+s.data().getInt("tones")*0.2F);p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.NOTE,p.getX(),p.getY()+1,p.getZ(),16,1,1,1,0.1);}if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.crystal_resonance.progress",s.data().getInt("tones"),3),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("tones")>=3&&p.isAlive();}
}