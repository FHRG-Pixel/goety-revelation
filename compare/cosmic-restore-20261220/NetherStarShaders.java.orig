package com.goetyrevelation.client.shader;

import com.goetyrevelation.GoetyRevelation;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

import java.io.IOException;

/**
 * 阿波利昂宇宙血条的核心着色器（cosmic.json / cosmic.vsh / cosmic.fsh）。
 * <p>
 * 1.21.1 版直接使用原版 {@link ShaderInstance} + {@link Uniform}，
 * 替代原作自定义的 NetherStarShaderInstance / ATAUniform 子系统。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class NetherStarShaders {

    /** 星辰贴图的 UV 区域（原作的贴图星点方案已改为程序化星点，保留数组供后续扩展）。 */
    public static ShaderInstance cosmicShader;
    public static Uniform cosmicTime;
    public static Uniform cosmicYaw;
    public static Uniform cosmicPitch;
    public static Uniform cosmicExternalScale;
    public static Uniform cosmicOpacity;
    public static Uniform cosmicHurt;

    private NetherStarShaders() {
    }

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "cosmic"),
                    DefaultVertexFormat.BLOCK), shader -> {
                cosmicShader = shader;
                cosmicTime = shader.getUniform("time");
                cosmicYaw = shader.getUniform("yaw");
                cosmicPitch = shader.getUniform("pitch");
                cosmicExternalScale = shader.getUniform("externalScale");
                cosmicOpacity = shader.getUniform("opacity");
                cosmicHurt = shader.getUniform("hurt");
            });
        } catch (IOException e) {
            // 着色器缺失不应中断客户端启动；保留 null，由血条渲染回退到普通样式。
            GoetyRevelation.LOGGER.error("Failed to initialize cosmic shader; cosmic boss bar will fall back", e);
            cosmicShader = null;
        }
    }
}
