package com.goetyrevelation.entity;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.projectiles.IceChunk;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.goetyrevelation.config.EntityConfig;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * 冰霜隐士的冰锥坠落。
 * <p>
 * 移植自原作 RevelationFix 的 {@code HermitIceChunk}：复用 Goety 的 {@link IceChunk} 模型与渲染，
 * 在目标上空悬停一段时间（可缓慢追踪）后受重力砸落，命中实体或地面时造成范围冻结伤害。
 */
public class HermitIceChunk extends IceChunk {

    private static final int DEFAULT_LIFETIME = 240;
    private static final int DEFAULT_HOVER_TICKS = 30;
    private static final float EXECUTION_HEAL = 50.0F;
    private static final double FALL_ACCELERATION = 0.25D;

    private static final EntityDataAccessor<Integer> VISUAL_AGE =
            SynchedEntityData.defineId(HermitIceChunk.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HOVER_TICKS =
            SynchedEntityData.defineId(HermitIceChunk.class, EntityDataSerializers.INT);

    private int spellAge;
    private int lifetime = DEFAULT_LIFETIME;
    private float damage = EntityConfig.chunkDamage;
    private boolean empowered;
    private boolean hoverTracking;
    private boolean impacted;
    private boolean execution;
    private boolean executionRewarded;
    @Nullable
    private UUID ownerId;
    @Nullable
    private UUID targetId;

    public HermitIceChunk(EntityType<? extends HermitIceChunk> type, Level level) {
        super((EntityType<? extends IceChunk>) (EntityType<?>) type, level);
    }

    public static HermitIceChunk spawn(IceHermitEntity owner, LivingEntity target, boolean empowered, Vec3 position) {
        Level level = owner.level();
        HermitIceChunk chunk = new HermitIceChunk(
                (EntityType<? extends HermitIceChunk>) (EntityType<?>) ModEntityTypes.HERMIT_ICE_CHUNK.get(),
                level);
        chunk.configure(owner, target, empowered);
        chunk.setPos(position);
        if (!level.isClientSide) {
            level.addFreshEntity(chunk);
        }
        return chunk;
    }

    public HermitIceChunk configure(IceHermitEntity owner, LivingEntity target, boolean empowered) {
        this.setOwner(owner);
        this.setTarget(target);
        this.ownerId = owner.getUUID();
        this.targetId = target.getUUID();
        this.empowered = empowered;
        this.damage = empowered ? EntityConfig.empoweredChunkDamage : EntityConfig.chunkDamage;
        this.spellAge = 0;
        return this;
    }

    public HermitIceChunk setHoverTicks(int ticks) {
        int t = Math.max(0, ticks);
        this.entityData.set(HOVER_TICKS, t);
        this.lifetime = Math.max(DEFAULT_LIFETIME, t + 100);
        return this;
    }

    public HermitIceChunk setHoverTracking(boolean tracking) {
        this.hoverTracking = tracking;
        return this;
    }

    /** 标记为处决冰锥：只有命中仍处于冻结的目标才结算高额处决伤害。 */
    public HermitIceChunk setExecution(boolean execution) {
        this.execution = execution;
        if (execution) {
            this.damage = EntityConfig.executionDamage;
        }
        return this;
    }

    public boolean isExecution() {
        return this.execution;
    }

    public boolean isEmpoweredChunk() {
        return this.empowered;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VISUAL_AGE, 0);
        builder.define(HOVER_TICKS, DEFAULT_HOVER_TICKS);
    }

    @Override
    public void tick() {
        if (this.level().isClientSide) {
            this.baseTick();
            return;
        }
        this.baseTick();
        Level level = this.level();

        LivingEntity owner = this.resolveOwner(level);
        LivingEntity target = this.resolveTarget(level);

        this.spellAge++;
        if (owner == null || !owner.isAlive() || owner.level() != level
                || this.spellAge > this.lifetime) {
            this.discard();
            return;
        }

        if (this.impacted) {
            this.discard();
            return;
        }

        // 同步客户端渲染所需的视觉年龄
        if (this.spellAge % 5 == 0 || this.spellAge == 1) {
            this.entityData.set(VISUAL_AGE, this.spellAge);
        }

        int hoverTicks = this.entityData.get(HOVER_TICKS);
        if (this.spellAge <= hoverTicks) {
            // 悬停阶段：保持静止，可缓慢追踪目标水平位置
            this.setDeltaMovement(Vec3.ZERO);
            if (this.hoverTracking && target != null && this.isValidTarget(owner, target)) {
                Vec3 offset = new Vec3(
                        target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
                double len = offset.length();
                if (len > 1.0E-4D) {
                    Vec3 step = offset.scale(Math.min(0.28D, len) / len);
                    this.move(MoverType.SELF, step);
                }
                this.setDeltaMovement(Vec3.ZERO);
            }
            if (level instanceof ServerLevel serverLevel && this.spellAge % 4 == 0) {
                serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                        this.getX(), this.getY(), this.getZ(), 6,
                        0.8D, 0.4D, 0.8D, 0.02D);
            }
            return;
        }

        // 坠落阶段：叠加向下加速度，做扫掠碰撞检测
        Vec3 motion = this.getDeltaMovement().add(0.0D, -FALL_ACCELERATION, 0.0D);
        this.setDeltaMovement(motion);
        this.sweepAndMove(owner, level);
    }

