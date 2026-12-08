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

/** Final content batch: mixed vanilla encounters and five world-navigation trials. */
public final class BatchThirteenEvents {
    private BatchThirteenEvents() {}
    public static void registerAll() {
        EventRegistry.register(new VindicatorCrossfire());
        EventRegistry.register(new SpiderCavalry());
        EventRegistry.register(new ZombieEscort());
        EventRegistry.register(new WitchHunt());
        EventRegistry.register(new EndermanTrial());
        EventRegistry.register(new SwimRoute());
        EventRegistry.register(new CaveExit());
        EventRegistry.register(new NightSurvivor());
        EventRegistry.register(new MountUp());
        EventRegistry.register(new VerticalClimb());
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
    private static final class VindicatorCrossfire extends Challenge {
        VindicatorCrossfire(){super("vindicator_crossfire",130);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.VINDICATOR,3,14);ring(p,s,EntityType.PILLAGER,3,11);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.EMERALD,10));}
    }
    private static final class SpiderCavalry extends Challenge {
        SpiderCavalry(){super("spider_cavalry",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.SPIDER,4,12);ring(p,s,EntityType.SKELETON,3,15);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.STRING,20));}
    }
    private static final class ZombieEscort extends Challenge {
        ZombieEscort(){super("zombie_escort",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.ZOMBIE,4,12);ring(p,s,EntityType.ZOMBIE_VILLAGER,2,15);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.GOLDEN_APPLE,2));}
    }
    private static final class WitchHunt extends Challenge {
        WitchHunt(){super("witch_hunt",125);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.WITCH,3,14);ring(p,s,EntityType.STRAY,2,11);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.GLOWSTONE_DUST,12));}
    }
    private static final class EndermanTrial extends Challenge {
        EndermanTrial(){super("enderman_trial",130);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.ENDERMAN,4,13);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.ENDER_PEARL,6));}
    }
    private static final class SwimRoute extends Challenge {
        SwimRoute(){super("swim_route",130);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());s.data().putDouble("distance",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            double dx=p.getX()-s.data().getDouble("lastX"),dz=p.getZ()-s.data().getDouble("lastZ");
            if(p.isInWater())s.data().putDouble("distance",s.data().getDouble("distance")+Math.sqrt(dx*dx+dz*dz));
            s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.swim_route.progress",Math.min(35,(int)s.data().getDouble("distance")),35),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getDouble("distance")>=35;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.PRISMARINE_SHARD,12));}
    }
    private static final class CaveExit extends Challenge {
        CaveExit(){super("cave_exit",150);}
        @Override public boolean canRun(ServerPlayer p){return super.canRun(p)&&p.getY()>0&&!p.serverLevel().canSeeSky(p.blockPosition());}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("startY",p.getY());p.displayClientMessage(Component.translatable("event.random_events.cave_exit.instruction"),false);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return p.serverLevel().canSeeSky(p.blockPosition())&&p.getY()>=s.data().getDouble("startY")+2;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.TORCH,24));}
    }
    private static final class NightSurvivor extends Challenge {
        NightSurvivor(){super("night_survivor",150);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("night",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            long time=p.serverLevel().getDayTime()%24000L;
            int ticks=time>=13000L&&time<23000L?s.data().getInt("night")+1:0;
            s.data().putInt("night",ticks);
            if(s.elapsedTicks()%20==0)p.displayClientMessage(Component.translatable("event.random_events.night_survivor.progress",Math.min(60,ticks/20),60),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("night")>=1200;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.PHANTOM_MEMBRANE,3));}
    }
    private static final class MountUp extends Challenge {
        MountUp(){super("mount_up",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());s.data().putDouble("distance",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            double dx=p.getX()-s.data().getDouble("lastX"),dz=p.getZ()-s.data().getDouble("lastZ");
            double distance=p.getVehicle()!=null?s.data().getDouble("distance")+Math.sqrt(dx*dx+dz*dz):0;
            s.data().putDouble("distance",distance);s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.mount_up.progress",Math.min(30,(int)distance),30),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getDouble("distance")>=30;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.SADDLE,1));}
    }
    private static final class VerticalClimb extends Challenge {
        VerticalClimb(){super("vertical_climb",110);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("targetY",p.getY()+15);}
        @Override public void onTick(ServerPlayer p,EventState s){if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.vertical_climb.progress",Math.max(0,Math.min(15,(int)(p.getY()-s.data().getDouble("targetY")+15))),15),true);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return p.getY()>=s.data().getDouble("targetY");}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.IRON_PICKAXE,1));}
    }
}
