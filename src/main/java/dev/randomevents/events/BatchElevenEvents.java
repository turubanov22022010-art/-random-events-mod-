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

/** Eleventh batch: five high-threat encounters and five precision-control challenges. */
public final class BatchElevenEvents {
    private BatchElevenEvents() {}
    public static void registerAll() {
        EventRegistry.register(new IronGolemDuel());
        EventRegistry.register(new ZombifiedPiglinAmbush());
        EventRegistry.register(new ZombieVillagerHunt());
        EventRegistry.register(new WolfPack());
        EventRegistry.register(new WardenChallenge());
        EventRegistry.register(new FaceNorth());
        EventRegistry.register(new KeepDistance());
        EventRegistry.register(new CrouchStill());
        EventRegistry.register(new HotbarReserve());
        EventRegistry.register(new FoodReserve());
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
    private static final class IronGolemDuel extends Challenge {
        IronGolemDuel(){super("iron_golem_duel",140);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.IRON_GOLEM,1,16);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.IRON_INGOT,24));}
    }
    private static final class ZombifiedPiglinAmbush extends Challenge {
        ZombifiedPiglinAmbush(){super("zombified_piglin_ambush",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.ZOMBIFIED_PIGLIN,5,13);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.GOLD_NUGGET,24));}
    }
    private static final class ZombieVillagerHunt extends Challenge {
        ZombieVillagerHunt(){super("zombie_villager_hunt",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.ZOMBIE_VILLAGER,4,12);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.GOLDEN_APPLE,2));}
    }
    private static final class WolfPack extends Challenge {
        WolfPack(){super("wolf_pack",115);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.WOLF,5,11);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.BONE,20));}
    }
    private static final class WardenChallenge extends Challenge {
        WardenChallenge(){super("warden_challenge",150);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.WARDEN,1,18);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.SCULK_CATALYST,1));}
    }
    private static final class FaceNorth extends Challenge {
        FaceNorth(){super("face_north",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("facing",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            int ticks=p.getLookAngle().z< -0.85D?s.data().getInt("facing")+1:0;s.data().putInt("facing",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.face_north.progress",Math.min(5,ticks/20),5),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("facing")>=100;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.COMPASS,1));}
    }
    private static final class KeepDistance extends Challenge {
        KeepDistance(){super("keep_distance",110);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());s.data().putInt("safe",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            boolean far=EventSupport.distanceSquared(p.getX(),0,p.getZ(),s.data().getDouble("x"),0,s.data().getDouble("z"))>=144;
            int ticks=far?s.data().getInt("safe")+1:0;s.data().putInt("safe",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.keep_distance.progress",Math.min(5,ticks/20),5),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("safe")>=100;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.ENDER_PEARL,2));}
    }
    private static final class CrouchStill extends Challenge {
        CrouchStill(){super("crouch_still",90);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());s.data().putInt("still",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            double dx=p.getX()-s.data().getDouble("x"),dz=p.getZ()-s.data().getDouble("z");
            boolean valid=p.isCrouching()&&dx*dx+dz*dz<0.0025D;
            int ticks=valid?s.data().getInt("still")+1:0;s.data().putInt("still",ticks);
            s.data().putDouble("x",p.getX());s.data().putDouble("z",p.getZ());
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.crouch_still.progress",Math.min(5,ticks/20),5),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("still")>=100;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.SCULK_SENSOR,1));}
    }
    private static final class HotbarReserve extends Challenge {
        HotbarReserve(){super("hotbar_reserve",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("reserve",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            int empty=0;for(int i=0;i<9;i++)if(p.getInventory().getItem(i).isEmpty())empty++;
            int ticks=empty>=4?s.data().getInt("reserve")+1:0;s.data().putInt("reserve",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.hotbar_reserve.progress",Math.min(5,ticks/20),5),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("reserve")>=100;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.SHULKER_SHELL,1));}
    }
    private static final class FoodReserve extends Challenge {
        FoodReserve(){super("food_reserve",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("fed",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            int ticks=p.getFoodData().getFoodLevel()>=18?s.data().getInt("fed")+1:0;s.data().putInt("fed",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.food_reserve.progress",Math.min(5,ticks/20),5),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("fed")>=100;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.GOLDEN_CARROT,6));}
    }
}
