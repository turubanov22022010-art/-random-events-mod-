package dev.randomevents.event.epic.guardian;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
public final class EpicGuardianEntity extends Monster implements GeoEntity {
 private final AnimatableInstanceCache cache=new SingletonAnimatableInstanceCache(this);private int phase;
 public EpicGuardianEntity(EntityType<? extends EpicGuardianEntity> type,Level level){super(type,level);xpReward=18;}
 public static AttributeSupplier.Builder createAttributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,90).add(Attributes.ATTACK_DAMAGE,10).add(Attributes.MOVEMENT_SPEED,.31).add(Attributes.KNOCKBACK_RESISTANCE,.35).add(Attributes.FOLLOW_RANGE,40);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1.12,true));goalSelector.addGoal(7,new LookAtPlayerGoal(this,Player.class,24));goalSelector.addGoal(8,new RandomLookAroundGoal(this));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));}
 private String id(){return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath();}
 public void setPhase(int value){if(phase!=value){phase=value;triggerAnim("movement","phase_change");}}
 public void attackAnimation(){triggerAnim("movement","attack");}
 @Override public void registerControllers(AnimatableManager.ControllerRegistrar c){String id=id();c.add(new AnimationController<>(this,"movement",4,s->s.setAndContinue(s.isMoving()?RawAnimation.begin().thenLoop("animation."+id+".walk"):RawAnimation.begin().thenLoop("animation."+id+".idle"))).triggerableAnim("attack",RawAnimation.begin().thenPlay("animation."+id+".attack")).triggerableAnim("phase_change",RawAnimation.begin().thenPlay("animation."+id+".phase_change")));}
 @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
}