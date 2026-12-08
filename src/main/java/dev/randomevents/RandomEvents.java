package dev.randomevents;

import dev.randomevents.command.EventCommands;
import dev.randomevents.config.EventConfig;
import dev.randomevents.core.EventManager;
import dev.randomevents.core.EventRegistry;
import dev.randomevents.network.NetworkHandler;
import dev.randomevents.registry.ModBlocks;
import dev.randomevents.registry.ModEntities;
import dev.randomevents.registry.ModItems;
import dev.randomevents.registry.ModSounds;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(RandomEvents.MOD_ID)
public final class RandomEvents {
    public static final String MOD_ID = "random_events";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public RandomEvents(IEventBus modBus) {
        ModLoadingContext.get().getActiveContainer()
                .registerConfig(ModConfig.Type.COMMON, EventConfig.SPEC);
        modBus.addListener(NetworkHandler::register);

        ModEntities.register(modBus);
        ModBlocks.register(modBus);
        ModItems.register(modBus);
        ModSounds.register(modBus);

        EventRegistry.registerAll();
        NeoForge.EVENT_BUS.register(EventManager.class);
        NeoForge.EVENT_BUS.addListener(EventCommands::register);
        LOGGER.info("Random Events initialized");
    }
}
