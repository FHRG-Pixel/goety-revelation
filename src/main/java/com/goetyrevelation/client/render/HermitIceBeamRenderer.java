package com.goetyrevelation.client.render;

import com.goetyrevelation.client.shader.CoreShaders;
import com.goetyrevelation.entity.HermitIceBeam;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

/**
 * 冰光束渲染器。
 * <p>
 * 移植自原作 {@code HermitIceBeamRenderer} 的自定义几何：从地面向上拉出 50 格高的
 * 双层四棱柱，靠近镜头的一层更亮。光束随预热进度由宽变窄并变亮，
 * 同时通过 UV 纵向滚动让贴图产生持续上升的流动感。
 * <p>
 * 原作使用自定义 shader；工单 C2 起改用本模组的 {@code hermit_ice_beam} 着色器，
 * 几何与 UV 保持不变。着色器不可用（注册失败或被全局禁用）时回退到原版
 * {@link RenderType#beaconBeam}，行为与移植前完全一致。
 */
public class HermitIceBeamRenderer extends EntityRenderer<HermitIceBeam> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety_revelation", "textures/entity/ice_hermit/beacon_beam.png");

    /** 自定义着色器材质：Position/Color/UV0，加法混合，与原作 json 的 blend 一致。 */
    private static final RenderType SHADER_TYPE = RenderType.create(
            "goety_revelation_hermit_ice_beam",
            DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS,
            4096,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(CoreShaders::getHermitIceBeam))
                    .setTextureState(new RenderStateShard.TextureStateShard(TEXTURE, false, false))
                    .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setLightmapState(RenderStateShard.NO_LIGHTMAP)
                    .setOverlayState(RenderStateShard.NO_OVERLAY)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .createCompositeState(false));
    /** 原作固定高度：50 格。 */
    private static final float BEAM_HEIGHT = 50.0F;
    /** 满亮度光照值，避免光束被环境光压暗。 */
    private static final int FULL_LIGHT = 0xF000F0;

    public HermitIceBeamRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(@NotNull HermitIceBeam entity, float entityYaw, float partialTick,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int packedLight) {
        // 预热 15 tick 内宽度从 2.5 收到 0.005，亮度按平方增长
        float age = entity.getBeamAge() + partialTick;
        float progress = Mth.clamp(age / 15.0F, 0.0F, 1.0F);
        float brightness = progress * progress;
        float width = Mth.lerp(brightness, 2.5F, 0.005F);
        // 贴图纵向滚动：原作 -age % 10，再把 V 映射到 [0,1) 内循环
        float scroll = -age % 10.0F;
        float maxV = Mth.frac(scroll * 0.2F - Mth.floor(scroll * 0.1F));

        Matrix4f matrix = poseStack.last().pose();
        // 着色器不可用时保持移植前的原版发光材质
        boolean custom = CoreShaders.getHermitIceBeam() != null;
        VertexConsumer out = custom
                ? buffers.getBuffer(SHADER_TYPE)
                : buffers.getBuffer(RenderType.beaconBeam(TEXTURE, true));
        // 外层较暗较宽，内层较亮较细，叠出冰柱的发光核心
        drawHull(out, matrix, width * 0.5F, maxV - 1.0F, maxV,
                0.28F * brightness, 0.82F * brightness, brightness, custom);
        drawHull(out, matrix, width * 0.25F, maxV - 1.0F, maxV,
                0.75F * brightness, 0.95F * brightness, brightness, custom);

        super.render(entity, entityYaw, partialTick, poseStack, buffers, packedLight);
    }

    /** 光束高度远超实体包围盒，直接绕过视锥裁剪，避免抬头时整根消失。 */
    @Override
    public boolean shouldRender(@NotNull HermitIceBeam entity, @NotNull Frustum frustum, double x, double y, double z) {
        return true;
    }

    /** 绘制一圈四棱柱侧面：四个竖直四边形从 y=0 拉到 y=50。 */
    private static void drawHull(VertexConsumer out, Matrix4f matrix, float half,
                                 float minV, float maxV, float red, float green, float blue,
                                 boolean custom) {
        float x = -half;
        float z = -half;
        for (int side = 0; side < 4; side++) {
            float nextX = z;
            float nextZ = -x;
            vertex(out, matrix, x, 0.0F, z, 0.0F, minV, red, green, blue, custom);
            vertex(out, matrix, nextX, 0.0F, nextZ, 1.0F, minV, red, green, blue, custom);
            vertex(out, matrix, nextX, BEAM_HEIGHT, nextZ, 1.0F, maxV, red, green, blue, custom);
            vertex(out, matrix, x, BEAM_HEIGHT, z, 0.0F, maxV, red, green, blue, custom);
            x = nextX;
            z = nextZ;
        }
    }

    private static void vertex(VertexConsumer out, Matrix4f matrix, float x, float y, float z,
                               float u, float v, float red, float green, float blue, boolean custom) {
        if (custom) {
            // 自定义格式只有 Position/Color/UV0，写多余元素会抛 Missing elements
            out.addVertex(matrix, x, y, z)
                    .setColor(red, green, blue, 1.0F)
                    .setUv(u, v);
            return;
        }
        // beaconBeam 使用 BLOCK 顶点格式，必须补法线，否则 BufferBuilder 会抛 Missing elements
        out.addVertex(matrix, x, y, z)
                .setColor(red, green, blue, 1.0F)
                .setUv(u, v)
                .setLight(FULL_LIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull HermitIceBeam entity) {
        return TEXTURE;
    }
}
