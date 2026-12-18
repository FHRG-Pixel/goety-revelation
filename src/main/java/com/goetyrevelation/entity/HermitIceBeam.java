package com.goetyrevelation.entity;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.goetyrevelation.config.EntityConfig;
import com.goetyrevelation.mechanic.FrostbiteHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

/**
 * 冰霜隐士的冰光束。
 * <p>
 * 移植自原作 RevelationFix 的 {@code HermitIceBeam}：从地面向上发射一道竖直冰柱，
 * 预热 15 tick 后对菱形截面（半径 1.5、高 4）内的目标造成冻结伤害，随后消散。
 * 通常由 {@link HermitIceBeamWarning} 预警结束后生成。
 */
public class HermitIceBeam extends Entity {

    public static final int WARMUP_TICKS = 15;
    public static final double RADIUS = 1.5D;
    public static final double HEIGHT = 4.0D;

    private static final float NORMAL_BONUS = 7.0F;

    private static final EntityDataAccessor<Integer> AGE =
            SynchedEntityData.defineId(HermitIceBeam.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> EMPOWERED =
            SynchedEntityData.defineId(HermitIceBeam.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<UUID>> OWNER =
            SynchedEntityData.defineId(HermitIceBeam.class, EntityDataSerializers.OPTIONAL_UUID);

    private boolean struck;
    private float damage = EntityConfig.beamDamage;
    private float bonus = NORMAL_BONUS;

    public HermitIceBeam(EntityType<? extends HermitIceBeam> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static HermitIceBeam spawn(Level level, Vec3 feet, Optional<UUID> owner,
                                      boolean empowered, float damage, float bonus) {
        HermitIceBeam beam = new HermitIceBeam(
                (EntityType<? extends HermitIceBeam>) (EntityType<?>) ModEntityTypes.HERMIT_ICE_BEAM.get(),
                level);
        beam.damage = damage;
        beam.bonus = bonus;
        beam.setPos(feet);
        beam.entityData.set(OWNER, owner);
        beam.entityData.set(EMPOWERED, empowered);
        if (!level.isClientSide) {
            level.addFreshEntity(beam);
        }
        return beam;
    }

    public int getBeamAge() {
        return this.entityData.get(AGE);
    }

    public boolean isEmpoweredBeam() {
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
        int age = Math.min(16, this.getBeamAge() + 1);
        this.entityData.set(AGE, age);

        if (age == WARMUP_TICKS && !this.struck) {
            this.struck = true;
            this.strike();
        }
        if (age > WARMUP_TICKS) {
            this.discard();
        }
    }

    private void strike() {
        LivingEntity owner = this.resolveOwner();
        AABB area = new AABB(
                this.getX() - RADIUS, this.getY(), this.getZ() - RADIUS,
                this.getX() + RADIUS, this.getY() + HEIGHT, this.getZ() + RADIUS);
        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, area.inflate(1.0E-7D),
                candidate -> this.isValidTarget(owner, candidate))) {
            if (!this.intersectsDiamond(target.getBoundingBox())) {
                continue;
            }
            // 伤害固定为配置值；bonus 只作为霜蚀累积传给 FrostbiteHelper，不再叠加成额外伤害。
            FrostbiteHelper.hurt(target, this, owner, this.damage, this.bonus, true);
            target.addEffect(new MobEffectInstance(GoetyEffects.FREEZING, 300), owner);
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    this.getX(), this.getY() + 1.0D, this.getZ(), 30,
                    RADIUS * 0.5D, HEIGHT * 0.3D, RADIUS * 0.5D, 0.02D);
        }
    }

    @Nullable
    private LivingEntity resolveOwner() {
        UUID id = this.getOwnerUUID().orElse(null);
        if (id == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        Entity entity = serverLevel.getEntity(id);
        return entity instanceof LivingEntity living ? living : null;
    }

    private boolean isValidTarget(@Nullable LivingEntity owner, LivingEntity candidate) {
        // owner 为空时绝不能默认放行，否则会误伤 BOSS/冰墙/其他友方。
        if (owner == null) {
            return false;
        }
        if (owner instanceof IceHermitEntity hermit) {
            return hermit.isValidVictim(candidate);
        }
        return candidate != owner
                && !com.Polarice3.Goety.utils.MobUtil.areAllies(candidate, owner);
    }

    /** 原作的菱形截面判定：水平方向上 |dx| + |dz| <= RADIUS。 */
    public boolean intersectsDiamond(AABB box) {
        if (box.maxY < this.getY() || box.minY > this.getY() + HEIGHT) {
            return false;
        }
        double dx = Math.max(0.0D, Math.max(box.minX - this.getX(), this.getX() - box.maxX));
        double dz = Math.max(0.0D, Math.max(box.minZ - this.getZ(), this.getZ() - box.maxZ));
        return dx + dz <= RADIUS;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("BeamAge", this.getBeamAge());
        tag.putBoolean("BeamEmpowered", this.isEmpoweredBeam());
        tag.putBoolean("BeamStruck", this.struck);
        tag.putFloat("BeamDamage", this.damage);
        tag.putFloat("BeamBonus", this.bonus);
        this.getOwnerUUID().ifPresent(id -> tag.putUUID("BeamOwner", id));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.damage = tag.contains("BeamDamage") ? tag.getFloat("BeamDamage")
                : EntityConfig.beamDamage;
        this.bonus = tag.contains("BeamBonus") ? tag.getFloat("BeamBonus") : NORMAL_BONUS;
        int age = Math.max(0, Math.min(16, tag.getInt("BeamAge")));
        this.entityData.set(AGE, age);
        this.entityData.set(EMPOWERED, tag.getBoolean("BeamEmpowered"));
        this.entityData.set(OWNER,
                tag.hasUUID("BeamOwner") ? Optional.of(tag.getUUID("BeamOwner")) : Optional.empty());
        this.struck = tag.getBoolean("BeamStruck") || age >= WARMUP_TICKS;
    }
}
