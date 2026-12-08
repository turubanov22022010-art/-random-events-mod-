package dev.randomevents.client.renderer;
import dev.randomevents.event.epic.guardian.EpicGuardianEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
public final class EpicGuardianRenderer extends GeoEntityRenderer<EpicGuardianEntity>{public EpicGuardianRenderer(EntityRendererProvider.Context c){super(c,new EpicGuardianModel());shadowRadius=.55F;}}