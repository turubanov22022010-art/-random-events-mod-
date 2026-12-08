package dev.randomevents.registry;
import dev.randomevents.RandomEvents;
import dev.randomevents.event.epic.clockwork_titan.ClockworkTitan;
import dev.randomevents.event.epic.guardian.EpicGuardianEntity;
import dev.randomevents.event.epic.sky_whale.SkyWhaleEntity;
import dev.randomevents.event.epic.shadow_market.ShadowBrokerEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.*;
public final class ModEntities{
 public static final DeferredRegister<EntityType<?>> ENTITY_TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,RandomEvents.MOD_ID);
 public static final DeferredHolder<EntityType<?>,EntityType<ClockworkTitan>> CLOCKWORK_TITAN=ENTITY_TYPES.register("clockwork_titan",()->EntityType.Builder.of(ClockworkTitan::new,MobCategory.MONSTER).sized(2.2F,3.8F).clientTrackingRange(10).updateInterval(2).build("clockwork_titan"));
 public static final DeferredHolder<EntityType<?>,EntityType<EpicGuardianEntity>> MIRROR_SELF=ENTITY_TYPES.register("mirror_self",()->EntityType.Builder.of(EpicGuardianEntity::new,MobCategory.MONSTER).sized(.7F,2.0F).clientTrackingRange(10).updateInterval(2).build("mirror_self"));
 public static final DeferredHolder<EntityType<?>,EntityType<EpicGuardianEntity>> GRAVITY_WARDEN=ENTITY_TYPES.register("gravity_warden",()->EntityType.Builder.of(EpicGuardianEntity::new,MobCategory.MONSTER).sized(.9F,2.2F).clientTrackingRange(12).updateInterval(2).build("gravity_warden"));
 public static final DeferredHolder<EntityType<?>,EntityType<EpicGuardianEntity>> DUNGEON_SENTINEL=ENTITY_TYPES.register("dungeon_sentinel",()->EntityType.Builder.of(EpicGuardianEntity::new,MobCategory.MONSTER).sized(1.05F,2.5F).clientTrackingRange(12).updateInterval(2).build("dungeon_sentinel"));
 public static final DeferredHolder<EntityType<?>,EntityType<EpicGuardianEntity>> CHRONOPHAGE=ENTITY_TYPES.register("chronophage",()->EntityType.Builder.of(EpicGuardianEntity::new,MobCategory.MONSTER).sized(1.0F,2.4F).clientTrackingRange(12).updateInterval(2).build("chronophage"));
 public static final DeferredHolder<EntityType<?>,EntityType<SkyWhaleEntity>> SKY_WHALE=ENTITY_TYPES.register("sky_whale",()->EntityType.Builder.of(SkyWhaleEntity::new,MobCategory.MONSTER).sized(4.5F,2.6F).clientTrackingRange(16).updateInterval(2).build("sky_whale"));
 public static final DeferredHolder<EntityType<?>,EntityType<ShadowBrokerEntity>> SHADOW_BROKER=ENTITY_TYPES.register("shadow_broker",()->EntityType.Builder.of(ShadowBrokerEntity::new,MobCategory.MONSTER).sized(.7F,2.0F).clientTrackingRange(10).updateInterval(2).build("shadow_broker"));
 public static final DeferredHolder<EntityType<?>,EntityType<EpicGuardianEntity>> GLITCH_HOST=ENTITY_TYPES.register("glitch_host",()->EntityType.Builder.of(EpicGuardianEntity::new,MobCategory.MONSTER).sized(1.0F,2.3F).clientTrackingRange(12).updateInterval(2).build("glitch_host"));
 public static final DeferredHolder<EntityType<?>,EntityType<EpicGuardianEntity>> DREAM_WARDEN=ENTITY_TYPES.register("dream_warden",()->EntityType.Builder.of(EpicGuardianEntity::new,MobCategory.MONSTER).sized(1.0F,2.3F).clientTrackingRange(12).updateInterval(2).build("dream_warden"));
 public static final DeferredHolder<EntityType<?>,EntityType<EpicGuardianEntity>> MEMORY_THIEF=ENTITY_TYPES.register("memory_thief",()->EntityType.Builder.of(EpicGuardianEntity::new,MobCategory.MONSTER).sized(1.0F,2.3F).clientTrackingRange(12).updateInterval(2).build("memory_thief"));
 private ModEntities(){}
 public static void register(IEventBus b){ENTITY_TYPES.register(b);b.addListener(ModEntities::attributes);}
 private static void attributes(EntityAttributeCreationEvent e){e.put(CLOCKWORK_TITAN.get(),ClockworkTitan.createAttributes().build());e.put(MIRROR_SELF.get(),EpicGuardianEntity.createAttributes().build());e.put(GRAVITY_WARDEN.get(),EpicGuardianEntity.createAttributes().build());e.put(DUNGEON_SENTINEL.get(),EpicGuardianEntity.createAttributes().build());e.put(CHRONOPHAGE.get(),EpicGuardianEntity.createAttributes().build());e.put(SKY_WHALE.get(),SkyWhaleEntity.createAttributes().build());e.put(SHADOW_BROKER.get(),ShadowBrokerEntity.createAttributes().build());e.put(GLITCH_HOST.get(),EpicGuardianEntity.createAttributes().build());e.put(DREAM_WARDEN.get(),EpicGuardianEntity.createAttributes().build());e.put(MEMORY_THIEF.get(),EpicGuardianEntity.createAttributes().build());}
}