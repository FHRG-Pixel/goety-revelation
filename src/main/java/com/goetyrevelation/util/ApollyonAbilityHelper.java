package com.goetyrevelation.util;

/**
 * 由 {@code ApostleApollyonMixin} 在 Goety 的 Apostle 上实现的扩展状态接口。
 * <p>
 * 与原作 {@code z1gned.goetyrevelation.util.ApollyonAbilityHelper} 保持一致的方法签名，
 * 便于后续模块（目标 AI、饰品、事件）直接复用。
 */
public interface ApollyonAbilityHelper {

    boolean allTitlesApostle_1_20_1$isApollyon();

    void allTitlesApostle_1_20_1$setApollyon(boolean value);

    void allTitlesApostle_1_20_1$setShooting(boolean value);

    boolean allTitlesApostle_1_20_1$isShooting();

    void allTitlesApostle_1_20_1$setHitCooldown(int value);

    int allTitlesApostle_1_20_1$getHitCooldown();

    void allTitlesApostle_1_20_1$setSilent(boolean value);

    boolean allTitlesApostle_1_20_1$isSilent();

    void setDoom(boolean value);

    boolean getDoom();

    void setSettingUpDoom(boolean value);

    boolean isSettingUpDoom();

    int allTitleApostle$getTitleNumber();

    int getApollyonTime();

    void setApollyonTime(int value);

    /** 结局演出剩余 tick（-1 表示未开始）。 */
    int revelation$getDeathTimeLeft();

    void revelation$setDeathTimeLeft(int value);

    /** 演出膨胀进度。 */
    int revelation$getDeathGrowingTime();

    void revelation$setDeathGrowingTime(int value);

    /** 收束阶段起始进度（-1 表示尚未进入收束）。 */
    int revelation$getFinalDeathTime();

    void revelation$setFinalDeathTime(int value);

    boolean revelation$getDeathFlag(int mask);

    void revelation$setDeathFlag(int mask, boolean value);

    /** 末日幻影是否激活（原作 {@code Apollyon2Interface#revelaionfix$illusionMode}）。 */
    boolean illusionMode();

    void setIllusionMode(boolean value);

    /** 末日幻影的四个偏移量，按 partialTicks 平滑插值。 */
    net.minecraft.world.phys.Vec3[] getIllusionOffsets(float partialTicks);
}
