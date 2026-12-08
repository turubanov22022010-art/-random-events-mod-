package dev.randomevents.event.epic;
import dev.randomevents.core.EventRegistry;
import dev.randomevents.event.epic.storm_caller.StormCallerEvent;
import dev.randomevents.event.epic.frozen_time_bubble.FrozenTimeBubbleEvent;
import dev.randomevents.event.epic.spore_blight.SporeBlightEvent;
import dev.randomevents.event.epic.echo_arena.EchoArenaEvent;
import dev.randomevents.event.epic.starfall.StarfallEvent;
public final class EpicBatchThree {
 private EpicBatchThree(){}
 public static void registerAll(){
  EventRegistry.register(new StormCallerEvent());
  EventRegistry.register(new FrozenTimeBubbleEvent());
  EventRegistry.register(new SporeBlightEvent());
  EventRegistry.register(new EchoArenaEvent());
  EventRegistry.register(new StarfallEvent());
 }
}