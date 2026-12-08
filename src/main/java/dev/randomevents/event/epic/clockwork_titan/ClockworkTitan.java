package dev.randomevents.event.epic.clockwork_titan;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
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
public final class ClockworkTitan extends Monster implements GeoEntity {
 private final AnimatableInstanceCache cache=new SingletonAnimatableInstanceCache(this);
 public ClockworkTitan(EntityType<? extends ClockworkTitan> type,Level level){super(type,level);this.xpReward=35;}
 public static AttributeSupplier.Builder createAttributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,300).add(Attributes.ATTACK_DAMAGE,16).add(Attributes.MOVEMENT_SPEED,.27).add(Attributes.KNOCKBACK_RESISTANCE,.9).add(Attributes.FOLLOW_RANGE,40);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1.15,true));goalSelector.addGoal(7,new LookAtPlayerGoal(this,Player.class,24));goalSelector.addGoal(8,new RandomLookAroundGoal(this));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));}
 public void attackAnimation(){triggerAnim("movement","attack");}
 public void phaseAnimation(){triggerAnim("movement","phase_change");}
 @Override public void registerControllers(AnimatableManager.ControllerRegistrar c){c.add(new AnimationController<>(this,"movement",4,s->s.setAndContinue(s.isMoving()?RawAnimation.begin().thenLoop("animation.clockwork_titan.walk"):RawAnimation.begin().thenLoop("animation.clockwork_titan.idle"))).triggerableAnim("attack",RawAnimation.begin().thenPlay("animation.clockwork_titan.attack")).triggerableAnim("phase_change",RawAnimation.begin().thenPlay("animation.clockwork_titan.phase_change")));}
 @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
}