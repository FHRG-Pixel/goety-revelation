package com.goetyrevelation.client.model.curio;

import com.Polarice3.Goety.client.render.model.ApostleModel;
import com.goetyrevelation.GoetyRevelation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * 亚波伦之帽的佩戴模型。
 * <p>
 * 移植自原作 RevelationFix 的 {@code ApollyonHatModel}：直接复用 Goety 使徒模型的
 * 头部与帽体（{@code head/hat2}），渲染时跟随头部旋转并上抬 0.065625 格。
 */
public class ApollyonHatModel extends Model {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "apollyon_hat"), "main");

    private static final float HEAD_LIFT = 0.065625F;

    public final ModelPart head;
    private final ModelPart hat;

    public ApollyonHatModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.head = root.getChild("head");
        this.hat = this.head.getChild("hat2");
    }

    public static LayerDefinition createBodyLayer() {
        return ApostleModel.createBodyLayer();
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight,
                               int packedOverlay, int color) {
        poseStack.pushPose();
        this.head.translateAndRotate(poseStack);
        poseStack.translate(0.0F, HEAD_LIFT, 0.0F);
        this.hat.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        poseStack.popPose();
    }
}
