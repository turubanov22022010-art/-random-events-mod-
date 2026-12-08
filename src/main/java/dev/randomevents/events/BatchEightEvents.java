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

/** Eighth batch: five combat encounters and five route/survival objectives. */
public final class BatchEightEvents {
    private BatchEightEvents() {}
    public static void registerAll() {
        EventRegistry.register(new IllusionerRitual());
        EventRegistry.register(new BlazeLine());
        EventRegistry.register(new HoglinCharge());
        EventRegistry.register(new RavagerDuel());
        EventRegistry.register(new PiglinRaid());
        EventRegistry.register(new Backtrack());
        EventRegistry.register(new ShelterSeeker());
        EventRegistry.register(new Grounded());
        EventRegistry.register(new InventoryRelay());
        EventRegistry.register(new Northbound());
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
    private static final class IllusionerRitual extends Challenge {
        IllusionerRitual(){super("illusioner_ritual",135);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.ILLUSIONER,1,16);ring(p,s,EntityType.VINDICATOR,3,12);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.TOTEM_OF_UNDYING,1));}
    }
    private static final class BlazeLine extends Challenge {
        BlazeLine(){super("blaze_line",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.BLAZE,5,14);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.BLAZE_ROD,8));}
    }
    private static final class HoglinCharge extends Challenge {
        HoglinCharge(){super("hoglin_charge",115);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.HOGLIN,4,13);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.PORKCHOP,12));}
    }
    private static final class RavagerDuel extends Challenge {
        RavagerDuel(){super("ravager_duel",150);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.RAVAGER,1,18);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.SADDLE,1));}
    }
    private static final class PiglinRaid extends Challenge {
        PiglinRaid(){super("piglin_raid",125);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);ring(p,s,EntityType.PIGLIN,5,13);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return EventSupport.aliveTracked(p,s,"mob")==0;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.GOLD_INGOT,12));}
    }
    private static final class Backtrack extends Challenge {
        Backtrack(){super("backtrack",120);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());s.data().putDouble("distance",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            double dx=p.getX()-s.data().getDouble("lastX"),dz=p.getZ()-s.data().getDouble("lastZ");
            double lx=-p.getLookAngle().x,lz=-p.getLookAngle().z;
            double dot=dx*lx+dz*lz;
            if(dot>0)s.data().putDouble("distance",s.data().getDouble("distance")+dot);
            s.data().putDouble("lastX",p.getX());s.data().putDouble("lastZ",p.getZ());
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.backtrack.progress",Math.min(25,(int)s.data().getDouble("distance")),25),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getDouble("distance")>=25;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.COMPASS,1));}
    }
    private static final class ShelterSeeker extends Challenge {
        ShelterSeeker(){super("shelter_seeker",100);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("covered",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            int ticks=!p.serverLevel().canSeeSky(p.blockPosition())?s.data().getInt("covered")+1:0;
            s.data().putInt("covered",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.shelter_seeker.progress",Math.min(6,ticks/20),6),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("covered")>=120;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.IRON_INGOT,8));}
    }
    private static final class Grounded extends Challenge {
        Grounded(){super("grounded",90);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putInt("grounded",0);}
        @Override public void onTick(ServerPlayer p,EventState s){
            int ticks=p.onGround()?s.data().getInt("grounded")+1:0;s.data().putInt("grounded",ticks);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.grounded.progress",Math.min(8,ticks/20),8),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("grounded")>=160;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.COOKED_CHICKEN,8));}
    }
    private static final class InventoryRelay extends Challenge {
        private static final net.minecraft.world.item.Item[] ITEMS={Items.EMERALD,Items.IRON_INGOT,Items.BREAD,Items.AMETHYST_SHARD};
        InventoryRelay(){super("inventory_relay",110);}
        @Override public void onStart(ServerPlayer p,EventState s){
            super.onStart(p,s);
            for(int i=0;i<ITEMS.length;i++){
                s.data().putInt("before"+i,p.getInventory().countItem(ITEMS[i]));
                EventSupport.spawnItem(p,s,new ItemStack(ITEMS[i],1),p.getX()+Math.cos(i*Math.PI/2)*6,p.getY()+1,p.getZ()+Math.sin(i*Math.PI/2)*6);
            }
            p.displayClientMessage(Component.translatable("event.random_events.inventory_relay.instruction"),false);
        }
        @Override public void onTick(ServerPlayer p,EventState s){
            int found=0;for(int i=0;i<ITEMS.length;i++)if(p.getInventory().countItem(ITEMS[i])>s.data().getInt("before"+i))found++;
            s.data().putInt("found",found);
            if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.inventory_relay.progress",found,ITEMS.length),true);
        }
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return s.data().getInt("found")>=ITEMS.length;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.DIAMOND,1));}
    }
    private static final class Northbound extends Challenge {
        Northbound(){super("northbound",110);}
        @Override public void onStart(ServerPlayer p,EventState s){super.onStart(p,s);s.data().putDouble("startZ",p.getZ());}
        private double distance(ServerPlayer p,EventState s){return Math.max(0,s.data().getDouble("startZ")-p.getZ());}
        @Override public void onTick(ServerPlayer p,EventState s){if(s.elapsedTicks()%10==0)p.displayClientMessage(Component.translatable("event.random_events.northbound.progress",Math.min(30,(int)distance(p,s)),30),true);}
        @Override public boolean shouldFinish(ServerPlayer p,EventState s){return distance(p,s)>=30;}
        @Override public void onEnd(ServerPlayer p,EventState s){finish(p,s,new ItemStack(Items.FIREWORK_ROCKET,6));}
    }
}
