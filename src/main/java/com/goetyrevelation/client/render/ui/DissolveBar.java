package com.goetyrevelation.client.render.ui;

import com.goetyrevelation.client.shader.CoreShaders;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * 带噪声溶解的 GUI 贴图绘制（工单 C6）。
 * <p>
 * 使用 {@code dissolve_2d} 着色器：Sampler0 为血条贴图，Sampler1 为无缝噪声图，
 * {@code Dissolve} 从 0（完整）到 1（几乎完全消失）推进。着色器不可用时
 * {@link #available()} 返回 false，调用方应回退到普通 {@code graphics.blit}。
 */
public final class DissolveBar {

    /** 阿波利昂血条贴图，与 {@code BossBarApollyonMixin} 保持一致。 */
    public static final ResourceLocation BAR_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety_revelation", "textures/ui/boss_bar/apollyon/boss_bar_simple.png");

    private static RenderType type;

    private DissolveBar() {
    }

    public static boolean available() {
        return CoreShaders.getDissolve2d() != null;
    }

    private static RenderType type() {
        if (type == null) {
            type = RenderType.create(
                    "goety_revelation_dissolve_bar",
                    DefaultVertexFormat.POSITION_TEX,
                    VertexFormat.Mode.QUADS,
                    4096,
                    false,
                    true,
                    RenderType.CompositeState.builder()
                            .setShaderState(new RenderStateShard.ShaderStateShard(CoreShaders::getDissolve2d))
                            .setTextureState(new RenderStateShard.TextureStateShard(BAR_TEXTURE, false, false))
                            .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                            .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                            .setCullState(RenderStateShard.NO_CULL)
                            .setLightmapState(RenderStateShard.NO_LIGHTMAP)
                            .setOverlayState(RenderStateShard.NO_OVERLAY)
                            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                            .createCompositeState(false));
        }
        return type;
    }

    /** 设置溶解进度；0 为完整贴图，1 为几乎全部消失。 */
    public static void setDissolve(float amount) {
        Uniform uniform = CoreShaders.dissolve2dAmount;
        if (uniform != null) {
            uniform.set(amount);
        }
    }

    /**
     * 以溶解着色器绘制贴图的一段区域。
     * <p>
     * 噪声图绑定到纹理单元 1（Sampler1）；先冲刷已排队的 GUI 顶点，保证绘制顺序。
     */
    public static void blit(GuiGraphics graphics, int x, int y, float u, float v,
                            int width, int height, int textureWidth, int textureHeight) {
        if (!available() || width <= 0 || height <= 0) {
            return;
        }
        RenderSystem.setShaderTexture(1, CoreShaders.NOISE_TEXTURE);
        graphics.flush();
        Matrix4f matrix = graphics.pose().last().pose();
        VertexConsumer out = graphics.bufferSource().getBuffer(type());
        float u0 = u / (float) textureWidth;
        float v0 = v / (float) textureHeight;
        float u1 = (u + width) / (float) textureWidth;
        float v1 = (v + height) / (float) textureHeight;
        out.addVertex(matrix, x, y + height, 0.0F).setUv(u0, v1);
        out.addVertex(matrix, x + width, y + height, 0.0F).setUv(u1, v1);
        out.addVertex(matrix, x + width, y, 0.0F).setUv(u1, v0);
        out.addVertex(matrix, x, y, 0.0F).setUv(u0, v0);
        graphics.flush();
    }
}
