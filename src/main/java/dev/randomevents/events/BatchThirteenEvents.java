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

/** Thirteenth batch: five combat encounters and five survival skill trials. */
public final class BatchThirteenEvents {
    private BatchThirteenEvents() {}

    public static void registerAll() {
        EventRegistry.register(new DrownedAttack());
        EventRegistry.register(new VindicatorSurge());
        EventRegistry.register(new SkeletonVolley());
        EventRegistry.register(new PillagerPatrol());
        EventRegistry.register(new EndermanStandoff());
        EventRegistry.register(new MovingTarget());
        EventRegistry.register(new JumpSequence());
        EventRegistry.register(new WaterBreak());
        EventRegistry.register(new BlockClimber());
        EventRegistry.register(new NightWatcher());
    }

    private abstract static class Challenge implements RandomEvent {
        private final String id;
        private final int seconds;
        Challenge(String id, int seconds) { this.id = id; this.seconds = seconds; }
        @Override public final String id() { return id; }
        @Override public final String translationKey() { return "event.random_events." + id; }
        @Override public final int durationTicks() { return seconds * 20; }
        @Override public void onStart(ServerPlayer p, EventState s) {
            p.playNotifySound(SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.75F, 1.0F);
        }
        @Override public void onCleanup(ServerPlayer p, EventState s) {
            EventSupport.discardTracked(p, s);
        }
        protected void spawnRing(ServerPlayer p, EventState s, EntityType<? extends Mob> type, int count, double radius) {
            for (int i = 0; i < count; i++) {
                double angle = Math.PI * 2.0D * i / count;
                Mob mob = EventSupport.spawnMob(p, s, type,
                        p.getX() + Math.cos(angle) * radius,
                        p.getZ() + Math.sin(angle) * radius);
                if (mob != null) mob.setTarget(p);
            }
        }
        protected void complete(ServerPlayer p, EventState s, ItemStack reward) {
            boolean success = shouldFinish(p, s);
            p.displayClientMessage(Component.translatable("event.random_events." + id +
                    (success ? ".success" : ".failed")), false);
            if (success && reward != null && !p.getInventory().add(reward)) p.drop(reward, false);
        }
        protected void progress(ServerPlayer p, String id, int value, int goal) {
            p.displayClientMessage(Component.translatable("event.random_events." + id + ".progress",
                    Math.min(value, goal), goal), true);
        }
    }

