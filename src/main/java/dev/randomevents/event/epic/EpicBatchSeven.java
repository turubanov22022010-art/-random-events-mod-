package dev.randomevents.event.epic;
import dev.randomevents.core.EventRegistry;
import dev.randomevents.event.epic.mad_alchemist.MadAlchemistEvent;
import dev.randomevents.event.epic.last_lighthouse.LastLighthouseEvent;
import dev.randomevents.event.epic.ant_colony.AntColonyEvent;
import dev.randomevents.event.epic.dice_god.DiceGodEvent;
import dev.randomevents.event.epic.phantom_orchestra.PhantomOrchestraEvent;
public final class EpicBatchSeven {
 private EpicBatchSeven(){}
 public static void registerAll(){
  EventRegistry.register(new MadAlchemistEvent());
  EventRegistry.register(new LastLighthouseEvent());
  EventRegistry.register(new AntColonyEvent());
  EventRegistry.register(new DiceGodEvent());
  EventRegistry.register(new PhantomOrchestraEvent());
 }
}