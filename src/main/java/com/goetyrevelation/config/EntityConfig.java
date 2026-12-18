package com.goetyrevelation.config;

import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 原作 RevelationFix 4.9 {@code EntityConfig} 的 1.21.1 NeoForge 版本。
 * <p>
 * 仅收录冰霜隐士的生命值与技能伤害项，键名与默认值沿用原作；
 * 单次受击上限 {@code maximumDamagePerHit} 仍由 {@link ApollyonConfig} 提供。
 * <p>
 * 缓存字段在配置加载/重载时刷新，实体属性构建早于配置加载时使用默认值。
 */
public final class EntityConfig {

    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    /** 冰霜隐士生命值；取该值与基础生命（268）的较大者。 */
    public static final ModConfigSpec.ConfigValue<Double> MAXIMUM_HEALTH;
    /** 一阶段冰霜吐息每跳伤害（原作技能，本移植暂未实现）。 */
    public static final ModConfigSpec.ConfigValue<Double> BREATH_DAMAGE;
    /** 冻结目标处决伤害。 */
    public static final ModConfigSpec.ConfigValue<Double> EXECUTION_DAMAGE;
    /** 普通冰刺伤害。 */
    public static final ModConfigSpec.ConfigValue<Double> SPIKE_DAMAGE;
    /** 冰雨云每跳伤害（两个阶段相同）。 */
    public static final ModConfigSpec.ConfigValue<Double> CLOUD_DAMAGE;
    /** 一阶段冰风暴每跳范围伤害。 */
    public static final ModConfigSpec.ConfigValue<Double> STORM_DAMAGE;
    /** 强化阶段冰风暴每跳范围伤害。 */
    public static final ModConfigSpec.ConfigValue<Double> EMPOWERED_STORM_DAMAGE;
    /** 一阶段落冰冲击伤害。 */
    public static final ModConfigSpec.ConfigValue<Double> CHUNK_DAMAGE;
    /** 强化阶段落冰冲击伤害。 */
    public static final ModConfigSpec.ConfigValue<Double> EMPOWERED_CHUNK_DAMAGE;
    /** 冰墙每跳伤害（两个阶段相同）。 */
    public static final ModConfigSpec.ConfigValue<Double> WALL_DAMAGE;
    /** 暴风雪冰刺雨伤害（原作技能，本移植暂未实现）。 */
    public static final ModConfigSpec.ConfigValue<Double> BLIZZARD_SPIKE_DAMAGE;
    /** 绝对零度脉冲伤害（仪式与终域共用）。 */
    public static final ModConfigSpec.ConfigValue<Double> ABSOLUTE_PULSE_DAMAGE;
    /** 绝对零度冰雨冰刺伤害（仪式与终域共用）。 */
    public static final ModConfigSpec.ConfigValue<Double> ABSOLUTE_SPIKE_DAMAGE;
    /** 绝对零度光束伤害（仪式领域）。 */
    public static final ModConfigSpec.ConfigValue<Double> BEAM_DAMAGE;
    /** 最终领域光束伤害。 */
    public static final ModConfigSpec.ConfigValue<Double> FINAL_BEAM_DAMAGE;
    /** 二阶段每秒回复的生命值。 */
    public static final ModConfigSpec.ConfigValue<Double> REGENERATION_PER_SECOND;

    /** 运行期缓存（默认值与配置默认值一致）。 */
    public static double maximumHealth = 268.0D;
    public static float breathDamage = 8.0F;
    public static float executionDamage = 100.0F;
    public static float spikeDamage = 10.0F;
    public static float cloudDamage = 2.0F;
    public static float stormDamage = 6.0F;
    public static float empoweredStormDamage = 12.0F;
    public static float chunkDamage = 17.0F;
    public static float empoweredChunkDamage = 22.0F;
    public static float wallDamage = 1.0F;
    public static float blizzardSpikeDamage = 8.0F;
    public static float absolutePulseDamage = 3.0F;
    public static float absoluteSpikeDamage = 10.0F;
    public static float beamDamage = 10.0F;
    public static float finalBeamDamage = 20.0F;
    public static double regenerationPerSecond = 1.0D;

