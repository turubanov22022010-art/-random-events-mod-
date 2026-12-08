package dev.randomevents.event.epic;
import dev.randomevents.core.EventRegistry;
import dev.randomevents.event.epic.blood_moon_hunt.BloodMoonHuntEvent;
import dev.randomevents.event.epic.paper_guardians.PaperGuardiansEvent;
import dev.randomevents.event.epic.sky_rift.SkyRiftEvent;
import dev.randomevents.event.epic.watching_gods.WatchingGodsEvent;
import dev.randomevents.event.epic.toy_kingdom.ToyKingdomEvent;
public final class EpicBatchFour {
 private EpicBatchFour(){}
 public static void registerAll(){
  EventRegistry.register(new BloodMoonHuntEvent());
  EventRegistry.register(new PaperGuardiansEvent());
  EventRegistry.register(new SkyRiftEvent());
  EventRegistry.register(new WatchingGodsEvent());
  EventRegistry.register(new ToyKingdomEvent());
 }
}