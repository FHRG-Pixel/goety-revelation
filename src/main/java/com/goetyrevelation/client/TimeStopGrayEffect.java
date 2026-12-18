package com.goetyrevelation.client;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.client.post.PostEffect;
import com.goetyrevelation.client.post.PostEffectManager;
import com.goetyrevelation.time.TimeStopState;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 时间停止的全屏灰化后处理（工单 P2）。
 * <p>
 * 效果链 {@code shaders/post/gray.json} 共 4 个 pass：先由可复用程序
 * {@code goety_revelation:aberration} 做径向采样模糊，再经原版
 * {@code color_convolve} 降低饱和度。Blur / FallOff / Saturation 三个 uniform
 * 由本类按时间停止已持续秒数逐帧写入，{@link net.minecraft.client.renderer.PostChain#setUniform}
 * 会把它们分发给链上所有声明了同名 uniform 的 pass。
 * <p>
 * 后处理总开关关闭或链创建失败时不启用效果，GUI 层会回退到原来的灰色蒙版。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class TimeStopGrayEffect {

    /** gray 后处理链的路径（相对 assets/goety_revelation）。 */
    private static final ResourceLocation GRAY = ResourceLocation.fromNamespaceAndPath(
            GoetyRevelation.DATA_NAMESPACE, "shaders/post/gray.json");

    private static PostEffect effect;
    /** 是否已在非激活状态下预先创建效果链，避免首次触发时现场编译。 */
    private static boolean prewarmed;
    /** 本次时间停止是否已经启动计时。 */
    private static boolean running;
    /** 本次时间停止经过的毫秒数；0 表示尚未开始计时。 */
    private static long startedAt;

    private TimeStopGrayEffect() {
    }

    /** GUI 层回退判断：真实后处理是否在起作用。 */
    public static boolean isEffectActive() {
        return running && effect != null && effect.isActive();
    }

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post event) {
        if (!PostEffectManager.isEnabled()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        boolean active = TimeStopState.active && player != null
                && TimeStopState.dimension != null
                && TimeStopState.dimension.equals(player.level().dimension().location());
        if (effect == null) {
            effect = PostEffectManager.register(GRAY);
        }
        if (!active) {
            // 非激活时提前编译效果链，确保时间停止触发的第一帧即可出效果
            if (!prewarmed && player != null) {
                var mainTarget = minecraft.getMainRenderTarget();
                if (mainTarget != null && mainTarget.width > 0 && mainTarget.height > 0) {
                    effect.prewarm(mainTarget.width, mainTarget.height);
                    prewarmed = effect.isReady();
                }
            }
            effect.setEnabled(false);
            running = false;
            startedAt = 0L;
            return;
        }
        if (!running) {
            effect.setEnabled(true);
            startedAt = Util.getMillis();
            running = true;
        }
        float elapsed = (Util.getMillis() - startedAt) / 1000.0F;

        // 模糊在 0.8 秒内缓出到 0.4；FallOff 与 Saturation 随时间继续推进，
        // 最终留下接近单色的灰化画面（与原作 TimeStoppingGrayPostEffect 一致）。
        float easeOut = Mth.clamp(elapsed / 0.8F, 0.0F, 1.0F);
        float blur = 0.4F * (1.0F - (1.0F - easeOut) * (1.0F - easeOut) * (1.0F - easeOut));
        effect.setUniform("Blur", blur);
        effect.setUniform("FallOff", Math.max(3.0F, 12.0F - elapsed * 5.0F));
        effect.setUniform("Saturation", Math.max(0.1F, 1.0F - elapsed * 0.5F));
    }
}