    static {
        BUILDER.push("IceHermit");
        MAXIMUM_HEALTH = BUILDER.comment(
                        "The configured maximum health of the Ice Hermit. The larger of this value and the inherited maximum health (268) is used.")
                .defineInRange("maximumHealth", 268.0D, 1.0D, 32768.0D);
        BREATH_DAMAGE = BUILDER.comment("The damage per hit of first-phase frost breath.")
                .defineInRange("breathDamage", 8.0D, 0.0D, 32768.0D);
        EXECUTION_DAMAGE = BUILDER.comment("The damage of a frozen-target execution.")
                .defineInRange("executionDamage", 100.0D, 0.0D, 32768.0D);
        SPIKE_DAMAGE = BUILDER.comment("The damage per hit of basic ice spikes.")
                .defineInRange("spikeDamage", 10.0D, 0.0D, 32768.0D);
        CLOUD_DAMAGE = BUILDER.comment("The damage per hit of hail clouds in both phases.")
                .defineInRange("cloudDamage", 2.0D, 0.0D, 32768.0D);
        STORM_DAMAGE = BUILDER.comment("The area damage per hit of a first-phase frost storm.")
                .defineInRange("stormDamage", 6.0D, 0.0D, 32768.0D);
        EMPOWERED_STORM_DAMAGE = BUILDER.comment("The area damage per hit of an empowered frost storm.")
                .defineInRange("empoweredStormDamage", 12.0D, 0.0D, 32768.0D);
        CHUNK_DAMAGE = BUILDER.comment("The impact damage of first-phase falling ice.")
                .defineInRange("chunkDamage", 17.0D, 0.0D, 32768.0D);
        EMPOWERED_CHUNK_DAMAGE = BUILDER.comment("The impact damage of empowered falling ice.")
                .defineInRange("empoweredChunkDamage", 22.0D, 0.0D, 32768.0D);
        WALL_DAMAGE = BUILDER.comment(
                        "The damage per hit of glacial walls in both phases. Ritual pillars do not deal this damage.")
                .defineInRange("wallDamage", 1.0D, 0.0D, 32768.0D);
        BLIZZARD_SPIKE_DAMAGE = BUILDER.comment("The damage per hit of the ice spike rain released by blizzard.")
                .defineInRange("blizzardSpikeDamage", 8.0D, 0.0D, 32768.0D);
        ABSOLUTE_PULSE_DAMAGE = BUILDER.comment(
                        "The damage of each absolute zero pulse, including ritual and final domains.")
                .defineInRange("absolutePulseDamage", 3.0D, 0.0D, 32768.0D);
        ABSOLUTE_SPIKE_DAMAGE = BUILDER.comment(
                        "The damage per hit of the ice spike rain in absolute zero, including ritual and final domains.")
                .defineInRange("absoluteSpikeDamage", 10.0D, 0.0D, 32768.0D);
        BEAM_DAMAGE = BUILDER.comment("The damage of every beam released by non-final absolute zero domains.")
                .defineInRange("beamDamage", 10.0D, 0.0D, 32768.0D);
        FINAL_BEAM_DAMAGE = BUILDER.comment("The damage of every beam released by the final absolute zero domain.")
                .defineInRange("finalBeamDamage", 20.0D, 0.0D, 32768.0D);
        REGENERATION_PER_SECOND = BUILDER.comment(
                        "The health recovered each second while fighting in the second phase.")
                .defineInRange("regenerationPerSecond", 1.0D, 0.0D, 32768.0D);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    /** 配置加载/重载后刷新运行期缓存。 */
    public static void onConfigLoad(ModConfigEvent event) {
        if (event instanceof ModConfigEvent.Unloading || event.getConfig().getSpec() != SPEC) {
            return;
        }
        maximumHealth = MAXIMUM_HEALTH.get();
        breathDamage = BREATH_DAMAGE.get().floatValue();
        executionDamage = EXECUTION_DAMAGE.get().floatValue();
        spikeDamage = SPIKE_DAMAGE.get().floatValue();
        cloudDamage = CLOUD_DAMAGE.get().floatValue();
        stormDamage = STORM_DAMAGE.get().floatValue();
        empoweredStormDamage = EMPOWERED_STORM_DAMAGE.get().floatValue();
        chunkDamage = CHUNK_DAMAGE.get().floatValue();
        empoweredChunkDamage = EMPOWERED_CHUNK_DAMAGE.get().floatValue();
        wallDamage = WALL_DAMAGE.get().floatValue();
        blizzardSpikeDamage = BLIZZARD_SPIKE_DAMAGE.get().floatValue();
        absolutePulseDamage = ABSOLUTE_PULSE_DAMAGE.get().floatValue();
        absoluteSpikeDamage = ABSOLUTE_SPIKE_DAMAGE.get().floatValue();
        beamDamage = BEAM_DAMAGE.get().floatValue();
        finalBeamDamage = FINAL_BEAM_DAMAGE.get().floatValue();
        regenerationPerSecond = REGENERATION_PER_SECOND.get();
    }

    private EntityConfig() {
    }
}
