package dev.randomevents.client.renderer;

import dev.randomevents.event.epic.sky_whale.SkyWhaleEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class SkyWhaleRenderer extends GeoEntityRenderer<SkyWhaleEntity> {
    public SkyWhaleRenderer(EntityRendererProvider.Context context) {
        super(context, new SkyWhaleModel());
        shadowRadius = 1.4F;
    }
}
