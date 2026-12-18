package com.goetyrevelation.entity;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.neutral.GlacialWall;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.goetyrevelation.config.EntityConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 冰霜隐士的冰川之墙。
 * <p>
 * 复用 Goety 的 {@link GlacialWall}（蓝冰碑体，从地面升起、可被镐类工具破坏），
 * 在其上叠加原作 RevelationFix 的隐士墙体逻辑：
 * 周期性冻结并伤害周围目标，随主人死亡或寿命耗尽后消失。
 */
public class HermitGlacialWall extends GlacialWall {

    /** 原作 EntityConfig#wallLifetime 默认 240 tick，AbstractMonolith 的寿命以秒为单位。 */
    private static final int LIFETIME_SECONDS = 12;
    /** 仪式冰柱需要覆盖整场 600 tick 仪式，留出余量。 */
    private static final int RITUAL_LIFETIME_SECONDS = 40;
    private static final float NORMAL_HEALTH = 60.0F;
    private static final float EMPOWERED_HEALTH = 100.0F;
    private static final float RITUAL_HEALTH = 150.0F;
    /** 仪式标记需要同步到客户端，渲染器据此放大、换贴图并画锁链。 */
    private static final EntityDataAccessor<Boolean> DATA_RITUAL_PILLAR =
            SynchedEntityData.defineId(HermitGlacialWall.class, EntityDataSerializers.BOOLEAN);

    private boolean empowered;
    private boolean ritualPillar;
    private int ritualIndex = -1;

    public HermitGlacialWall(EntityType<? extends HermitGlacialWall> type, Level level) {
        super((EntityType<? extends Owned>) (EntityType<?>) type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_RITUAL_PILLAR, false);
    }

    /**
     * 在指定位置生成一堵墙；{@code position} 为方块底部中心坐标。
     */
    public static HermitGlacialWall spawn(IceHermitEntity owner, @Nullable LivingEntity target,
                                          boolean empowered, Vec3 position, float yRot) {
        Level level = owner.level();
        HermitGlacialWall wall = new HermitGlacialWall(
                (EntityType<? extends HermitGlacialWall>) (EntityType<?>) ModEntityTypes.HERMIT_GLACIAL_WALL.get(),
                level);
        wall.setPos(position);
        wall.configure(owner, empowered, yRot);
        if (!level.isClientSide) {
            level.addFreshEntity(wall);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,
                                Blocks.BLUE_ICE.defaultBlockState()),
                        position.x, position.y + 0.2D, position.z, 10, 0.4D, 0.2D, 0.4D, 0.1D);
                serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                        position.x, position.y + 0.5D, position.z, 6, 0.3D, 0.4D, 0.3D, 0.02D);
            }
        }
        return wall;
    }

    public HermitGlacialWall configure(IceHermitEntity owner, boolean empowered, float yRot) {
        this.setTrueOwner(owner);
        this.setYRot(yRot);
        this.setLifeSpan(LIFETIME_SECONDS);
        this.empowered = empowered;
        this.applyMaxHealth(empowered ? EMPOWERED_HEALTH : NORMAL_HEALTH);
        return this;
    }

    private void applyMaxHealth(float health) {
        AttributeInstance attribute = this.getAttribute(Attributes.MAX_HEALTH);
        if (attribute != null) {
            attribute.setBaseValue(health);
        }
        this.setHealth(health);
    }

    public boolean isEmpoweredWall() {
        return this.empowered;
    }

    /**
     * 配置为半血仪式的四根冰柱之一。
     * <p>
     * 原作仪式冰柱：生命 150、静止不动、不造成接触伤害，被打碎会中断仪式。
     */
    public HermitGlacialWall setRitualPillar(int index) {
        this.setRitualPillarState(true);
        this.ritualIndex = index;
        this.setLifeSpan(RITUAL_LIFETIME_SECONDS);
        this.applyMaxHealth(RITUAL_HEALTH);
        this.setNoAi(true);
        return this;
    }

    private void setRitualPillarState(boolean ritual) {
        this.ritualPillar = ritual;
        this.entityData.set(DATA_RITUAL_PILLAR, ritual);
    }

    public boolean isRitualPillar() {
        return this.entityData.get(DATA_RITUAL_PILLAR);
    }

    /** 仪式冰柱在原作中放大到 1.3 倍，渲染器据此切换贴图并绘制锁链。 */
    public float getPillarScale() {
        return this.isRitualPillar() ? 1.3F : 1.0F;
    }

    public int getRitualIndex() {
        return this.ritualIndex;
    }

    @Nullable
    public IceHermitEntity getHermitOwner() {
        LivingEntity owner = this.getTrueOwner();
        return owner instanceof IceHermitEntity hermit ? hermit : null;
    }

    /**
     * 免疫来自冰霜隐士及其所属单位的伤害（冰刺、冰风暴、冰雨、冰锥等），
     * 避免 BOSS 自己的攻击把自己的墙体打碎。玩家仍可用镐类工具正常破坏墙体。
     */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isFriendlyDamage(source)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    private boolean isFriendlyDamage(DamageSource source) {
        IceHermitEntity owner = this.getHermitOwner();
        if (owner == null) {
            return false;
        }
        Entity attacker = source.getEntity();
        Entity direct = source.getDirectEntity();
        if (attacker == owner || direct == owner) {
            return true;
        }
        if (attacker instanceof HermitGlacialWall || direct instanceof HermitGlacialWall) {
            return true;
        }
        if (attacker instanceof Owned owned && owned.getTrueOwner() == owner) {
            return true;
        }
        if (direct instanceof Owned owned && owned.getTrueOwner() == owner) {
            return true;
        }
        if (attacker instanceof Projectile projectile && projectile.getOwner() == owner) {
            return true;
        }
        return direct instanceof Projectile projectile && projectile.getOwner() == owner;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide || !this.isAlive() || this.isEmerging()) {
            return;
        }

        IceHermitEntity owner = this.getHermitOwner();
        if (owner == null || !owner.isAlive() || owner.level() != this.level()) {
            this.discard();
            return;
        }

        // 原作：每 20 tick 对 3~4 格内的有效目标施加冻结与墙体伤害；仪式冰柱不参与
        if (!this.isRitualPillar() && this.tickCount % 20 == 0) {
            double radius = this.empowered ? 4.0D : 3.0D;
            AABB area = this.getBoundingBox().inflate(radius, 1.0D, radius);
            float damage = EntityConfig.wallDamage;
            for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, area,
                    candidate -> candidate != owner && owner.isValidVictim(candidate))) {
                if (this.distanceToSqr(victim) > radius * radius) {
                    continue;
                }
                victim.addEffect(new MobEffectInstance(GoetyEffects.FREEZING, 600), owner);
                victim.hurt(this.damageSources().indirectMagic(this, owner), damage);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("HermitEmpowered", this.empowered);
        tag.putBoolean("HermitRitualPillar", this.ritualPillar);
        tag.putInt("HermitRitualIndex", this.ritualIndex);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.empowered = tag.getBoolean("HermitEmpowered");
        this.setRitualPillarState(tag.getBoolean("HermitRitualPillar"));
        this.ritualIndex = tag.contains("HermitRitualIndex") ? tag.getInt("HermitRitualIndex") : -1;
    }

    public static BlockPos groundBelow(Level level, BlockPos start) {
        BlockPos pos = start;
        for (int i = 0; i < 5 && level.isEmptyBlock(pos.below()); i++) {
            pos = pos.below();
        }
        return pos;
    }
}
