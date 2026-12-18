package com.goetyrevelation.client.animation;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/**
 * 冰霜隐士的关键帧动画。
 * <p>
 * 移植自原作 RevelationFix 的 {@code IceHermitAnimations}，沿用原版
 * {@link AnimationDefinition} 数据结构（与监守者、犰狳同一套格式）。
 * 原作约 1MB 的十套动画在此精简为待机、行走、七套施法（A01~A07）、
 * 通用施法、仪式吟唱、受创硬直与死亡，骨骼名与 {@code IceHermitModel} 一致。
 * <p>
 * 数据约定：
 * <ul>
 *   <li>构建器 {@code withLength} 与 {@link Keyframe} 的时间参数均为<b>秒</b>，
 *       {@code IceHermitModel#animateKeyframes} 会把游戏 tick 换算成毫秒后再换算成秒；</li>
 *   <li>{@code rotation()} 的三个分量依次为绕 X / Y / Z 轴的<b>角度</b>（度），
 *       正值方向遵循原版 {@link KeyframeAnimations#degreeVec}；</li>
 *   <li>{@code position()} 的三个分量是 ModelPart 的<b>模型空间偏移</b>（1 单位 = 1 像素），
 *       仅用于整体下沉、行走起伏这类位移；</li>
 *   <li>{@link AnimationDefinition.Builder#looping()} 的动画会按 {@code length} 循环取模，
 *       否则播放到末尾后停在最后一帧，由 {@code IceHermitModel} 的状态机切换回待机。</li>
 * </ul>
 * 所有通道都使用 {@link AnimationChannel.Interpolations#LINEAR} 线性插值，
 * 避免原作中 STEP 插值在低帧率下产生跳变。
 */
public final class IceHermitAnimations {

    /**
     * 待机（2 秒循环）：躯干做一次完整呼吸，头部左右微摆，披风与双臂跟随呼吸轻晃。
     * 首尾关键帧数值相同，保证循环接缝处不跳变。
     */
    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(2.0F)
            .looping()
            .addAnimation("body", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(1.0F, 1.2F, 0.0F, 0.0F),
                    frame(2.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("head", rotation(
                    frame(0.0F, 0.9F, 0.0F, 0.0F),
                    frame(1.0F, -0.9F, 0.0F, 0.0F),
                    frame(2.0F, 0.9F, 0.0F, 0.0F)))
            .addAnimation("capes", rotation(
                    frame(0.0F, 7.0F, 0.0F, 0.0F),
                    frame(1.0F, 3.5F, 0.0F, 0.0F),
                    frame(2.0F, 7.0F, 0.0F, 0.0F)))
            .addAnimation("cape02", rotation(
                    frame(0.0F, 5.5F, 0.0F, 0.0F),
                    frame(1.0F, 2.0F, 0.0F, 0.0F),
                    frame(2.0F, 5.5F, 0.0F, 0.0F)))
            .addAnimation("right_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 2.9F),
                    frame(1.0F, 2.9F, 0.0F, 1.2F),
                    frame(2.0F, 0.0F, 0.0F, 2.9F)))
            .addAnimation("left_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, -2.9F),
                    frame(1.0F, 2.9F, 0.0F, -1.2F),
                    frame(2.0F, 0.0F, 0.0F, -2.9F)))
            .build();

    /**
     * 行走（1 秒循环）：左右腿反相摆动（±40°），双臂反向摆动（±28.6°）模拟步态；
     * {@code all} 在 0.25 / 0.75 秒处下沉 0.6 像素，形成步伐起伏，0.5 秒回到原位。
     */
    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(1.0F)
            .looping()
            .addAnimation("right_leg", rotation(
                    frame(0.0F, 40.0F, 0.0F, 0.0F),
                    frame(0.5F, -40.0F, 0.0F, 0.0F),
                    frame(1.0F, 40.0F, 0.0F, 0.0F)))
            .addAnimation("left_leg", rotation(
                    frame(0.0F, -40.0F, 0.0F, 0.0F),
                    frame(0.5F, 40.0F, 0.0F, 0.0F),
                    frame(1.0F, -40.0F, 0.0F, 0.0F)))
            .addAnimation("right_arm", rotation(
                    frame(0.0F, -28.6F, 0.0F, 0.0F),
                    frame(0.5F, 28.6F, 0.0F, 0.0F),
                    frame(1.0F, -28.6F, 0.0F, 0.0F)))
            .addAnimation("left_arm", rotation(
                    frame(0.0F, 28.6F, 0.0F, 0.0F),
                    frame(0.5F, -28.6F, 0.0F, 0.0F),
                    frame(1.0F, 28.6F, 0.0F, 0.0F)))
            .addAnimation("all", position(
                    posFrame(0.0F, 0.0F, 0.0F, 0.0F),
                    posFrame(0.25F, 0.0F, -0.6F, 0.0F),
                    posFrame(0.5F, 0.0F, 0.0F, 0.0F),
                    posFrame(0.75F, 0.0F, -0.6F, 0.0F),
                    posFrame(1.0F, 0.0F, 0.0F, 0.0F)))
            .build();

