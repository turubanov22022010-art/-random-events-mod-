package dev.randomevents.client;
import dev.randomevents.RandomEvents;
import dev.randomevents.client.renderer.EpicGuardianRenderer;
import dev.randomevents.registry.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
@EventBusSubscriber(modid=RandomEvents.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class MirrorSelfClient{
 private MirrorSelfClient(){}
 @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(ModEntities.MIRROR_SELF.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.GRAVITY_WARDEN.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.DUNGEON_SENTINEL.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.CHRONOPHAGE.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.GLITCH_HOST.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.DREAM_WARDEN.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.MEMORY_THIEF.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.STORM_CALLER.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.FROZEN_WRAITH.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.SPORE_HEART.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.ECHO_CHAMPION.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.STAR_SENTINEL.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.BLOOD_MARSHAL.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.PAPER_GUARDIAN.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.RIFT_SENTINEL.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.WATCHER.get(),EpicGuardianRenderer::new);e.registerEntityRenderer(ModEntities.TOY_KING.get(),EpicGuardianRenderer::new);}
}