package dev.randomevents.event.epic.paper_guardians;
import dev.randomevents.core.EventState;
import dev.randomevents.event.epic.EpicEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public final class PaperGuardiansEvent extends EpicEvent {
 public PaperGuardiansEvent(){super("paper_guardians",7200,new ItemStack(Items.PAPER,64));}
 @Override protected void onEpicStart(ServerPlayer p,EventState s){s.data().putInt("steps",0);s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());}
 @Override protected void onEpicTick(ServerPlayer p,EventState s){double dx=p.getX()-s.data().getDouble("x"),dz=p.getZ()-s.data().getDouble("z");if(dx*dx+dz*dz>100){s.data().putInt("steps",s.data().getInt("steps")+1);s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());}if(s.elapsedTicks()%240==0&&s.elapsedTicks()>0)p.addEffect(new MobEffectInstance(MobEffects.LEVITATION,30,0));if(s.elapsedTicks()%20==0)p.displayClientMessage(net.minecraft.network.chat.Component.translatable("event.random_events.paper_guardians.progress",s.data().getInt("steps"),5),true);}
 @Override protected boolean objectiveCompleted(ServerPlayer p,EventState s){return s.data().getInt("steps")>=5;}
 @Override protected void onEpicCleanup(ServerPlayer p,EventState s){p.removeEffect(MobEffects.LEVITATION);}
}