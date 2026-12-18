package com.goetyrevelation.client.render;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.client.model.KeeperSwordItemModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * 末影守卫剑的上下文差异化外观（对应原作 separate_transforms）：
 * 物品栏使用平面图标 {@code ender_keeper_sword_gui}，
 * 手持使用原作 3D 模型 + 发光层。
 */
public class KeeperSwordItemRenderer extends BlockEntityWithoutLevelRenderer {

    private static final ResourceLocation GUI_MODEL = id("item/ender_keeper_sword_gui");
    private static final ResourceLocation TEXTURE = id("textures/item/combat/keeper_sword.png");

    private KeeperSwordItemModel model;

    public KeeperSwordItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext context,
            @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource,
            int packedLight, int packedOverlay) {
        Minecraft minecraft = Minecraft.getInstance();
        if (context == ItemDisplayContext.GUI) {
            BakedModel baked = minecraft.getModelManager()
                    .getModel(ModelResourceLocation.standalone(GUI_MODEL));
            boolean leftHand = false;
            boolean flatLighting = !baked.usesBlockLight();
            if (flatLighting) {
                com.mojang.blaze3d.platform.Lighting.setupForFlatItems();
            }
            poseStack.pushPose();
            poseStack.translate(0.5F, 0.5F, 0.5F);
            minecraft.getItemRenderer().render(stack, context, leftHand, poseStack, bufferSource,
                    packedLight, packedOverlay, baked);
            poseStack.popPose();
            if (flatLighting) {
                if (bufferSource instanceof MultiBufferSource.BufferSource buffer) {
                    buffer.endBatch();
                }
                com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
            }
            return;
        }
        if (this.model == null) {
            this.model = new KeeperSwordItemModel(
                    minecraft.getEntityModels().bakeLayer(KeeperSwordItemModel.LAYER_LOCATION));
        }
        boolean firstPerson = context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                || context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        if (firstPerson) {
            // 模型原点在实体手部坐标系（y=24px），剑身近 3 格；第一人称直接在原点绘制会贴脸成“巨柱”。
            // 把握把抬回物品原点并前倾，让剑身伸向画面外而不是竖着占满屏幕。
            poseStack.translate(context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? -0.25F : 0.25F,
                    0.35F, -0.05F);
            poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-25.0F));
            poseStack.scale(0.5F, 0.5F, 0.5F);
        }
        VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(bufferSource,
                RenderType.entityCutoutNoCull(TEXTURE), true, stack.hasFoil());
        this.model.renderToBuffer(poseStack, consumer, packedLight, packedOverlay, 0xFFFFFFFF);
        // 发光层改用本体贴图的低透明度自发光，避免 extra 贴图出现大块品红色
        VertexConsumer glow = ItemRenderer.getFoilBufferDirect(bufferSource,
                RenderType.entityTranslucentEmissive(TEXTURE), true, stack.hasFoil());
        this.model.renderToBuffer(poseStack, glow, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                0x22FFFFFF);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, path);
    }
}
