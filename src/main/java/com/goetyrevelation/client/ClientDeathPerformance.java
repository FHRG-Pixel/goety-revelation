package com.goetyrevelation.client;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.death.DeathPerformance;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/**
 * 结局演出的客户端表现：围绕阿波利昂绘制持续旋转的猩红二十面体线框。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class ClientDeathPerformance {

    private static final float PHI = (1.0F + Mth.sqrt(5.0F)) / 2.0F;

    /** 12 个二十面体顶点。 */
    private static final float[][] VERTICES = buildVertices();
    /** 顶点之间的棱。 */
    private static final int[][] EDGES = buildEdges();

    private ClientDeathPerformance() {
    }

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Post<?, ?> event) {
        if (!(event.getEntity() instanceof Apostle apostle)) {
            return;
        }
        ApollyonAbilityHelper helper = (ApollyonAbilityHelper) apostle;
        int left = helper.revelation$getDeathTimeLeft();
        if (left <= 0) {
            return;
        }
        float percent;
        if (left > DeathPerformance.MAX_TIME - DeathPerformance.CHANGE_TIME) {
            percent = (float) (DeathPerformance.MAX_TIME - left) / DeathPerformance.CHANGE_TIME;
        } else if (left > DeathPerformance.CHANGE_TIME) {
            percent = 1.0F;
        } else {
            percent = (float) left / DeathPerformance.CHANGE_TIME;
        }
        float scale = Math.max(0.0F, Math.min(1.0F, percent)) * 6.0F;
        if (scale <= 0.01F) {
            return;
        }

        PoseStack stack = event.getPoseStack();
        stack.pushPose();
        stack.translate(0.0D, apostle.getBbHeight() / 2.0D, 0.0D);
        double time = (apostle.level().getGameTime() + event.getPartialTick()) * 50.0D;
        stack.mulPose(Axis.XP.rotationDegrees((float) (time % 360.0D)));
        stack.mulPose(Axis.YP.rotationDegrees((float) (time % 720.0D)));
        stack.mulPose(Axis.ZP.rotationDegrees((float) (time % 540.0D)));
        stack.scale(scale, scale, scale);

        VertexConsumer consumer = event.getMultiBufferSource().getBuffer(RenderType.lines());
        PoseStack.Pose pose = stack.last();
        float alpha = Math.min(1.0F, percent * 1.5F);
        for (int[] edge : EDGES) {
            float[] a = VERTICES[edge[0]];
            float[] b = VERTICES[edge[1]];
            consumer.addVertex(pose, a[0], a[1], a[2])
                    .setColor(0.54F, 0.0F, 0.11F, alpha)
                    .setNormal(pose, a[0], a[1], a[2]);
            consumer.addVertex(pose, b[0], b[1], b[2])
                    .setColor(0.54F, 0.0F, 0.11F, alpha)
                    .setNormal(pose, b[0], b[1], b[2]);
        }
        stack.popPose();
    }

    private static float[][] buildVertices() {
        return new float[][]{
                {0.0F, 1.0F, PHI}, {0.0F, -1.0F, PHI}, {0.0F, 1.0F, -PHI}, {0.0F, -1.0F, -PHI},
                {1.0F, PHI, 0.0F}, {-1.0F, PHI, 0.0F}, {1.0F, -PHI, 0.0F}, {-1.0F, -PHI, 0.0F},
                {PHI, 0.0F, 1.0F}, {-PHI, 0.0F, 1.0F}, {PHI, 0.0F, -1.0F}, {-PHI, 0.0F, -1.0F}
        };
    }

    private static int[][] buildEdges() {
        int[][] temp = new int[30][2];
        int count = 0;
        for (int i = 0; i < VERTICES.length; i++) {
            for (int j = i + 1; j < VERTICES.length; j++) {
                float dx = VERTICES[i][0] - VERTICES[j][0];
                float dy = VERTICES[i][1] - VERTICES[j][1];
                float dz = VERTICES[i][2] - VERTICES[j][2];
                float distance = dx * dx + dy * dy + dz * dz;
                if (Math.abs(distance - 4.0F) < 0.01F) {
                    temp[count++] = new int[]{i, j};
                }
            }
        }
        int[][] edges = new int[count][2];
        System.arraycopy(temp, 0, edges, 0, count);
        return edges;
    }
}
