package com.goetyrevelation.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 原作 {@code BlockConfig} 中符文反应堆部分的 1.21.1 NeoForge 版本。
 * <p>
 * 数值与注释均来自原作反编译：普通结构每秒按核心类型扣魂，
 * 自动施法结构额外消耗聚晶成本并乘以总倍率。
 */
public final class RuneReactorConfig {

    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    /** 根之图腾的仪式 tick 间隔。 */
    public static final ModConfigSpec.IntValue ROOT_TOTEM_DELAY;
    /** 灵魂图腾的仪式 tick 间隔。 */
    public static final ModConfigSpec.IntValue SOUL_TOTEM_DELAY;
    /** 灵魂转移宝石的仪式 tick 间隔。 */
    public static final ModConfigSpec.IntValue TRANSFER_CORE_DELAY;

    /** 普通结构：生机核心每秒消耗。 */
    public static final ModConfigSpec.IntValue ANIMATION_CORE_COST;
    /** 普通结构：饥饿核心每秒消耗。 */
    public static final ModConfigSpec.IntValue HUNGER_CORE_COST;
    /** 普通结构：秘法核心每秒消耗。 */
    public static final ModConfigSpec.IntValue MYSTIC_CORE_COST;
    /** 普通结构：风核心每秒消耗。 */
    public static final ModConfigSpec.IntValue WIND_CORE_COST;

    /** 自动施法结构：生机核心每秒消耗。 */
    public static final ModConfigSpec.IntValue ANIMATION_CORE_COST_FOCUS;
    /** 自动施法结构：饥饿核心每秒消耗。 */
    public static final ModConfigSpec.IntValue HUNGER_CORE_COST_FOCUS;
    /** 自动施法结构：秘法核心每秒消耗。 */
    public static final ModConfigSpec.IntValue MYSTIC_CORE_COST_FOCUS;
    /** 自动施法结构：风核心每秒消耗。 */
    public static final ModConfigSpec.IntValue WIND_CORE_COST_FOCUS;
    /** 自动施法结构的总灵魂消耗倍率。 */
    public static final ModConfigSpec.DoubleValue SPELLING_COST_MULTIPLIER;

    static {
        BUILDER.push("Rune Reactor");
        ROOT_TOTEM_DELAY = BUILDER.comment("The delay from the Totem of Roots for the server-side tick effect of Rune Reactor, Default: 4")
                .defineInRange("rootTotemDelay", 4, 1, Short.MAX_VALUE);
        SOUL_TOTEM_DELAY = BUILDER.comment("The delay from the Totem of Souls for the server-side tick effect of Rune Reactor, Default: 1")
                .defineInRange("soulTotemDelay", 1, 1, Short.MAX_VALUE);
        TRANSFER_CORE_DELAY = BUILDER.comment("The delay from the Transfer Gem for the server-side tick effect of Rune Reactor, Default: 1")
                .defineInRange("transferCoreDelay", 1, 1, Short.MAX_VALUE);
        ANIMATION_CORE_COST = BUILDER.comment("The core's soul cost per second(normal structure), Default: 2")
                .defineInRange("normalStructure_AnimationCoreCost", 2, 0, 128);
        HUNGER_CORE_COST = BUILDER.comment("The core's soul cost per second(normal structure), Default: 4")
                .defineInRange("normalStructure_HungerCoreCost", 4, 0, 128);
        MYSTIC_CORE_COST = BUILDER.comment("The core's soul cost per second(normal structure), Default: 2")
                .defineInRange("normalStructure_MysticCoreCost", 2, 0, 128);
        WIND_CORE_COST = BUILDER.comment("The core's soul cost per second(normal structure), Default: 1")
                .defineInRange("normalStructure_WindCoreCost", 1, 0, 128);
        ANIMATION_CORE_COST_FOCUS = BUILDER.comment("The core's soul cost per second(auto-spelling structure), Default: 2")
                .defineInRange("focusStructure_AnimationCoreCost", 2, 0, 128);
        HUNGER_CORE_COST_FOCUS = BUILDER.comment("The core's soul cost per second(auto-spelling structure), Default: 2")
                .defineInRange("focusStructure_HungerCoreCost", 2, 0, 128);
        MYSTIC_CORE_COST_FOCUS = BUILDER.comment("The core's soul cost per second(auto-spelling structure), Default: 2")
                .defineInRange("focusStructure_MysticCoreCost", 2, 0, 128);
        WIND_CORE_COST_FOCUS = BUILDER.comment("The core's soul cost per second(auto-spelling structure), Default: 2")
                .defineInRange("focusStructure_WindCoreCost", 2, 0, 128);
        SPELLING_COST_MULTIPLIER = BUILDER.comment("The total soul cost multiplier of auto-spelling structure, Default: 1.0")
                .defineInRange("runeReactor_spellingCostMultiplier", 1.0D, 0.0D, 128.0D);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private RuneReactorConfig() {
    }
}
