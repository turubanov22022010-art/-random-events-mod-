package dev.randomevents.event.epic;
import dev.randomevents.core.EventRegistry;
import dev.randomevents.event.epic.ice_titan_thaw.IceTitanThawEvent;
import dev.randomevents.event.epic.soul_lanterns.SoulLanternsEvent;
import dev.randomevents.event.epic.portal_chase.PortalChaseEvent;
import dev.randomevents.event.epic.honey_war.HoneyWarEvent;
import dev.randomevents.event.epic.silent_apocalypse.SilentApocalypseEvent;
public final class EpicBatchEight {
 private EpicBatchEight(){}
 public static void registerAll(){
  EventRegistry.register(new IceTitanThawEvent());
  EventRegistry.register(new SoulLanternsEvent());
  EventRegistry.register(new PortalChaseEvent());
  EventRegistry.register(new HoneyWarEvent());
  EventRegistry.register(new SilentApocalypseEvent());
 }
}