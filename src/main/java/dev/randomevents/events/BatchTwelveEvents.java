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

import java.util.UUID;

/** Twelfth batch: five mob encounters/rescue objectives and five exploration trials. */
public final class BatchTwelveEvents {
    private BatchTwelveEvents() {}
    public static void registerAll() {
        EventRegistry.register(new VindicatorRaid());
        EventRegistry.register(new BeeSwarm());
        EventRegistry.register(new GoatCharge());
        EventRegistry.register(new AllayRecovery());
        EventRegistry.register(new TraderEscort());
        EventRegistry.register(new CaveExplorer());
        EventRegistry.register(new YawTurn());
        EventRegistry.register(new FlintCollector());
        EventRegistry.register(new NoDamageSprint());
        EventRegistry.register(new SunlightStay());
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
    private static final class VindicatorRaid extends Challenge {
        VindicatorRaid(){super("vindicator_raid",125);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.VINDICATOR,5,13);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.EMERALD,8));}
    }
    private static final class BeeSwarm extends Challenge {
        BeeSwarm(){super("bee_swarm",110);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.BEE,5,10);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.HONEYCOMB,12));}
    }
    private static final class GoatCharge extends Challenge {
        GoatCharge(){super("goat_charge",115);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.GOAT,4,14);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.GOAT_HORN,1));}
    }
    private static final class AllayRecovery extends Challenge {
        AllayRecovery(){super("allay_recovery",130);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);
            for(int i=0;i<3;i++){double a=Math.PI*2.0D*i/3.0D;Mob allay=EventSupport.spawnMob(p,s,EntityType.ALLAY,p.getX()+Math.cos(a)*12,p.getZ()+Math.sin(a)*12);
                if(allay!=null)s.data().putUUID("allay"+i,allay.getUUID());}
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            int found=0;
            for(int i=0;i<3;i++){
                if(s.data().getBoolean("found"+i)){found++;continue;}
                UUID id=s.data().hasUUID("allay"+i)?s.data().getUUID("allay"+i):null;
                Entity e=id==null?null:p.serverLevel().getEntity(id);
                if(e!=null&&e.isAlive()){
                    EventSupport.particles(p.serverLevel(),ParticleTypes.HAPPY_VILLAGER,e.getX(),e.getY()+1,e.getZ(),2,0.3,0.3,0.3,0);
                    if(e.distanceToSqr(p)<=12.25D){s.data().putBoolean("found"+i,true);found++;}
                }
            }
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.allay_recovery.progress",found,3),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getBoolean("found0")&&s.data().getBoolean("found1")&&s.data().getBoolean("found2");}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.AMETHYST_SHARD,12));}
    }
    private static final class TraderEscort extends Challenge {
        TraderEscort(){super("trader_escort",130);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);
            Mob trader=EventSupport.spawnMob(p,s,EntityType.WANDERING_TRADER,p.getX()+8,p.getZ()+8);
            if(trader!=null)s.data().putUUID("trader",trader.getUUID());
            for(int i=0;i<2;i++)EventSupport.spawnMob(p,s,EntityType.TRADER_LLAMA,p.getX()+Math.cos(i*Math.PI)*10,p.getZ()+Math.sin(i*Math.PI)*10);
            s.data().putInt("escort",0);
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            UUID id=s.data().hasUUID("trader")?s.data().getUUID("trader"):null;
            Entity trader=id==null?null:p.serverLevel().getEntity(id);
            int ticks=trader!=null&&trader.isAlive()&&trader.distanceToSqr(p)<=576D?s.data().getInt("escort")+1:0;
            s.data().putInt("escort",ticks);
            if(s.elapsedTicks()%20==0)p.displayClientMessage(Component.translatable("event.random_events.trader_escort.progress",Math.min(60,ticks/20),60),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("escort")>=1200;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.EMERALD,12));}
    }
    private static final class CaveExplorer extends Challenge {
        CaveExplorer(){super("cave_explorer",130);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("targetY",p.getY()-16);p.displayClientMessage(Component.translatable("event.random_events.cave_explorer.instruction"),false);}
        @Override public void onTick(ServerPlayer p,EventState s){if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.cave_explorer.progress",Math.max(0,Math.min(16,(int)(s.data().getDouble("targetY")+16-p.getY()))),16),true);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return p.getY()<=s.data().getDouble("targetY")&&!p.serverLevel().canSeeSky(p.blockPosition());}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.RAW_GOLD,8));}
    }
    private static final class YawTurn extends Challenge {
        YawTurn(){super("yaw_turn",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("lastYaw",p.getYRot());s.data().putDouble("turned",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            double delta=p.getYRot()-s.data().getDouble("lastYaw");
            while(delta>180)delta-=360;while(delta< -180)delta+=360;
            s.data().putDouble("turned",s.data().getDouble("turned")+Math.abs(delta));s.data().putDouble("lastYaw",p.getYRot());
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.yaw_turn.progress",Math.min(360,(int)s.data().getDouble("turned")),360),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getDouble("turned")>=360;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.SPYGLASS,1));}
    }
    private static final class FlintCollector extends Challenge {
        FlintCollector(){super("flint_collector",110);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);s.data().putInt("before",p.getInventory().countItem(Items.FLINT));
            for(int i=0;i<5;i++){double a=Math.PI*2.0D*i/5.0D;EventSupport.spawnItem(p,s,new ItemStack(Items.FLINT),p.getX()+Math.cos(a)*(5+i),p.getY()+1,p.getZ()+Math.sin(a)*(5+i));}
        }
        @Override public void onTick(ServerPlayer p,EventState s){int found=Math.min(5,Math.max(0,p.getInventory().countItem(Items.FLINT)-s.data().getInt("before")));s.data().putInt("found",found);if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.flint_collector.progress",found,5),true);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("found")>=5;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.IRON_PICKAXE,1));}
    }
    private static final class NoDamageSprint extends Challenge {
        NoDamageSprint(){super("no_damage_sprint",110);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putFloat("health",p.getHealth());s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());s.data().putDouble("distance",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            double dx=p.getX()-s.data().getDouble("lastX"),dz=p.getZ()-s.data().getDouble("lastZ");
            if(p.getHealth()<s.data().getFloat("health"))s.data().putDouble("distance",0);
            else if(p.isSprinting()&&p.onGround())s.data().putDouble("distance",s.data().getDouble("distance")+Math.sqrt(dx*dx+dz*dz));
            s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.no_damage_sprint.progress",Math.min(25,(int)s.data().getDouble("distance")),25),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getDouble("distance")>=25;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.GOLDEN_APPLE,1));}
    }
    private static final class SunlightStay extends Challenge {
        SunlightStay(){super("sunlight_stay",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("sun",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            boolean exposed=p.serverLevel().canSeeSky(p.blockPosition())&&p.serverLevel().getMaxLocalRawBrightness(p.blockPosition())>=12;
            int ticks=exposed?s.data().getInt("sun")+1:0;s.data().putInt("sun",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.sunlight_stay.progress",Math.min(5,ticks/20),5),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("sun")>=100;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.GLOWSTONE_DUST,8));}
    }
}
