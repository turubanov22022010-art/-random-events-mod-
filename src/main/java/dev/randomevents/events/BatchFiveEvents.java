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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/** Fifth content batch: ten challenges with explicit outcomes and reversible world interaction. */
public final class BatchFiveEvents {
    private BatchFiveEvents() {}
    public static void registerAll() {
        EventRegistry.register(new VindicatorManhunt());
        EventRegistry.register(new CaveSpiderNest());
        EventRegistry.register(new DrownedTide());
        EventRegistry.register(new ShulkerLockdown());
        EventRegistry.register(new ElderGuardianTrial());
        EventRegistry.register(new TreasureGrid());
        EventRegistry.register(new Waterline());
        EventRegistry.register(new OrbitRun());
        EventRegistry.register(new PrecisionLanding());
        EventRegistry.register(new NoDamageContract());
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

    /** A coordinated group of vindicators surrounds the player. */
    private static final class VindicatorManhunt extends Challenge{
        VindicatorManhunt(){super("vindicator_manhunt",115);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.VINDICATOR,5,14.0D);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.vindicator_manhunt.success":"event.random_events.vindicator_manhunt.failed");
            if(ok)reward(p,new ItemStack(Items.EMERALD,5));
        }
    }

    /** Two waves of cave spiders with a larger second nest. */
    private static final class CaveSpiderNest extends Challenge{
        CaveSpiderNest(){super("cave_spider_nest",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("wave",1);spawnWave(p,s,1);}
        private void spawnWave(ServerPlayer p,EventState s,int wave){
            ring(p,s,EntityType.CAVE_SPIDER,wave==1?4:6,10.0D+wave*2.0D);
            p.displayClientMessage(Component.translatable("event.random_events.cave_spider_nest.wave",wave,2),false);
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            if(s.data().getInt("wave")==1&&EventSupport.aliveTracked(p,s,"mob")==0){s.data().putInt("wave",2);spawnWave(p,s,2);}
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("wave")==2&&EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.cave_spider_nest.success":"event.random_events.cave_spider_nest.failed");
            if(ok)reward(p,new ItemStack(Items.STRING,16));
        }
    }

    /** Drowned arrive from a wide perimeter. */
    private static final class DrownedTide extends Challenge{
        DrownedTide(){super("drowned_tide",110);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.DROWNED,6,15.0D);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.drowned_tide.success":"event.random_events.drowned_tide.failed");
            if(ok)reward(p,new ItemStack(Items.COPPER_INGOT,8));
        }
    }

    /** Shulkers guard the area from four directions. */
    private static final class ShulkerLockdown extends Challenge{
        ShulkerLockdown(){super("shulker_lockdown",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.SHULKER,4,12.0D);}
        @Override public void onTick(ServerPlayer p,EventState s){
            if(s.elapsedTicks()%15==0)EventSupport.particles(p.serverLevel(),ParticleTypes.END_ROD,p.getX(),p.getY()+1.0D,p.getZ(),4,0.7D,0.5D,0.7D,0.01D);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.shulker_lockdown.success":"event.random_events.shulker_lockdown.failed");
            if(ok)reward(p,new ItemStack(Items.SHULKER_SHELL,2));
        }
    }

