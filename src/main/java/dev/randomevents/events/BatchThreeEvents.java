package dev.randomevents.events;

import dev.randomevents.core.EventRegistry;
import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEvent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/** Third content batch: ten self-contained challenges with bounded lifetimes and cleanup. */
public final class BatchThreeEvents {
    private BatchThreeEvents() {}

    public static void registerAll() {
        EventRegistry.register(new SilverfishInfestation());
        EventRegistry.register(new StrayCrossfire());
        EventRegistry.register(new BlazeConvergence());
        EventRegistry.register(new HoglinStampede());
        EventRegistry.register(new RavagerBreaker());
        EventRegistry.register(new EchoTrail());
        EventRegistry.register(new StillnessProtocol());
        EventRegistry.register(new SupplyRecovery());
        EventRegistry.register(new PulseAlignment());
        EventRegistry.register(new VerticalAscent());
    }

    private abstract static class Challenge implements RandomEvent {
        private final String id;
        private final int seconds;
        Challenge(String id, int seconds) { this.id = id; this.seconds = seconds; }
        @Override public final String id() { return id; }
        @Override public final String translationKey() { return "event.random_events." + id; }
        @Override public final int durationTicks() { return seconds * 20; }
        @Override public void onStart(ServerPlayer player, EventState state) {
            player.playNotifySound(SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.75F, 1.0F);
        }
        @Override public void onCleanup(ServerPlayer player, EventState state) {
            EventSupport.discardTracked(player, state);
        }
        protected void announce(ServerPlayer player, String key) {
            player.displayClientMessage(Component.translatable(key), false);
        }
        protected void reward(ServerPlayer player, ItemStack stack) {
            if (!player.getInventory().add(stack)) player.drop(stack, false);
        }
        protected void spawnRing(ServerPlayer player, EventState state, EntityType<? extends Mob> type,
                                 int count, double radius, String group) {
            for (int i = 0; i < count; i++) {
                double angle = Math.PI * 2.0D * i / count;
                Mob mob = EventSupport.spawnMob(player, state, type,
                        player.getX() + Math.cos(angle) * radius,
                        player.getZ() + Math.sin(angle) * radius);
                if (mob != null) {
                    mob.setTarget(player);
                    if (!"mob".equals(group)) EventSupport.track(state, mob, group);
                }
            }
        }
    }

