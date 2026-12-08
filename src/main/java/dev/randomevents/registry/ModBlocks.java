package dev.randomevents.registry;
import dev.randomevents.RandomEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;
public final class ModBlocks{
 public static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(RandomEvents.MOD_ID);
 public static final DeferredBlock<Block> SPRING_HEART=BLOCKS.register("spring_heart",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.5F).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> GRAVITY_ANCHOR=BLOCKS.register("gravity_anchor",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(3.0F).lightLevel(state->7).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> DUNGEON_SEAL=BLOCKS.register("dungeon_seal",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(3.5F).lightLevel(state->5).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> TIME_ANCHOR=BLOCKS.register("time_anchor",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(3.0F).lightLevel(state->9).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> WIND_PYLON=BLOCKS.register("wind_pylon",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(3.0F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> MARKET_SIGIL=BLOCKS.register("market_sigil",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(2.5F).lightLevel(state->5).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> GLITCH_NODE=BLOCKS.register("glitch_node",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).strength(3.0F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> DREAM_ANCHOR=BLOCKS.register("dream_anchor",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> MEMORY_FRAGMENT=BLOCKS.register("memory_fragment",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2.8F).lightLevel(state->7).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> STORM_TOTEM=BLOCKS.register("storm_totem",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> FROZEN_CLOCK=BLOCKS.register("frozen_clock",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> SPORE_POD=BLOCKS.register("spore_pod",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> ARENA_RUNE=BLOCKS.register("arena_rune",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> STAR_FRAGMENT=BLOCKS.register("star_fragment",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> BLOOD_ALTAR=BLOCKS.register("blood_altar",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> PAPER_SEAL=BLOCKS.register("paper_seal",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> RIFT_ANCHOR=BLOCKS.register("rift_anchor",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> WATCHING_EYE=BLOCKS.register("watching_eye",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> TOY_CHEST=BLOCKS.register("toy_chest",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> MIMIC_CHEST=BLOCKS.register("mimic_chest",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> TIDAL_BEACON=BLOCKS.register("tidal_beacon",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> GHOST_SIGNAL=BLOCKS.register("ghost_signal",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> BONE_ROOT=BLOCKS.register("bone_root",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 public static final DeferredBlock<Block> NEON_PYLON=BLOCKS.register("neon_pylon",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).strength(2.8F).lightLevel(state->8).noOcclusion().noCollission()));
 private ModBlocks(){}
 public static void register(IEventBus b){BLOCKS.register(b);}
}