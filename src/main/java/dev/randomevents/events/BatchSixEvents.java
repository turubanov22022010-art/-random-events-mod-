package dev.randomevents.events;

import dev.randomevents.core.EventRegistry;
import dev.randomevents.core.EventState;
import dev.randomevents.core.RandomEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Sixth batch: five vanilla encounters and five original movement/collection trials. */
public final class BatchSixEvents {
    private BatchSixEvents() {}
    public static void registerAll() {
        EventRegistry.register(new SkeletonFormation());
        EventRegistry.register(new WitchCircle());
        EventRegistry.register(new MagmaSurge());
        EventRegistry.register(new PillagerCheckpoint());
        EventRegistry.register(new EndermanAttention());
        EventRegistry.register(new CacheRush());
        EventRegistry.register(new LongMarch());
        EventRegistry.register(new HighGround());
        EventRegistry.register(new Stillness());
        EventRegistry.register(new MomentumTrial());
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
    private static final class SkeletonFormation extends Challenge {
        SkeletonFormation(){super("skeleton_formation",115);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.SKELETON,5,13);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.BONE,12));}
    }
    private static final class WitchCircle extends Challenge {
        WitchCircle(){super("witch_circle",125);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.WITCH,3,14);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.REDSTONE,10));}
    }
    private static final class MagmaSurge extends Challenge {
        MagmaSurge(){super("magma_surge",110);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.MAGMA_CUBE,5,12);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.MAGMA_CREAM,8));}
    }
    private static final class PillagerCheckpoint extends Challenge {
        PillagerCheckpoint(){super("pillager_checkpoint",130);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.PILLAGER,5,16);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.CROSSBOW,1));}
    }
    private static final class EndermanAttention extends Challenge {
        EndermanAttention(){super("enderman_attention",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.ENDERMAN,3,11);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.ENDER_PEARL,4));}
    }
    private static final class CacheRush extends Challenge {
        CacheRush(){super("cache_rush",100);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);s.data().putInt("baseline",p.getInventory().countItem(Items.GOLD_INGOT));
            for(int i=0;i<5;i++){double a=Math.PI*2.0D*i/5.0D;
                EventSupport.spawnItem(p,s,new ItemStack(Items.GOLD_INGOT),p.getX()+Math.cos(a)*(5+i),p.getY()+1,p.getZ()+Math.sin(a)*(5+i));}
            p.displayClientMessage(Component.translatable("event.random_events.cache_rush.instruction"),false);
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            int found=Math.max(0,p.getInventory().countItem(Items.GOLD_INGOT)-s.data().getInt("baseline"));
            s.data().putInt("found",Math.min(5,found));
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.cache_rush.progress",Math.min(5,found),5),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("found")>=5;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.GOLDEN_CARROT,4));}
    }
    private static final class LongMarch extends Challenge {
        LongMarch(){super("long_march",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());}
        private double distance(ServerPlayer p,EventState s){return Math.sqrt(EventSupport.distanceSquared(p.getX(),0,p.getZ(),s.data().getDouble("x"),0,s.data().getDouble("z")));}
        @Override public void onTick(ServerPlayer p,EventState s){if(s.elapsedTicks()%20==0)p.displayClientMessage(Component.translatable("event.random_events.long_march.progress",Math.min(40,(int)distance(p,s)),40),true);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return distance(p,s)>=40;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.COOKED_BEEF,8));}
    }
    private static final class HighGround extends Challenge {
        HighGround(){super("high_ground",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("targetY",p.getY()+12);p.displayClientMessage(Component.translatable("event.random_events.high_ground.instruction"),false);}
        @Override public void onTick(ServerPlayer p,EventState s){if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.high_ground.progress",Math.max(0,Math.min(12,(int)(p.getY()-s.data().getDouble("targetY")+12))),12),true);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return p.getY()>=s.data().getDouble("targetY");}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.FEATHER,12));}
    }
    private static final class Stillness extends Challenge {
        Stillness(){super("stillness",90);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());s.data().putInt("still",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            boolean inside=EventSupport.distanceSquared(p.getX(),0,p.getZ(),s.data().getDouble("x"),0,s.data().getDouble("z"))<=6.25;
            int ticks=inside?s.data().getInt("still")+1:0;s.data().putInt("still",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.stillness.progress",Math.min(5,ticks/20),5),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("still")>=100;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.AMETHYST_SHARD,8));}
    }
    private static final class MomentumTrial extends Challenge {
        MomentumTrial(){super("momentum_trial",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());s.data().putDouble("distance",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            double dx=p.getX()-s.data().getDouble("lastX"),dz=p.getZ()-s.data().getDouble("lastZ");
            if(p.onGround())s.data().putDouble("distance",s.data().getDouble("distance")+Math.sqrt(dx*dx+dz*dz));
            s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.momentum_trial.progress",Math.min(60,(int)s.data().getDouble("distance")),60),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getDouble("distance")>=60;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.SUGAR,12));}
    }
}
