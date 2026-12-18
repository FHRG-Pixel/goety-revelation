package com.goetyrevelation.mixin;

import com.Polarice3.Goety.client.render.ApostleRenderer;
import com.Polarice3.Goety.client.render.CultistRenderer;
import com.Polarice3.Goety.client.render.model.CultistModel;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.goetyrevelation.client.render.ApostleTextures;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 阿波利昂外观（对应原作 revelationfix 的 {@code ApostleRendererMixin}）。
 * <p>
 * 贴图按 manba / 下界 / 主世界三路分流；末日状态下叠加多个偏移幻影并强制本体可见。
 */
@Mixin(ApostleRenderer.class)
public abstract class ApostleRendererMixin extends CultistRenderer<Apostle> {

    protected ApostleRendererMixin(EntityRendererProvider.Context context, CultistModel<Apostle> model, float shadow) {
        super(context, model, shadow);
    }

    @Inject(method = "getTextureLocation(Lcom/Polarice3/Goety/common/entities/boss/Apostle;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void revelation$setTexture(Apostle entity, CallbackInfoReturnable<ResourceLocation> cir) {
        if (((ApollyonAbilityHelper) entity).allTitlesApostle_1_20_1$isApollyon()) {
            cir.setReturnValue(ApostleTextures.base(entity.isSecondPhase(), entity.isInNether()));
        }
    }

    @Inject(method = "render(Lcom/Polarice3/Goety/common/entities/boss/Apostle;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void revelation$renderIllusions(Apostle entity, float entityYaw, float partialTicks, PoseStack poseStack,
                                            MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        ApollyonAbilityHelper helper = (ApollyonAbilityHelper) entity;
        if (entity.isDeadOrDying() || entity.isRemoved()) {
            return;
        }
        if (!helper.allTitlesApostle_1_20_1$isApollyon() || !revelation$isDoomed(entity)) {
            return;
        }
        ci.cancel();
        boolean wasInvisible = entity.isInvisible();
        if (wasInvisible) {
            entity.setInvisible(false);
        }
        try {
            if (!helper.illusionMode()) {
                super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
                return;
            }
            Vec3[] offsets = helper.getIllusionOffsets(partialTicks);
            float bob = this.getBob(entity, partialTicks);
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
            for (int i = 0; i < offsets.length; i++) {
                poseStack.pushPose();
                poseStack.translate(
                        offsets[i].x + Mth.cos((float) i + bob * 0.5F) * 0.025D,
                        offsets[i].y + Mth.cos((float) i + bob * 0.75F) * 0.0125D,
                        offsets[i].z + Mth.cos((float) i + bob * 0.7F) * 0.025D);
                super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
                poseStack.popPose();
            }
        } finally {
            if (wasInvisible) {
                entity.setInvisible(true);
            }
        }
    }

    /** 原作 {@code SafeClass.isDoom}：二阶段、下界且血量不超过 1/14。 */
    private static boolean revelation$isDoomed(Apostle entity) {
        return entity.isSecondPhase() && entity.isInNether()
                && entity.getHealth() / entity.getMaxHealth() <= 0.071428575F;
    }
}
