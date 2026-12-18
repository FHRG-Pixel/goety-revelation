package com.goetyrevelation.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

/**
 * 线框几何绘制工具（移植自原作 {@code z1gned.goetyrevelation.util.RendererUtils}）。
 */
public final class RendererUtils {

    private RendererUtils() {
    }

    public static void vertexRPNormal(VertexConsumer consumer, PoseStack.Pose pose, int light,
                                      float x, float y, float z, float u, float v,
                                      float nX, float nY, float nZ, float r, float g, float b, float a) {
        consumer.addVertex(pose.pose(), x, y, 0.0F)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nX, nY, nZ);
    }

    public static void renderRegularPolygon5(PoseStack.Pose pose, VertexConsumer consumer, float radius,
                                             int light, float r, float g, float b, float a,
                                             float percentage, float depth) {
        float PI = 3.1415925F;
        float angel = PI * 0.4F;
        for (float alpha = 0.0F; alpha < 2.0F * PI; alpha += angel) {
            double cos = Mth.cos(alpha);
            double sin = Mth.sin(alpha);
            float aDelta = angel * percentage;
            double cosNext = Mth.cos(alpha + aDelta);
            double sinNext = Mth.sin(alpha + aDelta);
            float x = (float) (radius * cos);
            float y = (float) (radius * sin);
            float x2 = (float) (radius * cosNext);
            float y2 = (float) (radius * sinNext);
            pose.pose().translate(0.0F, 0.0F, depth);
            vertexRPNormal(consumer, pose, light, x, y, 0.0F, 0.0F, 0.0F, x2 - x, 1.0F, y2 - y, r, g, b, a);
            vertexRPNormal(consumer, pose, light, x2, y2, 0.0F, 1.0F, 0.0F, x2 - x, 1.0F, y2 - y, r, g, b, a);
            pose.pose().translate(0.0F, 0.0F, -depth);
        }
    }

    public static void renderRegularPolygon5div1(PoseStack.Pose pose, VertexConsumer consumer, float radius,
                                                 int light, float r, float g, float b, float a,
                                                 float percentage, float depth) {
        float PI = (float) Math.PI;
        float angel = PI * 0.4F;
        for (float alpha = 0.0F; alpha < 2.0F * PI; alpha += angel) {
            if (Float.floatToIntBits(alpha) == Float.floatToIntBits(angel * 2.0F)) {
                continue;
            }
            double cos = Mth.cos(alpha);
            double sin = Mth.sin(alpha);
            double cosNext = Mth.lerp(percentage, cos, Mth.cos(alpha + angel));
            double sinNext = Mth.lerp(percentage, sin, Mth.sin(alpha + angel));
            float x = (float) (radius * cos);
            float y = (float) (radius * sin);
            float x2 = (float) (radius * cosNext);
            float y2 = (float) (radius * sinNext);
            pose.pose().translate(0.0F, 0.0F, depth);
            vertexRPNormal(consumer, pose, light, x, y, 0.0F, 0.0F, 0.0F, x2 - x, 1.0F, y2 - y, r, g, b, a);
            vertexRPNormal(consumer, pose, light, x2, y2, 0.0F, 1.0F, 0.0F, x2 - x, 1.0F, y2 - y, r, g, b, a);
            pose.pose().translate(0.0F, 0.0F, -depth);
        }
    }

    /**
     * 绘制正二十面体线框（阿波利昂下界死亡特效），{@code percent} 控制棱线延伸程度。
     */
    public static void renderRegularIcosahedron(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource,
                                                float radius, int light,
                                                float r, float g, float b, float a, float percent) {
        float PI = (float) Math.PI;
        RenderType type = RenderType.lines();
        VertexConsumer consumer = bufferSource.getBuffer(type);
        a = Math.max(0.0F, a);
        float alpha = 1.1074114F;
        float beta = PI * 0.4F;
        float innerRadius = 1.309017F;
        float l = 1.0F;
        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotation(-PI / 2.0F));
        poseStack.scale(radius, radius, radius);
        renderRegularPolygon5(poseStack.last(), consumer, l, light, r, g, b, a, percent, innerRadius);
        for (int i = 0; i < 5; ++i) {
            poseStack.mulPose(Axis.ZP.rotation(beta));
            poseStack.pushPose();
            poseStack.mulPose(Axis.ZP.rotation(PI));
            poseStack.mulPose(Axis.YP.rotation(alpha));
            renderRegularPolygon5div1(poseStack.last(), consumer, l, light, r, g, b, a, percent, innerRadius);
            poseStack.popPose();
        }
        poseStack.mulPose(Axis.YP.rotation(PI));
        renderRegularPolygon5(poseStack.last(), consumer, l, light, r, g, b, a, percent, innerRadius);
        for (int i = 0; i < 5; ++i) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(72.0F));
            poseStack.pushPose();
            poseStack.mulPose(Axis.ZP.rotation(PI));
            poseStack.mulPose(Axis.YP.rotation(alpha));
            renderRegularPolygon5div1(poseStack.last(), consumer, l, light, r, g, b, a, percent, innerRadius);
            poseStack.popPose();
        }
        poseStack.popPose();
        bufferSource.endBatch(type);
    }
}
