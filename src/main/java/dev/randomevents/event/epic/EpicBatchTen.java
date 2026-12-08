package dev.randomevents.event.epic;
import dev.randomevents.core.EventRegistry;
import dev.randomevents.event.epic.crystal_resonance.CrystalResonanceEvent;
import dev.randomevents.event.epic.nightmare_realm.NightmareRealmEvent;
import dev.randomevents.event.epic.ent_march.EntMarchEvent;
import dev.randomevents.event.epic.world_eater.WorldEaterEvent;
import dev.randomevents.event.epic.architect_trial.ArchitectTrialEvent;
public final class EpicBatchTen {
 private EpicBatchTen(){}
 public static void registerAll(){
  EventRegistry.register(new CrystalResonanceEvent());
  EventRegistry.register(new NightmareRealmEvent());
  EventRegistry.register(new EntMarchEvent());
  EventRegistry.register(new WorldEaterEvent());
  EventRegistry.register(new ArchitectTrialEvent());
 }
}