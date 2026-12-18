package com.goetyrevelation.config;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 启示录之弓配置（对应原作 2.3.6 {@code ItemConfig} 的 Bow of Revelation 段）。
 */
public final class BowConfig {

    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    /** 随机负面效果黑名单，默认排除末影通量。 */
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EFFECT_BLACK_LIST;
    /** 是否启用自动射击、逐箭加速与弹幕。 */
    public static final ModConfigSpec.ConfigValue<Boolean> AUTO_FIRE_ENABLED;
    /** 每成功射出一箭后的射速倍率。 */
    public static final ModConfigSpec.ConfigValue<Double> SPEED_MULTIPLIER_PER_ARROW;
    /** 未穿齐使徒套装时的射速倍率上限。 */
    public static final ModConfigSpec.ConfigValue<Double> NORMAL_SPEED_LIMIT;
    /** 穿齐使徒套装时的射速倍率上限。 */
    public static final ModConfigSpec.ConfigValue<Double> APOLLYON_SET_SPEED_LIMIT;
    public static final ModConfigSpec.ConfigValue<Boolean> BARRAGE_ENABLED;
    public static final ModConfigSpec.ConfigValue<Integer> BARRAGE_WARMUP_TICKS;
    public static final ModConfigSpec.ConfigValue<Integer> BARRAGE_DURATION_TICKS;
    public static final ModConfigSpec.ConfigValue<Integer> BARRAGE_COOLDOWN_TICKS;
    public static final ModConfigSpec.ConfigValue<Integer> BARRAGE_SHOT_INTERVAL_TICKS;

    static {
        BUILDER.push("Bow of Revelation");
        EFFECT_BLACK_LIST = BUILDER
                .comment("A list of mob effects excluded from the random effects added by Bow of Revelation arrows.")
                .defineListAllowEmpty("effectBlackList", List.of("goety:ender_flux"),
                        () -> "goety:ender_flux", o -> o instanceof String);
        AUTO_FIRE_ENABLED = BUILDER
                .comment("If false, disables automatic fire, firing speed acceleration and barrage. Manual release remains available.")
                .define("autoFireEnabled", true);
        SPEED_MULTIPLIER_PER_ARROW = BUILDER
                .comment("The firing speed multiplier applied after each successfully fired arrow.")
                .defineInRange("speedMultiplierPerArrow", 1.1D, 1.0D, 32768.0D);
        NORMAL_SPEED_LIMIT = BUILDER
                .comment("The maximum firing speed multiplier without the full Apollyon set.")
                .defineInRange("normalSpeedLimit", 2.25D, 1.0D, 32768.0D);
        APOLLYON_SET_SPEED_LIMIT = BUILDER
                .comment("The maximum firing speed multiplier while wearing the full Apollyon set.")
                .defineInRange("apollyonSetSpeedLimit", 3.5D, 1.0D, 32768.0D);
        BARRAGE_ENABLED = BUILDER
                .comment("Whether the barrage can be activated while automatic fire is enabled.")
                .define("barrageEnabled", true);
        BARRAGE_WARMUP_TICKS = BUILDER
                .comment("Warmup time of the barrage in ticks. Set to 0 to skip it.")
                .defineInRange("barrageWarmupTicks", 40, 0, 32768);
        BARRAGE_DURATION_TICKS = BUILDER
                .comment("Duration of the barrage in ticks.")
                .defineInRange("barrageDurationTicks", 300, 1, 32768);
        BARRAGE_COOLDOWN_TICKS = BUILDER
                .comment("Cooldown after the barrage ends, in ticks. Set to 0 for no cooldown.")
                .defineInRange("barrageCooldownTicks", 1600, 0, 32768);
        BARRAGE_SHOT_INTERVAL_TICKS = BUILDER
                .comment("Interval between barrage volleys, in ticks.")
                .defineInRange("barrageShotIntervalTicks", 1, 1, 32768);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private BowConfig() {
    }
}
