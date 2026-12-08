package dev.randomevents.event.epic;
import dev.randomevents.core.EventRegistry;
import dev.randomevents.event.epic.forbidden_library.ForbiddenLibraryEvent;
import dev.randomevents.event.epic.mech_pilot.MechPilotEvent;
import dev.randomevents.event.epic.wishing_well.WishingWellEvent;
import dev.randomevents.event.epic.shapeshifter_hunt.ShapeshifterHuntEvent;
import dev.randomevents.event.epic.sky_pirates.SkyPiratesEvent;
public final class EpicBatchNine {
 private EpicBatchNine(){}
 public static void registerAll(){
  EventRegistry.register(new ForbiddenLibraryEvent());
  EventRegistry.register(new MechPilotEvent());
  EventRegistry.register(new WishingWellEvent());
  EventRegistry.register(new ShapeshifterHuntEvent());
  EventRegistry.register(new SkyPiratesEvent());
 }
}