    private void sweepAndMove(LivingEntity owner, Level level) {
        Vec3 start = this.position();
        Vec3 motion = this.getDeltaMovement();
        Vec3 end = start.add(motion);
        AABB body = this.getBoundingBox();
        AABB swept = body.expandTowards(motion).inflate(1.0E-6D);

        double contact = Double.POSITIVE_INFINITY;
        LivingEntity victim = null;

        for (VoxelShape shape : level.getEntityCollisions(this, swept)) {
            for (AABB box : shape.toAabbs()) {
                contact = Math.min(contact, rayAABBContact(body, start, end, box));
            }
        }
        if (this.isValidOwner(owner)) {
            for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, swept,
                    living -> this.isValidTarget(owner, living))) {
                double at = rayAABBContact(body, start, end, candidate.getBoundingBox());
                if (at < contact) {
                    contact = at;
                    victim = candidate;
                }
            }
        }

        if (Double.isFinite(contact)) {
            this.setPos(start.lerp(end, Math.max(0.0D, Math.min(1.0D, contact))));
            this.impact(victim, owner, level);
        } else {
            this.move(MoverType.SELF, motion);
            if (this.onGround() || this.horizontalCollision || this.verticalCollision) {
                this.impact(null, owner, level);
            }
        }
    }

    private void impact(@Nullable LivingEntity direct, LivingEntity owner, Level level) {
        if (this.impacted || level.isClientSide) {
            return;
        }
        this.impacted = true;
        if (this.execution) {
            // 处决冰锥生成在目标脚下，常常先撞到方块导致 direct==null；
            // 此时直接对记录的目标结算，避免「落地目标吃不到处决伤害」。
            LivingEntity victim = direct != null ? direct : this.resolveTarget(level);
            if (victim != null) {
                this.damageTarget(victim, owner);
            }
        } else if (direct != null) {
            this.damageTarget(direct, owner);
        }
        // 处决冰锥只结算直接命中，不做范围伤害
        if (!this.execution && this.isValidOwner(owner)) {
            double radius = this.empowered ? 1.5D : 0.75D;
            AABB area = new AABB(
                    this.getX() - radius, this.getY() - 0.5D, this.getZ() - radius,
                    this.getX() + radius, this.getY() + 2.0D, this.getZ() + radius);
            Vec3 rayStart = this.position().add(0.0D, 0.05D, 0.0D);
            for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area,
                    living -> living != direct && this.isValidTarget(owner, living))) {
                if (level.clip(new ClipContext(rayStart, victim.getEyePosition(),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this))
                        .getType() != HitResult.Type.MISS) {
                    continue;
                }
                this.damageTarget(victim, owner);
            }
        }

        this.playSound(SoundEvents.GLASS_BREAK, 2.0F, 1.0F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    (ParticleOptions) new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState()),
                    this.getX(), this.getY() + 0.5D, this.getZ(), 40,
                    1.0D, 0.7D, 1.0D, 0.1D);
        }
        this.discard();
    }

    private void damageTarget(LivingEntity target, LivingEntity owner) {
        if (!this.isValidOwner(owner) || !this.isValidTarget(owner, target)) {
            return;
        }
        if (this.execution) {
            // 命中时目标已解冻：只造成普通冰锥伤害，不再触发处决奖励
            if (!IceHermitEntity.isFrozenTarget(target)) {
                target.hurt(ModDamageSource.indirectFreeze(this, owner),
                        this.empowered ? EntityConfig.empoweredChunkDamage : EntityConfig.chunkDamage);
                return;
            }
            target.hurt(ModDamageSource.indirectFreeze(this, owner), this.damage);
            target.addEffect(new MobEffectInstance(GoetyEffects.FREEZING, 300), owner);
            if (this.empowered && !this.executionRewarded && owner instanceof IceHermitEntity hermit) {
                this.executionRewarded = true;
                hermit.heal(EXECUTION_HEAL);
            }
            return;
        }
        target.hurt(ModDamageSource.indirectFreeze(this, owner), this.damage);
        target.addEffect(new MobEffectInstance(GoetyEffects.FREEZING, 300), owner);
    }

    private boolean isValidOwner(@Nullable LivingEntity owner) {
        return owner != null && owner.isAlive() && owner.level() == this.level()
                && this.ownerId != null && this.ownerId.equals(owner.getUUID());
    }

    private boolean isValidTarget(LivingEntity owner, LivingEntity candidate) {
        if (candidate == owner) {
            return false;
        }
        if (owner instanceof IceHermitEntity hermit) {
            return hermit.isValidVictim(candidate);
        }
        return candidate.isAlive() && !candidate.isSpectator();
    }

    @Nullable
    private LivingEntity resolveOwner(Level level) {
        if (this.ownerId == null) {
            return null;
        }
        if (level instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(this.ownerId);
            return entity instanceof LivingEntity living ? living : null;
        }
        return null;
    }

    @Nullable
    private LivingEntity resolveTarget(Level level) {
        if (this.targetId == null) {
            return null;
        }
        if (level instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(this.targetId);
            return entity instanceof LivingEntity living ? living : null;
        }
        return null;
    }

    /** 计算从 start 到 end 的射线与 AABB 的交点参数 t（0~1），无交点返回 +∞。 */
    private static double rayAABBContact(AABB body, Vec3 start, Vec3 end, AABB box) {
        double tMin = 0.0D;
        double tMax = 1.0D;
        double[] s = {start.x, start.y, start.z};
        double[] e = {end.x, end.y, end.z};
        double[] bMin = {box.minX, box.minY, box.minZ};
        double[] bMax = {box.maxX, box.maxY, box.maxZ};
        for (int i = 0; i < 3; i++) {
            double d = e[i] - s[i];
            if (Math.abs(d) < 1.0E-8D) {
                if (s[i] < bMin[i] || s[i] > bMax[i]) {
                    return Double.POSITIVE_INFINITY;
                }
            } else {
                double t1 = (bMin[i] - s[i]) / d;
                double t2 = (bMax[i] - s[i]) / d;
                if (t1 > t2) {
                    double tmp = t1;
                    t1 = t2;
                    t2 = tmp;
                }
                tMin = Math.max(tMin, t1);
                tMax = Math.min(tMax, t2);
                if (tMin > tMax) {
                    return Double.POSITIVE_INFINITY;
                }
            }
        }
        return tMin >= 0.0D && tMin <= 1.0D ? tMin : Double.POSITIVE_INFINITY;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("HermitSpellAge", this.spellAge);
        tag.putInt("HermitLifetime", this.lifetime);
        tag.putFloat("HermitDamage", this.damage);
        tag.putBoolean("HermitEmpowered", this.empowered);
        tag.putBoolean("HermitHoverTracking", this.hoverTracking);
        tag.putBoolean("HermitImpacted", this.impacted);
        tag.putBoolean("HermitExecution", this.execution);
        tag.putBoolean("HermitExecutionRewarded", this.executionRewarded);
        tag.putInt("HermitHoverTicks", this.entityData.get(HOVER_TICKS));
        if (this.ownerId != null) {
            tag.putUUID("HermitOwner", this.ownerId);
        }
        if (this.targetId != null) {
            tag.putUUID("HermitTarget", this.targetId);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.spellAge = tag.getInt("HermitSpellAge");
        this.lifetime = tag.contains("HermitLifetime") ? tag.getInt("HermitLifetime") : DEFAULT_LIFETIME;
        this.damage = tag.contains("HermitDamage") ? tag.getFloat("HermitDamage")
                : EntityConfig.chunkDamage;
        this.empowered = tag.getBoolean("HermitEmpowered");
        this.hoverTracking = tag.getBoolean("HermitHoverTracking");
        this.impacted = tag.getBoolean("HermitImpacted");
        this.execution = tag.getBoolean("HermitExecution");
        this.executionRewarded = tag.getBoolean("HermitExecutionRewarded");
        if (tag.contains("HermitHoverTicks")) {
            this.entityData.set(HOVER_TICKS, Math.max(0, tag.getInt("HermitHoverTicks")));
        }
        this.ownerId = tag.hasUUID("HermitOwner") ? tag.getUUID("HermitOwner") : null;
        this.targetId = tag.hasUUID("HermitTarget") ? tag.getUUID("HermitTarget") : null;
        this.entityData.set(VISUAL_AGE, this.spellAge);
    }
}
