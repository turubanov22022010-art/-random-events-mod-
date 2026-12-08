package dev.randomevents.events;

import dev.randomevents.core.EventRegistry;
import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEvent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ninth batch: five vanilla threats and five precision/movement objectives. */
public final class BatchNineEvents {
    private BatchNineEvents() {}
    public static void registerAll() {
        EventRegistry.register(new ZombiePack());
        EventRegistry.register(new PiglinBruteRaid());
        EventRegistry.register(new WitherSkeletonPatrol());
        EventRegistry.register(new SlimeBurst());
        EventRegistry.register(new ZoglinRampage());
        EventRegistry.register(new SprintBurst());
        EventRegistry.register(new NoJumpRoute());
        EventRegistry.register(new Skywatch());
        EventRegistry.register(new TorchRelay());
        EventRegistry.register(new CompassCourse());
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
    private static final class ZombiePack extends Challenge {
        ZombiePack(){super("zombie_pack",115);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.ZOMBIE,6,12);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.ROTTEN_FLESH,16));}
    }
    private static final class PiglinBruteRaid extends Challenge {
        PiglinBruteRaid(){super("piglin_brute_raid",130);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.PIGLIN_BRUTE,3,14);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.GOLD_INGOT,16));}
    }
    private static final class WitherSkeletonPatrol extends Challenge {
        WitherSkeletonPatrol(){super("wither_skeleton_patrol",125);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.WITHER_SKELETON,4,13);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.COAL,16));}
    }
    private static final class SlimeBurst extends Challenge {
        SlimeBurst(){super("slime_burst",110);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);
            for(int i=0;i<5;i++){double a=Math.PI*2.0D*i/5.0D;
                Mob mob=EventSupport.spawnMob(p,s,EntityType.SLIME,p.getX()+Math.cos(a)*11,p.getZ()+Math.sin(a)*11);
                if(mob instanceof Slime slime)slime.setSize(1,true);}
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.SLIME_BALL,12));}
    }
    private static final class ZoglinRampage extends Challenge {
        ZoglinRampage(){super("zoglin_rampage",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.ZOGLIN,3,15);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.COOKED_PORKCHOP,10));}
    }
    private static final class SprintBurst extends Challenge {
        SprintBurst(){super("sprint_burst",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());s.data().putDouble("distance",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            double dx=p.getX()-s.data().getDouble("lastX"),dz=p.getZ()-s.data().getDouble("lastZ");
            double distance=p.isSprinting()&&p.onGround()?s.data().getDouble("distance")+Math.sqrt(dx*dx+dz*dz):0;
            s.data().putDouble("distance",distance);s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.sprint_burst.progress",Math.min(30,(int)distance),30),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getDouble("distance")>=30;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.SUGAR,12));}
    }
    private static final class NoJumpRoute extends Challenge {
        NoJumpRoute(){super("no_jump_route",110);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());s.data().putDouble("distance",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            double dx=p.getX()-s.data().getDouble("lastX"),dz=p.getZ()-s.data().getDouble("lastZ");
            double distance=p.onGround()?s.data().getDouble("distance")+Math.sqrt(dx*dx+dz*dz):0;
            s.data().putDouble("distance",distance);s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.no_jump_route.progress",Math.min(25,(int)distance),25),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getDouble("distance")>=25;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.LEATHER_BOOTS,1));}
    }
    private static final class Skywatch extends Challenge {
        Skywatch(){super("skywatch",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("look",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            int ticks=p.getLookAngle().y>0.65D?s.data().getInt("look")+1:0;s.data().putInt("look",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.skywatch.progress",Math.min(5,ticks/20),5),true);
            if(ticks>0&&s.elapsedTicks()%10==0)EventSupport.particles(p.serverLevel(),ParticleTypes.END_ROD,p.getX(),p.getEyeY()+1,p.getZ(),2,0.2,0.2,0.2,0);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("look")>=100;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.FIREWORK_ROCKET,4));}
    }
    private static final class TorchRelay extends Challenge {
        TorchRelay(){super("torch_relay",110);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);s.data().putInt("baseline",p.getInventory().countItem(Items.TORCH));
            for(int i=0;i<5;i++){double a=Math.PI*2.0D*i/5.0D;EventSupport.spawnItem(p,s,new ItemStack(Items.TORCH),p.getX()+Math.cos(a)*(5+i),p.getY()+1,p.getZ()+Math.sin(a)*(5+i));}
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            int count=Math.max(0,p.getInventory().countItem(Items.TORCH)-s.data().getInt("baseline"));s.data().putInt("found",Math.min(5,count));
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.torch_relay.progress",Math.min(5,count),5),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("found")>=5;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.LANTERN,2));}
    }
    private static final class CompassCourse extends Challenge {
        CompassCourse(){super("compass_course",150);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);
            for(int i=0;i<4;i++){double a=p.getYRot()*Math.PI/180.0D+i*Math.PI/2.0D;
                s.data().putDouble("x"+i,p.getX()+Math.cos(a)*16);s.data().putDouble("z"+i,p.getZ()+Math.sin(a)*16);}
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            int found=0;
            for(int i=0;i<4;i++){
                if(s.data().getBoolean("visited"+i)){found++;continue;}
                double x=s.data().getDouble("x"+i),z=s.data().getDouble("z"+i);
                EventSupport.particles(p.serverLevel(),ParticleTypes.HAPPY_VILLAGER,x,p.getY()+1,z,3,0.5,0.5,0.5,0);
                if(EventSupport.distanceSquared(p.getX(),p.getY(),p.getZ(),x,p.getY(),z)<=12.25){s.data().putBoolean("visited"+i,true);found++;}
            }
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.compass_course.progress",found,4),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getBoolean("visited0")&&s.data().getBoolean("visited1")&&s.data().getBoolean("visited2")&&s.data().getBoolean("visited3");}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.COMPASS,1));}
    }
}
