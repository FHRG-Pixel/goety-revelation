package com.goetyrevelation.entity;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.projectiles.IceStorm;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.goetyrevelation.config.EntityConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * 冰霜隐士的冰风暴。
 * <p>
 * 移植自原作 RevelationFix 的 {@code HermitIceStorm}：以 0.3 格/tick 的速度追踪目标，
 * 每 20 tick 对 4 格内可见目标造成冻结伤害；强化阶段每 40 tick 追加一枚冰刺。
 * 渲染复用 Goety 的 {@code IceStormRenderer}。
 */
public class HermitIceStorm extends IceStorm {

    private static final double SPEED = 0.3D;
    private static final int NORMAL_LIFETIME = 900;
    private static final int EMPOWERED_LIFETIME = 900;
    private static final int AREA_RADIUS = 4;
    private static final int HIT_INTERVAL = 20;
    private static final int SPIKE_INTERVAL = 40;

    private int spellAge;
    private int lifetime = NORMAL_LIFETIME;
    private float damage = EntityConfig.stormDamage;
    private boolean empowered;
    @Nullable
    private UUID targetId;

    public HermitIceStorm(EntityType<? extends HermitIceStorm> type, Level level) {
        super((EntityType<? extends AbstractHurtingProjectile>) (EntityType<?>) type, level);
        this.setSize(6.0F);
        this.noPhysics = true;
    }

    public static HermitIceStorm spawn(IceHermitEntity owner, @Nullable LivingEntity target, Vec3 position) {
        Level level = owner.level();
        HermitIceStorm storm = new HermitIceStorm(
                (EntityType<? extends HermitIceStorm>) (EntityType<?>) ModEntityTypes.HERMIT_ICE_STORM.get(),
                level);
        storm.setPos(position);
        storm.configure(owner, target, owner.isEmpowered());
        if (!level.isClientSide) {
            level.addFreshEntity(storm);
        }
        return storm;
    }

    public HermitIceStorm configure(IceHermitEntity owner, @Nullable LivingEntity target, boolean empowered) {
        this.setOwner(owner);
        this.targetId = target == null ? null : target.getUUID();
        this.empowered = empowered;
        this.spellAge = 0;
        this.lifetime = empowered ? EMPOWERED_LIFETIME : NORMAL_LIFETIME;
        this.damage = empowered ? EntityConfig.empoweredStormDamage : EntityConfig.stormDamage;
        if (target != null) {
            Vec3 aim = target.getBoundingBox().getCenter().subtract(this.position()).normalize();
            this.setDeltaMovement(aim.scale(SPEED));
        } else {
            this.setDeltaMovement(owner.getLookAngle().scale(SPEED));
        }
        return this;
    }

    public boolean isEmpoweredStorm() {
        return this.empowered;
    }

    @Override
    public void tick() {
        if (this.level().isClientSide) {
            // 仅维持 tickCount 与位置插值，客户端位置由服务端同步
            this.baseTick();
            return;
        }

        this.baseTick();
        Level level = this.level();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        IceHermitEntity hermit = this.getOwner() instanceof IceHermitEntity owner ? owner : null;
        this.spellAge++;
        if (hermit == null || !hermit.isAlive() || hermit.level() != level
                || this.spellAge > this.lifetime) {
            this.discard();
            return;
        }

        LivingEntity target = this.resolveTarget(serverLevel);
        Vec3 motion = this.getDeltaMovement();
        if (target != null) {
            Vec3 desired = target.getBoundingBox().getCenter().subtract(this.position())
                    .normalize().scale(SPEED);
            motion = motion.add(desired.subtract(motion).scale(this.empowered ? 0.15D : 0.025D));
        }
        if (motion.lengthSqr() > 1.0E-8D) {
            motion = motion.normalize().scale(SPEED);
        }
        this.setDeltaMovement(motion);

        // 普通风暴撞到方块即消散（原作行为）
        Vec3 next = this.position().add(motion);
        HitResult hit = level.clip(new ClipContext(this.position(), next,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit.getType() != HitResult.Type.MISS) {
            this.discard();
            return;
        }
        this.setPos(next.x, next.y, next.z);

        if (this.spellAge % 4 == 0) {
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    this.getX(), this.getY() + 1.0D, this.getZ(), 16, 2.0D, 1.0D, 2.0D, 0.03D);
        }
        if (this.spellAge % HIT_INTERVAL == 0) {
            this.applyAreaDamage(serverLevel, hermit);
        }
        if (this.empowered && target != null && this.spellAge % SPIKE_INTERVAL == 0) {
            this.spawnEmpoweredSpike(hermit, target);
        }
    }

    @Nullable
    private LivingEntity resolveTarget(ServerLevel level) {
        if (this.targetId == null) {
            return null;
        }
        Entity entity = level.getEntity(this.targetId);
        return entity instanceof LivingEntity living && living.isAlive() ? living : null;
    }

    private void applyAreaDamage(ServerLevel level, IceHermitEntity owner) {
        AABB area = new AABB(
                this.getX() - AREA_RADIUS, this.getY() - AREA_RADIUS, this.getZ() - AREA_RADIUS,
                this.getX() + AREA_RADIUS, this.getY() + AREA_RADIUS, this.getZ() + AREA_RADIUS);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area,
                candidate -> candidate != owner && owner.isValidVictim(candidate))) {
            if (this.distanceToSqr(victim) > (double) AREA_RADIUS * AREA_RADIUS) {
                continue;
            }
            HitResult hit = level.clip(new ClipContext(this.position(), victim.getEyePosition(),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() != HitResult.Type.MISS) {
                continue;
            }
            victim.hurt(ModDamageSource.indirectFreeze(this, owner), this.damage);
            victim.addEffect(new MobEffectInstance(GoetyEffects.FREEZING, 300), owner);
        }
    }

    private void spawnEmpoweredSpike(IceHermitEntity owner, LivingEntity target) {
        HermitIceSpike spike = new HermitIceSpike(this.level(), owner);
        Vec3 aim = target.getEyePosition().subtract(this.position()).normalize();
        spike.setPos(this.getX(), this.getY(), this.getZ());
        spike.shoot(aim.x, aim.y, aim.z, 1.4F, 2.0F);
        this.level().addFreshEntity(spike);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("HermitSpellAge", this.spellAge);
        tag.putInt("HermitLifetime", this.lifetime);
        tag.putFloat("HermitDamage", this.damage);
        tag.putBoolean("HermitEmpowered", this.empowered);
        if (this.targetId != null) {
            tag.putUUID("HermitTarget", this.targetId);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.spellAge = tag.getInt("HermitSpellAge");
        this.lifetime = tag.contains("HermitLifetime") ? tag.getInt("HermitLifetime") : NORMAL_LIFETIME;
        this.damage = tag.contains("HermitDamage") ? tag.getFloat("HermitDamage")
                : EntityConfig.stormDamage;
        this.empowered = tag.getBoolean("HermitEmpowered");
        this.targetId = tag.hasUUID("HermitTarget") ? tag.getUUID("HermitTarget") : null;
    }
}
