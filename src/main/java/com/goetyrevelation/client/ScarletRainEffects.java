package com.goetyrevelation.client;

import com.goetyrevelation.config.ApollyonConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * 下界血雨渲染：覆盖原版 {@code minecraft:the_nether} 的天气渲染。
 * <p>
 * 对应原作 {@code ClientEventsHandler#renderNetherScarletRain}，但改为挂到
 * {@link DimensionSpecialEffects#renderSnowAndRain} 上，非血雨状态返回 {@code false}
 * 交还原版逻辑。
 */
public final class ScarletRainEffects extends DimensionSpecialEffects.NetherEffects {

    private static final ResourceLocation RAIN_LOCATION =
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/environment/rain.png");

    @Override
    public boolean renderSnowAndRain(ClientLevel level, int ticks, float partialTick,
                                     LightTexture lightTexture, double camX, double camY, double camZ) {
        if (!ScarletRain.isScarletRaining()) {
            return false;
        }
        float rainLevel = ScarletRain.getRainLevel(partialTick);
        if (rainLevel <= 0.0F) {
            return false;
        }

        lightTexture.turnOnLightLayer();
        int cameraX = Mth.floor(camX);
        int cameraY = Mth.floor(camY);
        int cameraZ = Mth.floor(camZ);
        Tesselator tesselator = Tesselator.getInstance();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(Minecraft.useShaderTransparency());
        int radius = Minecraft.useFancyGraphics() ? 10 : 5;
        RenderSystem.setShader(GameRenderer::getParticleShader);
        RenderSystem.setShaderTexture(0, RAIN_LOCATION);
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        boolean dynamic = ApollyonConfig.ENABLE_DYNAMIC_SCARLET_RAIN.get();
        Matrix4f staticTilt = dynamic ? null
                : new Matrix4f().rotation(new Quaternionf().rotationAxis(-0.21816616F, 1.0F, 0.0F, 1.0F));
        int bottom = cameraY - radius;
        int top = cameraY + radius;

        for (int z = cameraZ - radius; z <= cameraZ + radius; ++z) {
            for (int x = cameraX - radius; x <= cameraX + radius; ++x) {
                int relX = x - cameraX;
                int relZ = z - cameraZ;
                float length = Mth.sqrt((float) (relX * relX + relZ * relZ));
                if (length <= 0.0F) {
                    continue;
                }
                double d0 = (double) (-relZ / length) * 0.5D;
                double d1 = (double) (relX / length) * 0.5D;
                RandomSource random = RandomSource.create(
                        (long) x * (long) x * 3121L + (long) x * 45238971L
                                ^ (long) z * (long) z * 418711L + (long) z * 13761L);
                int scroll = (ticks + x * x * 3121 + x * 45238971 + z * z * 418711 + z * 13761) & 0x1F;
                float uvOffset = -((float) scroll + partialTick) / 32.0F * (3.0F + random.nextFloat());
                double dx = (double) x + 0.5D - camX;
                double dz = (double) z + 0.5D - camZ;
                float distance = Mth.sqrt((float) (dx * dx + dz * dz)) / (float) radius;
                float alpha = ((1.0F - distance * distance) * 0.5F + 0.5F) * rainLevel;
                pos.set(x, bottom, z);
                int light = LevelRenderer.getLightColor(level, pos);

                Matrix4f matrix = staticTilt;
                if (dynamic) {
                    float angle = (-22.5F + ((float) scroll + partialTick) / 2.0F) * Mth.DEG_TO_RAD;
                    matrix = new Matrix4f().rotation(new Quaternionf().rotationAxis(angle, 1.0F, 0.0F, 1.0F));
                }

                float x1 = (float) ((double) x - camX - d0 + 0.5D);
                float x2 = (float) ((double) x - camX + d0 + 0.5D);
                float z1 = (float) ((double) z - camZ - d1 + 0.5D);
                float z2 = (float) ((double) z - camZ + d1 + 0.5D);
                float yTop = (float) ((double) top - camY);
                float yBottom = (float) ((double) bottom - camY);
                float vTop = (float) bottom * 0.25F + uvOffset;
                float vBottom = (float) top * 0.25F + uvOffset;

                buffer.addVertex(matrix, x1, yTop, z1).setUv(0.0F, vTop)
                        .setColor(1.0F, 1.0F, 1.0F, alpha).setLight(light);
                buffer.addVertex(matrix, x2, yTop, z2).setUv(1.0F, vTop)
                        .setColor(1.0F, 1.0F, 1.0F, alpha).setLight(light);
                buffer.addVertex(matrix, x2, yBottom, z2).setUv(1.0F, vBottom)
                        .setColor(1.0F, 1.0F, 1.0F, alpha).setLight(light);
                buffer.addVertex(matrix, x1, yBottom, z1).setUv(0.0F, vBottom)
                        .setColor(1.0F, 1.0F, 1.0F, alpha).setLight(light);
            }
        }

        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        lightTexture.turnOffLightLayer();
        return true;
    }
}
