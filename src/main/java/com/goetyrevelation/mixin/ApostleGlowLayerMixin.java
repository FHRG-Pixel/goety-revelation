package com.goetyrevelation.mixin;

import com.Polarice3.Goety.client.render.ModRenderType;
import com.Polarice3.Goety.client.render.model.CultistModel;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.goetyrevelation.client.render.ApostleTextures;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FastColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 阿波利昂专属发光层：发光贴图跟随当前选中的那套基础贴图（manba / 下界 / 主世界）。
 */
@Mixin(targets = "com.Polarice3.Goety.client.render.ApostleRenderer$ApostleGlowLayer", remap = false)
public abstract class ApostleGlowLayerMixin extends RenderLayer<Apostle, CultistModel<Apostle>> {

    public ApostleGlowLayerMixin(RenderLayerParent<Apostle, CultistModel<Apostle>> parent) {
        super(parent);
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private void revelation$apollyonGlow(PoseStack poseStack, MultiBufferSource bufferSource,
            int packedLight, Apostle apostle, float limbSwing, float limbSwingAmount, float partialTicks,
            float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (apostle.isDeadOrDying()) {
            return;
        }
        if (apostle instanceof ApollyonAbilityHelper helper
                && helper.allTitlesApostle_1_20_1$isApollyon()) {
            RenderType renderType = ModRenderType.wraith(
                    ApostleTextures.glow(apostle.isSecondPhase(), apostle.isInNether()));
            VertexConsumer consumer = bufferSource.getBuffer(renderType);
            this.getParentModel().renderToBuffer(poseStack, consumer, 0xF00000,
                    OverlayTexture.NO_OVERLAY, FastColor.ARGB32.color(38, 255, 255, 255));
            ci.cancel();
        }
    }
}
