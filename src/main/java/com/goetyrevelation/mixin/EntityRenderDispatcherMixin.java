package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 对应原作 {@code EntityRenderDispatcherMixin#cancelApollyoDoomBox}：
 * 下界末日幻影期间取消本体碰撞箱绘制，避免 5 个副本共用一个判定框而穿帮。
 */
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {

    @Inject(method = "renderHitbox", at = @At("HEAD"), cancellable = true)
    private static void revelation$cancelDoomHitbox(PoseStack poseStack, VertexConsumer consumer,
            Entity entity, float partialTicks, float red, float green, float blue, CallbackInfo ci) {
        if (entity instanceof Apostle apostle) {
            ApollyonAbilityHelper helper = (ApollyonAbilityHelper) apostle;
            if (helper.allTitlesApostle_1_20_1$isApollyon()
                    && apostle.isSecondPhase()
                    && apostle.isInNether()
                    && apostle.getHealth() / apostle.getMaxHealth() <= 0.071428575F
                    && helper.illusionMode()) {
                ci.cancel();
            }
        }
    }
}
