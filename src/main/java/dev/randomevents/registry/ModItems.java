package dev.randomevents.registry;
import dev.randomevents.RandomEvents;
import dev.randomevents.item.GearHeartItem;
import dev.randomevents.item.GravityCoreItem;
import dev.randomevents.item.DungeonKeyItem;
import dev.randomevents.item.ChronoShardItem;
import dev.randomevents.item.WhaleSongItem;
import dev.randomevents.item.ShadowSealItem;
import dev.randomevents.item.GlitchCureItem;
import dev.randomevents.item.DreamFeatherItem;
import dev.randomevents.item.MemoryShardItem;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;
public final class ModItems{
 public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(RandomEvents.MOD_ID);
 public static final DeferredItem<Item> GEAR_HEART=ITEMS.register("gear_heart",()->new GearHeartItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<Item> MIRROR_TOKEN=ITEMS.register("mirror_token",()->new GearHeartItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<Item> GRAVITY_CORE=ITEMS.register("gravity_core",()->new GravityCoreItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<Item> DUNGEON_KEY=ITEMS.register("dungeon_key",()->new DungeonKeyItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<Item> CHRONO_SHARD=ITEMS.register("chrono_shard",()->new ChronoShardItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<Item> WHALE_SONG=ITEMS.register("whale_song",()->new WhaleSongItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<Item> SHADOW_SEAL=ITEMS.register("shadow_seal",()->new ShadowSealItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<Item> GLITCH_CURE=ITEMS.register("glitch_cure",()->new GlitchCureItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<Item> DREAM_FEATHER=ITEMS.register("dream_feather",()->new DreamFeatherItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<Item> MEMORY_SHARD=ITEMS.register("memory_shard",()->new MemoryShardItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<BlockItem> SPRING_HEART=ITEMS.register("spring_heart",()->new BlockItem(ModBlocks.SPRING_HEART.get(),new Item.Properties()));
 public static final DeferredItem<BlockItem> GRAVITY_ANCHOR=ITEMS.register("gravity_anchor",()->new BlockItem(ModBlocks.GRAVITY_ANCHOR.get(),new Item.Properties()));
 public static final DeferredItem<BlockItem> DUNGEON_SEAL=ITEMS.register("dungeon_seal",()->new BlockItem(ModBlocks.DUNGEON_SEAL.get(),new Item.Properties()));
 public static final DeferredItem<BlockItem> TIME_ANCHOR=ITEMS.register("time_anchor",()->new BlockItem(ModBlocks.TIME_ANCHOR.get(),new Item.Properties()));
 public static final DeferredItem<BlockItem> WIND_PYLON=ITEMS.register("wind_pylon",()->new BlockItem(ModBlocks.WIND_PYLON.get(),new Item.Properties()));
 public static final DeferredItem<BlockItem> MARKET_SIGIL=ITEMS.register("market_sigil",()->new BlockItem(ModBlocks.MARKET_SIGIL.get(),new Item.Properties()));
 public static final DeferredItem<BlockItem> GLITCH_NODE=ITEMS.register("glitch_node",()->new BlockItem(ModBlocks.GLITCH_NODE.get(),new Item.Properties()));
 public static final DeferredItem<BlockItem> DREAM_ANCHOR=ITEMS.register("dream_anchor",()->new BlockItem(ModBlocks.DREAM_ANCHOR.get(),new Item.Properties()));
 public static final DeferredItem<BlockItem> MEMORY_FRAGMENT=ITEMS.register("memory_fragment",()->new BlockItem(ModBlocks.MEMORY_FRAGMENT.get(),new Item.Properties()));
 public static final DeferredItem<Item> STORM_HEART=ITEMS.register("storm_heart",()->new GearHeartItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<BlockItem> STORM_TOTEM=ITEMS.register("storm_totem",()->new BlockItem(ModBlocks.STORM_TOTEM.get(),new Item.Properties()));
 public static final DeferredItem<Item> ICE_HOURGLASS=ITEMS.register("ice_hourglass",()->new GearHeartItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<BlockItem> FROZEN_CLOCK=ITEMS.register("frozen_clock",()->new BlockItem(ModBlocks.FROZEN_CLOCK.get(),new Item.Properties()));
 public static final DeferredItem<Item> SPORE_ANTIDOTE=ITEMS.register("spore_antidote",()->new GearHeartItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<BlockItem> SPORE_POD=ITEMS.register("spore_pod",()->new BlockItem(ModBlocks.SPORE_POD.get(),new Item.Properties()));
 public static final DeferredItem<Item> ECHO_BLADE=ITEMS.register("echo_blade",()->new GearHeartItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<BlockItem> ARENA_RUNE=ITEMS.register("arena_rune",()->new BlockItem(ModBlocks.ARENA_RUNE.get(),new Item.Properties()));
 public static final DeferredItem<Item> STAR_CORE=ITEMS.register("star_core",()->new GearHeartItem(new Item.Properties().stacksTo(16)));
 public static final DeferredItem<BlockItem> STAR_FRAGMENT=ITEMS.register("star_fragment",()->new BlockItem(ModBlocks.STAR_FRAGMENT.get(),new Item.Properties()));
 private ModItems(){}
 public static void register(IEventBus b){ITEMS.register(b);}
}