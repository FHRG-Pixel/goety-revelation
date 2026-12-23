package com.goetyrevelation.client.render.ui;

import com.goetyrevelation.client.shader.NetherStarShaders;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.function.Supplier;

/**
 * 宇宙血条绘制（移植自原作 {@code NetherStarBar}）。
 * <p>
 * 1.21.1 的 GUI 走批量缓冲：这里把 cosmic 四边形写入 GUI 的 BufferSource，
 * 用自定义 RenderType 保证它在基础血条贴图之后刷出，从而显示在血条填充层之上。
 * 星辰采样器不可用时自动改用 {@code cosmic_procedural} 的程序化星点。
 */
public final class NetherStarBar {

    public static final ResourceLocation BAR_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety_revelation", "textures/ui/boss_bar/apollyon/boss_bar_simple.png");

    @Nullable
    private static RenderType cosmicType;
    @Nullable
    private static RenderType proceduralType;

    private NetherStarBar() {
    }

    @Nullable
    private static RenderType typeFor(boolean withSprites) {
        if (withSprites) {
            if (cosmicType == null && NetherStarShaders.cosmicShader != null) {
                cosmicType = create("goety_revelation_cosmic_bar", () -> NetherStarShaders.cosmicShader);
            }
            return cosmicType;
        }
        if (proceduralType == null && NetherStarShaders.proceduralShader != null) {
            proceduralType = create("goety_revelation_cosmic_bar_procedural",
                    () -> NetherStarShaders.proceduralShader);
        }
        return proceduralType;
    }

    private static RenderType create(String name, Supplier<ShaderInstance> shader) {
        return RenderType.create(
                name,
                DefaultVertexFormat.BLOCK,
                VertexFormat.Mode.QUADS,
                1536,
                false,
                false,
                RenderType.CompositeState.builder()
                        .setShaderState(new RenderStateShard.ShaderStateShard(shader))
                        .setTextureState(new RenderStateShard.TextureStateShard(BAR_TEXTURE, false, false))
                        .setTransparencyState(RenderStateShard.ADDITIVE_TRANSPARENCY)
                        .setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.NO_LIGHTMAP)
                        .setOverlayState(RenderStateShard.NO_OVERLAY)
                        .createCompositeState(false));
    }

    /**
     * 绘制宇宙血条填充层（调用时机：BossBarEvent.drawBar 内，使用同一 GUI 批次）。
     */
    public static void drawCosmicBar(PoseStack pose, MultiBufferSource.BufferSource buffers,
                                     int x, int y, int width, int height, int hurt) {
        if (width <= 0 || height <= 0) {
            return;
        }
        boolean withSprites = NetherStarShaders.cosmicSpritesUsable();
        NetherStarShaders.Uniforms uniforms = NetherStarShaders.uniformsFor(withSprites);
        ShaderInstance shader = withSprites ? NetherStarShaders.cosmicShader : NetherStarShaders.proceduralShader;
        RenderType type = typeFor(withSprites);
        if (shader == null || uniforms == null || type == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        float yaw = 0.0F;
        float pitch = 0.0F;
        if (minecraft.player != null) {
            yaw = (float) (minecraft.player.getYRot() * 1.0E-5);
            pitch = (float) (minecraft.player.getXRot() * 1.0E-5);
        }
        // 与原作 enableCosmicShader 对齐：time 直接用毫秒，opacity 为 10.0。
        setUniform(uniforms.time, (float) Util.getMillis());
        setUniform(uniforms.yaw, yaw);
        setUniform(uniforms.pitch, pitch);
        setUniform(uniforms.externalScale, 100.0F);
        setUniform(uniforms.opacity, 10.0F);
        if (uniforms.hurt != null) {
            uniforms.hurt.set(hurt);
        }
        if (withSprites) {
            NetherStarShaders.bindCosmicSamplers();
        }
        shader.apply();

        Matrix4f matrix = pose.last().pose();
        float u0 = 0.0F;
        float u1 = (float) width / 256.0F;
        float v0 = 32.0F / 256.0F;
        float v1 = 40.0F / 256.0F;
        VertexConsumer consumer = buffers.getBuffer(type);
        consumer.addVertex(matrix, x, y + height, 0.0F)
                .setColor(1.0F, 1.0F, 1.0F, 2.0F).setUv(u0, v1).setLight(0xF000F0).setNormal(0.0F, 0.0F, 0.0F);
        consumer.addVertex(matrix, x, y, 0.0F)
                .setColor(1.0F, 1.0F, 1.0F, 2.0F).setUv(u0, v0).setLight(0xF000F0).setNormal(0.0F, 0.0F, 0.0F);
        consumer.addVertex(matrix, x + width, y, 0.0F)
                .setColor(1.0F, 1.0F, 1.0F, 2.0F).setUv(u1, v0).setLight(0xF000F0).setNormal(0.0F, 0.0F, 0.0F);
        consumer.addVertex(matrix, x + width, y + height, 0.0F)
                .setColor(1.0F, 1.0F, 1.0F, 2.0F).setUv(u1, v1).setLight(0xF000F0).setNormal(0.0F, 0.0F, 0.0F);
    }

    private static void setUniform(@Nullable Uniform uniform, float value) {
        if (uniform != null) {
            uniform.set(value);
        }
    }
}
