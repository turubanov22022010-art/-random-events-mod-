package dev.randomevents.events;

import dev.randomevents.core.EventRegistry;
import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEvent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/** Fourth content batch. Objectives are server-authoritative and all spawned entities are tracked. */
public final class BatchFourEvents {
    private BatchFourEvents() {}
    public static void registerAll() {
        EventRegistry.register(new EndermanPurge());
        EventRegistry.register(new WitchesBargain());
        EventRegistry.register(new GuardianAmbush());
        EventRegistry.register(new PiglinRevolt());
        EventRegistry.register(new SkeletonCrossfire());
        EventRegistry.register(new RelicRecovery());
        EventRegistry.register(new BeaconCircuit());
        EventRegistry.register(new HeartbeatTrial());
        EventRegistry.register(new CompassDrift());
        EventRegistry.register(new StaminaRun());
    }
    private abstract static class Challenge implements RandomEvent {
        private final String id; private final int seconds;
        Challenge(String id,int seconds){this.id=id;this.seconds=seconds;}
        @Override public final String id(){return id;}
        @Override public final String translationKey(){return "event.random_events."+id;}
        @Override public final int durationTicks(){return seconds*20;}
        @Override public void onStart(ServerPlayer p,EventState s){p.playNotifySound(SoundEvents.BEACON_ACTIVATE,SoundSource.PLAYERS,0.75F,1.0F);}
        @Override public void onCleanup(ServerPlayer p,EventState s){EventSupport.discardTracked(p,s);}
        protected void announce(ServerPlayer p,String key){p.displayClientMessage(Component.translatable(key),false);}
        protected void reward(ServerPlayer p,ItemStack stack){if(!p.getInventory().add(stack))p.drop(stack,false);}
        protected void ring(ServerPlayer p,EventState s,EntityType<? extends Mob> type,int count,double radius){
            for(int i=0;i<count;i++){
                double a=Math.PI*2.0D*i/count;
                Mob m=EventSupport.spawnMob(p,s,type,p.getX()+Math.cos(a)*radius,p.getZ()+Math.sin(a)*radius);
                if(m!=null)m.setTarget(p);
            }
        }
    }

    /** Endermen form a perimeter and must all be defeated. */
    private static final class EndermanPurge extends Challenge{
        EndermanPurge(){super("enderman_purge",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.ENDERMAN,4,14.0D);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.enderman_purge.success":"event.random_events.enderman_purge.failed");
            if(ok)reward(p,new ItemStack(Items.ENDER_PEARL,4));
        }
    }

