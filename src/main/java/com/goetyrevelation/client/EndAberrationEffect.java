package com.goetyrevelation.client;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.client.post.PostEffect;
import com.goetyrevelation.client.post.PostEffectManager;
import com.goetyrevelation.network.EndRitualStatePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * 终末仪式的画面色散（工单 G1，对应原作 {@code AberrationDistortionPostEffect}）。
 * <p>
 * 门控条件与原作一致：终末维度、仪式进行中（{@link EndRitualState}）、玩家距祭坛
 * 不超过 400 格；任一条件不满足就关闭效果并清掉客户端仪式状态。
 * <p>
 * 原作 post/aberration.json 引用的其实是另一个 program（{@code aberration_distortion}，
 * 按 Multiplier 做 RGB 横向偏移）；本工程按工单要求复用已落地的 {@code program/aberration}
 * （50 次径向采样的分通道色散），把原作随距离衰减的 Multiplier 曲线映射到 Blur / FallOff。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class EndAberrationEffect {

    private static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "shaders/post/aberration.json");
    /** 原作 400 格（平方后比较）。 */
    private static final double MAX_DISTANCE_SQR = 400.0D * 400.0D;

    @Nullable
    private static PostEffect effect;
    private static boolean wasActive;

    private EndAberrationEffect() {
    }

    /**
     * 门控判断；对所有可能为空的状态（玩家、祭坛坐标、链）都做了兜底。
     */
    public static boolean canUse() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || !player.isAlive()) {
            return false;
        }
        if (!player.level().dimension().equals(Level.END)) {
            return false;
        }
        BlockPos pos = EndRitualState.pos();
        if (!EndRitualState.isRunning() || pos == null) {
            return false;
        }
        if (player.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) > MAX_DISTANCE_SQR) {
            EndRitualState.clear();
            return false;
        }
        return true;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        boolean active = canUse();
        if (active) {
            if (effect == null) {
                effect = PostEffectManager.register(ID);
            }
            effect.setEnabled(true);
            effect.setFrameUpdate(EndAberrationEffect::updateUniforms);
        } else if (wasActive && effect != null) {
            effect.setEnabled(false);
            effect.setFrameUpdate(null);
        }
        wasActive = active;
    }

    private static void updateUniforms() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        BlockPos pos = EndRitualState.pos();
        if (effect == null || player == null || pos == null) {
            return;
        }
        float distance = Mth.sqrt((float) player.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)));
        // 原作：(20 - d) * 0.1，再夹到 [0, 2] 后缩放；这里映射到径向采样强度。
        float ramp = Mth.clamp((20.0F - distance) * 0.1F, 0.0F, 2.0F) * 0.5F;
        float blur = ramp * 0.35F + (float) Math.random() * 0.004F;
        effect.setUniform("Blur", blur);
        effect.setUniform("FallOff", 8.0F);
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
        wasActive = false;
        EndRitualState.clear();
        if (effect != null) {
            effect.setEnabled(false);
            effect.setFrameUpdate(null);
        }
    }

    /** 供 G2 判断“仪式画面”是否在播放。 */
    public static boolean isActive() {
        return wasActive;
    }
}
