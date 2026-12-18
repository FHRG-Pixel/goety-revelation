package com.goetyrevelation.client.render.curio;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.client.model.curio.ApollyonHatModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * 亚波伦之帽的 Curios 渲染器（移植自原作 {@code ApollyonHatRenderer}）。
 * <p>
 * 主世界/末地使用 {@code apollyon.png}，下界使用 {@code apollyon_second.png}。
 */
public final class ApollyonHatCurioRenderer implements ICurioRenderer {

    private static final ResourceLocation TEXTURE = texture("apollyon.png");
    private static final ResourceLocation NETHER_TEXTURE = texture("apollyon_second.png");

    private static ApollyonHatModel model;

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE,
                "textures/entity/apollyon/" + name);
    }

    private static ApollyonHatModel model() {
        if (model == null) {
            model = new ApollyonHatModel(
                    Minecraft.getInstance().getEntityModels().bakeLayer(ApollyonHatModel.LAYER));
        }
        return model;
    }

    public static void clearModel() {
        model = null;
    }

    private static ResourceLocation textureFor(LivingEntity wearer) {
        return wearer.level().dimension() == Level.NETHER ? NETHER_TEXTURE : TEXTURE;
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
                || !(renderLayerParent.getModel() instanceof HumanoidModel<?>)) {
            return;
        }
        ApollyonHatModel hat = model();
        ICurioRenderer.followHeadRotations(wearer, hat.head);
        hat.renderToBuffer(poseStack, buffer.getBuffer(hat.renderType(textureFor(wearer))), light,
                OverlayTexture.NO_OVERLAY, -1);
    }
}
