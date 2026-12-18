package com.goetyrevelation.client.model.armor;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.FastColor;

/**
 * 预烘焙的护甲网格：每 8 个 float 描述一个顶点
 * （x, y, z, u, v, nx, ny, nz），位置单位 1/16。
 * <p>
 * 数据由原作 RevelationFix 的<b>对象数组</b>形式迁移而来；这里保持只读，
 * {@code bone} 为 {@code head/body/rightArm/leftArm/rightLeg/leftLeg} 的索引。
 */
public record ArmorMesh(int bone, float[] vertices) {

    public void render(Pose pose, VertexConsumer buffer, int light, int overlay, int color) {
        float red = FastColor.ARGB32.red(color) / 255.0F;
        float green = FastColor.ARGB32.green(color) / 255.0F;
        float blue = FastColor.ARGB32.blue(color) / 255.0F;
        float alpha = FastColor.ARGB32.alpha(color) / 255.0F;
        for (int i = 0; i < this.vertices.length; i += 8) {
            buffer.addVertex(pose, this.vertices[i] / 16.0F, this.vertices[i + 1] / 16.0F,
                            this.vertices[i + 2] / 16.0F)
                    .setColor(red, green, blue, alpha)
                    .setUv(this.vertices[i + 3], this.vertices[i + 4])
                    .setOverlay(overlay)
                    .setLight(light)
                    .setNormal(pose, this.vertices[i + 5], this.vertices[i + 6], this.vertices[i + 7]);
        }
    }
}
