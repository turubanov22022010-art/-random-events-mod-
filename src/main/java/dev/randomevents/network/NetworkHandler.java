package dev.randomevents.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class NetworkHandler {
    private NetworkHandler() {}
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(TimerSyncPayload.TYPE, TimerSyncPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientTimerState.update(payload)));
        registrar.playToClient(EventIntroPayload.TYPE, EventIntroPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientEventIntroState.show(payload.eventId())));
    }
}
