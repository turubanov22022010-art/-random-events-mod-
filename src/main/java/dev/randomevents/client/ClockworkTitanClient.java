package dev.randomevents.client;
import dev.randomevents.RandomEvents;
import dev.randomevents.client.renderer.ClockworkTitanRenderer;
import dev.randomevents.registry.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
@EventBusSubscriber(modid=RandomEvents.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class ClockworkTitanClient{
 private ClockworkTitanClient(){}
 @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(ModEntities.CLOCKWORK_TITAN.get(),ClockworkTitanRenderer::new);}
}