    /** Two contained burrow waves. */
    private static final class SilverfishInfestation extends Challenge {
        SilverfishInfestation() { super("silverfish_infestation", 110); }
        @Override public void onStart(ServerPlayer p, EventState s) {
            super.onStart(p,s); s.data().putInt("wave",1); wave(p,s,1);
        }
        private void wave(ServerPlayer p, EventState s, int n) {
            spawnRing(p,s,EntityType.SILVERFISH,n==1?4:6,10.0D+n*2.0D,"mob");
            p.displayClientMessage(Component.translatable("event.random_events.silverfish_infestation.wave",n,2),false);
        }
        @Override public void onTick(ServerPlayer p, EventState s) {
            if (s.data().getInt("wave")==1 && EventSupport.aliveTracked(p,s,"mob")==0) {
                s.data().putInt("wave",2); wave(p,s,2);
            }
        }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) {
            return s.data().getInt("wave")==2 && EventSupport.aliveTracked(p,s,"mob")==0;
        }
        @Override public void onEnd(ServerPlayer p, EventState s) {
            boolean ok=shouldFinish(p,s);
            announce(p,ok?"event.random_events.silverfish_infestation.success":"event.random_events.silverfish_infestation.failed");
            if(ok) reward(p,new ItemStack(Items.AMETHYST_SHARD,6));
        }
    }

    /** A ring of strays pressures the player from range. */
    private static final class StrayCrossfire extends Challenge {
        StrayCrossfire() { super("stray_crossfire",105); }
        @Override public void onStart(ServerPlayer p, EventState s) {
            super.onStart(p,s); spawnRing(p,s,EntityType.STRAY,5,16.0D,"mob");
        }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) {
            return EventSupport.aliveTracked(p,s,"mob")==0;
        }
        @Override public void onEnd(ServerPlayer p, EventState s) {
            boolean ok=shouldFinish(p,s);
            announce(p,ok?"event.random_events.stray_crossfire.success":"event.random_events.stray_crossfire.failed");
            if(ok) reward(p,new ItemStack(Items.ARROW,24));
        }
    }

    /** Blazes are distributed around the player to create a multi-angle encounter. */
    private static final class BlazeConvergence extends Challenge {
        BlazeConvergence() { super("blaze_convergence",115); }
        @Override public void onStart(ServerPlayer p, EventState s) {
            super.onStart(p,s); spawnRing(p,s,EntityType.BLAZE,4,13.0D,"mob");
        }
        @Override public void onTick(ServerPlayer p, EventState s) {
            if ((s.elapsedTicks()%10)==0) {
                EventSupport.particles(p.serverLevel(),ParticleTypes.FLAME,p.getX(),p.getY()+1.0D,p.getZ(),
                        5,0.8D,0.5D,0.8D,0.01D);
            }
        }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) {
            return EventSupport.aliveTracked(p,s,"mob")==0;
        }
        @Override public void onEnd(ServerPlayer p, EventState s) {
            boolean ok=shouldFinish(p,s);
            announce(p,ok?"event.random_events.blaze_convergence.success":"event.random_events.blaze_convergence.failed");
            if(ok) reward(p,new ItemStack(Items.BLAZE_POWDER,5));
        }
    }

    /** Two waves of hoglins with increasing numbers. */
    private static final class HoglinStampede extends Challenge {
        HoglinStampede() { super("hoglin_stampede",125); }
        @Override public void onStart(ServerPlayer p, EventState s) {
            super.onStart(p,s); s.data().putInt("wave",1); wave(p,s,1);
        }
        private void wave(ServerPlayer p, EventState s, int n) {
            spawnRing(p,s,EntityType.HOGLIN,n==1?3:5,12.0D+n*2.0D,"mob");
            p.displayClientMessage(Component.translatable("event.random_events.hoglin_stampede.wave",n,2),false);
        }
        @Override public void onTick(ServerPlayer p, EventState s) {
            if (s.data().getInt("wave")==1 && EventSupport.aliveTracked(p,s,"mob")==0) {
                s.data().putInt("wave",2); wave(p,s,2);
            }
        }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) {
            return s.data().getInt("wave")==2 && EventSupport.aliveTracked(p,s,"mob")==0;
        }
        @Override public void onEnd(ServerPlayer p, EventState s) {
            boolean ok=shouldFinish(p,s);
            announce(p,ok?"event.random_events.hoglin_stampede.success":"event.random_events.hoglin_stampede.failed");
            if(ok) reward(p,new ItemStack(Items.PORKCHOP,10));
        }
    }

    /** A named ravager is the sole victory condition; escorts do not count as the target. */
    private static final class RavagerBreaker extends Challenge {
        RavagerBreaker() { super("ravager_breaker",135); }
        @Override public void onStart(ServerPlayer p, EventState s) {
            super.onStart(p,s);
            Mob boss=EventSupport.spawnMob(p,s,EntityType.RAVAGER,p.getX()+16.0D,p.getZ()+4.0D);
            if(boss==null) { s.data().putBoolean("spawnFailed",true); return; }
            boss.setTarget(p); boss.setCustomName(Component.translatable("event.random_events.ravager_breaker.target"));
            boss.setCustomNameVisible(true); EventSupport.track(s,boss,"boss");
            for(int i=0;i<2;i++) {
                Mob escort=EventSupport.spawnMob(p,s,EntityType.PILLAGER,p.getX()-13.0D,p.getZ()+i*5.0D);
                if(escort!=null) escort.setTarget(p);
            }
        }
        @Override public void onTick(ServerPlayer p, EventState s) {
            Entity boss=EventSupport.tracked(p,s,"boss",0);
            if(!s.data().getBoolean("spawnFailed") && (boss==null || !boss.isAlive())) s.data().putBoolean("defeated",true);
        }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return s.data().getBoolean("defeated"); }
        @Override public void onEnd(ServerPlayer p, EventState s) {
            boolean ok=s.data().getBoolean("defeated")&&!s.data().getBoolean("spawnFailed");
            announce(p,ok?"event.random_events.ravager_breaker.success":"event.random_events.ravager_breaker.failed");
            if(ok) reward(p,new ItemStack(Items.EMERALD,7));
        }
    }

    /** Five spatial echoes must be visited in order; the points are fixed at event start. */
    private static final class EchoTrail extends Challenge {
        EchoTrail() { super("echo_trail",120); }
        @Override public void onStart(ServerPlayer p, EventState s) {
            super.onStart(p,s); s.data().putInt("step",0);
            for(int i=0;i<5;i++) {
                double a=(Math.PI*2.0D*i/5.0D)+p.getYRot()*Math.PI/180.0D;
                double r=9.0D+(i%2)*5.0D;
                s.data().putDouble("x"+i,p.getX()+Math.cos(a)*r);
                s.data().putDouble("z"+i,p.getZ()+Math.sin(a)*r);
            }
            announce(p,"event.random_events.echo_trail.instruction");
        }
        @Override public void onTick(ServerPlayer p, EventState s) {
            int i=s.data().getInt("step"); if(i>=5)return;
            double x=s.data().getDouble("x"+i),z=s.data().getDouble("z"+i);
            EventSupport.particles(p.serverLevel(),ParticleTypes.END_ROD,x,p.getY()+1.0D,z,7,0.4D,0.7D,0.4D,0.01D);
            if(EventSupport.distanceSquared(p.getX(),p.getY(),p.getZ(),x,p.getY(),z)<=9.0D) {
                s.data().putInt("step",i+1);
                p.displayClientMessage(Component.translatable("event.random_events.echo_trail.progress",i+1,5),true);
            }
        }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return s.data().getInt("step")>=5; }
        @Override public void onEnd(ServerPlayer p, EventState s) {
            boolean ok=shouldFinish(p,s); announce(p,ok?"event.random_events.echo_trail.success":"event.random_events.echo_trail.failed");
            if(ok) reward(p,new ItemStack(Items.ENDER_PEARL,2));
        }
    }

    /** Maintain crouch and remain inside a small radius for a continuous interval. */
    private static final class StillnessProtocol extends Challenge {
        StillnessProtocol() { super("stillness_protocol",95); }
        @Override public void onStart(ServerPlayer p, EventState s) {
            super.onStart(p,s); s.data().putDouble("x",p.getX()); s.data().putDouble("z",p.getZ()); s.data().putInt("stable",0);
        }
        @Override public void onTick(ServerPlayer p, EventState s) {
            double dx=p.getX()-s.data().getDouble("x"),dz=p.getZ()-s.data().getDouble("z");
            boolean still=p.isShiftKeyDown() && dx*dx+dz*dz<=0.16D;
            int progress=still?s.data().getInt("stable")+1:0;
            s.data().putInt("stable",progress); s.data().putDouble("x",p.getX()); s.data().putDouble("z",p.getZ());
            if(s.elapsedTicks()%10==0) p.displayClientMessage(Component.translatable("event.random_events.stillness_protocol.progress",Math.min(progress,100),100),true);
            if(still) EventSupport.particles(p.serverLevel(),ParticleTypes.WAX_ON,p.getX(),p.getY()+1.0D,p.getZ(),1,0.15D,0.2D,0.15D,0.0D);
        }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return s.data().getInt("stable")>=100; }
        @Override public void onEnd(ServerPlayer p, EventState s) {
            boolean ok=shouldFinish(p,s); announce(p,ok?"event.random_events.stillness_protocol.success":"event.random_events.stillness_protocol.failed");
            if(ok) reward(p,new ItemStack(Items.GOLD_INGOT,3));
        }
    }

    /** Recover four spawned supply bundles without counting pre-existing inventory. */
    private static final class SupplyRecovery extends Challenge {
        SupplyRecovery() { super("supply_recovery",105); }
        @Override public void onStart(ServerPlayer p, EventState s) {
            super.onStart(p,s); s.data().putInt("baseline",p.getInventory().countItem(Items.IRON_INGOT));
            s.data().putInt("recovered",0);
            for(int i=0;i<4;i++) {
                double a=Math.PI*2.0D*i/4.0D;
                EventSupport.spawnItem(p,s,new ItemStack(Items.IRON_INGOT,2),
                        p.getX()+Math.cos(a)*(5.0D+i*2.0D),p.getY()+1.0D,p.getZ()+Math.sin(a)*(5.0D+i*2.0D));
            }
        }
        @Override public void onTick(ServerPlayer p, EventState s) {
            int got=Math.max(0,p.getInventory().countItem(Items.IRON_INGOT)-s.data().getInt("baseline"));
            s.data().putInt("recovered",Math.min(8,got));
            if(s.elapsedTicks()%10==0) p.displayClientMessage(Component.translatable("event.random_events.supply_recovery.progress",Math.min(4,got/2),4),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return s.data().getInt("recovered")>=8; }
        @Override public void onEnd(ServerPlayer p, EventState s) {
            boolean ok=shouldFinish(p,s); announce(p,ok?"event.random_events.supply_recovery.success":"event.random_events.supply_recovery.failed");
            if(ok) reward(p,new ItemStack(Items.IRON_INGOT,4));
        }
    }

    /** Reach three moving-in-time markers only during their activation windows. */
    private static final class PulseAlignment extends Challenge {
        PulseAlignment() { super("pulse_alignment",115); }
        @Override public void onStart(ServerPlayer p, EventState s) {
            super.onStart(p,s); s.data().putInt("step",0);
            for(int i=0;i<3;i++) {
                double a=p.getYRot()*Math.PI/180.0D+(i-1)*1.25D;
                s.data().putDouble("x"+i,p.getX()+Math.sin(a)*((i+1)*8.0D));
                s.data().putDouble("z"+i,p.getZ()-Math.cos(a)*((i+1)*8.0D));
            }
            announce(p,"event.random_events.pulse_alignment.instruction");
        }
        @Override public void onTick(ServerPlayer p, EventState s) {
            int i=s.data().getInt("step"); if(i>=3)return;
            int phase=s.elapsedTicks()%40;
            double x=s.data().getDouble("x"+i),z=s.data().getDouble("z"+i);
            EventSupport.particles(p.serverLevel(),phase<14?ParticleTypes.END_ROD:ParticleTypes.SMOKE,
                    x,p.getY()+1.0D,z,phase<14?5:1,0.3D,0.5D,0.3D,0.0D);
            if(phase<14 && EventSupport.distanceSquared(p.getX(),p.getY(),p.getZ(),x,p.getY(),z)<=6.25D) {
                s.data().putInt("step",i+1);
                p.displayClientMessage(Component.translatable("event.random_events.pulse_alignment.progress",i+1,3),true);
            }
        }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return s.data().getInt("step")>=3; }
        @Override public void onEnd(ServerPlayer p, EventState s) {
            boolean ok=shouldFinish(p,s); announce(p,ok?"event.random_events.pulse_alignment.success":"event.random_events.pulse_alignment.failed");
            if(ok) reward(p,new ItemStack(Items.AMETHYST_SHARD,10));
        }
    }

    /** Three fixed altitude gates require actual vertical progress, not simply elapsed time. */
    private static final class VerticalAscent extends Challenge {
        VerticalAscent() { super("vertical_ascent",110); }
        @Override public void onStart(ServerPlayer p, EventState s) {
            super.onStart(p,s); s.data().putDouble("baseY",p.getY()); s.data().putInt("step",0);
        }
        @Override public void onTick(ServerPlayer p, EventState s) {
            int step=s.data().getInt("step");
            if(step>=3)return;
            double target=s.data().getDouble("baseY")+6.0D*(step+1);
            EventSupport.particles(p.serverLevel(),ParticleTypes.CLOUD,p.getX(),target,p.getZ(),3,0.7D,0.15D,0.7D,0.0D);
            if(p.getY()>=target) {
                s.data().putInt("step",step+1);
                p.displayClientMessage(Component.translatable("event.random_events.vertical_ascent.progress",step+1,3),true);
            }
        }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return s.data().getInt("step")>=3; }
        @Override public void onEnd(ServerPlayer p, EventState s) {
            boolean ok=shouldFinish(p,s); announce(p,ok?"event.random_events.vertical_ascent.success":"event.random_events.vertical_ascent.failed");
            if(ok) reward(p,new ItemStack(Items.FEATHER,8));
        }
    }
}
