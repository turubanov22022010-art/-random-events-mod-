package dev.randomevents.client;

import dev.randomevents.RandomEvents;
import dev.randomevents.client.renderer.SkyWhaleRenderer;
import dev.randomevents.registry.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = RandomEvents.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SkyWhaleClient {
    private SkyWhaleClient() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SKY_WHALE.get(), SkyWhaleRenderer::new);
    }
}
