package dev.randomevents.client.renderer;

import dev.randomevents.RandomEvents;
import dev.randomevents.event.epic.shadow_market.ShadowBrokerEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class ShadowBrokerModel extends GeoModel<ShadowBrokerEntity> {
    @Override
    public ResourceLocation getModelResource(ShadowBrokerEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(RandomEvents.MOD_ID, "geo/entity/shadow_broker.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ShadowBrokerEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(RandomEvents.MOD_ID, "textures/entity/shadow_broker.png");
    }

    @Override
    public ResourceLocation getAnimationResource(ShadowBrokerEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(RandomEvents.MOD_ID, "animations/entity/shadow_broker.animation.json");
    }
}
