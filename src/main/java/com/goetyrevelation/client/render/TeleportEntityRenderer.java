package com.goetyrevelation.client.render;

import com.goetyrevelation.client.model.entity.TeleportEntityModel;
import com.goetyrevelation.entity.TeleportEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * 传送标记渲染（原作 {@code TeleportEntityRenderer}）：半透明自转方块。
 */
public class TeleportEntityRenderer extends EntityRenderer<TeleportEntity> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety_revelation", "textures/entity/teleport_entity/teleport_entity.png");

    private final TeleportEntityModel model;

    public TeleportEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new TeleportEntityModel(context.bakeLayer(TeleportEntityModel.LAYER));
    }

    @Override
    public void render(TeleportEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(-0.5D, -0.2D, -0.5D);
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityTranslucent(TEXTURE));
        this.model.setupAnim(entity, 0.0F, 0.0F, entity.tickCount + partialTick, 0.0F, 0.0F);
        this.model.renderToBuffer(poseStack, buffer, 0xF000F0, OverlayTexture.NO_OVERLAY, 0x99FFFFFF);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(TeleportEntity entity) {
        return TEXTURE;
    }

    @Override
    public boolean shouldRender(TeleportEntity entity, Frustum frustum, double x, double y, double z) {
        return true;
    }
}