    /** The named witch is the objective; spiders are distractions, not alternate victory conditions. */
    private static final class WitchesBargain extends Challenge{
        WitchesBargain(){super("witches_bargain",125);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);
            Mob witch=EventSupport.spawnMob(p,s,EntityType.WITCH,p.getX()+15.0D,p.getZ()+3.0D);
            if(witch==null){s.data().putBoolean("spawnFailed",true);return;}
            witch.setTarget(p);witch.setCustomName(Component.translatable("event.random_events.witches_bargain.target"));
            witch.setCustomNameVisible(true);EventSupport.track(s,witch,"boss");
            for(int i=0;i<2;i++){Mob spider=EventSupport.spawnMob(p,s,EntityType.SPIDER,p.getX()-12.0D,p.getZ()+i*5.0D);if(spider!=null)spider.setTarget(p);}
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            Entity target=EventSupport.tracked(p,s,"boss",0);
            if(!s.data().getBoolean("spawnFailed")&&(target==null||!target.isAlive()))s.data().putBoolean("defeated",true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getBoolean("defeated");}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=s.data().getBoolean("defeated")&&!s.data().getBoolean("spawnFailed");
            announce(p,ok?"event.random_events.witches_bargain.success":"event.random_events.witches_bargain.failed");
            if(ok)reward(p,new ItemStack(Items.GLASS_BOTTLE,6));
        }
    }

    /** Guardians attack from several directions; the player must clear the full group. */
    private static final class GuardianAmbush extends Challenge{
        GuardianAmbush(){super("guardian_ambush",115);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.GUARDIAN,5,13.0D);}
        @Override public void onTick(ServerPlayer p,EventState s){
            if(s.elapsedTicks()%12==0)EventSupport.particles(p.serverLevel(),ParticleTypes.BUBBLE,p.getX(),p.getY()+0.5D,p.getZ(),4,0.7D,0.5D,0.7D,0.01D);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.guardian_ambush.success":"event.random_events.guardian_ambush.failed");
            if(ok)reward(p,new ItemStack(Items.PRISMARINE_SHARD,8));
        }
    }

    /** Two waves of piglins, with brutes joining the second wave. */
    private static final class PiglinRevolt extends Challenge{
        PiglinRevolt(){super("piglin_revolt",130);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("wave",1);spawnWave(p,s,1);}
        private void spawnWave(ServerPlayer p,EventState s,int wave){
            ring(p,s,EntityType.PIGLIN,wave==1?3:4,12.0D+wave*2.0D);
            if(wave==2){Mob brute=EventSupport.spawnMob(p,s,EntityType.PIGLIN_BRUTE,p.getX()-16.0D,p.getZ()-5.0D);if(brute!=null)brute.setTarget(p);}
            p.displayClientMessage(Component.translatable("event.random_events.piglin_revolt.wave",wave,2),false);
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            if(s.data().getInt("wave")==1&&EventSupport.aliveTracked(p,s,"mob")==0){s.data().putInt("wave",2);spawnWave(p,s,2);}
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("wave")==2&&EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.piglin_revolt.success":"event.random_events.piglin_revolt.failed");
            if(ok)reward(p,new ItemStack(Items.GOLD_INGOT,8));
        }
    }

    /** Six skeletons are spread in a wide firing line. */
    private static final class SkeletonCrossfire extends Challenge{
        SkeletonCrossfire(){super("skeleton_crossfire",110);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.SKELETON,6,17.0D);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.skeleton_crossfire.success":"event.random_events.skeleton_crossfire.failed");
            if(ok)reward(p,new ItemStack(Items.BONE,12));
        }
    }

    /** Three separate relic stacks must be collected; existing shards do not count. */
    private static final class RelicRecovery extends Challenge{
        RelicRecovery(){super("relic_recovery",105);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);s.data().putInt("baseline",p.getInventory().countItem(Items.AMETHYST_SHARD));
            for(int i=0;i<3;i++){double a=Math.PI*2.0D*i/3.0D;EventSupport.spawnItem(p,s,new ItemStack(Items.AMETHYST_SHARD,3),
                    p.getX()+Math.cos(a)*(7.0D+i*2.0D),p.getY()+1.0D,p.getZ()+Math.sin(a)*(7.0D+i*2.0D));}
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            int gained=Math.max(0,p.getInventory().countItem(Items.AMETHYST_SHARD)-s.data().getInt("baseline"));
            s.data().putInt("gained",Math.min(9,gained));
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.relic_recovery.progress",Math.min(3,gained/3),3),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("gained")>=9;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.relic_recovery.success":"event.random_events.relic_recovery.failed");
            if(ok)reward(p,new ItemStack(Items.AMETHYST_SHARD,3));
        }
    }

    /** Four fixed beacons form a route around the starting position. */
    private static final class BeaconCircuit extends Challenge{
        BeaconCircuit(){super("beacon_circuit",120);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);s.data().putInt("step",0);
            for(int i=0;i<4;i++){double a=p.getYRot()*Math.PI/180.0D+i*Math.PI/2.0D;
                s.data().putDouble("x"+i,p.getX()+Math.cos(a)*12.0D);s.data().putDouble("z"+i,p.getZ()+Math.sin(a)*12.0D);}
            announce(p,"event.random_events.beacon_circuit.instruction");
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            int i=s.data().getInt("step");if(i>=4)return;
            double x=s.data().getDouble("x"+i),z=s.data().getDouble("z"+i);
            EventSupport.particles(p.serverLevel(),ParticleTypes.END_ROD,x,p.getY()+1.0D,z,6,0.45D,0.8D,0.45D,0.01D);
            if(EventSupport.distanceSquared(p.getX(),p.getY(),p.getZ(),x,p.getY(),z)<=9.0D){
                s.data().putInt("step",i+1);p.displayClientMessage(Component.translatable("event.random_events.beacon_circuit.progress",i+1,4),true);
            }
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("step")>=4;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.beacon_circuit.success":"event.random_events.beacon_circuit.failed");
            if(ok)reward(p,new ItemStack(Items.GLOWSTONE_DUST,8));
        }
    }

    /** A health reserve challenge: taking damage is allowed, crossing the reserve fails immediately. */
    private static final class HeartbeatTrial extends Challenge{
        HeartbeatTrial(){super("heartbeat_trial",85);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);s.data().putDouble("reserve",Math.max(4.0D,p.getHealth()-6.0D));announce(p,"event.random_events.heartbeat_trial.warning");
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            if(p.getHealth()<=s.data().getDouble("reserve"))s.data().putBoolean("failed",true);
            if(s.elapsedTicks()%12==0)EventSupport.particles(p.serverLevel(),ParticleTypes.HEART,p.getX(),p.getY()+1.8D,p.getZ(),1,0.2D,0.2D,0.2D,0.0D);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getBoolean("failed");}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=!s.data().getBoolean("failed")&&s.elapsedTicks()>=durationTicks();
            announce(p,ok?"event.random_events.heartbeat_trial.success":"event.random_events.heartbeat_trial.failed");
            if(ok)reward(p,new ItemStack(Items.GOLDEN_APPLE,1));
        }
    }

    /** Reach a distant point, then return to the exact starting area. */
    private static final class CompassDrift extends Challenge{
        CompassDrift(){super("compass_drift",125);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);s.data().putDouble("startX",p.getX());s.data().putDouble("startY",p.getY());s.data().putDouble("startZ",p.getZ());
            double a=p.getYRot()*Math.PI/180.0D;
            s.data().putDouble("targetX",p.getX()-Math.sin(a)*28.0D);s.data().putDouble("targetZ",p.getZ()+Math.cos(a)*28.0D);
            announce(p,"event.random_events.compass_drift.outbound");
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            int stage=s.data().getInt("stage");
            double x=stage==0?s.data().getDouble("targetX"):s.data().getDouble("startX");
            double z=stage==0?s.data().getDouble("targetZ"):s.data().getDouble("startZ");
            EventSupport.particles(p.serverLevel(),ParticleTypes.HAPPY_VILLAGER,x,p.getY()+1.0D,z,4,0.5D,0.7D,0.5D,0.0D);
            double y=stage==0?s.data().getDouble("startY"):s.data().getDouble("startY");
            if(EventSupport.distanceSquared(p.getX(),p.getY(),p.getZ(),x,y,z)<=16.0D){
                if(stage==0){s.data().putInt("stage",1);announce(p,"event.random_events.compass_drift.return");}
                else s.data().putInt("stage",2);
            }
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("stage")>=2;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.compass_drift.success":"event.random_events.compass_drift.failed");
            if(ok)reward(p,new ItemStack(Items.COMPASS,1));
        }
    }

    /** Accumulate actual horizontal sprint distance, ignoring walking and stationary ticks. */
    private static final class StaminaRun extends Challenge{
        StaminaRun(){super("stamina_run",105);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());s.data().putDouble("distance",0.0D);
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            double dx=p.getX()-s.data().getDouble("lastX"),dz=p.getZ()-s.data().getDouble("lastZ");
            if(p.isSprinting()&&p.onGround())s.data().putDouble("distance",s.data().getDouble("distance")+Math.sqrt(dx*dx+dz*dz));
            s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.stamina_run.progress",
                    Math.min(80,(int)s.data().getDouble("distance")),80),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getDouble("distance")>=80.0D;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.stamina_run.success":"event.random_events.stamina_run.failed");
            if(ok)reward(p,new ItemStack(Items.COOKED_BEEF,8));
        }
    }
}
