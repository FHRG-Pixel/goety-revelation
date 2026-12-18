package com.goetyrevelation.client.render;

import com.goetyrevelation.entity.StarArrowEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

/**
 * 星辰之矢渲染器（原作的 StarArrowRenderer 的简化移植）：
 * 面向镜头的加色发光星芒，并在外侧叠加一圈缓慢旋转的冲击波光环。
 */
public class StarArrowRenderer extends EntityRenderer<StarArrowEntity> {

    private static final ResourceLocation STAR_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety_revelation", "textures/particle/star.png");
    private static final ResourceLocation WAVE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety_revelation", "textures/particle/shockwave.png");

    public StarArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    @NotNull
    public ResourceLocation getTextureLocation(@NotNull StarArrowEntity entity) {
        return STAR_TEXTURE;
    }

    @Override
    public void render(@NotNull StarArrowEntity entity, float yaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int light) {
        if (entity.isInvisible()) {
            return;
        }
        int color = entity.getStarColor();
        float red = ((color >> 16) & 0xFF) / 255.0F;
        float green = ((color >> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;
        float alpha = Math.min(1.0F, (entity.tickCount + partialTicks) / 4.0F);
        float size = entity.getStarSize();
        float spin = (entity.tickCount + partialTicks) * 18.0F;

        poseStack.pushPose();
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.ZP.rotationDegrees(spin));

        // 星芒本体
        poseStack.pushPose();
        poseStack.scale(size, size, size);
        Matrix4f starMatrix = poseStack.last().pose();
        VertexConsumer star = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(STAR_TEXTURE));
        drawQuad(star, poseStack, starMatrix, 1.0F, red, green, blue, alpha);
        poseStack.popPose();

        // 外圈光环
        poseStack.pushPose();
        float waveScale = size * (2.4F + 0.25F * (float) Math.sin((entity.tickCount + partialTicks) * 0.35D));
        poseStack.scale(waveScale, waveScale, waveScale);
        Matrix4f waveMatrix = poseStack.last().pose();
        VertexConsumer wave = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(WAVE_TEXTURE));
        drawQuad(wave, poseStack, waveMatrix, 0.55F, red, green, blue, alpha * 0.45F);
        poseStack.popPose();

        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, bufferSource, light);
    }

    private static void drawQuad(VertexConsumer consumer, PoseStack poseStack, Matrix4f matrix,
                                 float halfSize, float red, float green, float blue, float alpha) {
        int packedLight = LightTexture.FULL_BRIGHT;
        consumer.addVertex(matrix, -halfSize, -halfSize, 0.0F)
                .setColor(red, green, blue, alpha)
                .setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(poseStack.last(), 0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, halfSize, -halfSize, 0.0F)
                .setColor(red, green, blue, alpha)
                .setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(poseStack.last(), 0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, halfSize, halfSize, 0.0F)
                .setColor(red, green, blue, alpha)
                .setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(poseStack.last(), 0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, -halfSize, halfSize, 0.0F)
                .setColor(red, green, blue, alpha)
                .setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(poseStack.last(), 0.0F, 0.0F, 1.0F);
    }
}
