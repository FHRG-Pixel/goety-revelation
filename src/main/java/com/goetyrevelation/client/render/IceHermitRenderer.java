package com.goetyrevelation.client.render;

import com.goetyrevelation.client.model.IceHermitModel;
import com.goetyrevelation.entity.IceHermitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * 冰霜隐士渲染器（原作 {@code IceHermitEntityRenderer} 的简化版）。
 */
public class IceHermitRenderer extends MobRenderer<IceHermitEntity, IceHermitModel> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety_revelation", "textures/entity/ice_hermit/ice_hermit.png");

    public IceHermitRenderer(EntityRendererProvider.Context context) {
        super(context, new IceHermitModel(context.bakeLayer(IceHermitModel.LAYER_LOCATION)), 0.5F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull IceHermitEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(@NotNull IceHermitEntity entity, @NotNull PoseStack pose, float partialTick) {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }
}
