/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.entities.hostile.servants.ObsidianMonolith
 *  com.Polarice3.Goety.common.entities.projectiles.NetherMeteor
 *  com.Polarice3.Goety.init.ModSounds
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.tags.DamageTypeTags
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.damagesource.DamageTypes
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  org.jetbrains.annotations.NotNull
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.hostile.servants.ObsidianMonolith;
import com.Polarice3.Goety.common.entities.projectiles.NetherMeteor;
import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.goetyrevelation.config.ApollyonConfig;
import com.goetyrevelation.util.ATAHelper;
import com.goetyrevelation.util.PlayerAbilityHelper;

@Mixin(value={Player.class})
public abstract class PlayerApollyonMixin
extends LivingEntity
implements PlayerAbilityHelper {
    @Unique
    private static final EntityDataAccessor<Float> SPIN = SynchedEntityData.defineId(Player.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    @Unique
    private static final EntityDataAccessor<Integer> INVUL = SynchedEntityData.defineId(Player.class, (EntityDataSerializer)EntityDataSerializers.INT);
    @Unique
    private static final EntityDataAccessor<Integer> METEOR = SynchedEntityData.defineId(Player.class, (EntityDataSerializer)EntityDataSerializers.INT);
    @Unique
    private static final EntityDataAccessor<Integer> METEORING = SynchedEntityData.defineId(Player.class, (EntityDataSerializer)EntityDataSerializers.INT);
    @Unique
    private ObsidianMonolith obsidianMonolith;

    protected PlayerApollyonMixin(EntityType<? extends LivingEntity> p_20966_, Level p_20967_) {
        super(p_20966_, p_20967_);
    }

    @Inject(at={@At(value="TAIL")}, method={"defineSynchedData"})
    private void registerData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(SPIN, 0.0f);
        builder.define(INVUL, 0);
        builder.define(METEOR, 0);
        builder.define(METEORING, 0);
    }

    @Inject(at={@At(value="TAIL")}, method={"readAdditionalSaveData"})
    private void readNbt(CompoundTag p_36215_, CallbackInfo ci) {
        this.setMeteor(p_36215_.getInt("Meteor"));
        this.setMeteoring(p_36215_.getInt("Meteoring"));
    }

    @Inject(at={@At(value="TAIL")}, method={"addAdditionalSaveData"})
    private void writeNbt(CompoundTag p_36265_, CallbackInfo ci) {
        p_36265_.putInt("Meteor", this.getMeteor());
        p_36265_.putInt("Meteoring", this.getMeteoring());
    }

    @Inject(at={@At(value="RETURN")}, method={"isInvulnerableTo"}, cancellable=true)
    private void invul(DamageSource p_36249_, CallbackInfoReturnable<Boolean> cir) {
        if (!p_36249_.is(DamageTypes.FELL_OUT_OF_WORLD)
                && !p_36249_.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && this.getInvulTick() > 0
                && ((Boolean)ApollyonConfig.PLAYER_INVULNERABLE.get()).booleanValue()) {
            cir.setReturnValue(true);
        }
        if (p_36249_.is(DamageTypeTags.IS_EXPLOSION) && this.getMeteoring() > 0) {
            cir.setReturnValue(true);
        }
        if (p_36249_.is(DamageTypeTags.IS_FIRE) && ATAHelper.hasHalo(this)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(at={@At(value="RETURN")}, method={"aiStep"})
    private void spinTick(CallbackInfo ci) {
        if (this.getInvulTick() > 0) {
            this.setInvulTick(this.getInvulTick() - 1);
        }
        if (this.level().isClientSide && this.isAlive()) {
            if (this.getSpin() < 3.14f) {
                this.setSpin(this.getSpin() + 0.01f);
            } else {
                this.setSpin(-3.14f);
            }
        }
        // 以下均为服务端状态推进与实体生成，客户端重复执行会造成陨石幽灵实体与状态漂移。
        if (this.level().isClientSide) {
            return;
        }
        if (this.isAlive()) {
            if (ATAHelper.hasHalo(this)) {
                if (this.getMeteor() > 0) {
                    this.setMeteor(this.getMeteor() - 1);
                }
                if (this.getMeteoring() > 0) {
                    this.setMeteoring(this.getMeteoring() - 1);
                }
                if (this.level().dimension() == Level.NETHER && this.tickCount % 25 == 0) {
                    this.heal(0.8f);
                }
            }
            if (this.getMeteoring() > 0) {
                ServerLevel serverLevel;
                if (this.tickCount % 20 == 0) {
                    BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos(this.getRandomX(0.2), this.getY(), this.getRandomZ(0.2));
                    while ((double)blockPos.getY() < this.getY() + 64.0 && !this.level().getBlockState((BlockPos)blockPos).isSolidRender((BlockGetter)this.level(), (BlockPos)blockPos)) {
                        blockPos.move(Direction.UP);
                    }
                    if ((double)blockPos.getY() > this.getY() + 32.0) {
                        NetherMeteor fireball = this.getNetherMeteor();
                        fireball.setDangerous(false);
                        fireball.setPos((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ());
                        this.level().addFreshEntity((Entity)fireball);
                    }
                }
                if (!this.level().isClientSide && !(serverLevel = (ServerLevel)this.level()).isThundering()) {
                    serverLevel.setWeatherParameters(0, 6000, true, true);
                }
            }
        }
    }

    @Inject(at={@At(value="RETURN")}, method={"getDeathSound"}, cancellable=true)
    private void deathSound(CallbackInfoReturnable<SoundEvent> cir) {
        if (ATAHelper.hasHalo(this)) {
            cir.setReturnValue(((SoundEvent)ModSounds.APOSTLE_DEATH.get()));
        }
    }

    @Inject(at={@At(value="RETURN")}, method={"getHurtSound"}, cancellable=true)
    private void hurtSound(DamageSource p_36310_, CallbackInfoReturnable<SoundEvent> cir) {
        if (ATAHelper.hasHalo(this)) {
            cir.setReturnValue(((SoundEvent)ModSounds.APOSTLE_HURT.get()));
        }
    }

    @ModifyArg(at=@At(value="INVOKE", target="Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"), index=1, method={"hurt"})
    private float modifyTokenDamage(float p_21017_) {
        if (this.getInvulTick() > 0 && !((Boolean)ApollyonConfig.PLAYER_INVULNERABLE.get()).booleanValue()) {
            p_21017_ *= 0.2f;
        }
        // 晋升之环的维度减伤统一在 ApollyonEvents 处理，这里不再重复乘算
        return p_21017_;
    }

    @Override
    public float getSpin() {
        return ((Float)this.entityData.get(SPIN)).floatValue();
    }

    @Override
    public void setSpin(float spin) {
        this.entityData.set(SPIN, Float.valueOf(spin));
    }

    @Override
    public int getInvulTick() {
        return (Integer)this.entityData.get(INVUL);
    }

    @Override
    public void setInvulTick(int tick) {
        this.entityData.set(INVUL, tick);
    }

    @Override
    public int getMeteor() {
        return (Integer)this.entityData.get(METEOR);
    }

    @Override
    public void setMeteor(int tick) {
        this.entityData.set(METEOR, tick);
    }

    @Override
    public int getMeteoring() {
        return (Integer)this.entityData.get(METEORING);
    }

    @Override
    public void setMeteoring(int tick) {
        this.entityData.set(METEORING, tick);
    }

    @Override
    public ObsidianMonolith getMonolith() {
        return this.obsidianMonolith;
    }

    @Override
    public void setMonolith(ObsidianMonolith obsidianMonolith) {
        this.obsidianMonolith = obsidianMonolith;
    }

    @Unique
    @NotNull
    private NetherMeteor getNetherMeteor() {
        int range = this.getHealth() < this.getMaxHealth() / 2.0f ? 450 : 900;
        int trueRange = this.getHealth() < this.getMaxHealth() / 4.0f ? range / 2 : range;
        RandomSource random = this.level().random;
        double d = random.nextBoolean() ? 1.0 : -1.0;
        double e = random.nextBoolean() ? 1.0 : -1.0;
        double d2 = (double)random.nextInt(trueRange) * d;
        double d3 = -900.0;
        double d4 = (double)random.nextInt(trueRange) * e;
        return new NetherMeteor(this.level(), (LivingEntity)this, d2, d3, d4);
    }
}





