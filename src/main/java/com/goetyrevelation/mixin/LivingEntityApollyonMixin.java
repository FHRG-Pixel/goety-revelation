/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.effects.GoetyEffects
 *  com.Polarice3.Goety.common.entities.boss.Apostle
 *  com.Polarice3.Goety.common.entities.neutral.Owned
 *  com.Polarice3.Goety.common.entities.util.SummonCircle
 *  com.Polarice3.Goety.init.ModSounds
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.targeting.TargetingConditions
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.ServerLevelAccessor
 *  net.minecraft.world.level.material.Fluid
 *  net.minecraft.world.level.material.FluidState
 *  net.minecraft.world.level.material.Fluids
 *  net.minecraft.world.phys.AABB
 *  net.minecraftforge.common.ForgeHooks
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.common.entities.util.SummonCircle;
import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.goetyrevelation.config.ApollyonConfig;
import com.goetyrevelation.entity.ModEntityTypes;
import com.goetyrevelation.entity.WitherServant;
import com.goetyrevelation.util.ATAHelper;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import com.goetyrevelation.util.PlayerAbilityHelper;

@Mixin(value={LivingEntity.class})
public abstract class LivingEntityApollyonMixin extends Entity implements com.goetyrevelation.util.ApostleDeathStateAccess {
    @Unique
    private int allTitlesApostle_1_20_1$ambientSoundTime;

    @Shadow
    protected boolean dead;

    @Override
    public void revelation$setDead(boolean value) {
        this.dead = value;
    }

    @Shadow
    protected abstract float getSoundVolume();

    @Shadow
    public abstract float getHealth();

    public LivingEntityApollyonMixin(EntityType<?> p_19870_, Level p_19871_) {
        super(p_19870_, p_19871_);
    }

    @Inject(at={@At(value="RETURN")}, method={"checkTotemDeathProtection"}, cancellable=true)
    private void protect(DamageSource p_21263_, CallbackInfoReturnable<Boolean> cir) {
        Player player;
        LivingEntity living = (LivingEntity)(Object)this;
        if (living instanceof Player && ATAHelper.hasHalo((LivingEntity)(player = (Player)living)) && ((PlayerAbilityHelper)player).getMeteor() <= 0) {
            player.setHealth(player.getMaxHealth() / 2.0f);
            ((PlayerAbilityHelper)player).setMeteor(36000);
            ((PlayerAbilityHelper)player).setMeteoring(6000);
            ((PlayerAbilityHelper)player).setInvulTick(600);
            this.allTitlesApostle_1_20_1$spawnWitherServant(player);
            cir.setReturnValue(true);
        }
    }

    @Inject(at={@At(value="RETURN")}, method={"tick"})
    private void getTarget(CallbackInfo ci) {
        Mob mob;
        LivingEntity target;
        LivingEntity livingEntity = (LivingEntity)(Object)this;
        // 全 FOLLOW_RANGE 的 Owned 扫描很昂贵，降到每 10 tick 一次
        if (livingEntity.tickCount % 10 != 0) {
            return;
        }
        if (livingEntity instanceof Mob && (target = (mob = (Mob)livingEntity).getTarget()) != null && mob.isAlive() && target instanceof Player) {
            Player player = (Player)target;
            Owned owned = (Owned)mob.level().getNearestEntity(Owned.class, TargetingConditions.DEFAULT, (LivingEntity)mob, 0.0, 0.0, 0.0, new AABB(mob.blockPosition()).inflate(mob.getAttributeValue(Attributes.FOLLOW_RANGE)));
            if (owned != null && owned.getTrueOwner() == player && !owned.isDeadOrDying()) {
                mob.setTarget((LivingEntity)owned);
            }
        }
    }

    @Inject(at={@At(value="HEAD")}, method={"canStandOnFluid"}, cancellable=true)
    private void walkOnLava(FluidState p_204042_, CallbackInfoReturnable<Boolean> cir) {
        Player player;
        LivingEntity livingEntity = (LivingEntity)(Object)this;
        if (livingEntity instanceof Player && ATAHelper.hasHalo((LivingEntity)(player = (Player)livingEntity))) {
            cir.setReturnValue(p_204042_.is(Fluids.LAVA) && !player.isCrouching());
        }
    }

    @Inject(at={@At(value="HEAD")}, method={"baseTick"})
    private void ambientSound(CallbackInfo ci) {
        Player player;
        LivingEntity livingEntity = (LivingEntity)(Object)this;
        if (livingEntity instanceof Player && ATAHelper.hasHalo((LivingEntity)(player = (Player)livingEntity)) && player.isAlive() && player.getRandom().nextInt(1000) < this.allTitlesApostle_1_20_1$ambientSoundTime++) {
            this.allTitlesApostle_1_20_1$resetAmbientSoundTime();
            if (((Boolean)ApollyonConfig.ENABLE_PLAYER_AMBIENT.get()).booleanValue()) {
                player.playSound((SoundEvent)ModSounds.APOSTLE_AMBIENT.get(), this.getSoundVolume(), this.getSoundVolume());
            }
        }
    }

    @Inject(at={@At(value="HEAD")}, method={"playHurtSound"})
    private void hurtSound(DamageSource p_21160_, CallbackInfo ci) {
        this.allTitlesApostle_1_20_1$resetAmbientSoundTime();
    }

    @Inject(at={@At(value="HEAD")}, method={"hurt"})
    private void burn(DamageSource p_21016_, float p_21017_, CallbackInfoReturnable<Boolean> cir) {
        if (p_21016_.getEntity() == null) {
            return;
        }
        Entity entity = p_21016_.getEntity();
        if (entity instanceof Player) {
            Player player = (Player)entity;
            if (!this.isInvulnerableTo(p_21016_)
                    && !((LivingEntity) (Object) this).isDamageSourceBlocked(p_21016_)
                    && ATAHelper.hasHalo((LivingEntity)player)) {
                ((LivingEntity)(Object)this).addEffect(new MobEffectInstance(GoetyEffects.BURN_HEX, 100), this);
            }
        }
    }

    @Unique
    private void allTitlesApostle_1_20_1$spawnWitherServant(Player player) {
        Level level = player.level();
        WitherServant witherBoss = new WitherServant((EntityType<? extends WitherServant>)((EntityType)ModEntityTypes.WITHER_SERVANT.get()), player.level());
        witherBoss.setTrueOwner((LivingEntity)player);
        witherBoss.finalizeSpawn((ServerLevelAccessor)((ServerLevel)level), level.getCurrentDifficultyAt(player.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
        SummonCircle summonCircle = new SummonCircle(level, player.blockPosition().offset(0, 2, 0), (Entity)witherBoss, false, true, (LivingEntity)player);
        level.addFreshEntity((Entity)summonCircle);
    }

    @Unique
    public int allTitlesApostle_1_20_1$getAmbientSoundInterval() {
        return 440;
    }

    @Unique
    private void allTitlesApostle_1_20_1$resetAmbientSoundTime() {
        this.allTitlesApostle_1_20_1$ambientSoundTime = -this.allTitlesApostle_1_20_1$getAmbientSoundInterval();
    }
}








