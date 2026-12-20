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
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * 宇宙血条绘制（移植自原作 {@code NetherStarBar}）。
 * <p>
 * 1.21.1 的 GUI 走批量缓冲：这里把 cosmic 四边形写入 GUI 的 BufferSource，
 * 用自定义 RenderType 保证它在基础血条贴图之后刷出，从而显示在血条填充层之上。
 */
public final class NetherStarBar {

    public static final ResourceLocation BAR_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety_revelation", "textures/ui/boss_bar/apollyon/boss_bar_simple.png");

    private static RenderType cosmicType;

    private NetherStarBar() {
    }

    @Nullable
    public static RenderType cosmicType() {
        ShaderInstance shader = NetherStarShaders.cosmicShader;
        if (shader == null) {
            return null;
        }
        if (cosmicType == null) {
            cosmicType = RenderType.create(
                    "goety_revelation_cosmic_bar",
                    DefaultVertexFormat.BLOCK,
                    VertexFormat.Mode.QUADS,
                    1536,
                    false,
                    false,
                    RenderType.CompositeState.builder()
                            .setShaderState(new RenderStateShard.ShaderStateShard(() -> NetherStarShaders.cosmicShader))
                            .setTextureState(new RenderStateShard.TextureStateShard(BAR_TEXTURE, false, false))
                            .setTransparencyState(RenderStateShard.ADDITIVE_TRANSPARENCY)
                            .setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
                            .setCullState(RenderStateShard.NO_CULL)
                            .setLightmapState(RenderStateShard.NO_LIGHTMAP)
                            .setOverlayState(RenderStateShard.NO_OVERLAY)
                            .createCompositeState(false));
        }
        return cosmicType;
    }

    /**
     * 绘制宇宙血条填充层（调用时机：BossBarEvent.drawBar 内，使用同一 GUI 批次）。
     */
    public static void drawCosmicBar(PoseStack pose, MultiBufferSource.BufferSource buffers,
                                     int x, int y, int width, int height, int hurt) {
        RenderType type = cosmicType();
        ShaderInstance shader = NetherStarShaders.cosmicShader;
        if (type == null || shader == null || width <= 0 || height <= 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        float yaw = 0.0F;
        float pitch = 0.0F;
        if (minecraft.player != null) {
            yaw = (float) (minecraft.player.getYRot() * 1.0E-5);
            pitch = (float) (minecraft.player.getXRot() * 1.0E-5);
        }
        setUniform(NetherStarShaders.cosmicTime, (float) Util.getMillis() / 20.0F);
        setUniform(NetherStarShaders.cosmicYaw, yaw);
        setUniform(NetherStarShaders.cosmicPitch, pitch);
        setUniform(NetherStarShaders.cosmicExternalScale, 100.0F);
        setUniform(NetherStarShaders.cosmicOpacity, 6.0F);
        if (NetherStarShaders.cosmicHurt != null) {
            NetherStarShaders.cosmicHurt.set(hurt);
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
