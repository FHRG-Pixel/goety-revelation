package com.goetyrevelation.entity;

import com.goetyrevelation.config.EntityConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.UUID;

/**
 * 冰霜隐士冰光束的预警线。
 * <p>
 * 移植自原作 RevelationFix 的 {@code HermitIceBeamWarning}：在目标位置停留 20 tick
 * 作为预警，结束后在同位置生成真正的 {@link HermitIceBeam} 并消散。
 */
public class HermitIceBeamWarning extends Entity {

    public static final int WARNING_TICKS = 20;

    private static final float NORMAL_BONUS = 7.0F;

    private static final EntityDataAccessor<Integer> AGE =
            SynchedEntityData.defineId(HermitIceBeamWarning.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> EMPOWERED =
            SynchedEntityData.defineId(HermitIceBeamWarning.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<UUID>> OWNER =
            SynchedEntityData.defineId(HermitIceBeamWarning.class, EntityDataSerializers.OPTIONAL_UUID);

    private boolean triggered;
    private float damage = EntityConfig.beamDamage;
    private float bonus = NORMAL_BONUS;

    public HermitIceBeamWarning(EntityType<? extends HermitIceBeamWarning> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static HermitIceBeamWarning spawn(IceHermitEntity owner, Vec3 feet, boolean empowered) {
        return spawn(owner, feet, empowered, EntityConfig.beamDamage, NORMAL_BONUS);
    }

    public static HermitIceBeamWarning spawn(IceHermitEntity owner, Vec3 feet, boolean empowered,
                                             float damage, float bonus) {
        Level level = owner.level();
        HermitIceBeamWarning warning = new HermitIceBeamWarning(
                (EntityType<? extends HermitIceBeamWarning>) (EntityType<?>) ModEntityTypes.HERMIT_ICE_BEAM_WARNING.get(),
                level);
        warning.damage = damage;
        warning.bonus = bonus;
        warning.setPos(feet);
        warning.entityData.set(OWNER, Optional.of(owner.getUUID()));
        warning.entityData.set(EMPOWERED, empowered);
        if (!level.isClientSide) {
            level.addFreshEntity(warning);
        }
        return warning;
    }

    public int getWarningAge() {
        return this.entityData.get(AGE);
    }

    public boolean isEmpoweredWarning() {
        return this.entityData.get(EMPOWERED);
    }

    public Optional<UUID> getOwnerUUID() {
        return this.entityData.get(OWNER);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(AGE, 0);
        builder.define(EMPOWERED, false);
        builder.define(OWNER, Optional.empty());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (this.triggered) {
            this.discard();
            return;
        }
        int age = Math.min(WARNING_TICKS, this.getWarningAge() + 1);
        this.entityData.set(AGE, age);

        if (age >= WARNING_TICKS) {
            this.triggered = true;
            HermitIceBeam.spawn(this.level(), this.position(), this.getOwnerUUID(),
                    this.isEmpoweredWarning(), this.damage, this.bonus);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                        this.getX(), this.getY() + 0.5D, this.getZ(), 12,
                        0.6D, 0.4D, 0.6D, 0.02D);
            }
            this.discard();
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("WarningAge", this.getWarningAge());
        tag.putBoolean("WarningEmpowered", this.isEmpoweredWarning());
        tag.putBoolean("WarningTriggered", this.triggered);
        tag.putFloat("BeamDamage", this.damage);
        tag.putFloat("BeamBonus", this.bonus);
        this.getOwnerUUID().ifPresent(id -> tag.putUUID("WarningOwner", id));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.damage = tag.contains("BeamDamage") ? tag.getFloat("BeamDamage")
                : EntityConfig.beamDamage;
        this.bonus = tag.contains("BeamBonus") ? tag.getFloat("BeamBonus") : NORMAL_BONUS;
        int age = Math.max(0, Math.min(WARNING_TICKS, tag.getInt("WarningAge")));
        this.entityData.set(AGE, age);
        this.entityData.set(EMPOWERED, tag.getBoolean("WarningEmpowered"));
        this.entityData.set(OWNER,
                tag.hasUUID("WarningOwner") ? Optional.of(tag.getUUID("WarningOwner")) : Optional.empty());
        this.triggered = tag.getBoolean("WarningTriggered");
    }
}
