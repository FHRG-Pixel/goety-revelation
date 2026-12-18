package com.goetyrevelation.client.render.curio;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.client.model.curio.ApollyonRobeModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * 亚波伦长袍的 Curios 渲染器（移植自原作 {@code ApollyonRobeRenderer}）。
 * <p>
 * 主世界/末地使用 {@code apollyon_robe_normal.png}，下界使用 {@code apollyon_robe_nether.png}；
 * 渲染前把穿戴者躯干/双臂的姿势复制到长袍模型上。
 */
public final class ApollyonRobeCurioRenderer implements ICurioRenderer {

    private static final ResourceLocation NORMAL = texture("apollyon_robe_normal.png");
    private static final ResourceLocation NETHER = texture("apollyon_robe_nether.png");

    private static ApollyonRobeModel model;

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE,
                "textures/models/curio/" + name);
    }

    private static ApollyonRobeModel model() {
        if (model == null) {
            model = new ApollyonRobeModel(
                    Minecraft.getInstance().getEntityModels().bakeLayer(ApollyonRobeModel.LAYER));
        }
        return model;
    }

    public static void clearModel() {
        model = null;
    }

    private static ResourceLocation textureFor(LivingEntity wearer) {
        return wearer.level().dimension() == Level.NETHER ? NETHER : NORMAL;
    }

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext slotContext,
                                                                          PoseStack poseStack,
                                                                          RenderLayerParent<T, M> renderLayerParent,
                                                                          MultiBufferSource buffer, int light,
                                                                          float limbSwing, float limbSwingAmount,
                                                                          float partialTicks, float ageInTicks,
                                                                          float netHeadYaw, float headPitch) {
        LivingEntity wearer = slotContext.entity();
        if (!slotContext.visible() || wearer.isInvisible()
                || !(renderLayerParent.getModel() instanceof HumanoidModel<?> parent)) {
            return;
        }
        boolean slim = wearer instanceof AbstractClientPlayer player
                && player.getSkin().model() == PlayerSkin.Model.SLIM;
        ApollyonRobeModel robe = model();
        robe.copyWearerPose(parent, slim);
        VertexConsumer vertices = ItemRenderer.getArmorFoilBuffer(buffer,
                robe.renderType(textureFor(wearer)), stack.hasFoil());
        robe.renderToBuffer(poseStack, vertices, light, OverlayTexture.NO_OVERLAY, -1);
    }
}
