package com.goetyrevelation.client.render.ui;

import com.goetyrevelation.client.shader.CoreShaders;
import com.goetyrevelation.mixin.CompositeRenderTypeStateAccessor;
import com.goetyrevelation.mixin.CompositeStateTextureAccessor;
import com.goetyrevelation.mixin.EmptyTextureStateAccessor;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Boss 名称专用的噪声溶解绘制路径（工单 C7）。
 * <p>
 * 不替换 {@link Font} 的 RenderType，也不改动其它文字的绘制：只在本类被调用时，
 * 用一个包装过的 {@link MultiBufferSource} 把字体原本的图集 RenderType 换成
 * {@code dissolve_text} 材质，仍然由 {@link Font#drawInBatch} 负责逐字排版。
 * 噪声图绑定到纹理单元 1（Sampler1），{@code Dissolve} 从 1（几乎全部侵蚀、
 * 不可见）降到 0（完整显示）完成名称的显现动画。
 * <p>
 * 着色器不可用或无法解析字体图集时，直接回退到普通 {@code drawString}。
 */
public final class DissolveText {

    /** 名称从完全侵蚀到完整显示的时长（毫秒）。 */
    public static final int APPEAR_DURATION_MS = 1200;

    /** 字体图集 → dissolve_text 材质缓存，避免每帧创建 RenderType。 */
    private static final Map<ResourceLocation, RenderType> TYPES = new HashMap<>();

    private DissolveText() {
    }

    public static boolean available() {
        return CoreShaders.getDissolveText() != null;
    }

    /** 名称出现动画的溶解值：1 完全不可见，0 完整显示。 */
    public static float appearProgress(long startMillis) {
        float elapsed = (Util.getMillis() - startMillis) / (float) APPEAR_DURATION_MS;
        return 1.0F - Mth.clamp(elapsed, 0.0F, 1.0F);
    }

    public static void setDissolve(float amount) {
        Uniform dissolve = CoreShaders.dissolveTextAmount;
        if (dissolve != null) {
            dissolve.set(Mth.clamp(amount, 0.0F, 1.0F));
        }
        Uniform time = CoreShaders.dissolveTextTime;
        if (time != null) {
            time.set(Util.getMillis() / 1000.0F);
        }
    }

    /**
     * 以噪声溶解材质绘制一段文字。
     *
     * @param dissolve 1 为几乎完全消失，0 为完整显示；≤0.001 时走普通绘制
     * @return 文字宽度，与 {@link Font#drawInBatch} 一致
     */
    public static int draw(GuiGraphics graphics, Font font, Component text, int x, int y,
                           int color, boolean shadow, float dissolve) {
        if (!available() || dissolve <= 0.001F) {
            return graphics.drawString(font, text, x, y, color, shadow);
        }
        setDissolve(dissolve);
        RenderSystem.setShaderTexture(1, CoreShaders.NOISE_TEXTURE);
        // 先冲刷已排队的 GUI 顶点，保证名称与血条的绘制顺序
        graphics.flush();
        Matrix4f matrix = graphics.pose().last().pose();
        MultiBufferSource.BufferSource original = graphics.bufferSource();
        MultiBufferSource dissolving = type -> {
            RenderType remapped = dissolveType(type);
            return original.getBuffer(remapped != null ? remapped : type);
        };
        int width = font.drawInBatch(text, x, y, color, shadow, matrix, dissolving,
                Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        graphics.flush();
        return width;
    }

    /** 用 dissolve_text 复刻字体图集 RenderType 的状态，仅替换着色器与纹理单元。 */
    private static RenderType dissolveType(RenderType source) {
        Optional<ResourceLocation> texture = textureOf(source);
        return texture.map(id -> TYPES.computeIfAbsent(id, DissolveText::createType)).orElse(null);
    }

    /** 读取字体 RenderType 实际使用的图集路径；无法读取时返回空，调用方回退普通绘制。 */
    private static Optional<ResourceLocation> textureOf(RenderType type) {
        if (!(type instanceof CompositeRenderTypeStateAccessor stateAccessor)) {
            return Optional.empty();
        }
        RenderType.CompositeState state = stateAccessor.goetyrevelation$state();
        // CompositeState / EmptyTextureStateShard 都是 final 类，mixin 在运行期为其附加接口，
        // 编译期必须经 Object 转换才能通过 instanceof 的类型检查。
        if (!(((Object) state) instanceof CompositeStateTextureAccessor textureAccessor)) {
            return Optional.empty();
        }
        RenderStateShard.EmptyTextureStateShard textureState = textureAccessor.goetyrevelation$textureState();
        if (!(((Object) textureState) instanceof EmptyTextureStateAccessor accessor)) {
            return Optional.empty();
        }
        return accessor.goetyrevelation$cutoutTexture();
    }

    private static RenderType createType(ResourceLocation texture) {
        return RenderType.create(
                "goety_revelation_dissolve_text",
                DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
                VertexFormat.Mode.QUADS,
                256,
                false,
                true,
                RenderType.CompositeState.builder()
                        .setShaderState(new RenderStateShard.ShaderStateShard(CoreShaders::getDissolveText))
                        .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.NO_OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                        .createCompositeState(false));
    }
}
