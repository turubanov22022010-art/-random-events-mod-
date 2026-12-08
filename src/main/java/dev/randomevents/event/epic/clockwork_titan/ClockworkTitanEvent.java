package dev.randomevents.event.epic.clockwork_titan;
import dev.randomevents.core.*;
import dev.randomevents.event.epic.EpicEvent;
import dev.randomevents.events.EventSupport;
import dev.randomevents.registry.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.level.BlockEvent;
public final class ClockworkTitanEvent extends EpicEvent{
 private static final int HEARTS=4;
 public ClockworkTitanEvent(){super("clockwork_titan",7200,()->new ItemStack(ModItems.GEAR_HEART.get()));}
 protected void onEpicStart(ServerPlayer p,EventState s){
  Mob m=EventSupport.spawnMob(p,s,ModEntities.CLOCKWORK_TITAN.get(),p.getX()+8,p.getZ()+8);
  if(!(m instanceof ClockworkTitan titan)){s.data().putBoolean("spawn_failed",true);return;}
  titan.setCustomName(Component.translatable("event.random_events.clockwork_titan.boss"));titan.setCustomNameVisible(true);titan.setYRot(p.getYRot()+180);titan.setTarget(p);titan.setInvulnerable(true);
  BlockPos o=BlockPos.containing(titan.getX(),titan.getY(),titan.getZ());
  BlockPos[] ps={o.offset(-1,2,1),o.offset(0,2,1),o.offset(-1,3,1),o.offset(0,3,1)};
  for(BlockPos pos:ps){BlockRollback.snapshot(p.serverLevel(),s,pos);p.serverLevel().setBlock(pos,ModBlocks.SPRING_HEART.get().defaultBlockState(),3);}
  s.data().putInt("spring_hearts_broken",0);s.data().putInt("attack_ticks",0);s.data().putInt("last_phase",0);
 }
 public static void onSpringHeartBroken(BlockEvent.BreakEvent e){
  if(!(e.getPlayer() instanceof ServerPlayer p)||!e.getState().is(ModBlocks.SPRING_HEART.get()))return;
  RandomEventsSavedData d=EventManager.data(p.serverLevel());if(!"clockwork_titan".equals(d.activeId()))return;
  EventState s=EventState.load(d.activeState());int n=Math.min(HEARTS,s.data().getInt("spring_hearts_broken")+1);s.data().putInt("spring_hearts_broken",n);d.setActive(d.activeId(),s.save());
  p.displayClientMessage(Component.translatable("event.random_events.clockwork_titan.hearts",n,HEARTS),true);
 }
 protected void onEpicTick(ServerPlayer p,EventState s){
  Entity e=EventSupport.tracked(p,s,"mob",0);if(!(e instanceof ClockworkTitan t)||!t.isAlive())return;
  int broken=s.data().getInt("spring_hearts_broken");t.setInvulnerable(broken<HEARTS);if(broken<HEARTS){setBossProgress(broken/(float)HEARTS);return;}
  float hp=t.getHealth()/t.getMaxHealth();int phase=hp>2F/3F?0:hp>1F/3F?1:2;
  if(phase!=s.data().getInt("last_phase")){s.data().putInt("last_phase",phase);t.phaseAnimation();t.playSound(SoundEvents.ANVIL_LAND,1.5F,.65F+phase*.22F);ServerLevel l=p.serverLevel();l.sendParticles(ParticleTypes.CRIT,t.getX(),t.getY()+2,t.getZ(),55,1.3,1,1.3,.12);l.sendParticles(ParticleTypes.FLAME,t.getX(),t.getY()+1,t.getZ(),24,1,.7,1,.04);}
  int ticks=s.data().getInt("attack_ticks")+1;s.data().putInt("attack_ticks",ticks);int cd=phase==0?58:phase==1?43:30;
  if(ticks>=cd){s.data().putInt("attack_ticks",0);t.attackAnimation();double radius=phase==0?3.4:phase==1?5:6.5;if(t.distanceToSqr(p)<=radius*radius){p.hurt(t.damageSources().mobAttack(t),phase==0?8:phase==1?11:14);p.knockback(phase==2?1.45:.9,t.getX()-p.getX(),t.getZ()-p.getZ());}p.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK,t.getX(),t.getY()+.5,t.getZ(),18+phase*8,radius*.35,.15,radius*.35,0);}
  setBossProgress(hp);
 }
 protected Component stageTitle(int stage){return Component.translatable("event.random_events.clockwork_titan.stage."+(stage+1));}
 protected boolean objectiveCompleted(ServerPlayer p,EventState s){return !s.data().getBoolean("spawn_failed")&&s.data().getInt("spring_hearts_broken")>=HEARTS&&EventSupport.aliveTracked(p,s,"mob")==0;}
}