package dev.randomevents.events;

import dev.randomevents.core.EventRegistry;
import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Seventh batch: five hostile encounters and five exploration/movement trials. */
public final class BatchSevenEvents {
    private BatchSevenEvents() {}
    public static void registerAll() {
        EventRegistry.register(new HuskRush());
        EventRegistry.register(new StrayAmbush());
        EventRegistry.register(new PhantomFlock());
        EventRegistry.register(new VexSwarm());
        EventRegistry.register(new SilverfishBreach());
        EventRegistry.register(new QuietSteps());
        EventRegistry.register(new Torchbearer());
        EventRegistry.register(new Wayfinder());
        EventRegistry.register(new DeepDescent());
        EventRegistry.register(new JumpCount());
    }
    private abstract static class Challenge implements RandomEvent {
        private final String id; private final int seconds;
        Challenge(String id,int seconds){this.id=id;this.seconds=seconds;}
        @Override public final String id(){return id;}
        @Override public final String translationKey(){return "event.random_events."+id;}
        @Override public final int durationTicks(){return seconds*20;}
        @Override public void onStart(ServerPlayer p,EventState s){p.playNotifySound(SoundEvents.BEACON_ACTIVATE,SoundSource.PLAYERS,0.75F,1.0F);}
        @Override public void onCleanup(ServerPlayer p,EventState s){EventSupport.discardTracked(p,s);}
        protected void ring(ServerPlayer p,EventState s,EntityType<? extends Mob> type,int count,double radius){
            for(int i=0;i<count;i++){double a=Math.PI*2.0D*i/count;
                Mob m=EventSupport.spawnMob(p,s,type,p.getX()+Math.cos(a)*radius,p.getZ()+Math.sin(a)*radius);
                if(m!=null)m.setTarget(p);}
        }
        protected void finish(ServerPlayer p,EventState s,ItemStack reward){
            boolean ok=shouldFinish(p,s);
            p.displayClientMessage(Component.translatable("event.random_events."+id+(ok?".success":".failed")),false);
            if(ok&&reward!=null&&!p.getInventory().add(reward))p.drop(reward,false);
        }
    }
    private static final class HuskRush extends Challenge {
        HuskRush(){super("husk_rush",115);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.HUSK,5,13);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.ROTTEN_FLESH,12));}
    }
    private static final class StrayAmbush extends Challenge {
        StrayAmbush(){super("stray_ambush",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.STRAY,4,15);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.ARROW,24));}
    }
    private static final class PhantomFlock extends Challenge {
        PhantomFlock(){super("phantom_flock",125);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.PHANTOM,4,16);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.PHANTOM_MEMBRANE,4));}
    }
    private static final class VexSwarm extends Challenge {
        VexSwarm(){super("vex_swarm",110);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.VEX,4,10);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.EMERALD,4));}
    }
    private static final class SilverfishBreach extends Challenge {
        SilverfishBreach(){super("silverfish_breach",105);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.SILVERFISH,7,9);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.STONE,24));}
    }
    private static final class QuietSteps extends Challenge {
        QuietSteps(){super("quiet_steps",110);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());s.data().putDouble("distance",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            double dx=p.getX()-s.data().getDouble("lastX"),dz=p.getZ()-s.data().getDouble("lastZ");
            if(p.isCrouching()&&!p.isSprinting())s.data().putDouble("distance",s.data().getDouble("distance")+Math.sqrt(dx*dx+dz*dz));
            s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.quiet_steps.progress",Math.min(20,(int)s.data().getDouble("distance")),20),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getDouble("distance")>=20;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.SCULK_SENSOR,1));}
    }
    private static final class Torchbearer extends Challenge {
        Torchbearer(){super("torchbearer",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("bright",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            int ticks=p.serverLevel().getMaxLocalRawBrightness(p.blockPosition())>=8?s.data().getInt("bright")+1:0;
            s.data().putInt("bright",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.torchbearer.progress",Math.min(5,ticks/20),5),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("bright")>=100;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.TORCH,16));}
    }
    private static final class Wayfinder extends Challenge {
        Wayfinder(){super("wayfinder",140);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);
            for(int i=0;i<3;i++){double a=p.getYRot()*Math.PI/180.0D+i*Math.PI*2.0D/3.0D;
                s.data().putDouble("x"+i,p.getX()+Math.cos(a)*14);s.data().putDouble("z"+i,p.getZ()+Math.sin(a)*14);}
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            int found=0;
            for(int i=0;i<3;i++){
                if(s.data().getBoolean("visited"+i)){found++;continue;}
                double x=s.data().getDouble("x"+i),z=s.data().getDouble("z"+i);
                EventSupport.particles(p.serverLevel(),ParticleTypes.HAPPY_VILLAGER,x,p.getY()+1,z,3,0.5,0.5,0.5,0);
                if(EventSupport.distanceSquared(p.getX(),p.getY(),p.getZ(),x,p.getY(),z)<=12.25){s.data().putBoolean("visited"+i,true);found++;}
            }
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.wayfinder.progress",found,3),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getBoolean("visited0")&&s.data().getBoolean("visited1")&&s.data().getBoolean("visited2");}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.COMPASS,1));}
    }
    private static final class DeepDescent extends Challenge {
        DeepDescent(){super("deep_descent",120);}
        @Override public boolean canRun(ServerPlayer p){return super.canRun(p)&&p.serverLevel().dimension()==Level.OVERWORLD&&p.getY()>40;}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("targetY",p.getY()-12);p.displayClientMessage(Component.translatable("event.random_events.deep_descent.instruction"),false);}
        @Override public void onTick(ServerPlayer p,EventState s){if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.deep_descent.progress",Math.max(0,Math.min(12,(int)(s.data().getDouble("targetY")+12-p.getY()))),12),true);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return p.getY()<=s.data().getDouble("targetY");}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.RAW_IRON,8));}
    }
    private static final class JumpCount extends Challenge {
        JumpCount(){super("jump_count",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putBoolean("wasGround",p.onGround());s.data().putInt("jumps",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            boolean grounded=p.onGround();
            if(s.data().getBoolean("wasGround")&&!grounded&&p.getDeltaMovement().y>0.1D)s.data().putInt("jumps",s.data().getInt("jumps")+1);
            s.data().putBoolean("wasGround",grounded);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.jump_count.progress",Math.min(8,s.data().getInt("jumps")),8),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("jumps")>=8;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.SLIME_BALL,8));}
    }
}
