package com.goetyrevelation.client.layer;

import com.goetyrevelation.client.model.entity.OdamaneHaloModel;
import com.goetyrevelation.util.ATAHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.Util;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 终末之环的玩家渲染层。
 * <p>
 * 对应原作 {@code OdamaneHaloLayer}：跟随玩家头部摆放模型，翼部骨部按
 * 90°/秒匀速旋转（左右同向、上下反向），中间大环做 1px 上下浮动；
 * 以 {@code entityCutoutNoCull} + 全亮光照绘制 64×64 的 {@code halo_the_end.png}。
 * 原作在着色器包下还有一遍 emissive 亮边，这里省略以免出现叠色发糊。
 */
public class OdamaneHaloLayer<M extends PlayerModel<AbstractClientPlayer>>
        extends RenderLayer<AbstractClientPlayer, M> {

    // 注意：资源命名空间是 DATA_NAMESPACE(goety_revelation)，不是 MOD_ID(goetyrevelation)
    private static final ResourceLocation HALO_TEX = ResourceLocation.fromNamespaceAndPath(
            com.goetyrevelation.GoetyRevelation.DATA_NAMESPACE,
            "textures/entity/player/halo_the_end.png");

    private final OdamaneHaloModel model;

    public OdamaneHaloLayer(RenderLayerParent<AbstractClientPlayer, M> parent, EntityModelSet models) {
        super(parent);
        this.model = new OdamaneHaloModel(models.bakeLayer(OdamaneHaloModel.LAYER), true);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (player.isInvisible() || !ATAHelper.hasOdamane(player)) {
            return;
        }
        // 原作：(sin(玩家名长度) * 3201123 + 时间 * 90) 度，每 90° 折合 1.5708 弧度
        float phase = (Mth.sin((float) player.getName().getString().length()) * 3201123.0F
                + (float) (Util.getMillis() * 0.09D)) * 0.017453292F;

        poseStack.pushPose();
        // 头部骨部本身没有位移/旋转（原作同样不随头部俯仰），只借用它的坐标层级
        this.model.head.translateAndRotate(poseStack);
        this.model.Halo.translateAndRotate(poseStack);
        poseStack.translate(0.0D, 0.0D, -0.5D);

        this.model.bone2.zRot = phase;
        this.model.bone3.zRot = phase;
        this.model.bone4.zRot = -phase;
        this.model.bone5.zRot = -phase;
        this.model.bone.y = Mth.sin(phase) + 1.0F;

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(HALO_TEX));
        this.model.Halo.render(poseStack, vertexConsumer, 0xF000F0, OverlayTexture.NO_OVERLAY);

        poseStack.popPose();
    }
}
