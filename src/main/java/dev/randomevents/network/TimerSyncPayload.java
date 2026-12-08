package dev.randomevents.network;

import dev.randomevents.RandomEvents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record TimerSyncPayload(int mode, boolean frozen, long remaining, long total, String eventId, int elapsed, int duration) implements CustomPacketPayload {
    public static final int HIDDEN=0, COUNTDOWN=1, PAUSED=2, ACTIVE=3;
    public static final Type<TimerSyncPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(RandomEvents.MOD_ID,"timer_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf,TimerSyncPayload> CODEC=StreamCodec.of(TimerSyncPayload::write,TimerSyncPayload::read);
    private static void write(RegistryFriendlyByteBuf b,TimerSyncPayload p){b.writeVarInt(p.mode);b.writeBoolean(p.frozen);b.writeVarLong(p.remaining);b.writeVarLong(p.total);b.writeUtf(p.eventId,128);b.writeVarInt(p.elapsed);b.writeVarInt(p.duration);}
    private static TimerSyncPayload read(RegistryFriendlyByteBuf b){return new TimerSyncPayload(b.readVarInt(),b.readBoolean(),b.readVarLong(),b.readVarLong(),b.readUtf(128),b.readVarInt(),b.readVarInt());}
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
