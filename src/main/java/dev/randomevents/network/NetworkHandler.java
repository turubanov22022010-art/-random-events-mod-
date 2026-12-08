package dev.randomevents.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class NetworkHandler {
    private NetworkHandler(){}
    public static void register(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToClient(TimerSyncPayload.TYPE,TimerSyncPayload.CODEC,
            (payload,context)->context.enqueueWork(()->ClientTimerState.update(payload)));
    }
}
