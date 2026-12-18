package com.goetyrevelation.client.render;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.client.shader.CoreShaders;
import com.goetyrevelation.entity.QuietusVirtualEntity;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * 寂灭光束渲染（原作 {@code QuietusBeamRenderer} 的简化移植）。
 * <p>
 * 工单 C1 起优先使用移植的 {@code quietus_beam} 着色器：几何是沿 +Y 的单位圆柱
 * （y ∈ 0..1，xz 为单位圆），由 vsh 用 {@code BeamLength} 拉伸长度、用 {@code Progress}
 * 收缩半径，fsh 负责噪声侵蚀与红白边缘。每根光束在写完后立即冲刷自己的批次，
 * 避免同帧多根光束互相覆盖 uniform。
 * <p>
 * 着色器不可用（注册失败或被全局禁用）时回退到移植前的 billboard 光带实现，
 * 行为与旧版完全一致。
 */
public class QuietusBeamRenderer extends EntityRenderer<QuietusVirtualEntity> {

    /** 回退路径的光束半径（原作圆柱半径约 0.16）。 */
    private static final float RADIUS = 0.22F;
    /** 回退路径相邻发光片的间距。 */
    private static final float STEP = 0.6F;
    /** 回退路径的紫白色调。 */
    private static final float BEAM_R = 0.66F;
    private static final float BEAM_G = 0.34F;
    private static final float BEAM_B = 1.0F;
    /** 自定义圆柱的圆周分段数。 */
    private static final int SEGMENTS = 24;

