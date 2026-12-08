package dev.randomevents.network;

import dev.randomevents.RandomEvents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record EventIntroPayload(String eventId) implements CustomPacketPayload {
    public static final Type<EventIntroPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(RandomEvents.MOD_ID, "event_intro"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EventIntroPayload> CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeUtf(payload.eventId(), 128),
            buf -> new EventIntroPayload(buf.readUtf(128)));
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
