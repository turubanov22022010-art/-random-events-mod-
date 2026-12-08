package dev.randomevents.client.renderer;

import dev.randomevents.RandomEvents;
import dev.randomevents.event.epic.sky_whale.SkyWhaleEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class SkyWhaleModel extends GeoModel<SkyWhaleEntity> {
    @Override
    public ResourceLocation getModelResource(SkyWhaleEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(RandomEvents.MOD_ID, "geo/entity/sky_whale.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(SkyWhaleEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(RandomEvents.MOD_ID, "textures/entity/sky_whale.png");
    }

    @Override
    public ResourceLocation getAnimationResource(SkyWhaleEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(RandomEvents.MOD_ID, "animations/entity/sky_whale.animation.json");
    }
}
