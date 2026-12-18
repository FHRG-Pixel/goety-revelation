package com.goetyrevelation.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/**
 * 末影守卫剑的 3D 模型（移植自原作 {@code KeeperSwordItemModel}）。
 */
public class KeeperSwordItemModel extends EntityModel<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "keeper_sword"), "main");

    private final ModelPart sword;

    public KeeperSwordItemModel(ModelPart root) {
        this.sword = root.getChild("sword");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition sword = partdefinition.addOrReplaceChild("sword", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        PartDefinition swordRot = sword.addOrReplaceChild("sword_rot", CubeListBuilder.create(),
                PartPose.offsetAndRotation(1.0F, 0.0F, 9.2207F, 1.5708F, 0.0F, -1.5708F));
        PartDefinition blade = swordRot.addOrReplaceChild("blade", CubeListBuilder.create()
                .texOffs(0, 10).addBox(-4.0F, -29.0F, -23.5F, 8.0F, 28.0F, 1.0F, CubeDeformation.NONE)
                .texOffs(0, 47).addBox(-4.5F, -1.0F, -24.0F, 9.0F, 16.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -29.0F, 24.0F));
        PartDefinition edge = blade.addOrReplaceChild("edge", CubeListBuilder.create()
                .texOffs(38, 10).addBox(-3.5F, -12.0F, -0.5F, 7.0F, 24.0F, 1.0F, new CubeDeformation(0.005F)),
                PartPose.offset(0.0F, -41.0F, -23.0F));
        PartDefinition tip = edge.addOrReplaceChild("tip", CubeListBuilder.create(),
                PartPose.offset(11.0F, -3.5F, 0.0F));
        tip.addOrReplaceChild("cube_r1", CubeListBuilder.create()
                .texOffs(68, 7).addBox(-2.5F, -2.5F, -0.5F, 5.0F, 5.0F, 1.0F, new CubeDeformation(0.007F)),
                PartPose.offsetAndRotation(-11.0F, -8.5F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition handle = swordRot.addOrReplaceChild("handle", CubeListBuilder.create(),
                PartPose.offset(0.0F, -6.0F, 1.0F));
        PartDefinition guard = handle.addOrReplaceChild("guard", CubeListBuilder.create()
                .texOffs(23, 47).addBox(-4.0F, -4.0F, -2.5F, 8.0F, 8.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        guard.addOrReplaceChild("cube_r2", CubeListBuilder.create()
                .texOffs(68, 21).addBox(-2.5F, -2.5F, -0.5F, 5.0F, 5.0F, 1.0F, CubeDeformation.NONE)
                .texOffs(68, 14).addBox(-2.5F, -2.5F, -6.5F, 5.0F, 5.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.0F, 0.0F, 0.7854F));
        guard.addOrReplaceChild("cube_r3", CubeListBuilder.create()
                .texOffs(50, 47).addBox(-8.0F, -16.0F, 0.0F, 10.0F, 16.0F, 0.0F, CubeDeformation.NONE)
                .texOffs(19, 10).addBox(-1.5F, -16.0F, -4.5F, 0.0F, 16.0F, 9.0F, CubeDeformation.NONE)
                .texOffs(23, 61).addBox(-3.0F, -10.0F, -1.5F, 3.0F, 10.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(4.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.3927F));
        guard.addOrReplaceChild("cube_r4", CubeListBuilder.create()
                .texOffs(19, 36).addBox(-16.0F, -8.0F, 0.0F, 16.0F, 10.0F, 0.0F, CubeDeformation.NONE)
                .texOffs(0, 0).addBox(-16.0F, -1.5F, -4.5F, 16.0F, 0.0F, 9.0F, CubeDeformation.NONE)
                .texOffs(51, 0).addBox(-10.0F, -3.0F, -1.5F, 10.0F, 3.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(2.0F, 4.0F, 0.0F, 0.0F, 0.0F, -0.3927F));
        handle.addOrReplaceChild("hilt", CubeListBuilder.create()
                .texOffs(55, 7).addBox(5.5F, 5.0F, -3.0F, 3.0F, 14.0F, 3.0F, CubeDeformation.NONE)
                .texOffs(55, 25).addBox(5.5F, 5.0F, -3.0F, 3.0F, 14.0F, 3.0F, new CubeDeformation(0.25F)),
                PartPose.offset(-7.0F, -10.0F, 1.5F));
        PartDefinition pommel = handle.addOrReplaceChild("pommel", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        pommel.addOrReplaceChild("cube_r5", CubeListBuilder.create()
                .texOffs(62, 64).addBox(0.0F, 0.0F, 0.0F, 0.0F, 12.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 7.25F, -2.0F, -0.3927F, 0.0F, 0.0F));
        pommel.addOrReplaceChild("cube_r6", CubeListBuilder.create()
                .texOffs(53, 64).addBox(0.0F, 0.0F, -4.0F, 0.0F, 12.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 7.25F, 2.0F, 0.3927F, 0.0F, 0.0F));
        pommel.addOrReplaceChild("cube_r7", CubeListBuilder.create()
                .texOffs(0, 40).addBox(2.0F, -2.0F, -1.0F, 5.0F, 4.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(0, 66).addBox(-2.0F, 2.0F, -1.0F, 4.0F, 5.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(36, 64).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer,
            int packedLight, int packedOverlay, int color) {
        this.sword.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
