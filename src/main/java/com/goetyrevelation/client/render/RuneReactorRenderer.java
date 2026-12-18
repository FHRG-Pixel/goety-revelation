package com.goetyrevelation.client.render;

import com.goetyrevelation.block.RuneReactorBlock;
import com.goetyrevelation.block.RuneReactorBlockEntity;
import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 符文反应堆方块实体渲染器（移植自原作 {@code RuneReactorBERenderer}）。
 * <p>
 * 法杖等非仪式核心的插入物会悬浮在方块上方，缓慢上下浮动并持续旋转；
 * 仪式核心（灵魂图腾等）由方块模型本身表现，不在 BER 中绘制。
 */
public class RuneReactorRenderer implements BlockEntityRenderer<RuneReactorBlockEntity> {

    private final ItemRenderer itemRenderer;

    public RuneReactorRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(RuneReactorBlockEntity blockEntity, float partialTick, PoseStack poseStack,
            MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ItemStack stack = blockEntity.getInsertItem();
        if (stack.isEmpty() || RuneReactorBlock.isRitualStructureCore(stack)) {
            return;
        }
        poseStack.pushPose();
        float frames = (float) (Blaze3D.getTime() * 100.0);
        float phase = frames % 1000.0F;
        float bob = 0.0F;
        if (phase < 300.0F) {
            if (phase < 100.0F) {
                bob = easeInOutQuint(phase / 100.0F);
            } else if (phase >= 200.0F) {
                bob = 1.0F - easeInOutExpo(phase / 100.0F - 2.0F);
            } else {
                bob = 1.0F;
            }
        }
        poseStack.translate(0.5F, 1.1125F + bob / 5.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(
                blockEntity.getBlockPos().hashCode() + (float) (Blaze3D.getTime() * 45.0)));
        this.itemRenderer.renderStatic(stack, ItemDisplayContext.GROUND, 0xF000F0, packedOverlay,
                poseStack, bufferSource, blockEntity.getLevel(), 0);
        poseStack.popPose();
    }

    /** 与原作 endinglib 的 IN_OUT_QUINT 缓动等价。 */
    private static float easeInOutQuint(float t) {
        return t < 0.5F ? 16.0F * t * t * t * t * t
                : 1.0F - (float) Math.pow(-2.0F * t + 2.0F, 5.0) / 2.0F;
    }

    /** 与原作 endinglib 的 IN_OUT_EXPO 缓动等价。 */
    private static float easeInOutExpo(float t) {
        if (t <= 0.0F) {
            return 0.0F;
        }
        if (t >= 1.0F) {
            return 1.0F;
        }
        return t < 0.5F
                ? (float) Math.pow(2.0F, 20.0F * t - 10.0F) / 2.0F
                : (2.0F - (float) Math.pow(2.0F, -20.0F * t + 10.0F)) / 2.0F;
    }
}
