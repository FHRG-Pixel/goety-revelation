package com.goetyrevelation.client.render;

import com.goetyrevelation.GoetyRevelation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * 天启长弓的上下文差异化外观：
 * <p>
 * 物品栏（GUI/展示框）使用竖直图标 {@code bow_of_revelation_icon}，
 * 手持时使用原作的斜置长弓模型 {@code bow_of_revelation}（含拉弓帧）。
 */
public class BowOfRevelationItemRenderer extends BlockEntityWithoutLevelRenderer {

    private static final ResourceLocation ICON_MODEL = id("item/bow_of_revelation_icon");
    private static final ResourceLocation HELD_MODEL = id("item/bow_of_revelation_held");
    private static final ResourceLocation PULLING_0 = id("item/bow_of_revelation_pulling_0");
    private static final ResourceLocation PULLING_1 = id("item/bow_of_revelation_pulling_1");
    private static final ResourceLocation PULLING_2 = id("item/bow_of_revelation_pulling_2");
    private static final ResourceLocation PULLING_FULL = id("item/bow_of_revelation_pulling_full");

    public BowOfRevelationItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel model = minecraft.getModelManager().getModel(ModelResourceLocation.standalone(
                context == ItemDisplayContext.GUI ? ICON_MODEL : heldModel(stack)));
        boolean leftHand = context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        // 物品栏图标是平面模型，需切换为平面光照，避免被 3D 方向光压暗
        boolean flatLighting = context == ItemDisplayContext.GUI && !model.usesBlockLight();
        if (flatLighting) {
            com.mojang.blaze3d.platform.Lighting.setupForFlatItems();
        }
        poseStack.pushPose();
        // 外层已平移 -0.5，这里抵消后交给标准物品渲染重新应用模型变换
        poseStack.translate(0.5F, 0.5F, 0.5F);
        minecraft.getItemRenderer().render(stack, context, leftHand, poseStack, bufferSource,
                packedLight, packedOverlay, model);
        poseStack.popPose();
        if (flatLighting) {
            // 批量顶点要先绘制，再恢复 3D 光照，否则平面图标仍会被压暗
            if (bufferSource instanceof MultiBufferSource.BufferSource buffer) {
                buffer.endBatch();
            }
            com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        }
    }

    /** 本地玩家拉弓时按蓄力秒数选择拉弓帧（与原作模型 overrides 一致）。 */
    private static ResourceLocation heldModel(ItemStack stack) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isUsingItem()) {
            return HELD_MODEL;
        }
        // 渲染管线传入的 stack 通常不是 getUseItem() 的同一实例，按物品与组件比较
        if (!ItemStack.isSameItemSameComponents(player.getUseItem(), stack)) {
            return HELD_MODEL;
        }
        float pull = player.getTicksUsingItem() / 20.0F;
        if (pull >= 3.5F) {
            return PULLING_FULL;
        }
        if (pull >= 0.5F) {
            return PULLING_2;
        }
        if (pull >= 0.361F) {
            return PULLING_1;
        }
        return pull > 0.0F ? PULLING_0 : HELD_MODEL;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, path);
    }
}
