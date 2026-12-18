package com.goetyrevelation.client;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.client.post.PostEffect;
import com.goetyrevelation.client.post.PostEffectManager;
import com.goetyrevelation.util.ATAHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * 传送镜头畸变（工单 G3，原作 {@code BarrelDistortionCoordinatesPostEffect} +
 * {@code TeleportCameraTask}）。
 * <p>
 * 原作在终末之环 + 符文反应堆的传送实体交互里创建 {@code TeleportCameraTask}，10 tick 内
 * 用 {@code sin(t/10·π)·0.3} 把画面压成桶形；本工程尚未移植该交互，因此改由客户端检测
 * “玩家一 tick 内位移超过 4 格”作为传送触发，并要求佩戴终末之环，与原作的前置条件一致。
 * <p>
 * 所有触发路径（登入 / 断线 / 切维度 / 死亡重生）都会调用 {@link #reset()}，避免静态
 * tickCount 残留导致重连后画面一直畸变。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class BarrelDistortionEffect {

    private static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE,
                    "shaders/post/barrel_distortion_coordinates.json");
    /** 与原作一致：10 tick 走完一次。 */
    private static final int DURATION = 10;
    /** 单 tick 位移超过 4 格视为传送。 */
    private static final double TELEPORT_DISTANCE_SQR = 16.0D;

    @Nullable
    private static PostEffect effect;
    private static int tickCount;
    private static float offsetX;
    private static float offsetY;
    @Nullable
    private static Vec3 lastPosition;
    @Nullable
    private static ResourceKey<Level> lastDimension;

    private BarrelDistortionEffect() {
    }

    /** 开始一次传送畸变；重复调用会重置进度。 */
    public static void begin() {
        if (!PostEffectManager.isEnabled()) {
            return;
        }
        if (effect == null) {
            effect = PostEffectManager.register(ID);
        }
        offsetX = ((float) Math.random() - 0.5F) * 0.2F;
        offsetY = ((float) Math.random() - 0.5F) * 0.2F;
        tickCount = 0;
        effect.setEnabled(true);
        effect.setFrameUpdate(BarrelDistortionEffect::updateUniforms);
        GoetyRevelation.LOGGER.info("Barrel distortion begin (offset={}, {})", offsetX, offsetY);
    }

    /** 显式清理：关闭链、清空进度与随机偏移。 */
    public static void reset() {
        boolean wasRunning = tickCount > 0;
        int previousTick = tickCount;
        tickCount = 0;
        offsetX = 0.0F;
        offsetY = 0.0F;
        if (effect != null) {
            effect.setEnabled(false);
            effect.setFrameUpdate(null);
        }
        if (wasRunning) {
            GoetyRevelation.LOGGER.info("Barrel distortion reset (was at tick {})", previousTick);
        }
    }

    private static void updateUniforms() {
        if (effect == null || tickCount <= 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        float partialTick = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        float distortion = (float) Math.sin((tickCount + partialTick) / 10.0F * (float) Math.PI) * 0.3F;
        effect.setUniform("Distortion", distortion);
        effect.setVectorUniform("CenterOffset", offsetX, offsetY);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            reset();
            lastPosition = null;
            lastDimension = null;
            return;
        }
        if (!player.isAlive()) {
            // 死亡瞬间（重生前的死亡界面）也要清掉，避免死亡画面残留畸变。
            reset();
            lastPosition = null;
            lastDimension = player.level().dimension();
            return;
        }
        ResourceKey<Level> dimension = player.level().dimension();
        if (lastDimension != null && !lastDimension.equals(dimension)) {
            // 传送 → 切维度：先清掉旧维度的畸变，本 tick 不再启动。
            reset();
            lastPosition = player.position();
            lastDimension = dimension;
            return;
        }
        Vec3 position = player.position();
        if (lastPosition != null && tickCount <= 0 && player.isAlive()
                && position.distanceToSqr(lastPosition) > TELEPORT_DISTANCE_SQR
                && ATAHelper.hasOdamane(player)) {
            begin();
        }
        lastPosition = position;
        lastDimension = dimension;

        if (tickCount <= 0 && effect != null && effect.isEnabled()) {
            // begin() 之后第一次 tick 从 1 开始计数。
            tickCount = 1;
        } else if (tickCount > 0) {
            ++tickCount;
        }
        if (tickCount >= DURATION) {
            reset();
        }
    }

    @SubscribeEvent
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        reset();
        lastPosition = null;
        lastDimension = null;
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        reset();
        lastPosition = null;
        lastDimension = null;
    }

    @SubscribeEvent
    public static void onClone(ClientPlayerNetworkEvent.Clone event) {
        // 死亡重生 / 切维度重建玩家实体。
        reset();
        lastPosition = null;
        lastDimension = null;
    }
}
