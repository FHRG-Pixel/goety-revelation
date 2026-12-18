package com.goetyrevelation.compat.tetra;

/**
 * 锻造锤方块实体的黑暗锭强化状态访问接口。
 * <p>
 * 由 {@code TetraHammerBaseBlockEntityMixin} 实现，用于在不直接依赖 Tetra 内部实现的情况下
 * 读取/写入「已强化次数」（原作 revelationfix 的 {@code HammerBaseEntityEC}）。
 */
public interface HammerBaseEntityAccess {

    /** 是否已完成全部强化（7 次），即原作语义中的「黑暗锭锻造锤」。 */
    boolean goetyRevelation$isDarkIngot();

    /** 当前已强化次数（0~7）。 */
    int goetyRevelation$getImproved();

    /** 设置已强化次数。 */
    void goetyRevelation$setImproved(int improved);
}
