package com.goetyrevelation.client;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.client.post.PostEffect;
import com.goetyrevelation.client.post.PostEffectManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * 终末仪式的 movie 后处理（工单 G2，对应原作 {@code TheEndEffect}）。
 * <p>
 * 与原作一致：门控沿用 G1 的仪式状态（{@link EndAberrationEffect#isActive()}），
 * 仪式活跃时 tickCount 在 25 tick 内升到满、结束后再降回 0；画面上下各压出
 * 15%·Percent 的黑边，并在祭坛位置渲染一个随 Percent/时间生长的冰霜球（屏幕空间
 * 球体求交 + lichen/fade 两张程序化噪声图做冻结与融化）。
 * <p>
 * 两张贴图由 {@code tools/gen_movie_textures.ps1} 确定性生成，原作包内并不存在，
 * 这里只保证“可复现”，不冒充原作资源。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class EndMovieEffect {

    private static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "shaders/post/movie.json");
    private static final ResourceLocation LICHEN =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "textures/ui/lichen.png");
    private static final ResourceLocation FADE =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "textures/ui/fade.png");
    /** 原作 tickCount 上限。 */
    private static final int MAX_TICKS = 25;

    @Nullable
    private static PostEffect effect;
    private static int tickCount;
    private static int tickCountO;
    /** 上一 tick 仪式画面是否活跃，用于检测上升沿并重置时间轴。 */
    private static boolean ritualActive;
    /** 原作的时间累积：按帧 partialTick 累加，跨秒时补 1 秒。 */
    private static float lastStamp;
    private static float time;

    /**
     * 每帧捕获的相机矩阵；在 AFTER_LEVEL 时点由本类最高优先级写入。
     * <p>
     * 注意：{@link RenderLevelStageEvent#getModelViewMatrix()} 在这里是
     * {@code new Matrix4f().rotation(camera.rotation().conjugate())}，只有旋转、不含
     * {@code -cameraPos} 平移。因此球心必须先减去 {@link #CAMERA_POS} 才能得到 shader
     * 期望的相机空间坐标。
     */
    private static final Matrix4f MODEL_VIEW = new Matrix4f();
    private static final Matrix4f PROJECTION = new Matrix4f();
    /** 每帧捕获的相机世界坐标，用于把世界坐标换算到相机空间。 */
    private static Vec3 CAMERA_POS = Vec3.ZERO;

    private EndMovieEffect() {
    }

    /** 必须早于 {@link PostEffectManager} 的 AFTER_LEVEL 回调执行。 */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void captureMatrices(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            return;
        }
        MODEL_VIEW.set(event.getModelViewMatrix());
        PROJECTION.set(event.getProjectionMatrix());
        CAMERA_POS = event.getCamera().getPosition();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            stop();
            return;
        }
        tickCountO = tickCount;
        boolean active = EndAberrationEffect.isActive();
        if (active && !ritualActive) {
            resetTimeline();
        }
        ritualActive = active;
        if (active) {
            if (tickCount < MAX_TICKS) {
                ++tickCount;
            }
        } else if (tickCount > 0) {
            --tickCount;
        }

        if (tickCount > 0 || tickCountO > 0) {
            if (effect == null) {
                effect = PostEffectManager.register(ID);
            }
            effect.setEnabled(true);
            effect.setFrameUpdate(EndMovieEffect::updateUniforms);
        } else if (effect != null && effect.isEnabled()) {
            effect.setEnabled(false);
            effect.setFrameUpdate(null);
        }
    }

    private static void updateUniforms() {
        if (effect == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        float partialTick = minecraft.getTimer().getGameTimeDeltaPartialTick(false);

        if (partialTick < lastStamp) {
            time += 1.0F - lastStamp;
            time += partialTick;
        } else {
            time += partialTick - lastStamp;
        }
        lastStamp = partialTick;

        float percent = Mth.lerp(partialTick, tickCountO, tickCount) / MAX_TICKS;
        float easedPercent = 1.0F - (1.0F - percent) * (1.0F - percent) * (1.0F - percent);
        float seriousTotalTime = time * 0.05F;

        effect.setUniform("Percent", easedPercent);
        effect.setUniform("SeriousTotalTime", seriousTotalTime);
        effect.setSampler(0, "LichenSampler", LICHEN);
        effect.setSampler(0, "FadeSampler", FADE);

        BlockPos pos = EndRitualState.pos();
        if (pos == null) {
            // 仪式状态已清空：把球半径归零，避免链上残留上一帧的球体。
            effect.setVectorUniform("SphereMetrics", 0.0F, 0.0F, 0.0F);
            return;
        }

        Vec3 center = Vec3.atCenterOf(pos).add(0.0D, 0.25D, 0.0D);
        // MODEL_VIEW 只有旋转，必须先把球心平移到相机原点再旋转，才是 shader 需要的相机空间坐标。
        Vector4f sphereCenter = MODEL_VIEW.transform(new Vector4f(
                (float) (center.x - CAMERA_POS.x),
                (float) (center.y - CAMERA_POS.y),
                (float) (center.z - CAMERA_POS.z),
                0.0F));
        float centerDistanceSqr = sphereCenter.x * sphereCenter.x
                + sphereCenter.y * sphereCenter.y
                + sphereCenter.z * sphereCenter.z;
        float centerDistance = Mth.sqrt(centerDistanceSqr);
        float sphereRadius = 4.0F * easedPercent * Math.min(seriousTotalTime / 2.0F, 1.0F);
        float meltStrength = 1.0F;
        if (centerDistance < sphereRadius) {
            if (sphereRadius > 2.0F) {
                float meltProgress = Mth.clamp(
                        (centerDistance - 2.0F) / (sphereRadius - 2.0F), 0.0F, 1.0F);
                meltStrength = meltProgress * meltProgress * (3.0F - 2.0F * meltProgress);
            } else {
                meltStrength = 0.0F;
            }
        }

        effect.setVectorUniform("SphereCenterView", sphereCenter.x, sphereCenter.y, sphereCenter.z);
        effect.setVectorUniform("RayScale", PROJECTION.m00(), PROJECTION.m11());
        effect.setVectorUniform("SphereMetrics", centerDistanceSqr, sphereRadius, meltStrength);
    }

    private static void resetTimeline() {
        lastStamp = 0.0F;
        time = 0.0F;
    }

    @SubscribeEvent
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        stop();
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        stop();
    }

    @SubscribeEvent
    public static void onClone(ClientPlayerNetworkEvent.Clone event) {
        stop();
    }

    private static void stop() {
        tickCount = 0;
        tickCountO = 0;
        ritualActive = false;
        resetTimeline();
        if (effect != null) {
            effect.setEnabled(false);
            effect.setFrameUpdate(null);
        }
    }
}
