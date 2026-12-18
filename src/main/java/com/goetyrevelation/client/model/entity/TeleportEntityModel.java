package com.goetyrevelation.client.model.entity;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.entity.TeleportEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 传送标记的 3D 模型（原作 {@code TeleportEntityModel}）。
 * <p>
 * 原作只有一个 {@code main} 骨部：{@code texOffs(0, 16)} 的 17×14×17 方块，
 * 整体位于 y=17 的锚点上，配合半透明渲染形成缓慢自转的传送立方。
 */
public class TeleportEntityModel extends EntityModel<TeleportEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "teleport_entity"), "main");

    private final ModelPart main;

    public TeleportEntityModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.main = root.getChild("main");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("main",
                CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(-8.5F, -6.5F, -8.5F, 17.0F, 14.0F, 17.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 17.0F, 0.0F));
        return LayerDefinition.create(mesh, 16, 16);
    }

    @Override
    public void setupAnim(TeleportEntity entity, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
        this.main.yRot = ageInTicks * 0.15F;
        this.main.xRot = Mth.sin(ageInTicks * 0.1F) * 0.08F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
            com.mojang.blaze3d.vertex.VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        this.main.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
