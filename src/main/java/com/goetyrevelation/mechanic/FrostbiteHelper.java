package com.goetyrevelation.mechanic;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.goetyrevelation.entity.IceHermitEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.Holder;
import org.jetbrains.annotations.Nullable;

/**
 * 霜蚀机制（原作 {@code Frostbite} / {@code FrostCapability}）。
 * <p>
 * 移植版用一个不依赖 capability 的轻量实现：累积值、冻结周期与衰减都存放在实体持久化数据里，
 * 仅服务端结算；视觉上的冰蓝边框由原版 {@code setTicksFrozen} 提供。
 * <ul>
 *   <li>霜蚀上限：普通生物 100、Boss 500，每件皮革护甲 +15</li>
 *   <li>累积到上限时冻结 {@code FREEZE_TICKS} tick，并进入 100 tick 恢复期（期间不再累积）</li>
 *   <li>未冻结时每 60 tick 自然衰减 2 点</li>
 *   <li>每 10 tick 按当前比例施加：缓慢 → 冻结 → 虚弱 → 枯竭 → 诅咒</li>
 *   <li>冻结期间锁定水平移动与导航，并可通过冻结伤害进一步累积霜蚀</li>
 * </ul>
 */
public final class FrostbiteHelper {

    private static final String NBT_VALUE = "goetyrevelation_frost_value";
    private static final String NBT_REMAINING = "goetyrevelation_frost_remaining";
    private static final String NBT_DECAY = "goetyrevelation_frost_decay";

    private static final float NORMAL_MAX = 100.0F;
    private static final float BOSS_MAX = 500.0F;
    private static final float LEATHER_BONUS = 15.0F;
    /** 冻结 tick（remaining 中包含 100 tick 恢复期）。 */
    private static final int FREEZE_CYCLE = 300;

    private FrostbiteHelper() {
    }

    public static float getValue(LivingEntity target) {
        return target.getPersistentData().getFloat(NBT_VALUE);
    }

    public static int getFrozenTicks(LivingEntity target) {
        return Math.max(0, target.getPersistentData().getInt(NBT_REMAINING) - 100);
    }

    public static boolean isFrozen(LivingEntity target) {
        return !exempt(target) && getFrozenTicks(target) > 0;
    }

    public static boolean exempt(@Nullable LivingEntity target) {
        return target instanceof Player player && (player.isCreative() || player.isSpectator());
    }

    public static boolean isBoss(LivingEntity target) {
        return target instanceof IceHermitEntity
                || target instanceof WitherBoss
                || target instanceof EnderDragon
                || target instanceof Apostle;
    }

    public static float getMaximum(LivingEntity target) {
        float result = isBoss(target) ? BOSS_MAX : NORMAL_MAX;
        for (ItemStack stack : target.getArmorSlots()) {
            if (!(stack.getItem() instanceof ArmorItem)) {
                continue;
            }
            if (isLeatherArmor(stack.getItem())) {
                result += LEATHER_BONUS;
            }
        }
        return result;
    }

    private static boolean isLeatherArmor(Item item) {
        return item == Items.LEATHER_HELMET
                || item == Items.LEATHER_CHESTPLATE
                || item == Items.LEATHER_LEGGINGS
                || item == Items.LEATHER_BOOTS;
    }

    /**
     * 累积霜蚀值；冻结或恢复期间不再累积。
     * 只有冰霜隐士（或它的召唤物/弹体）造成的霜蚀才会被冰霜长袍减半；
     * 玩家武器（沁冰等）造成的霜蚀不受目标长袍影响。
     */
    public static void add(LivingEntity target, float amount, @Nullable Entity source) {
        if (isHermitSource(source) && CuriosFinder.hasFrostRobes(target)) {
            amount *= 0.5F;
        }
        addRaw(target, amount);
    }

    private static boolean isHermitSource(@Nullable Entity source) {
        if (source instanceof IceHermitEntity) {
            return true;
        }
        return source instanceof net.minecraft.world.entity.OwnableEntity ownable
                && ownable.getOwner() instanceof IceHermitEntity;
    }

    /** 环境寒冷累积：穿戴冰霜长袍时完全免疫（原作 {@code environmental} 分支）。 */
    public static void addEnvironmental(LivingEntity target, float amount) {
        if (CuriosFinder.hasFrostRobes(target)) {
            return;
        }
        addRaw(target, amount);
    }

    private static void addRaw(LivingEntity target, float amount) {
        if (target.level().isClientSide() || !target.isAlive() || exempt(target) || amount <= 0.0F) {
            return;
        }
        CompoundTag nbt = target.getPersistentData();
        if (nbt.getInt(NBT_REMAINING) > 0) {
            return;
        }
        float maximum = getMaximum(target);
        float next = Math.min(maximum, nbt.getFloat(NBT_VALUE) + amount);
        nbt.putFloat(NBT_VALUE, next);
        if (next >= maximum) {
            freeze(target, nbt);
        }
    }

    private static void freeze(LivingEntity target, CompoundTag nbt) {
        nbt.putInt(NBT_REMAINING, FREEZE_CYCLE);
        target.stopRiding();
        // 原版冻结值提供冰蓝边框与缓慢视觉
        target.setTicksFrozen(Math.max(target.getTicksFrozen(), FREEZE_CYCLE - 100));
    }