    private static final ResourceLocation BEAM_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            GoetyRevelation.DATA_NAMESPACE, "textures/particle/spear_trail.png");

    /**
     * 回退材质：光束着色器会把顶点色与贴图相乘；lightning() 的加法混合会把紫色冲成白色，
     * 这里改用正常半透明混合，保留紫白色调。
     */
    private static final RenderType BEAM_TYPE = RenderType.create(
            "goety_revelation_quietus_beam",
            DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
            VertexFormat.Mode.QUADS,
            262144,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.POSITION_COLOR_TEX_LIGHTMAP_SHADER)
                    .setTextureState(new RenderStateShard.TextureStateShard(BEAM_TEXTURE, false, true))
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setLightmapState(RenderStateShard.LIGHTMAP)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .createCompositeState(false));

    /** 自定义着色器材质：Position/Color/Normal，双面三角形。 */
    private static final RenderType SHADER_TYPE = RenderType.create(
            "goety_revelation_quietus_beam_shader",
            DefaultVertexFormat.POSITION_COLOR_NORMAL,
            VertexFormat.Mode.TRIANGLES,
            4096,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(CoreShaders::getQuietusBeam))
                    .setTextureState(RenderStateShard.NO_TEXTURE)
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setLightmapState(RenderStateShard.NO_LIGHTMAP)
                    .setOverlayState(RenderStateShard.NO_OVERLAY)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .createCompositeState(false));

    public QuietusBeamRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(@NotNull QuietusVirtualEntity entity, float entityYaw, float partialTick,
            @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight) {
        float progress = Mth.clamp((entity.tickCount + partialTick) / QuietusVirtualEntity.LIFETIME, 0.0F, 1.0F);
        Vec3 forward = entity.getViewVector(partialTick);
        if (forward.lengthSqr() < 1.0E-4D) {
            return;
        }
        float length = entity.getDistance();
        if (length < 0.05F) {
            return;
        }
        ShaderInstance shader = CoreShaders.getQuietusBeam();
        if (shader != null) {
            renderShaderBeam(shader, bufferSource, poseStack, forward, length, progress, entity);
        } else {
            float alpha = (1.0F - progress) * 0.75F;
            if (alpha > 0.01F) {
                renderBillboardBeam(bufferSource, poseStack.last().pose(), forward, length, alpha, entity);
            }
        }
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    /** 自定义着色器路径：单位圆柱 + 每根光束独立冲刷。 */
    private static void renderShaderBeam(ShaderInstance shader, MultiBufferSource bufferSource,
            PoseStack poseStack, Vec3 forward, float length, float progress, QuietusVirtualEntity entity) {
        VertexConsumer out = bufferSource.getBuffer(SHADER_TYPE);
        // 顶点的 Position 必须保持本地坐标（y ∈ 0..1、xz 单位圆）：vsh 会先按
        // BeamLength/Progress 缩放本地坐标，再由 BeamMat（平移 + 朝向）放到世界里。
        // 因此这里不能再把 PoseStack 烘焙进顶点，否则缩放会作用到世界坐标上。
        drawCylinder(out);

        Uniform beamMat = CoreShaders.quietusBeamMat;
        if (beamMat != null) {
            beamMat.set(new Matrix4f(poseStack.last().pose()).mul(beamRotation(forward)));
        }
        Uniform beamLength = CoreShaders.quietusBeamLength;
        if (beamLength != null) {
            beamLength.set(length);
        }
        Uniform beamProgress = CoreShaders.quietusBeamProgress;
        if (beamProgress != null) {
            beamProgress.set(progress);
        }
        Uniform seed = CoreShaders.quietusBeamSeed;
        if (seed != null) {
            // Seed 在 json 中声明为 float，必须用 float 重载；set(int) 会走 IntBuffer 分支并 NPE
            seed.set((float) (entity.getId() % 1024));
        }
        // 同帧多根光束会共用同一个 ShaderInstance，立即冲刷保证 uniform 不被后一根覆盖
        if (bufferSource instanceof MultiBufferSource.BufferSource batched) {
            batched.endBatch(SHADER_TYPE);
        }
    }

    /** 把本地 +Y 旋到光束朝向的正交基：列向量依次是本地 X/Y/Z 的像。 */
    private static Matrix4f beamRotation(Vec3 forward) {
        Vec3 axis = forward.normalize();
        // 选择参考轴时避开与 axis 平行的方向，保证叉积不为零
        Vec3 reference = Math.abs(axis.y) > 0.999D
                ? new Vec3(0.0D, 0.0D, 1.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 side = reference.cross(axis).normalize();
        Vec3 up = axis.cross(side).normalize();
        Matrix4f rotation = new Matrix4f().identity();
        rotation.setColumn(0, new Vector4f((float) side.x, (float) side.y, (float) side.z, 0.0F));
        rotation.setColumn(1, new Vector4f((float) axis.x, (float) axis.y, (float) axis.z, 0.0F));
        rotation.setColumn(2, new Vector4f((float) up.x, (float) up.y, (float) up.z, 0.0F));
        return rotation;
    }

    /** 绘制 y ∈ 0..1、xz 单位圆的闭合圆柱（侧面 + 上下盖）。 */
    private static void drawCylinder(VertexConsumer out) {
        for (int i = 0; i < SEGMENTS; i++) {
            float a0 = (float) (i * Math.PI * 2.0D / SEGMENTS);
            float a1 = (float) ((i + 1) * Math.PI * 2.0D / SEGMENTS);
            float x0 = Mth.cos(a0);
            float z0 = Mth.sin(a0);
            float x1 = Mth.cos(a1);
            float z1 = Mth.sin(a1);

            // 侧面：每个顶点法线取自身径向，得到平滑的圆柱明暗
            triangle(out, x0, 0.0F, z0, x1, 0.0F, z1, x1, 1.0F, z1);
            triangle(out, x0, 0.0F, z0, x1, 1.0F, z1, x0, 1.0F, z0);

            // 下盖与上盖：法线为 ±Y，供 fsh 用 capFace 区分端面
            triangleY(out, 0.0F, x0, z0, x1, z1, -1.0F);
            triangleY(out, 1.0F, x0, z0, x1, z1, 1.0F);
        }
    }

    /** 写一个侧面三角形，法线由每个顶点的 xz 方向归一化得到。 */
    private static void triangle(VertexConsumer out,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2) {
        sideVertex(out, x0, y0, z0);
        sideVertex(out, x1, y1, z1);
        sideVertex(out, x2, y2, z2);
    }

    private static void sideVertex(VertexConsumer out, float x, float y, float z) {
        out.addVertex(x, y, z)
                .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                .setNormal(x, 0.0F, z);
    }

    /** 写一个端面三角形：中心点 + 两个圆周点。 */
    private static void triangleY(VertexConsumer out, float y,
            float x0, float z0, float x1, float z1, float normalY) {
        capVertex(out, 0.0F, y, 0.0F, normalY);
        capVertex(out, x0, y, z0, normalY);
        capVertex(out, x1, y, z1, normalY);
    }

    private static void capVertex(VertexConsumer out, float x, float y, float z, float normalY) {
        out.addVertex(x, y, z)
                .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                .setNormal(0.0F, normalY, 0.0F);
    }

    /** 回退路径：沿光束排列的镜头朝向发光片。 */
    private static void renderBillboardBeam(MultiBufferSource bufferSource, Matrix4f matrix, Vec3 forward,
            float length, float alpha, QuietusVirtualEntity entity) {
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vec3 origin = entity.position();
        VertexConsumer out = bufferSource.getBuffer(BEAM_TYPE);

        // 起点闪光
        drawBillboard(out, matrix, Vec3.ZERO, camera.subtract(origin), RADIUS * 1.4F, alpha * 0.8F);
        // 沿光束排列的发光片，形成连续的紫白光带
        for (float d = STEP; d < length; d += STEP) {
            float fade = 1.0F - d / length;
            float sheetAlpha = alpha * (0.3F + 0.6F * fade);
            float radius = RADIUS * (0.75F + 0.25F * fade);
            drawBillboard(out, matrix, forward.scale(d), camera.subtract(origin).subtract(forward.scale(d)),
                    radius, sheetAlpha);
        }
    }

    /** 在 localPosition 处绘制一个朝向镜头的发光四边形。 */
    private static void drawBillboard(VertexConsumer out, Matrix4f matrix, Vec3 localPosition,
            Vec3 toCamera, float radius, float alpha) {
        Vec3 view = toCamera.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 0.0D, 1.0D) : toCamera.normalize();
        Vec3 right = view.cross(new Vec3(0.0D, 1.0D, 0.0D));
        if (right.lengthSqr() < 1.0E-6D) {
            right = new Vec3(1.0D, 0.0D, 0.0D);
        }
        right = right.normalize().scale(radius);
        Vec3 up = view.cross(right).normalize().scale(radius);

        vertex(out, matrix, localPosition.subtract(right).subtract(up), alpha, 0.0F, 0.0F);
        vertex(out, matrix, localPosition.add(right).subtract(up), alpha, 1.0F, 0.0F);
        vertex(out, matrix, localPosition.add(right).add(up), alpha, 1.0F, 1.0F);
        vertex(out, matrix, localPosition.subtract(right).add(up), alpha, 0.0F, 1.0F);
    }

    private static void vertex(VertexConsumer out, Matrix4f matrix, Vec3 position,
            float alpha, float u, float v) {
        out.addVertex(matrix, (float) position.x, (float) position.y, (float) position.z)
                .setColor(BEAM_R, BEAM_G, BEAM_B, alpha)
                .setUv(u, v)
                .setLight(LightTexture.FULL_BRIGHT);
    }

    @Override
    public boolean shouldRender(@NotNull QuietusVirtualEntity entity, @NotNull Frustum frustum,
            double x, double y, double z) {
        return true;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull QuietusVirtualEntity entity) {
        return BEAM_TEXTURE;
    }
}
