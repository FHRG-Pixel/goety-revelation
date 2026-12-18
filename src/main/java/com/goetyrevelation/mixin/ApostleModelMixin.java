package com.goetyrevelation.mixin;

import com.Polarice3.Goety.client.render.model.ApostleModel;
import com.Polarice3.Goety.client.render.model.CultistModel;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.utils.MobUtil;
import com.goetyrevelation.client.render.ApostleTextures;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 阿波利昂的帽子/面罩显示规则：隐藏普通帽子，二阶段保留第二层帽子。
 */
@Mixin(ApostleModel.class)
public class ApostleModelMixin<T extends Apostle> extends CultistModel<T> {

    @Shadow
    public ModelPart hat2;

    public ApostleModelMixin(ModelPart part) {
        super(part);
    }

    @Inject(method = "setupAnim(Lcom/Polarice3/Goety/common/entities/boss/Apostle;FFFFF)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void revelation$hatVisible(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                                       float netHeadYaw, float headPitch, CallbackInfo ci) {
        ci.cancel();
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.nose.visible = !entity.isSecondPhase() && !(((ApollyonAbilityHelper) entity).allTitlesApostle_1_20_1$isApollyon()
                && ApostleTextures.manbaDay());
        this.hat.visible = false;
        this.hat2.visible = ((ApollyonAbilityHelper) entity).allTitlesApostle_1_20_1$isApollyon()
                || !entity.isSecondPhase() || !MobUtil.healthIsHalved(entity);
    }
}
