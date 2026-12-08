package dev.randomevents.client.renderer;
import dev.randomevents.RandomEvents;
import dev.randomevents.event.epic.clockwork_titan.ClockworkTitan;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
public final class ClockworkTitanModel extends GeoModel<ClockworkTitan>{
 public ResourceLocation getModelResource(ClockworkTitan e){return ResourceLocation.fromNamespaceAndPath(RandomEvents.MOD_ID,"geo/entity/clockwork_titan.geo.json");}
 public ResourceLocation getTextureResource(ClockworkTitan e){return ResourceLocation.fromNamespaceAndPath(RandomEvents.MOD_ID,"textures/entity/clockwork_titan.png");}
 public ResourceLocation getAnimationResource(ClockworkTitan e){return ResourceLocation.fromNamespaceAndPath(RandomEvents.MOD_ID,"animations/entity/clockwork_titan.animation.json");}
}