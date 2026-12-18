package com.goetyrevelation.client.render;

import com.goetyrevelation.client.shader.CoreShaders;
import com.goetyrevelation.entity.HermitIceBeam;
import com.goetyrevelation.entity.HermitIceBeamWarning;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

/**
 * 冰光束预警线渲染器。
 * <p>
 * 移植自原作 {@code HermitIceBeamWarningRenderer} 的地面几何：
 * 半径 1.5 的菱形环 + 四段高 0.4 的短墙，颜色为警示红。
 * 预警进度越接近 {@link HermitIceBeam#WARMUP_TICKS}，环与墙的亮度越高，
 * 并用正弦脉动提醒玩家即将落下的冰柱位置。
 * <p>
 * 原作使用自定义 shader 绘制；工单 C3 起改用本模组的 {@code hermit_ice_beam_warning}，
 * 该着色器不带 sampler，几何仅由顶点色与位置决定。着色器不可用时回退到原版
 * {@link RenderType#entityTranslucent}，行为与移植前一致。
 */
public class HermitIceBeamWarningRenderer extends EntityRenderer<HermitIceBeamWarning> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety_revelation", "textures/entity/ice_hermit/beacon_beam.png");

    /** 预警着色器材质：无贴图、半透明、双面。 */
    private static final RenderType SHADER_TYPE = RenderType.create(
            "goety_revelation_hermit_ice_beam_warning",
            DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS,
            4096,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(CoreShaders::getHermitIceBeamWarning))
                    .setTextureState(RenderStateShard.NO_TEXTURE)
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setLightmapState(RenderStateShard.NO_LIGHTMAP)
                    .setOverlayState(RenderStateShard.NO_OVERLAY)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .createCompositeState(false));
    /** 与原作一致的菱形半径与内环厚度。 */
    private static final float RADIUS = 1.5F;
    private static final float INNER_RADIUS = RADIUS - 0.1F;
    /** 外圈短墙高度与贴地抬高量，避免与地面 Z-fighting。 */
    private static final float WALL_HEIGHT = 0.4F;
    private static final float LIFT = 0.02F;
    /** 警示色：红色为主，少量绿色让发光更接近灼热感。 */
    private static final float RED = 1.0F;
    private static final float GREEN = 0.12F;
    private static final float BLUE = 0.16F;
    /** 满亮度光照值。 */
    private static final int FULL_LIGHT = 0xF000F0;

    public HermitIceBeamWarningRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(@NotNull HermitIceBeamWarning entity, float entityYaw, float partialTick,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int packedLight) {
        float age = entity.getWarningAge() + partialTick;
        float progress = Mth.clamp(age / HermitIceBeamWarning.WARNING_TICKS, 0.0F, 1.0F);
        // 每 tick 约 0.4 弧度的脉动，越接近落地越明显
        float pulse = 0.5F + 0.5F * Mth.sin(age * 0.4F);
        float ringAlpha = (0.18F + 0.32F * progress) * (0.7F + 0.3F * pulse);
        float wallAlpha = 0.35F + 0.45F * progress;

        Matrix4f matrix = poseStack.last().pose();
        boolean custom = CoreShaders.getHermitIceBeamWarning() != null;
        // 着色器不可用时回退到原版实体半透明材质
        VertexConsumer out = custom
                ? buffers.getBuffer(SHADER_TYPE)
                : buffers.getBuffer(RenderType.entityTranslucent(TEXTURE));

        float[] outerX = {RADIUS, 0.0F, -RADIUS, 0.0F};
        float[] outerZ = {0.0F, RADIUS, 0.0F, -RADIUS};
        float[] innerX = {INNER_RADIUS, 0.0F, -INNER_RADIUS, 0.0F};
        float[] innerZ = {0.0F, INNER_RADIUS, 0.0F, -INNER_RADIUS};

        for (int i = 0; i < 4; i++) {
            int next = (i + 1) % 4;
            // 贴地菱形环，UV 铺满整张贴图
            quad(out, matrix,
                    innerX[i], LIFT, innerZ[i], 0.0F, 0.0F,
                    outerX[i], LIFT, outerZ[i], 1.0F, 0.0F,
                    outerX[next], LIFT, outerZ[next], 1.0F, 1.0F,
                    innerX[next], LIFT, innerZ[next], 0.0F, 1.0F, ringAlpha, custom);
            // 外圈东南西北四段短墙
            quad(out, matrix,
                    outerX[i], LIFT, outerZ[i], 0.0F, 0.0F,
                    outerX[next], LIFT, outerZ[next], 1.0F, 0.0F,
                    outerX[next], LIFT + WALL_HEIGHT, outerZ[next], 1.0F, 1.0F,
                    outerX[i], LIFT + WALL_HEIGHT, outerZ[i], 0.0F, 1.0F, wallAlpha, custom);
        }

        super.render(entity, entityYaw, partialTick, poseStack, buffers, packedLight);
    }

    /** 以警示色绘制一个四边形，四角均使用同一透明度。 */
    private static void quad(VertexConsumer out, Matrix4f matrix,
                             float x1, float y1, float z1, float u1, float v1,
                             float x2, float y2, float z2, float u2, float v2,
                             float x3, float y3, float z3, float u3, float v3,
                             float x4, float y4, float z4, float u4, float v4,
                             float alpha, boolean custom) {
        vertex(out, matrix, x1, y1, z1, u1, v1, alpha, custom);
        vertex(out, matrix, x2, y2, z2, u2, v2, alpha, custom);
        vertex(out, matrix, x3, y3, z3, u3, v3, alpha, custom);
        vertex(out, matrix, x4, y4, z4, u4, v4, alpha, custom);
    }

    private static void vertex(VertexConsumer out, Matrix4f matrix, float x, float y, float z,
                               float u, float v, float alpha, boolean custom) {
        if (custom) {
            // 自定义格式只有 Position/Color/UV0
            out.addVertex(matrix, x, y, z)
                    .setColor(RED, GREEN, BLUE, alpha)
                    .setUv(u, v);
            return;
        }
        out.addVertex(matrix, x, y, z)
                .setColor(RED, GREEN, BLUE, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_LIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull HermitIceBeamWarning entity) {
        return TEXTURE;
    }
}
