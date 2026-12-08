package dev.randomevents.client.renderer;

import dev.randomevents.event.epic.shadow_market.ShadowBrokerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class ShadowBrokerRenderer extends GeoEntityRenderer<ShadowBrokerEntity> {
    public ShadowBrokerRenderer(EntityRendererProvider.Context context) {
        super(context, new ShadowBrokerModel());
        shadowRadius = 0.55F;
    }
}
