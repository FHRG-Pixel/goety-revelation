package com.goetyrevelation.effect;

import com.Polarice3.Goety.init.ModAttributes;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.event.QuietusEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 自定义状态效果。
 * <p>
 * 目前包含幽魂长鞭施加的「反制法术」：削弱目标的施法强度与施法效率。
 */
public final class ModEffects {

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.MOB_EFFECT,
                    GoetyRevelation.DATA_NAMESPACE);

    public static final DeferredHolder<MobEffect, MobEffect> COUNTERSPELL =
            EFFECTS.register("counterspell", CounterspellMobEffect::new);

    /** 寂灭（原作 {@code QuietusEffect}）：凋零 → 禁疗削血 → 到期爆炸并扩散。 */
    public static final DeferredHolder<MobEffect, MobEffect> QUIETUS =
            EFFECTS.register("quietus", QuietusMobEffect::new);

    /** 上游 witherstormmod 的「凋零病」效果；仅用于探测，不构成硬依赖。 */
    public static final ResourceLocation WITHER_SICKNESS_ID =
            ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_sickness");

    /** 「凋零病」酿造配方的催化剂物品；与 {@code recipe/brewing/wither_sickness.json} 一致。 */
    public static final ResourceLocation WITHER_SICKNESS_CATALYST_ID =
            ResourceLocation.fromNamespaceAndPath("witherstormmod", "tainted_dust");

    private ModEffects() {
    }

    /**
     * 上游是否真正就位：凋零病效果与催化剂物品都已注册。
     * <p>
     * 用注册表探测代替 {@code ModList.isLoaded("witherstormmod")}：上游若改名或只装了附属，
     * 这里返回 false，图鉴不会注入一页查不到效果的空白页。
     */
    public static boolean isWitherSicknessAvailable() {
        return BuiltInRegistries.MOB_EFFECT.containsKey(WITHER_SICKNESS_ID)
                && BuiltInRegistries.ITEM.containsKey(WITHER_SICKNESS_CATALYST_ID);
    }

    /** 反制法术：法术强度 -10%（每级再 -2.5%），冷却折扣与施法速度各 -5%。 */
    public static class CounterspellMobEffect extends MobEffect {

        private static final ResourceLocation SPELL_POWER_ID =
                ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "counterspell_spell_power");
        private static final ResourceLocation COOLDOWN_ID =
                ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "counterspell_cooldown");
        private static final ResourceLocation CASTING_ID =
                ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "counterspell_casting_speed");

        public CounterspellMobEffect() {
            super(MobEffectCategory.HARMFUL, 0xAA00AA);
            this.addAttributeModifier(ModAttributes.SPELL_POTENCY, SPELL_POWER_ID,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, amplifier -> -0.1D - 0.025D * amplifier);
            this.addAttributeModifier(ModAttributes.COOLDOWN_DISCOUNT, COOLDOWN_ID,
                    -0.05D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            this.addAttributeModifier(ModAttributes.CASTING_SPEED, CASTING_ID,
                    -0.05D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }
    }

    /**
     * 寂灭（原作 {@code QuietusEffect}）：
     * <ul>
     *   <li>I 级：持续附加凋零 II，结束时升级为 II；</li>
     *   <li>II 级起：最大生命 -50%（配合禁疗事件，即“生命凋谢”）；</li>
     *   <li>II 级到期：造成最大生命 20% 的魔法伤害 + 4 格爆炸，并向 8 格内的生物扩散 I 级寂灭；</li>
     *   <li>III 级：每 20 tick 造成最大生命 4% 的真实伤害（无视无敌帧）。</li>
     * </ul>
     */
    public static class QuietusMobEffect extends MobEffect {

        private static final ResourceLocation MAX_HEALTH_ID =
                ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "quietus_max_health");

        public QuietusMobEffect() {
            super(MobEffectCategory.HARMFUL, 0x5C0A1E);
            // II 级起最大生命 -50%；修饰器由效果系统自动增删
            this.addAttributeModifier(Attributes.MAX_HEALTH, MAX_HEALTH_ID,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                    amplifier -> amplifier >= 1 ? -0.5D : 0.0D);
        }

        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            // 原作：亚波伦不受寂灭影响
            if (entity instanceof com.Polarice3.Goety.common.entities.boss.Apostle apostle
                    && ((com.goetyrevelation.util.ApollyonAbilityHelper) apostle)
                    .allTitlesApostle_1_20_1$isApollyon()) {
                return true;
            }
            MobEffectInstance instance = entity.getEffect(ModEffects.QUIETUS);
            if (instance == null) {
                return true;
            }
            int duration = instance.getDuration();
            Level level = entity.level();

            if (amplifier == 0 && !level.isClientSide) {
                entity.addEffect(new MobEffectInstance(MobEffects.WITHER, duration, 2));
                if (duration <= 1) {
                    entity.addEffect(new MobEffectInstance(ModEffects.QUIETUS, 200, 1));
                }
            }
            if (amplifier == 1 && !level.isClientSide) {
                entity.setHealth(Math.min(entity.getHealth(), entity.getMaxHealth()));
                // 原作：结束瞬间若目标穿着下界长袍，则进阶为 II 级
                if (duration <= 1 && QuietusEvents.getCaster(entity) != null
                        && com.Polarice3.Goety.utils.CuriosFinder.hasNetherRobe(entity)) {
                    entity.addEffect(new MobEffectInstance(ModEffects.QUIETUS, 200, 2));
                }
            }
            if (amplifier >= 2) {
                entity.setHealth(Math.min(entity.getHealth(), entity.getMaxHealth()));
            }
            if (!level.isClientSide && amplifier == 2 && duration <= 1) {
                entity.invulnerableTime = 0;
                entity.hurt(level.damageSources().magic(), entity.getMaxHealth() * 0.2F);
                level.explode(entity, entity.getX(), entity.getY() + 0.0625D, entity.getZ(),
                        4.0F, Level.ExplosionInteraction.NONE);
                LivingEntity caster = QuietusEvents.getCaster(entity);
                // 原作：只有光环 / 终末之环持有者才能扩散寂灭
                boolean halo = caster != null
                        && (com.goetyrevelation.util.ATAHelper.hasHalo(caster)
                        || com.goetyrevelation.util.ATAHelper.hasOdamane(caster));
                if (halo) {
                    for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class,
                            entity.getBoundingBox().inflate(8.0D))) {
                        if (nearby == entity || nearby == caster || !nearby.isAlive()) {
                            continue;
                        }
                        nearby.addEffect(new MobEffectInstance(ModEffects.QUIETUS, 200, 2), caster);
                        QuietusEvents.recordCaster(nearby, caster);
                        nearby.invulnerableTime = 0;
                        nearby.hurt(level.damageSources().magic(), nearby.getMaxHealth() * 0.2F);
                    }
                }
                // 原作：爆发后自身进阶为 III 级
                entity.addEffect(new MobEffectInstance(ModEffects.QUIETUS, 200, 3));
            }
            if (!level.isClientSide && amplifier >= 3 && entity.isAlive()) {
                entity.invulnerableTime = 0;
                entity.hurt(level.damageSources().magic(), entity.getMaxHealth() * 0.04F);
                entity.invulnerableTime = 0;
            }
            return true;
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            if (amplifier <= 2) {
                return true;
            }
            return duration % 20 == 0;
        }
    }
}
