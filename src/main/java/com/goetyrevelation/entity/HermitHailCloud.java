package com.goetyrevelation.entity;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.projectiles.HailCloud;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.goetyrevelation.config.EntityConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * 冰霜隐士的冰雨云。
 * <p>
 * 移植自原作 RevelationFix 的 {@code HermitHailCloud}：悬浮在目标上空，
 * 每 20 tick 对云下 5 格（强化 7~10 格）范围内、且与云之间无遮挡的目标造成冻结伤害。
 * 强化阶段云会缓慢追向目标并逐渐扩大；渲染复用 Goety 的粒子表现。
 */
public class HermitHailCloud extends HailCloud {

    private static final int LIFETIME = 500;
    private static final int HIT_INTERVAL = 20;

    private int spellAge;
    private float damage = EntityConfig.cloudDamage;
    private boolean empowered;
    @Nullable
    private UUID targetId;

    public HermitHailCloud(EntityType<?> type, Level level) {
        super(type, level);
        this.activated = true;
    }

    public static HermitHailCloud spawn(IceHermitEntity owner, LivingEntity target, Vec3 position) {
        Level level = owner.level();
        HermitHailCloud cloud = new HermitHailCloud(
                (EntityType<?>) ModEntityTypes.HERMIT_HAIL_CLOUD.get(), level);
        cloud.setPos(position);
        cloud.configure(owner, target, owner.isEmpowered());
        if (!level.isClientSide) {
            level.addFreshEntity(cloud);
        }
        return cloud;
    }

    public HermitHailCloud configure(IceHermitEntity owner, LivingEntity target, boolean empowered) {
        this.setOwner(owner);
        this.setTarget(target);
        this.targetId = target.getUUID();
        this.empowered = empowered;
        this.damage = EntityConfig.cloudDamage;
        this.spellAge = 0;
        this.setRadius(empowered ? 7.0F : 5.0F);
        this.activated = true;
        this.setLifeSpan(LIFETIME);
        return this;
    }

    public boolean isEmpoweredCloud() {
        return this.empowered;
    }

    @Override
    public void tick() {
        if (this.level().isClientSide) {
            this.baseTick();
            // 父类的 cloudParticles/rainParticles 只在 ServerLevel 生效；客户端必须直接 addParticle。
            if (this.tickCount % 5 == 0) {
                float radius = this.getRadius();
                for (int i = 0; i < 16; i++) {
                    double angle = this.random.nextDouble() * Math.PI * 2.0D;
                    double r = Math.sqrt(this.random.nextDouble()) * radius;
                    this.level().addParticle(this.getRainParticle(),
                            this.getX() + Math.cos(angle) * r,
                            this.getY(),
                            this.getZ() + Math.sin(angle) * r,
                            0.0D, -0.05D, 0.0D);
                }
            }
            return;
        }

        this.baseTick();
        Level level = this.level();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        IceHermitEntity hermit = this.getOwner() instanceof IceHermitEntity owner ? owner : null;
        this.spellAge++;
        if (hermit == null || !hermit.isAlive() || hermit.level() != level || this.spellAge > LIFETIME) {
            this.discard();
            return;
        }
        this.lifeSpan = LIFETIME - this.spellAge;

        if (this.empowered) {
            this.setRadius(7.0F + 3.0F * Math.min(1.0F, (float) this.spellAge / (float) LIFETIME));
            LivingEntity target = this.resolveTarget(serverLevel);
            if (target != null && hermit.isValidVictim(target)) {
                double dx = target.getX() - this.getX();
                double dy = target.getY() + 4.0D - this.getY();
                double dz = target.getZ() - this.getZ();
                double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
                double scale = Math.min(0.175D, length) / Math.max(1.0E-6D, length);
                this.setPos(this.getX() + dx * scale, this.getY() + dy * scale, this.getZ() + dz * scale);
            }
        }

        if (this.spellAge % HIT_INTERVAL == 0) {
            this.applyHailDamage(serverLevel, hermit);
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

    private void applyHailDamage(ServerLevel level, IceHermitEntity owner) {
        float radius = this.getRadius();
        AABB below = new AABB(
                this.getX() - radius, this.getY() - 32.0D, this.getZ() - radius,
                this.getX() + radius, this.getY() + 0.5D, this.getZ() + radius);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, below,
                candidate -> candidate != owner && owner.isValidVictim(candidate))) {
            double dx = victim.getX() - this.getX();
            double dz = victim.getZ() - this.getZ();
            if (dx * dx + dz * dz > (double) radius * radius) {
                continue;
            }
            Vec3 head = victim.getEyePosition();
            Vec3 above = new Vec3(head.x, this.getY(), head.z);
            HitResult hit = level.clip(new ClipContext(above, head,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() != HitResult.Type.MISS) {
                continue;
            }
            victim.hurt(ModDamageSource.frostBreath(this, owner), this.damage);
            victim.addEffect(new MobEffectInstance(GoetyEffects.FREEZING, 300), owner);
        }
        level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY(), this.getZ(),
                48, radius * 0.8D, 0.2D, radius * 0.8D, 0.02D);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("HermitSpellAge", this.spellAge);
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
        this.damage = tag.contains("HermitDamage") ? tag.getFloat("HermitDamage")
                : EntityConfig.cloudDamage;
        this.empowered = tag.getBoolean("HermitEmpowered");
        this.targetId = tag.hasUUID("HermitTarget") ? tag.getUUID("HermitTarget") : null;
    }
}
