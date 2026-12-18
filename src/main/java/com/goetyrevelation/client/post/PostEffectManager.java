package com.goetyrevelation.client.post;

import com.goetyrevelation.GoetyRevelation;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 后处理效果管理器（工单 F1）。
 * <p>
 * 挂载点是 {@link RenderLevelStageEvent} 的 {@code AFTER_LEVEL} 阶段：此时关卡几何
 * 与半透明物体都已绘制完毕，天气、云层尚未开始，适合做全屏后处理。这里不引入
 * EndlessLib，也不替换或重定向 LevelRenderer 的渲染目标，效果链的输入/输出目标
 * 完全由各自的 post json 声明。
 * <p>
 * 总开关为 JVM 参数 {@code -Dgoetyrevelation.posteffects=false}。关闭时事件回调
 * 只做一次布尔判断；即使开启，没有启用中的效果也不会触碰任何 GL 状态。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class PostEffectManager {

    /** 总开关：关闭后不再注册/创建任何后处理链。 */
    private static final boolean ENABLED =
            Boolean.parseBoolean(System.getProperty("goetyrevelation.posteffects", "true"));

    /** 按注册顺序保存的效果表；空表时 {@link #onRenderLevelStage} 直接返回。 */
    private static final Map<ResourceLocation, PostEffect> EFFECTS = new LinkedHashMap<>();

    private PostEffectManager() {
    }

    public static boolean isEnabled() {
        return ENABLED;
    }

    /** 注册（或复用）一个效果；同名重复注册返回已有实例。 */
    public static PostEffect register(ResourceLocation id) {
        return EFFECTS.computeIfAbsent(id, PostEffect::new);
    }

    @Nullable
    public static PostEffect get(ResourceLocation id) {
        return EFFECTS.get(id);
    }

    /** 一次性切换全部效果的开关，供调试命令或配置读取。 */
    public static void setAllEnabled(boolean enabled) {
        for (PostEffect effect : EFFECTS.values()) {
            effect.setEnabled(enabled);
        }
    }

    /**
     * 在关卡渲染结束后依次执行启用的效果。
     * <p>
     * 关闭总开关或没有任何启用效果时立即返回，不读取渲染目标、不创建链，
     * 保证零额外开销。
     */
    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (!ENABLED) {
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            return;
        }
        if (EFFECTS.isEmpty()) {
            return;
        }
        boolean anyActive = false;
        for (PostEffect effect : EFFECTS.values()) {
            if (effect.isActive()) {
                anyActive = true;
                break;
            }
        }
        if (!anyActive) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget mainTarget = minecraft.getMainRenderTarget();
        if (mainTarget.width <= 0 || mainTarget.height <= 0) {
            return;
        }
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (PostEffect effect : EFFECTS.values()) {
            if (!effect.isActive()) {
                continue;
            }
            PostChain chain = effect.getOrCreate(mainTarget.width, mainTarget.height);
            if (chain != null) {
                effect.beforeProcess();
                chain.process(partialTick);
                // PostPass 结束时解绑了输出缓冲；不重新绑定主目标会让之后的第一人称手/手持物
                // 画进默认 framebuffer，再被主目标整屏 blit 覆盖。
                mainTarget.bindWrite(false);
                RenderSystem.viewport(0, 0, mainTarget.width, mainTarget.height);
            }
        }
    }
}
