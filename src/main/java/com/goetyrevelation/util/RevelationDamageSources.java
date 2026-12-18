package com.goetyrevelation.util;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * 本模组自定义伤害类型的统一入口。
 * <p>
 * 所有“额外/处决”伤害都必须通过 {@link net.minecraft.world.entity.LivingEntity#hurt}
 * 结算，以便正常走图腾保护、{@code die()}、无敌帧与 {@code lastHurtBy} 记账；
 * 这里只负责提供带专用伤害类型的 {@link DamageSource}。
 */
public final class RevelationDamageSources {

    /** 终末之力：穿透护甲、抗性、盾牌、无敌帧与效果（见 data/.../damage_type/fe_power.json 与 tags）。 */
    public static final ResourceKey<DamageType> FE_POWER = key("fe_power");
    /** 法术追加伤害：走常规护甲结算，但可被事件监听器识别，避免普通附魔效果二次触发。 */
    public static final ResourceKey<DamageType> SPELL_BONUS = key("spell_bonus");

    private RevelationDamageSources() {
    }

    private static ResourceKey<DamageType> key(String name) {
        // 伤害类型数据位于 data/goety_revelation/damage_type，必须用 DATA_NAMESPACE 而不是注册名 MOD_ID。
        return ResourceKey.create(Registries.DAMAGE_TYPE,
                ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, name));
    }

    public static DamageSource fePower(Level level, @Nullable Entity direct, @Nullable Entity causing) {
        return source(level, FE_POWER, direct, causing);
    }

    public static DamageSource spellBonus(Level level, @Nullable Entity direct, @Nullable Entity causing) {
        return source(level, SPELL_BONUS, direct, causing);
    }

    private static DamageSource source(Level level, ResourceKey<DamageType> key,
                                       @Nullable Entity direct, @Nullable Entity causing) {
        Holder<DamageType> holder = level.registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(key);
        return new DamageSource(holder, direct, causing);
    }
}
