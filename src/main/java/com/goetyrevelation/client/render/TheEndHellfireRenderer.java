package com.goetyrevelation.client.render;

import com.Polarice3.Goety.client.render.HellfireRenderer;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.model.IceBouquetModel;
import com.Polarice3.Goety.common.entities.projectiles.Hellfire;
import com.goetyrevelation.GoetyRevelation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * 终末狱火渲染（原作 {@code TheEndHellfireRenderer}）。
 * <p>
 * 复用 Goety 的 {@code IceBouquetModel}，按世界时间循环抽取 32 张火焰贴图，
 * 并叠加一层 {@code energySwirl} 发光。
 */
public class TheEndHellfireRenderer extends HellfireRenderer {

    private final IceBouquetModel<Hellfire> model;

    public TheEndHellfireRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new IceBouquetModel<>(context.bakeLayer(ModModelLayer.ICE_BOUQUET));
    }

    @Override
    public void render(Hellfire entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource bufferSource, int packedLight) {
        float progress = entity.getAnimationProgress(partialTicks);
        if (progress < 0.0F) {
            return;
        }
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F - entity.getYRot()));
        poseStack.scale(-progress, -(progress + 0.25F), progress);
        poseStack.translate(0.0D, -1.45D, 0.0D);

        ResourceLocation texture = this.getTextureLocation(entity);
        VertexConsumer consumer = bufferSource.getBuffer(this.model.renderType(texture));
        this.model.setupAnim(entity, 0.0F, 0.0F, partialTicks / 10.0F, 0.0F, 0.0F);
        this.model.renderToBuffer(poseStack, consumer, 15728640, OverlayTexture.NO_OVERLAY,
                0x26FFFFFF);
        VertexConsumer glow = bufferSource.getBuffer(RenderType.energySwirl(texture, 1.0F, 1.0F));
        this.model.renderToBuffer(poseStack, glow, 15728640, OverlayTexture.NO_OVERLAY,
                0xFFFFFFFF);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(Hellfire entity) {
        int index = (int) (entity.level().getGameTime() % 31L) + 1;
        // 贴图位于 assets/goety_revelation 下，必须用 DATA_NAMESPACE 而不是 MOD_ID
        return ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE,
                "textures/entity/hellfire/fire" + index + ".png");
    }
}
