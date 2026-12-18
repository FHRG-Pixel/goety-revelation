package com.goetyrevelation.client.render;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.item.EquipmentAppearance;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * 冈格尼尔的上下文差异化外观（对应原作 separate_transforms）：
 * <p>
 * 物品栏/展示框使用平面图标（{@code gungnir_gui}），
 * 手持与投掷物使用 Blockbench 立体长枪模型（{@code gungnir_normal}）。
 * 装备外观组件为转化态时改用 {@code transform/} 下的对应模型。
 */
public class GungnirItemRenderer extends BlockEntityWithoutLevelRenderer {

    private final ResourceLocation guiModel;
    private final ResourceLocation guiModelTransformed;
    private final ResourceLocation baseModel;
    private final ResourceLocation baseModelTransformed;

    public GungnirItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        this.guiModel = id("item/gungnir_gui");
        this.guiModelTransformed = id("item/transform/gungnir_gui");
        this.baseModel = id("item/gungnir_normal");
        this.baseModelTransformed = id("item/transform/gungnir_normal");
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean transformed = EquipmentAppearance.isTransformed(stack);
        ResourceLocation modelId;
        if (context == ItemDisplayContext.GUI) {
            modelId = transformed ? this.guiModelTransformed : this.guiModel;
        } else {
            modelId = transformed ? this.baseModelTransformed : this.baseModel;
        }
        BakedModel model = minecraft.getModelManager().getModel(ModelResourceLocation.standalone(modelId));
        boolean leftHand = context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        // 物品栏图标是平面模型，需切换为平面光照；builtin/entity 外层模型默认按 3D 光照，
        // 否则图标会被方向光压暗约一半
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
            // 物品是批量绘制，必须先把这批顶点画出去，否则恢复 3D 光照后
            // 真正 flush 时仍会用 3D 光照，图标依旧偏暗
            if (bufferSource instanceof MultiBufferSource.BufferSource buffer) {
                buffer.endBatch();
            }
            com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        }
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, path);
    }
}