    /** A named elder guardian is the boss objective; regular guardians are secondary threats. */
    private static final class ElderGuardianTrial extends Challenge{
        ElderGuardianTrial(){super("elder_guardian_trial",140);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);
            Mob boss=EventSupport.spawnMob(p,s,EntityType.ELDER_GUARDIAN,p.getX()+18.0D,p.getZ()+4.0D);
            if(boss==null){s.data().putBoolean("spawnFailed",true);return;}
            boss.setTarget(p);boss.setCustomName(Component.translatable("event.random_events.elder_guardian_trial.target"));
            boss.setCustomNameVisible(true);EventSupport.track(s,boss,"boss");
            for(int i=0;i<2;i++){Mob guard=EventSupport.spawnMob(p,s,EntityType.GUARDIAN,p.getX()-14.0D,p.getZ()+i*6.0D);if(guard!=null)guard.setTarget(p);}
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            Entity boss=EventSupport.tracked(p,s,"boss",0);
            if(!s.data().getBoolean("spawnFailed")&&(boss==null||!boss.isAlive()))s.data().putBoolean("defeated",true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getBoolean("defeated");}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=s.data().getBoolean("defeated")&&!s.data().getBoolean("spawnFailed");
            announce(p,ok?"event.random_events.elder_guardian_trial.success":"event.random_events.elder_guardian_trial.failed");
            if(ok)reward(p,new ItemStack(Items.SPONGE,2));
        }
    }

    /** Four cache bundles; only items acquired after the challenge begins count. */
    private static final class TreasureGrid extends Challenge{
        TreasureGrid(){super("treasure_grid",110);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);s.data().putInt("baseline",p.getInventory().countItem(Items.GOLD_INGOT));
            for(int i=0;i<4;i++){double a=Math.PI*2.0D*i/4.0D;EventSupport.spawnItem(p,s,new ItemStack(Items.GOLD_INGOT,2),
                    p.getX()+Math.cos(a)*(6.0D+i*2.0D),p.getY()+1.0D,p.getZ()+Math.sin(a)*(6.0D+i*2.0D));}
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            int count=Math.max(0,p.getInventory().countItem(Items.GOLD_INGOT)-s.data().getInt("baseline"));
            s.data().putInt("recovered",Math.min(8,count));
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.treasure_grid.progress",Math.min(4,count/2),4),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("recovered")>=8;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.treasure_grid.success":"event.random_events.treasure_grid.failed");
            if(ok)reward(p,new ItemStack(Items.GOLD_INGOT,4));
        }
    }

    /** Stay fully submerged for five continuous seconds; surfacing resets progress. */
    private static final class Waterline extends Challenge{
        Waterline(){super("waterline",90);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("submerged",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            int ticks=p.isUnderWater()?s.data().getInt("submerged")+1:0;
            s.data().putInt("submerged",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.waterline.progress",Math.min(100,ticks),100),true);
            if(p.isUnderWater()&&s.elapsedTicks()%8==0)EventSupport.particles(p.serverLevel(),ParticleTypes.BUBBLE,p.getX(),p.getEyeY(),p.getZ(),3,0.25D,0.25D,0.25D,0.01D);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("submerged")>=100;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.waterline.success":"event.random_events.waterline.failed");
            if(ok)reward(p,new ItemStack(Items.PRISMARINE_CRYSTALS,6));
        }
    }

    /** Complete a three-point orbit around the starting position. */
    private static final class OrbitRun extends Challenge{
        OrbitRun(){super("orbit_run",125);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);s.data().putInt("step",0);
            for(int i=0;i<3;i++){double a=p.getYRot()*Math.PI/180.0D+i*Math.PI*2.0D/3.0D;
                s.data().putDouble("x"+i,p.getX()+Math.cos(a)*16.0D);s.data().putDouble("z"+i,p.getZ()+Math.sin(a)*16.0D);}
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            int i=s.data().getInt("step");if(i>=3)return;
            double x=s.data().getDouble("x"+i),z=s.data().getDouble("z"+i);
            EventSupport.particles(p.serverLevel(),ParticleTypes.HAPPY_VILLAGER,x,p.getY()+1.0D,z,5,0.45D,0.7D,0.45D,0.0D);
            if(EventSupport.distanceSquared(p.getX(),p.getY(),p.getZ(),x,p.getY(),z)<=12.25D){
                s.data().putInt("step",i+1);p.displayClientMessage(Component.translatable("event.random_events.orbit_run.progress",i+1,3),true);
            }
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("step")>=3;}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.orbit_run.success":"event.random_events.orbit_run.failed");
            if(ok)reward(p,new ItemStack(Items.FIREWORK_ROCKET,8));
        }
    }

    /** Land on a small marked patch. The patch is only visual; no blocks are changed. */
    private static final class PrecisionLanding extends Challenge{
        PrecisionLanding(){super("precision_landing",100);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);BlockPos pos=EventSupport.safeSurface(p.serverLevel(),p.getX()+14.0D,p.getZ()+9.0D);
            s.data().putDouble("x",pos.getX()+0.5D);s.data().putDouble("y",pos.getY());s.data().putDouble("z",pos.getZ()+0.5D);
            announce(p,"event.random_events.precision_landing.instruction");
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            double x=s.data().getDouble("x"),y=s.data().getDouble("y"),z=s.data().getDouble("z");
            EventSupport.particles(p.serverLevel(),ParticleTypes.CLOUD,x,y+0.15D,z,8,0.6D,0.08D,0.6D,0.0D);
            if(p.onGround()&&EventSupport.distanceSquared(p.getX(),p.getY(),p.getZ(),x,y,z)<=2.25D)s.data().putBoolean("landed",true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getBoolean("landed");}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=shouldFinish(p,s);announce(p,ok?"event.random_events.precision_landing.success":"event.random_events.precision_landing.failed");
            if(ok)reward(p,new ItemStack(Items.FEATHER,12));
        }
    }

    /** Survive the full interval while limiting total health loss to two hearts. */
    private static final class NoDamageContract extends Challenge{
        NoDamageContract(){super("no_damage_contract",80);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);s.data().putDouble("initial",p.getHealth());s.data().putDouble("minimum",p.getHealth());
            announce(p,"event.random_events.no_damage_contract.warning");
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            double min=Math.min(s.data().getDouble("minimum"),p.getHealth());s.data().putDouble("minimum",min);
            if(s.data().getDouble("initial")-min>4.0D)s.data().putBoolean("failed",true);
            if(s.elapsedTicks()%20==0)EventSupport.particles(p.serverLevel(),ParticleTypes.HEART,p.getX(),p.getY()+1.8D,p.getZ(),1,0.2D,0.2D,0.2D,0.0D);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getBoolean("failed");}
        @Override public void onEnd(ServerPlayer p,EventState s){
            boolean ok=!s.data().getBoolean("failed")&&s.elapsedTicks()>=durationTicks();
            announce(p,ok?"event.random_events.no_damage_contract.success":"event.random_events.no_damage_contract.failed");
            if(ok)reward(p,new ItemStack(Items.GOLDEN_CARROT,8));
        }
    }
}
