package dev.randomevents.event.epic;
import dev.randomevents.core.EventRegistry;
import dev.randomevents.event.epic.mimic_outbreak.MimicOutbreakEvent;
import dev.randomevents.event.epic.tidal_wave.TidalWaveEvent;
import dev.randomevents.event.epic.ghost_train.GhostTrainEvent;
import dev.randomevents.event.epic.bone_garden.BoneGardenEvent;
import dev.randomevents.event.epic.neon_city.NeonCityEvent;
public final class EpicBatchFive {
 private EpicBatchFive(){}
 public static void registerAll(){
  EventRegistry.register(new MimicOutbreakEvent());
  EventRegistry.register(new TidalWaveEvent());
  EventRegistry.register(new GhostTrainEvent());
  EventRegistry.register(new BoneGardenEvent());
  EventRegistry.register(new NeonCityEvent());
 }
}