    /**
     * A01 冰刺（技能 1）：0~0.25 秒右臂抬至 -98° 平举法杖，0.25~0.55 秒保持突刺，
     * 0.55~0.9 秒缓慢收臂。左臂反向小幅后摆，躯干与头部轻微前倾。
     */
    public static final AnimationDefinition A01 = AnimationDefinition.Builder.withLength(0.9F)
            .addAnimation("right_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, -98.0F, 0.0F, -6.0F),
                    frame(0.55F, -93.0F, 0.0F, -4.0F),
                    frame(0.9F, -70.0F, 0.0F, -3.0F)))
            .addAnimation("right_arm02", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, -14.0F, 0.0F, 0.0F),
                    frame(0.55F, -10.0F, 0.0F, 0.0F),
                    frame(0.9F, -6.0F, 0.0F, 0.0F)))
            .addAnimation("left_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, 12.0F, 0.0F, 6.0F),
                    frame(0.9F, 6.0F, 0.0F, 3.0F)))
            .addAnimation("body", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, -5.0F, 0.0F, 0.0F),
                    frame(0.9F, -3.0F, 0.0F, 0.0F)))
            .addAnimation("head", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, -4.0F, 0.0F, 0.0F),
                    frame(0.9F, -2.0F, 0.0F, 0.0F)))
            .build();

    /**
     * A02 冰霜新星（技能 2）：0~0.3 秒双臂向两侧展开（Z 轴 ±55°），
     * 0.3~0.6 秒继续外展至 ±62° 并抖动披风，0.6~1.0 秒回落到展开姿态；
     * 躯干后仰、头部上抬，表现冰环自脚下向外炸开。
     */
    public static final AnimationDefinition A02 = AnimationDefinition.Builder.withLength(1.0F)
            .addAnimation("right_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, -30.0F, 0.0F, -55.0F),
                    frame(0.6F, -36.0F, 0.0F, -62.0F),
                    frame(1.0F, -30.0F, 0.0F, -55.0F)))
            .addAnimation("left_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, -30.0F, 0.0F, 55.0F),
                    frame(0.6F, -36.0F, 0.0F, 62.0F),
                    frame(1.0F, -30.0F, 0.0F, 55.0F)))
            .addAnimation("right_arm02", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, -10.0F, 0.0F, 0.0F),
                    frame(1.0F, -10.0F, 0.0F, 0.0F)))
            .addAnimation("left_arm02", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, -10.0F, 0.0F, 0.0F),
                    frame(1.0F, -10.0F, 0.0F, 0.0F)))
            .addAnimation("body", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, -6.0F, 0.0F, 0.0F),
                    frame(1.0F, -5.0F, 0.0F, 0.0F)))
            .addAnimation("head", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, -8.0F, 0.0F, 0.0F),
                    frame(1.0F, -6.0F, 0.0F, 0.0F)))
            .addAnimation("capes", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, 18.0F, 0.0F, 0.0F),
                    frame(0.6F, 24.0F, 0.0F, 0.0F),
                    frame(1.0F, 18.0F, 0.0F, 0.0F)))
            .build();

    /**
     * A03 冰川之墙（技能 3）：0~0.25 秒举杖蓄力（右臂 -80°），
     * 0.25~0.5 秒快速下砸（右臂 +35°、前臂 +12°），0.5~1.0 秒维持下砸姿态；
     * 躯干与头部同步先仰后俯，左臂向下压，模拟把冰墙钉入地面。
     */
    public static final AnimationDefinition A03 = AnimationDefinition.Builder.withLength(1.0F)
            .addAnimation("right_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, -80.0F, 0.0F, -4.0F),
                    frame(0.5F, 35.0F, 0.0F, 0.0F),
                    frame(1.0F, 28.0F, 0.0F, 0.0F)))
            .addAnimation("right_arm02", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, -18.0F, 0.0F, 0.0F),
                    frame(0.5F, 12.0F, 0.0F, 0.0F),
                    frame(1.0F, 8.0F, 0.0F, 0.0F)))
            .addAnimation("body", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, -4.0F, 0.0F, 0.0F),
                    frame(0.5F, 10.0F, 0.0F, 0.0F),
                    frame(1.0F, 8.0F, 0.0F, 0.0F)))
            .addAnimation("head", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, -6.0F, 0.0F, 0.0F),
                    frame(0.5F, 6.0F, 0.0F, 0.0F),
                    frame(1.0F, 4.0F, 0.0F, 0.0F)))
            .addAnimation("left_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, 0.0F, 0.0F, 12.0F),
                    frame(0.5F, 20.0F, 0.0F, 18.0F),
                    frame(1.0F, 16.0F, 0.0F, 14.0F)))
            .build();

    /**
     * A04 冰风暴（技能 4）：0~0.35 秒双臂平举向两侧张开（X -55°、Z ±30°），
     * 0.35~0.7 秒继续展开并让披风与第二层披风大幅扬起，
     * 0.7~1.1 秒回到初展姿态，循环感表现风暴持续汇聚。
     */
    public static final AnimationDefinition A04 = AnimationDefinition.Builder.withLength(1.1F)
            .addAnimation("right_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.35F, -55.0F, 0.0F, -30.0F),
                    frame(0.7F, -62.0F, 0.0F, -36.0F),
                    frame(1.1F, -55.0F, 0.0F, -30.0F)))
            .addAnimation("left_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.35F, -55.0F, 0.0F, 30.0F),
                    frame(0.7F, -62.0F, 0.0F, 36.0F),
                    frame(1.1F, -55.0F, 0.0F, 30.0F)))
            .addAnimation("right_arm02", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.35F, -12.0F, 0.0F, 0.0F),
                    frame(1.1F, -12.0F, 0.0F, 0.0F)))
            .addAnimation("left_arm02", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.35F, -12.0F, 0.0F, 0.0F),
                    frame(1.1F, -12.0F, 0.0F, 0.0F)))
            .addAnimation("body", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.35F, -7.0F, 0.0F, 0.0F),
                    frame(1.1F, -6.0F, 0.0F, 0.0F)))
            .addAnimation("capes", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.35F, 22.0F, 0.0F, 0.0F),
                    frame(0.7F, 30.0F, 0.0F, 0.0F),
                    frame(1.1F, 22.0F, 0.0F, 0.0F)))
            .addAnimation("cape02", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.35F, 16.0F, 0.0F, 0.0F),
                    frame(0.7F, 22.0F, 0.0F, 0.0F),
                    frame(1.1F, 16.0F, 0.0F, 0.0F)))
            .build();

    /**
     * A05 冰雨（技能 5）：0~0.35 秒双臂高举过头（右臂 -135°、左臂 -120°），
     * 0.35~0.8 秒到达最高点（-142° / -126°），0.8~1.2 秒略微回落；
     * 头部上仰、躯干后倾，用于召唤目标上空的冰雹云。
     */
    public static final AnimationDefinition A05 = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("right_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.35F, -135.0F, 0.0F, -8.0F),
                    frame(0.8F, -142.0F, 0.0F, -6.0F),
                    frame(1.2F, -135.0F, 0.0F, -8.0F)))
            .addAnimation("left_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.35F, -120.0F, 0.0F, 10.0F),
                    frame(0.8F, -126.0F, 0.0F, 8.0F),
                    frame(1.2F, -120.0F, 0.0F, 10.0F)))
            .addAnimation("right_arm02", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.35F, -16.0F, 0.0F, 0.0F),
                    frame(1.2F, -12.0F, 0.0F, 0.0F)))
            .addAnimation("left_arm02", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.35F, -14.0F, 0.0F, 0.0F),
                    frame(1.2F, -14.0F, 0.0F, 0.0F)))
            .addAnimation("head", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.35F, -12.0F, 0.0F, 0.0F),
                    frame(1.2F, -10.0F, 0.0F, 0.0F)))
            .addAnimation("body", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.35F, -6.0F, 0.0F, 0.0F),
                    frame(1.2F, -4.0F, 0.0F, 0.0F)))
            .build();

    /**
     * A06 冰光束（技能 6）：0~0.25 秒右臂抬至 -92° 让法杖平指目标，
     * 0.25~0.6 秒后坐至 -88°（蓄能反冲），0.6~1.0 秒回到 -92°；
     * 左臂抬起护在身前，躯干与头部略向前压，对应持续喷射的冰光束。
     */
    public static final AnimationDefinition A06 = AnimationDefinition.Builder.withLength(1.0F)
            .addAnimation("right_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, -92.0F, 0.0F, -2.0F),
                    frame(0.6F, -88.0F, 0.0F, -2.0F),
                    frame(1.0F, -92.0F, 0.0F, -2.0F)))
            .addAnimation("right_arm02", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, -4.0F, 0.0F, 0.0F),
                    frame(1.0F, -2.0F, 0.0F, 0.0F)))
            .addAnimation("left_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, 18.0F, 0.0F, 10.0F),
                    frame(1.0F, 14.0F, 0.0F, 8.0F)))
            .addAnimation("body", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, 4.0F, 0.0F, 0.0F),
                    frame(1.0F, 3.0F, 0.0F, 0.0F)))
            .addAnimation("head", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.25F, 4.0F, 0.0F, 0.0F),
                    frame(1.0F, 3.0F, 0.0F, 0.0F)))
            .build();

    /**
     * A07 冰锥 / 处决（技能 7）：0~0.3 秒将法杖高举过头（右臂 -120°），
     * 0.3~0.55 秒快速下劈（右臂 -40°、前臂由 -20° 反转至 +10°），
     * 0.55~1.0 秒维持下劈姿态；躯干与头部先仰后俯，用来表现冰锥砸落。
     */
    public static final AnimationDefinition A07 = AnimationDefinition.Builder.withLength(1.0F)
            .addAnimation("right_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, -120.0F, 0.0F, -6.0F),
                    frame(0.55F, -40.0F, 0.0F, -2.0F),
                    frame(1.0F, -36.0F, 0.0F, -2.0F)))
            .addAnimation("right_arm02", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, -20.0F, 0.0F, 0.0F),
                    frame(0.55F, 10.0F, 0.0F, 0.0F),
                    frame(1.0F, 8.0F, 0.0F, 0.0F)))
            .addAnimation("left_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, -30.0F, 0.0F, 14.0F),
                    frame(0.55F, 10.0F, 0.0F, 8.0F),
                    frame(1.0F, 8.0F, 0.0F, 6.0F)))
            .addAnimation("body", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, -8.0F, 0.0F, 0.0F),
                    frame(0.55F, 8.0F, 0.0F, 0.0F),
                    frame(1.0F, 6.0F, 0.0F, 0.0F)))
            .addAnimation("head", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, -10.0F, 0.0F, 0.0F),
                    frame(0.55F, 6.0F, 0.0F, 0.0F),
                    frame(1.0F, 4.0F, 0.0F, 0.0F)))
            .build();

    /**
     * 通用施法（0.8 秒）：0~0.3 秒右臂抬至 -92°、前臂 -20°，躯干前倾 4.6°；
     * 0.3~0.8 秒小幅回落并保持。只在 {@code SKILL_ID} 不在 1~7 时兜底使用，
     * 正常情况下由 A01~A07 覆盖。
     */
    public static final AnimationDefinition CAST = AnimationDefinition.Builder.withLength(0.8F)
            .addAnimation("right_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, -92.0F, 0.0F, -8.6F),
                    frame(0.8F, -83.0F, 0.0F, -6.9F)))
            .addAnimation("right_arm02", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, -20.0F, 0.0F, 0.0F),
                    frame(0.8F, -17.0F, 0.0F, 0.0F)))
            .addAnimation("left_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, 14.3F, 0.0F, 5.7F),
                    frame(0.8F, 8.6F, 0.0F, 2.9F)))
            .addAnimation("body", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.3F, -4.6F, 0.0F, 0.0F),
                    frame(0.8F, -2.9F, 0.0F, 0.0F)))
            .build();

    /**
     * 仪式吟唱 / 终域引导（3 秒循环）：双臂保持高举（-89°~-93°），
     * 1.5 秒处到达张开的最高点，披风扬起至 26°；首尾数值相同以便循环。
     * 半血仪式与最终绝对零度领域都复用这套姿态。
     */
    public static final AnimationDefinition RITUAL = AnimationDefinition.Builder.withLength(3.0F)
            .looping()
            .addAnimation("right_arm", rotation(
                    frame(0.0F, -89.0F, 0.0F, -11.5F),
                    frame(1.5F, -93.0F, 0.0F, -14.3F),
                    frame(3.0F, -89.0F, 0.0F, -11.5F)))
            .addAnimation("left_arm", rotation(
                    frame(0.0F, -89.0F, 0.0F, 11.5F),
                    frame(1.5F, -93.0F, 0.0F, 14.3F),
                    frame(3.0F, -89.0F, 0.0F, 11.5F)))
            .addAnimation("right_arm02", rotation(
                    frame(0.0F, -17.2F, 0.0F, 0.0F),
                    frame(1.5F, -21.8F, 0.0F, 0.0F),
                    frame(3.0F, -17.2F, 0.0F, 0.0F)))
            .addAnimation("left_arm02", rotation(
                    frame(0.0F, -17.2F, 0.0F, 0.0F),
                    frame(1.5F, -21.8F, 0.0F, 0.0F),
                    frame(3.0F, -17.2F, 0.0F, 0.0F)))
            .addAnimation("body", rotation(
                    frame(0.0F, -5.7F, 0.0F, 0.0F),
                    frame(1.5F, -8.0F, 0.0F, 0.0F),
                    frame(3.0F, -5.7F, 0.0F, 0.0F)))
            .addAnimation("head", rotation(
                    frame(0.0F, -8.6F, 0.0F, 0.0F),
                    frame(1.5F, -11.5F, 0.0F, 0.0F),
                    frame(3.0F, -8.6F, 0.0F, 0.0F)))
            .addAnimation("capes", rotation(
                    frame(0.0F, 20.0F, 0.0F, 0.0F),
                    frame(1.5F, 26.0F, 0.0F, 0.0F),
                    frame(3.0F, 20.0F, 0.0F, 0.0F)))
            .build();

    /**
     * 受创硬直（1 秒）：0 秒即为最大后仰（躯干 +20°、头部 -17.2°、双臂外张 ±34.4°），
     * 0.5 秒恢复到约三成幅度，1.0 秒完全回正。
     * 用于仪式被打断后的 60 tick 硬直，动画从最大幅度开始播放。
     */
    public static final AnimationDefinition STAGGER = AnimationDefinition.Builder.withLength(1.0F)
            .addAnimation("body", rotation(
                    frame(0.0F, 20.0F, 0.0F, 0.0F),
                    frame(0.5F, 5.7F, 0.0F, 0.0F),
                    frame(1.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("head", rotation(
                    frame(0.0F, -17.2F, 0.0F, 0.0F),
                    frame(0.5F, -5.7F, 0.0F, 0.0F),
                    frame(1.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("right_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, -34.4F),
                    frame(1.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("left_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 34.4F),
                    frame(1.0F, 0.0F, 0.0F, 0.0F)))
            .build();

    /**
     * 死亡（1.6 秒）：0~0.6 秒躯干前扑至 74.5°，0.6~1.6 秒继续倒至 88.8°；
     * 头部反向抬起、双腿后蹬、双臂外张，最后 {@code all} 整体下沉 6 像素，
     * 表现向前扑倒并陷入地面。
     */
    public static final AnimationDefinition DIE = AnimationDefinition.Builder.withLength(1.6F)
            .addAnimation("body", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.6F, 74.5F, 0.0F, 0.0F),
                    frame(1.6F, 88.8F, 0.0F, 0.0F)))
            .addAnimation("head", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(0.6F, -20.0F, 0.0F, 0.0F),
                    frame(1.6F, -14.3F, 0.0F, 0.0F)))
            .addAnimation("right_leg", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(1.6F, -25.8F, 0.0F, 0.0F)))
            .addAnimation("left_leg", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(1.6F, -17.2F, 0.0F, 0.0F)))
            .addAnimation("right_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(1.6F, 0.0F, 0.0F, -28.6F)))
            .addAnimation("left_arm", rotation(
                    frame(0.0F, 0.0F, 0.0F, 0.0F),
                    frame(1.6F, 0.0F, 0.0F, 28.6F)))
            .addAnimation("all", position(
                    posFrame(0.0F, 0.0F, 0.0F, 0.0F),
                    posFrame(1.6F, 0.0F, 6.0F, 0.0F)))
            .build();

    private IceHermitAnimations() {
    }

    /** 构造旋转关键帧：{@code time} 为秒，{@code xDeg/yDeg/zDeg} 为绕三轴的角度，线性插值。 */
    private static Keyframe frame(float time, float xDeg, float yDeg, float zDeg) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(xDeg, yDeg, zDeg),
                AnimationChannel.Interpolations.LINEAR);
    }

    /** 把一组旋转关键帧包装成 ROTATION 通道，供 {@code addAnimation} 使用。 */
    private static AnimationChannel rotation(Keyframe... frames) {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION, frames);
    }

    /** 构造位移关键帧：{@code time} 为秒，{@code x/y/z} 为模型像素偏移，线性插值。 */
    private static Keyframe posFrame(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z),
                AnimationChannel.Interpolations.LINEAR);
    }

    /** 把一组位移关键帧包装成 POSITION 通道，供 {@code addAnimation} 使用。 */
    private static AnimationChannel position(Keyframe... frames) {
        return new AnimationChannel(AnimationChannel.Targets.POSITION, frames);
    }
}
