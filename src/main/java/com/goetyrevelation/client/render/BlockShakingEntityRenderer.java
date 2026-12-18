package com.goetyrevelation.client.render;

import com.goetyrevelation.entity.BlockShakingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 方块震动虚影渲染（原作 {@code BlockShakingEntityRenderer} 的简化版）。
 * <p>
 * 在实体位置渲染 1.1 倍大小的方块模型，并用多边形偏移让它覆盖在原方块表面之上；
 * 原作的着色器全息效果用普通的方块渲染替代。
 */
public class BlockShakingEntityRenderer extends EntityRenderer<BlockShakingEntity> {

    private final BlockRenderDispatcher dispatcher;

    public BlockShakingEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.dispatcher = context.getBlockRenderDispatcher();
    }

    @Override
    public boolean shouldRender(BlockShakingEntity entity, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(BlockShakingEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource bufferSource, int packedLight) {
        BlockState state = entity.getBlockState();
        if (state == null || state.isAir() || state.getRenderShape() != RenderShape.MODEL) {
            return;
        }
        float progress = entity.getProgress(partialTick);
        if (progress <= 0.0F) {
            return;
        }
        BlockPos pos = entity.blockPosition();

        poseStack.pushPose();
        float scale = 1.1F;
        float offset = (scale - 1.0F) / 2.0F;
        poseStack.translate(-offset, -offset, -offset);
        poseStack.scale(scale, scale, scale);
        // 顶点先进入延迟缓冲，此处设置的多边形偏移在 endBatch 前就被关闭，实际不生效；
        // 1.1 倍放大已让表面离开原方块，无需偏移。
        this.dispatcher.renderSingleBlock(state, poseStack, bufferSource, packedLight,
                OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(BlockShakingEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
