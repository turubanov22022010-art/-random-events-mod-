package dev.randomevents.event.epic;
import dev.randomevents.core.EventRegistry;
import dev.randomevents.event.epic.cursed_compass.CursedCompassEvent;
import dev.randomevents.event.epic.puppet_master.PuppetMasterEvent;
import dev.randomevents.event.epic.item_devourer.ItemDevourerEvent;
import dev.randomevents.event.epic.elemental_shrines.ElementalShrinesEvent;
import dev.randomevents.event.epic.sandworm.SandwormEvent;
public final class EpicBatchSix {
 private EpicBatchSix(){}
 public static void registerAll(){
  EventRegistry.register(new CursedCompassEvent());
  EventRegistry.register(new PuppetMasterEvent());
  EventRegistry.register(new ItemDevourerEvent());
  EventRegistry.register(new ElementalShrinesEvent());
  EventRegistry.register(new SandwormEvent());
 }
}