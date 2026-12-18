package com.goetyrevelation.client;

import com.Polarice3.Goety.client.render.model.ApostleModel;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.util.RendererUtils;
import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/**
 * 下界阿波利昂死亡特效：环绕尸体的旋转红色二十面体线框，先扩张后收缩。
 * 移植自原作 {@code ClientHandler#apollyonDeath}。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ApollyonDeathEffect {

    private ApollyonDeathEffect() {
    }

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Post<Apostle, ApostleModel<Apostle>> event) {
        if (!(event.getEntity() instanceof Apostle apostle)
                || !apostle.isInNether() || !apostle.isDeadOrDying()) {
            return;
        }
        // 演出期间由 ClientDeathPerformance 绘制；这里只负责真正的死亡动画，避免双重提交线框。
        if (((com.goetyrevelation.util.ApollyonAbilityHelper) apostle)
                .revelation$getDeathTimeLeft() > 0) {
            return;
        }
        if (apostle.deathTime > 200) {
            return;
        }
        float partialTick = (float) apostle.deathTime + event.getPartialTick();
        float rawPercent = partialTick < 60.0F ? partialTick / 60.0F
                : (partialTick > 150.0F ? 1.0F - (partialTick - 150.0F) / 50.0F : 1.0F);
        // 原作 Easing.IN_OUT_SINE
        float percent = (float) (-(Math.cos(Math.PI * rawPercent) - 1.0) / 2.0);
        float scale = 8.0F * Math.max(0.0F, percent);

        PoseStack stack = event.getPoseStack();
        MultiBufferSource.BufferSource source = Minecraft.getInstance().renderBuffers().bufferSource();
        stack.pushPose();
        float degrees = (float) Blaze3D.getTime() * 50.0F;
        stack.mulPose(Axis.XP.rotationDegrees(degrees));
        stack.mulPose(Axis.YP.rotationDegrees(degrees));
        stack.mulPose(Axis.ZP.rotationDegrees(degrees));
        RendererUtils.renderRegularIcosahedron(stack, source, scale, 0xF000F0, 0.5411765F, 0.0F, 0.105882354F,
                percent, percent);
        stack.popPose();
    }
}
