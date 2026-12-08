package dev.randomevents.client.renderer;
import dev.randomevents.event.epic.clockwork_titan.ClockworkTitan;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
public final class ClockworkTitanRenderer extends GeoEntityRenderer<ClockworkTitan>{public ClockworkTitanRenderer(EntityRendererProvider.Context c){super(c,new ClockworkTitanModel());shadowRadius=1.7F;}}