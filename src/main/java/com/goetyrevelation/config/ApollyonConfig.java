package com.goetyrevelation.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 原作 {@code z1gned.goetyrevelation.config.ModConfig} 的 1.21.1 NeoForge 版本。
 */
public final class ApollyonConfig {

    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    /** 黑曜石巨碑存在时玩家是否无敌。 */
    public static final ModConfigSpec.ConfigValue<Boolean> PLAYER_INVULNERABLE;
    /** 是否启用玩家环境音。 */
    public static final ModConfigSpec.ConfigValue<Boolean> ENABLE_PLAYER_AMBIENT;
    /** 狱火每次造成的伤害比例。 */
    public static final ModConfigSpec.ConfigValue<Double> HELLFIRE_DAMAGE_AMOUNT;
    /** 狱云每次造成的伤害比例。 */
    public static final ModConfigSpec.ConfigValue<Double> HELLCLOUD_DAMAGE_AMOUNT;
    /** 阿波利昂生命值。 */
    public static final ModConfigSpec.ConfigValue<Double> APOLLYON_HEALTH;
    /** 阿波利昂单次受击伤害上限。 */
    public static final ModConfigSpec.ConfigValue<Double> APOLLYON_HURT_LIMIT;
    /** 使徒仪式召唤阿波利昂的概率（1 / value）。 */
    public static final ModConfigSpec.ConfigValue<Integer> SUMMON_APOLLYON_RANDOM_VALUE;
    /** 下界血雨开关。 */
    public static final ModConfigSpec.ConfigValue<Boolean> ENABLE_SCARLET_RAIN;
    /** 血雨雨丝是否随距离动态倾斜。 */
    public static final ModConfigSpec.ConfigValue<Boolean> ENABLE_DYNAMIC_SCARLET_RAIN;
    /** 原作 {@code barrierKillingMobsHealingMode}：结界杀死生物时是否让阿波利昂复活。 */
    public static final ModConfigSpec.ConfigValue<Boolean> BARRIER_KILLING_MOBS_HEALING_MODE;
    /** 原作 2.3.6 {@code EntityConfig.maximumDamagePerHit}：冰霜隐士单次受击的最终伤害上限。 */
    public static final ModConfigSpec.ConfigValue<Double> ICE_HERMIT_MAXIMUM_DAMAGE_PER_HIT;

    static {
        PLAYER_INVULNERABLE = BUILDER.comment("Determines whether the player will be invincible when there is an Obsidian monolith, Default: true")
                .define("player_invincible", true);
        ENABLE_PLAYER_AMBIENT = BUILDER.comment("Enable player ambient sound, Default: true")
                .define("player_ambient_sound", true);
        HELLFIRE_DAMAGE_AMOUNT = BUILDER.comment("Sets the damage percentage Hellfire deals each time, Default: 0.0444")
                .define("hellfire_damage_amount", 0.0444D);
        HELLCLOUD_DAMAGE_AMOUNT = BUILDER.comment("Sets the damage percentage Hellcloud deals each time, Default: 0.001")
                .define("hellcloud_damage_amount", 0.001D);
        APOLLYON_HEALTH = BUILDER.comment("Sets the apollyon's health, Default: 560")
                .define("apollyon_health", 560.0D);
        APOLLYON_HURT_LIMIT = BUILDER.comment("Limit the amount of damage Apollyon takes each time. Default: 20.0")
                .define("apollyon_hurt_limit", 20.0D);
        SUMMON_APOLLYON_RANDOM_VALUE = BUILDER.comment("The probability of summoning Apollyon during the ritual of summoning an apostle (Chance: 1 / value)")
                .defineInRange("summon_apollyon_random_value", 100, 1, Integer.MAX_VALUE);
        ENABLE_SCARLET_RAIN = BUILDER.comment("Enable nether scarlet rain while Apollyon is in second phase, Default: true")
                .define("enable_scarlet_rain", true);
        ENABLE_DYNAMIC_SCARLET_RAIN = BUILDER.comment("Enable dynamic tilt of scarlet rain streaks, Default: false")
                .define("enable_dynamic_scarlet_rain", false);
        BARRIER_KILLING_MOBS_HEALING_MODE = BUILDER.comment(
                        "If true, when a creature is killed by the Apollyon barrier, Apollyon returns from the death performance. Default: true")
                .define("barrier_killing_mobs_healing_mode", true);
        ICE_HERMIT_MAXIMUM_DAMAGE_PER_HIT = BUILDER.comment(
                        "The maximum health damage the Ice Hermit can take from a single hit after armor, enchantment and absorption reductions and damage events. Damage that bypasses invulnerability ignores this limit. Default: 20.0")
                .defineInRange("ice_hermit_maximum_damage_per_hit", 20.0D, 0.0D, 32768.0D);
        BUILDER.push("General");
        SPEC = BUILDER.build();
    }

    private ApollyonConfig() {
    }
}
