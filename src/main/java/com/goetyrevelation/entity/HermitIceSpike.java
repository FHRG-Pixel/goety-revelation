package com.goetyrevelation.entity;

import com.goetyrevelation.config.EntityConfig;
import com.goetyrevelation.mechanic.FrostbiteHelper;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;

/**
 * 冰霜隐士的冰刺投射物：命中造成伤害、减速并附加冻结。
 * <p>
 * 绝对零度领域的「冰雨」会使用更高的伤害与额外的霜蚀累积。
 */
public class HermitIceSpike extends ThrowableItemProjectile {

    private float damage = EntityConfig.spikeDamage;
    private float coldBonus = 0.0F;
    private static final int MAX_LIFETIME = 200;

    public HermitIceSpike(EntityType<? extends HermitIceSpike> type, Level level) {
        super(type, level);
    }

    public HermitIceSpike(Level level, LivingEntity owner) {
        super(ModEntityTypes.HERMIT_ICE_SPIKE.get(), owner, level);
    }

    @Override
    public void tick() {
        super.tick();
        // 无命中/脱靶的冰刺不能永久存在，避免实体泄漏。
        if (!this.level().isClientSide && this.tickCount > MAX_LIFETIME) {
            this.discard();
        }
    }

    /** 设置命中伤害与命中后累积的霜蚀值（原作 absoluteSpikeDamage / 冰雨 bonus）。 */
    public HermitIceSpike setDamageAndCold(float damage, float coldBonus) {
        this.damage = damage;
        this.coldBonus = coldBonus;
        return this;
    }

    @Override
    protected @NotNull Item getDefaultItem() {
        return Items.BLUE_ICE;
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        super.onHitEntity(result);
        Entity owner = this.getOwner();
        Entity target = result.getEntity();
        // 没有主人的冰刺不允许结算，避免误伤任何生物。
        if (owner == null) {
            this.discard();
            return;
        }
        // 避免冰刺命中隐士自己的冰墙或所属单位，造成「误伤」
        if (target instanceof HermitGlacialWall || target == owner
                || com.Polarice3.Goety.utils.MobUtil.areAllies(target, owner)) {
            return;
        }
        target.hurt(this.damageSources().thrown(this, owner), this.damage);
        if (target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), owner);
            living.setTicksFrozen(Math.max(living.getTicksFrozen(), 120));
            if (this.coldBonus > 0.0F) {
                FrostbiteHelper.add(living, this.coldBonus, owner);
            }
        }
    }

    @Override
    protected void onHit(@NotNull HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.discard();
        }
    }

    @Override
    public void addAdditionalSaveData(@NotNull net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("HermitDamage", this.damage);
        tag.putFloat("HermitColdBonus", this.coldBonus);
    }

    @Override
    public void readAdditionalSaveData(@NotNull net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.damage = tag.contains("HermitDamage") ? tag.getFloat("HermitDamage")
                : EntityConfig.spikeDamage;
        this.coldBonus = tag.getFloat("HermitColdBonus");
    }
}
