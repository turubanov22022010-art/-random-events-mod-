package dev.randomevents;
import dev.randomevents.command.EventCommands;
import dev.randomevents.config.EventConfig;
import dev.randomevents.core.*;
import dev.randomevents.event.epic.clockwork_titan.ClockworkTitanEvent;
import dev.randomevents.event.epic.gravity_wells.GravityWellsEvent;
import dev.randomevents.event.epic.living_dungeon.LivingDungeonEvent;
import dev.randomevents.event.epic.time_loop.TimeLoopEvent;
import dev.randomevents.event.epic.sky_whale.SkyWhaleEvent;
import dev.randomevents.event.epic.shadow_market.ShadowMarketEvent;
import dev.randomevents.event.epic.glitch_plague.GlitchPlagueEvent;
import dev.randomevents.event.epic.dream_realm.DreamRealmEvent;
import dev.randomevents.event.epic.memory_thief.MemoryThiefEvent;
import dev.randomevents.event.epic.storm_caller.StormCallerEvent;
import dev.randomevents.event.epic.frozen_time_bubble.FrozenTimeBubbleEvent;
import dev.randomevents.event.epic.spore_blight.SporeBlightEvent;
import dev.randomevents.event.epic.echo_arena.EchoArenaEvent;
import dev.randomevents.event.epic.starfall.StarfallEvent;
import dev.randomevents.event.epic.blood_moon_hunt.BloodMoonHuntEvent;
import dev.randomevents.event.epic.paper_guardians.PaperGuardiansEvent;
import dev.randomevents.event.epic.sky_rift.SkyRiftEvent;
import dev.randomevents.event.epic.watching_gods.WatchingGodsEvent;
import dev.randomevents.event.epic.toy_kingdom.ToyKingdomEvent;
import dev.randomevents.network.NetworkHandler;
import dev.randomevents.registry.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Mod(RandomEvents.MOD_ID) public final class RandomEvents{
 public static final String MOD_ID="random_events";public static final Logger LOGGER=LoggerFactory.getLogger(MOD_ID);
 public RandomEvents(IEventBus b){ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.COMMON,EventConfig.SPEC);b.addListener(NetworkHandler::register);ModEntities.register(b);ModBlocks.register(b);ModItems.register(b);ModSounds.register(b);EventRegistry.registerAll();NeoForge.EVENT_BUS.register(EventManager.class);NeoForge.EVENT_BUS.addListener(EventCommands::register);NeoForge.EVENT_BUS.addListener(ClockworkTitanEvent::onSpringHeartBroken);NeoForge.EVENT_BUS.addListener(GravityWellsEvent::onAnchorBroken);NeoForge.EVENT_BUS.addListener(LivingDungeonEvent::onSealBroken);NeoForge.EVENT_BUS.addListener(TimeLoopEvent::onAnchorBroken);NeoForge.EVENT_BUS.addListener(SkyWhaleEvent::onPylonBroken);NeoForge.EVENT_BUS.addListener(ShadowMarketEvent::onSigilBroken);NeoForge.EVENT_BUS.addListener(GlitchPlagueEvent::onNodeBroken);NeoForge.EVENT_BUS.addListener(DreamRealmEvent::onAnchorBroken);NeoForge.EVENT_BUS.addListener(MemoryThiefEvent::onFragmentBroken);NeoForge.EVENT_BUS.addListener(StormCallerEvent::onTotemBroken);NeoForge.EVENT_BUS.addListener(FrozenTimeBubbleEvent::onClockBroken);NeoForge.EVENT_BUS.addListener(SporeBlightEvent::onPodBroken);NeoForge.EVENT_BUS.addListener(EchoArenaEvent::onRuneBroken);NeoForge.EVENT_BUS.addListener(StarfallEvent::onFragmentBroken);NeoForge.EVENT_BUS.addListener(BloodMoonHuntEvent::onAltarBroken);NeoForge.EVENT_BUS.addListener(PaperGuardiansEvent::onSealBroken);NeoForge.EVENT_BUS.addListener(SkyRiftEvent::onAnchorBroken);NeoForge.EVENT_BUS.addListener(WatchingGodsEvent::onEyeBroken);NeoForge.EVENT_BUS.addListener(ToyKingdomEvent::onChestBroken);LOGGER.info("Random Events initialized");}
}