    private static final class DrownedAttack extends Challenge {
        DrownedAttack() { super("drowned_attack", 120); }
        @Override public void onStart(ServerPlayer p, EventState s) { super.onStart(p,s); spawnRing(p,s,EntityType.DROWNED,5,12); }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return EventSupport.aliveTracked(p,s,"mob") == 0; }
        @Override public void onEnd(ServerPlayer p, EventState s) { complete(p,s,new ItemStack(Items.TRIDENT,1)); }
    }
    private static final class VindicatorSurge extends Challenge {
        VindicatorSurge() { super("vindicator_surge", 110); }
        @Override public void onStart(ServerPlayer p, EventState s) { super.onStart(p,s); spawnRing(p,s,EntityType.VINDICATOR,4,14); }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return EventSupport.aliveTracked(p,s,"mob") == 0; }
        @Override public void onEnd(ServerPlayer p, EventState s) { complete(p,s,new ItemStack(Items.EMERALD,8)); }
    }
    private static final class SkeletonVolley extends Challenge {
        SkeletonVolley() { super("skeleton_volley", 115); }
        @Override public void onStart(ServerPlayer p, EventState s) { super.onStart(p,s); spawnRing(p,s,EntityType.SKELETON,5,13); }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return EventSupport.aliveTracked(p,s,"mob") == 0; }
        @Override public void onEnd(ServerPlayer p, EventState s) { complete(p,s,new ItemStack(Items.ARROW,32)); }
    }
    private static final class PillagerPatrol extends Challenge {
        PillagerPatrol() { super("pillager_patrol", 120); }
        @Override public void onStart(ServerPlayer p, EventState s) { super.onStart(p,s); spawnRing(p,s,EntityType.PILLAGER,4,15); }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return EventSupport.aliveTracked(p,s,"mob") == 0; }
        @Override public void onEnd(ServerPlayer p, EventState s) { complete(p,s,new ItemStack(Items.CROSSBOW,1)); }
    }
    private static final class EndermanStandoff extends Challenge {
        EndermanStandoff() { super("enderman_standoff", 110); }
        @Override public void onStart(ServerPlayer p, EventState s) { super.onStart(p,s); spawnRing(p,s,EntityType.ENDERMAN,2,12); }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return EventSupport.aliveTracked(p,s,"mob") == 0; }
        @Override public void onEnd(ServerPlayer p, EventState s) { complete(p,s,new ItemStack(Items.ENDER_PEARL,6)); }
    }
    private static final class MovingTarget extends Challenge {
        MovingTarget() { super("moving_target", 100); }
        @Override public void onStart(ServerPlayer p, EventState s) { super.onStart(p,s); s.data().putDouble("x",p.getX()); s.data().putDouble("z",p.getZ()); s.data().putInt("ticks",0); }
        @Override public void onTick(ServerPlayer p, EventState s) {
            double dx=p.getX()-s.data().getDouble("x"), dz=p.getZ()-s.data().getDouble("z");
            int ticks=dx*dx+dz*dz>0.01D?s.data().getInt("ticks")+1:0;
            s.data().putInt("ticks",ticks); s.data().putDouble("x",p.getX()); s.data().putDouble("z",p.getZ());
            if(s.elapsedTicks()%10==0) progress(p,id(),ticks/20,5);
        }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return s.data().getInt("ticks")>=100; }
        @Override public void onEnd(ServerPlayer p, EventState s) { complete(p,s,new ItemStack(Items.RABBIT_FOOT,2)); }
    }
    private static final class JumpSequence extends Challenge {
        JumpSequence() { super("jump_sequence", 100); }
        @Override public void onStart(ServerPlayer p, EventState s) { super.onStart(p,s); s.data().putBoolean("grounded",p.onGround()); s.data().putInt("jumps",0); }
        @Override public void onTick(ServerPlayer p, EventState s) {
            boolean was=s.data().getBoolean("grounded");
            if(was&&!p.onGround()) s.data().putBoolean("airborne",true);
            if(s.data().getBoolean("airborne")&&p.onGround()){s.data().putInt("jumps",s.data().getInt("jumps")+1);s.data().putBoolean("airborne",false);}
            s.data().putBoolean("grounded",p.onGround());
            if(s.elapsedTicks()%10==0) progress(p,id(),s.data().getInt("jumps"),8);
        }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return s.data().getInt("jumps")>=8; }
        @Override public void onEnd(ServerPlayer p, EventState s) { complete(p,s,new ItemStack(Items.SLIME_BALL,8)); }
    }
    private static final class WaterBreak extends Challenge {
        WaterBreak() { super("water_break", 110); }
        @Override public void onStart(ServerPlayer p, EventState s) { super.onStart(p,s); s.data().putInt("wet",0); }
        @Override public void onTick(ServerPlayer p, EventState s) {
            int ticks=p.isInWater()?s.data().getInt("wet")+1:0; s.data().putInt("wet",ticks);
            if(s.elapsedTicks()%10==0) progress(p,id(),ticks/20,6);
        }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return s.data().getInt("wet")>=120; }
        @Override public void onEnd(ServerPlayer p, EventState s) { complete(p,s,new ItemStack(Items.PRISMARINE_SHARD,10)); }
    }
    private static final class BlockClimber extends Challenge {
        BlockClimber() { super("block_climber", 120); }
        @Override public void onStart(ServerPlayer p, EventState s) { super.onStart(p,s); s.data().putDouble("y",p.getY()); }
        @Override public void onTick(ServerPlayer p, EventState s) { if(s.elapsedTicks()%10==0) progress(p,id(),Math.max(0,(int)(p.getY()-s.data().getDouble("y"))),12); }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return p.getY()-s.data().getDouble("y")>=12; }
        @Override public void onEnd(ServerPlayer p, EventState s) { complete(p,s,new ItemStack(Items.LADDER,16)); }
    }
    private static final class NightWatcher extends Challenge {
        NightWatcher() { super("night_watcher", 140); }
        @Override public void onStart(ServerPlayer p, EventState s) { super.onStart(p,s); s.data().putInt("night",0); }
        @Override public void onTick(ServerPlayer p, EventState s) {
            boolean night=!p.serverLevel().isDay();
            int ticks=night?s.data().getInt("night")+1:0; s.data().putInt("night",ticks);
            if(s.elapsedTicks()%20==0) progress(p,id(),ticks/20,10);
        }
        @Override public boolean shouldFinish(ServerPlayer p, EventState s) { return s.data().getInt("night")>=200; }
        @Override public void onEnd(ServerPlayer p, EventState s) { complete(p,s,new ItemStack(Items.PHANTOM_MEMBRANE,4)); }
    }
}