    /**
     * 指定长度的单体冻结（永恒怀表的 6% 单体冻结）。
     * <p>
     * 与自然冻结共用同一份状态：冻结 {@code ticks} tick 后进入 100 tick 恢复期。
     */
    public static void freezeFor(LivingEntity target, int ticks) {
        if (target.level().isClientSide() || !target.isAlive() || exempt(target) || ticks <= 0) {
            return;
        }
        CompoundTag nbt = target.getPersistentData();
        nbt.putInt(NBT_REMAINING, ticks + 100);
        target.stopRiding();
        target.setTicksFrozen(Math.max(target.getTicksFrozen(), ticks));
    }

    /** 提前解除冻结（攻击被单体冻结的目标时）。 */
    public static void thaw(LivingEntity target) {
        if (target.level().isClientSide()) {
            return;
        }
        // 必须同时清空累积值，否则下一 tick 会因 value >= maximum 立即重新冻结。
        clear(target.getPersistentData());
        target.setTicksFrozen(0);
    }

    /**
     * 造成一次冻结伤害并把伤害量累加为霜蚀值（原作 {@code Frostbite.hurt}）。
     *
     * @param freezing true 使用 Goety 的间接冻结伤害源（可触发冰霜类属性）
     * @return 伤害是否生效
     */
    public static boolean hurt(LivingEntity target, Entity direct, LivingEntity owner,
                               float damage, float bonus, boolean freezing) {
        if (target.level().isClientSide() || damage <= 0.0F) {
            return false;
        }
        DamageSource source = freezing
                ? ModDamageSource.indirectFreeze(direct, owner)
                : target.damageSources().source(DamageTypes.FREEZE, direct);
        boolean result = target.hurt(source, damage);
        if (result) {
            add(target, (freezing ? damage : 0.0F) + bonus, owner != null ? owner : direct);
            target.setTicksFrozen(Math.max(target.getTicksFrozen(), 200));
        }
        return result;
    }

    /** 每 tick 由 {@link com.goetyrevelation.event.FrostbiteEvents} 驱动。 */
    public static void tick(LivingEntity entity) {
        CompoundTag nbt = entity.getPersistentData();
        int remaining = nbt.getInt(NBT_REMAINING);
        float value = nbt.getFloat(NBT_VALUE);
        if (remaining == 0 && value == 0.0F) {
            return;
        }
        if (!entity.isAlive() || exempt(entity)) {
            clear(nbt);
            return;
        }
        if (remaining > 0) {
            nbt.putInt(NBT_REMAINING, remaining - 1);
            if (remaining == 1) {
                clear(nbt);
                return;
            }
        } else if (value > 0.0F) {
            float maximum = getMaximum(entity);
            if (value >= maximum) {
                freeze(entity, nbt);
            } else {
                int decay = nbt.getInt(NBT_DECAY) + 1;
                if (decay >= 60) {
                    decay = 0;
                    nbt.putFloat(NBT_VALUE, Math.max(0.0F, value - 2.0F));
                }
                nbt.putInt(NBT_DECAY, decay);
            }
        }
        if (getFrozenTicks(entity) > 0) {
            restrain(entity);
        }
        if (entity.tickCount % 10 == 0 && getValue(entity) > 0.0F) {
            applyThresholds(entity, getValue(entity) / getMaximum(entity));
        }
    }

    private static void clear(CompoundTag nbt) {
        nbt.putFloat(NBT_VALUE, 0.0F);
        nbt.putInt(NBT_REMAINING, 0);
        nbt.putInt(NBT_DECAY, 0);
    }

    /** 冻结期间锁定水平移动、跳跃与导航。 */
    private static void restrain(LivingEntity entity) {
        entity.setDeltaMovement(0.0D, Math.min(0.0D, entity.getDeltaMovement().y), 0.0D);
        entity.hurtMarked = true;
        if (entity instanceof Mob mob) {
            mob.getNavigation().stop();
        }
    }

    /** 按霜蚀比例施加阶梯效果（原作阈值：20/40/60/80/90%）。 */
    private static void applyThresholds(LivingEntity entity, float fraction) {
        if (fraction > 0.9F) {
            effect(entity, MobEffects.MOVEMENT_SLOWDOWN, 1);
            effect(entity, GoetyEffects.FREEZING, 1);
            effect(entity, MobEffects.WEAKNESS, 1);
            effect(entity, GoetyEffects.SAPPED, 1);
            effect(entity, GoetyEffects.CURSED, 0);
            return;
        }
        if (fraction > 0.2F) {
            effect(entity, MobEffects.MOVEMENT_SLOWDOWN, 0);
        }
        if (fraction > 0.4F) {
            effect(entity, GoetyEffects.FREEZING, 0);
        }
        if (fraction > 0.6F) {
            effect(entity, MobEffects.WEAKNESS, 0);
        }
        if (fraction > 0.8F) {
            effect(entity, GoetyEffects.SAPPED, 0);
        }
    }

    private static void effect(LivingEntity entity, Holder<MobEffect> effect, int amplifier) {
        MobEffectInstance old = entity.getEffect(effect);
        if (old == null
                || old.getAmplifier() < amplifier
                || (old.getAmplifier() == amplifier && old.getDuration() < 15)) {
            entity.addEffect(new MobEffectInstance(effect, 20, amplifier, false, false, true));
        }
    }
}
