package com.goetyrevelation.client.render;

import com.goetyrevelation.entity.RevelationCageEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

/**
 * 炼狱结界渲染器（原作 RevelationCageEntityRenderer 的简化移植）：
 * 绕施法者旋转的红色半透明正二十面体，消散阶段淡出。
 */
public class RevelationCageRenderer extends EntityRenderer<RevelationCageEntity> {

    private static final float SCALE = 5.8905764F;
    private static final float RED = 0.5411765F;
    private static final float GREEN = 0.0F;
    private static final float BLUE = 0.105882354F;

    /** 正二十面体的 12 个顶点（φ 为黄金比例）。 */
    private static final float[][] VERTICES;
    /** 20 个三角形面的顶点索引。 */
    private static final int[][] FACES;

    static {
        float t = (float) ((1.0 + Math.sqrt(5.0)) / 2.0);
        float n = (float) Math.sqrt(1.0 + t * t);
        float a = 1.0F / n;
        float b = t / n;
        VERTICES = new float[][]{
                {-a, b, 0}, {a, b, 0}, {-a, -b, 0}, {a, -b, 0},
                {0, -a, b}, {0, a, b}, {0, -a, -b}, {0, a, -b},
                {b, 0, -a}, {b, 0, a}, {-b, 0, -a}, {-b, 0, a}
        };
        FACES = new int[][]{
                {0, 11, 5}, {0, 5, 1}, {0, 1, 7}, {0, 7, 10}, {0, 10, 11},
                {1, 5, 9}, {5, 11, 4}, {11, 10, 2}, {10, 7, 6}, {7, 1, 8},
                {3, 9, 4}, {3, 4, 2}, {3, 2, 6}, {3, 6, 8}, {3, 8, 9},
                {4, 9, 5}, {2, 4, 11}, {6, 2, 10}, {8, 6, 7}, {9, 8, 1}
        };
    }

    public RevelationCageRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    @NotNull
    public ResourceLocation getTextureLocation(@NotNull RevelationCageEntity entity) {
        // 结界完全由着色几何构成，不绑定贴图
        return ResourceLocation.withDefaultNamespace("textures/misc/white.png");
    }

    @Override
    public void render(@NotNull RevelationCageEntity entity, float yaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int light) {
        float alpha = entity.isEnding()
                ? Math.max(0.0F, 1.0F - (entity.getEndingTicks() + partialTicks) / RevelationCageEntity.END_TICKS)
                : Math.min(1.0F, (entity.tickCount + partialTicks) / 10.0F);
        if (alpha <= 0.0F) {
            return;
        }
        poseStack.pushPose();
        float degrees = (entity.tickCount + partialTicks) * 2.5F;
        poseStack.mulPose(Axis.YP.rotationDegrees(degrees));
        poseStack.mulPose(Axis.XP.rotationDegrees(degrees));
        poseStack.mulPose(Axis.ZP.rotationDegrees(degrees));
        Matrix4f matrix = poseStack.last().pose();

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        for (int[] face : FACES) {
            for (int index : face) {
                float[] v = VERTICES[index];
                buffer.addVertex(matrix, v[0] * SCALE, v[1] * SCALE, v[2] * SCALE)
                        .setColor(RED, GREEN, BLUE, alpha);
            }
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.depthMask(Minecraft.useShaderTransparency());
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, bufferSource, light);
    }
}
