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

/** Tenth batch: five hostile encounters and five precision/survival challenges. */
public final class BatchTenEvents {
    private BatchTenEvents() {}
    public static void registerAll() {
        EventRegistry.register(new SpiderPack());
        EventRegistry.register(new BoggedVolley());
        EventRegistry.register(new BreezeSquad());
        EventRegistry.register(new EndermiteSwarm());
        EventRegistry.register(new PolarBearTerritory());
        EventRegistry.register(new CrouchCircuit());
        EventRegistry.register(new DarknessWait());
        EventRegistry.register(new InventoryBalance());
        EventRegistry.register(new HungerControl());
        EventRegistry.register(new HorizonLook());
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
    private static final class SpiderPack extends Challenge {
        SpiderPack(){super("spider_pack",115);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.SPIDER,5,12);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.STRING,16));}
    }
    private static final class BoggedVolley extends Challenge {
        BoggedVolley(){super("bogged_volley",125);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.BOGGED,4,15);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.ARROW,24));}
    }
    private static final class BreezeSquad extends Challenge {
        BreezeSquad(){super("breeze_squad",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.BREEZE,3,13);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.WIND_CHARGE,12));}
    }
    private static final class EndermiteSwarm extends Challenge {
        EndermiteSwarm(){super("endermite_swarm",105);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.ENDERMITE,6,9);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.ENDER_PEARL,3));}
    }
    private static final class PolarBearTerritory extends Challenge {
        PolarBearTerritory(){super("polar_bear_territory",125);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.POLAR_BEAR,2,14);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.COD,12));}
    }
    private static final class CrouchCircuit extends Challenge {
        CrouchCircuit(){super("crouch_circuit",140);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);
            for(int i=0;i<3;i++){double a=p.getYRot()*Math.PI/180.0D+i*Math.PI*2.0D/3.0D;
                s.data().putDouble("x"+i,p.getX()+Math.cos(a)*13);s.data().putDouble("z"+i,p.getZ()+Math.sin(a)*13);}
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            int found=0;
            for(int i=0;i<3;i++){
                if(s.data().getBoolean("visited"+i)){found++;continue;}
                double x=s.data().getDouble("x"+i),z=s.data().getDouble("z"+i);
                EventSupport.particles(p.serverLevel(),ParticleTypes.HAPPY_VILLAGER,x,p.getY()+1,z,3,0.4,0.4,0.4,0);
                if(p.isCrouching()&&EventSupport.distanceSquared(p.getX(),p.getY(),p.getZ(),x,p.getY(),z)<=12.25){s.data().putBoolean("visited"+i,true);found++;}
            }
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.crouch_circuit.progress",found,3),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getBoolean("visited0")&&s.data().getBoolean("visited1")&&s.data().getBoolean("visited2");}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.SCULK_SHRIEKER,1));}
    }
    private static final class DarknessWait extends Challenge {
        DarknessWait(){super("darkness_wait",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("dark",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            int ticks=p.serverLevel().getMaxLocalRawBrightness(p.blockPosition())<=4?s.data().getInt("dark")+1:0;
            s.data().putInt("dark",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.darkness_wait.progress",Math.min(5,ticks/20),5),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("dark")>=100;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.GLOW_INK_SAC,6));}
    }
    private static final class InventoryBalance extends Challenge {
        InventoryBalance(){super("inventory_balance",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("stable",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            int free=0;for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).isEmpty())free++;
            int ticks=free>=5?s.data().getInt("stable")+1:0;s.data().putInt("stable",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.inventory_balance.progress",Math.min(5,ticks/20),5),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("stable")>=100;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.SHULKER_SHELL,1));}
    }
    private static final class HungerControl extends Challenge {
        HungerControl(){super("hunger_control",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("fed",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            int ticks=p.getFoodData().getFoodLevel()>=16?s.data().getInt("fed")+1:0;s.data().putInt("fed",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.hunger_control.progress",Math.min(5,ticks/20),5),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("fed")>=100;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.COOKED_BEEF,8));}
    }
    private static final class HorizonLook extends Challenge {
        HorizonLook(){super("horizon_look",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("steady",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            int ticks=Math.abs(p.getLookAngle().y)<0.15D&&!p.isSprinting()?s.data().getInt("steady")+1:0;s.data().putInt("steady",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.horizon_look.progress",Math.min(5,ticks/20),5),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("steady")>=100;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.SPYGLASS,1));}
    }
}
