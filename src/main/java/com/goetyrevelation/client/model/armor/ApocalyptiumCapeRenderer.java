package com.goetyrevelation.client.model.armor;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/**
 * 天启胸甲披风的网格渲染：从 {@link ApocalyptiumCapeState} 采样当前帧顶点，
 * 逐三角形渲染正反两面。
 */
public final class ApocalyptiumCapeRenderer {

    private final float[] capeVertices = new float[225];
    private final float[] capeNormals = new float[this.capeVertices.length];

    public void render(ApocalyptiumCapeState state, float partialTick, Pose pose, VertexConsumer buffer,
                       int light, int overlay, int color) {
        float red = FastColor.ARGB32.red(color) / 255.0F;
        float green = FastColor.ARGB32.green(color) / 255.0F;
        float blue = FastColor.ARGB32.blue(color) / 255.0F;
        float alpha = FastColor.ARGB32.alpha(color) / 255.0F;
        state.sample(Mth.clamp(partialTick, 0.0F, 1.0F), this.capeVertices);
        this.updateCapeNormals();

        for (int row = 0; row < 14; row++) {
            for (int column = 0; column < 4; column++) {
                int a = row * 5 + column;
                int b = a + 1;
                int c = b + 5;
                int d = a + 5;
                int panel = row < 8 ? 0 : 1;
                float[] uv = ApocalyptiumArmorGeometry.CAPE_BACK_UV[panel];
                this.capeVertex(a, uv, panel, 1.0F, pose, buffer, light, overlay, red, green, blue, alpha);
                this.capeVertex(b, uv, panel, 1.0F, pose, buffer, light, overlay, red, green, blue, alpha);
                this.capeVertex(c, uv, panel, 1.0F, pose, buffer, light, overlay, red, green, blue, alpha);
                this.capeVertex(d, uv, panel, 1.0F, pose, buffer, light, overlay, red, green, blue, alpha);
                uv = ApocalyptiumArmorGeometry.CAPE_FRONT_UV[panel];
                this.capeVertex(d, uv, panel, -1.0F, pose, buffer, light, overlay, red, green, blue, alpha);
                this.capeVertex(c, uv, panel, -1.0F, pose, buffer, light, overlay, red, green, blue, alpha);
                this.capeVertex(b, uv, panel, -1.0F, pose, buffer, light, overlay, red, green, blue, alpha);
                this.capeVertex(a, uv, panel, -1.0F, pose, buffer, light, overlay, red, green, blue, alpha);
            }
        }
    }

    private void updateCapeNormals() {
        Arrays.fill(this.capeNormals, 0.0F);

        for (int row = 0; row < 14; row++) {
            for (int column = 0; column < 4; column++) {
                int a = row * 5 + column;
                int b = a + 1;
                int c = b + 5;
                int d = a + 5;
                this.accumulateCapeNormal(a, b, c);
                this.accumulateCapeNormal(a, c, d);
            }
        }

        for (int p = 0; p < this.capeNormals.length; p += 3) {
            float nx = this.capeNormals[p];
            float ny = this.capeNormals[p + 1];
            float nz = this.capeNormals[p + 2];
            float length = Mth.sqrt(nx * nx + ny * ny + nz * nz);
            if (length > 1.0E-5F) {
                this.capeNormals[p] = nx / length;
                this.capeNormals[p + 1] = ny / length;
                this.capeNormals[p + 2] = nz / length;
            } else {
                this.capeNormals[p] = 0.0F;
                this.capeNormals[p + 1] = 0.0F;
                this.capeNormals[p + 2] = 1.0F;
            }
        }
    }

    private void accumulateCapeNormal(int a, int b, int c) {
        a *= 3;
        b *= 3;
        c *= 3;
        float ux = this.capeVertices[b] - this.capeVertices[a];
        float uy = this.capeVertices[b + 1] - this.capeVertices[a + 1];
        float uz = this.capeVertices[b + 2] - this.capeVertices[a + 2];
        float vx = this.capeVertices[c] - this.capeVertices[a];
        float vy = this.capeVertices[c + 1] - this.capeVertices[a + 1];
        float vz = this.capeVertices[c + 2] - this.capeVertices[a + 2];
        float nx = uy * vz - uz * vy;
        float ny = uz * vx - ux * vz;
        float nz = ux * vy - uy * vx;
        this.capeNormals[a] = this.capeNormals[a] + nx;
        this.capeNormals[a + 1] = this.capeNormals[a + 1] + ny;
        this.capeNormals[a + 2] = this.capeNormals[a + 2] + nz;
        this.capeNormals[b] = this.capeNormals[b] + nx;
        this.capeNormals[b + 1] = this.capeNormals[b + 1] + ny;
        this.capeNormals[b + 2] = this.capeNormals[b + 2] + nz;
        this.capeNormals[c] = this.capeNormals[c] + nx;
        this.capeNormals[c + 1] = this.capeNormals[c + 1] + ny;
        this.capeNormals[c + 2] = this.capeNormals[c + 2] + nz;
    }

    private void capeVertex(int node, float[] uv, int panel, float side, Pose pose, VertexConsumer buffer,
                            int light, int overlay, float red, float green, float blue, float alpha) {
        float s = (float) (node % 5) / 4.0F;
        int row = node / 5;
        int start = panel == 0 ? 0 : 8;
        int end = panel == 0 ? 8 : 14;
        float t = (float) (row - start) / (float) (end - start);
        float u = Mth.lerp(t, Mth.lerp(s, uv[0], uv[2]), Mth.lerp(s, uv[4], uv[6]));
        float v = Mth.lerp(t, Mth.lerp(s, uv[1], uv[3]), Mth.lerp(s, uv[5], uv[7]));
        int p = node * 3;
        float nx = this.capeNormals[p] * side;
        float ny = this.capeNormals[p + 1] * side;
        float nz = this.capeNormals[p + 2] * side;
        buffer.addVertex(pose,
                        (this.capeVertices[p] + nx * 0.02F) / 16.0F,
                        (this.capeVertices[p + 1] + ny * 0.02F) / 16.0F,
                        (this.capeVertices[p + 2] + nz * 0.02F) / 16.0F)
                .setColor(red, green, blue, alpha)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}
