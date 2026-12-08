package dev.randomevents.client.renderer;
import dev.randomevents.RandomEvents;
import dev.randomevents.event.epic.guardian.EpicGuardianEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
public final class EpicGuardianModel extends GeoModel<EpicGuardianEntity>{
 private String id(EpicGuardianEntity e){return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();}
 public ResourceLocation getModelResource(EpicGuardianEntity e){return ResourceLocation.fromNamespaceAndPath(RandomEvents.MOD_ID,"geo/entity/"+id(e)+".geo.json");}
 public ResourceLocation getTextureResource(EpicGuardianEntity e){return ResourceLocation.fromNamespaceAndPath(RandomEvents.MOD_ID,"textures/entity/"+id(e)+".png");}
 public ResourceLocation getAnimationResource(EpicGuardianEntity e){return ResourceLocation.fromNamespaceAndPath(RandomEvents.MOD_ID,"animations/entity/"+id(e)+".animation.json");}
}