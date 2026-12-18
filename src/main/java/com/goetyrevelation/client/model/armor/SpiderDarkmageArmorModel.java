package com.goetyrevelation.client.model.armor;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/**
 * 蜘蛛暗法师护甲的自定义人形模型（128×128 UV）。
 * <p>
 * 移植自原作 RevelationFix 的 {@code SpiderDarkmageArmorModel}：几何与蜘蛛护甲同源，
 * 但胸甲背面多出六片「牙爪」并带呼吸/行走摆动的开合动画。
 */
public class SpiderDarkmageArmorModel extends SpiderArmorModel {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "spider_darkmage_armor"),
            "main");

    public final ModelPart right_fang_0;
    public final ModelPart right_fang_1;
    public final ModelPart right_fang_2;
    public final ModelPart left_fang_0;
    public final ModelPart left_fang_1;
    public final ModelPart left_fang_2;

    public SpiderDarkmageArmorModel(ModelPart root) {
        super(root);
        this.left_fang_0 = this.body_1.getChild("left_fang_0");
        this.left_fang_1 = this.body_1.getChild("left_fang_1");
        this.left_fang_2 = this.body_1.getChild("left_fang_2");
        this.right_fang_0 = this.body_1.getChild("right_fang_0");
        this.right_fang_1 = this.body_1.getChild("right_fang_1");
        this.right_fang_2 = this.body_1.getChild("right_fang_2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = createMesh();
        PartDefinition root = mesh.getRoot();
        PartDefinition body1 = root.addOrReplaceChild("body_1", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.01F)),
                PartPose.ZERO);
        body1.addOrReplaceChild("left_fang_2", CubeListBuilder.create()
                .texOffs(-22, 90).addBox(-7.5F, 0.0F, -11.0F, 15.0F, 0.0F, 22.0F, new CubeDeformation(0.001F)),
                PartPose.offsetAndRotation(9.8806F, 17.0F, 0.2836F, -0.054F, -0.3892F, 0.1415F));
        body1.addOrReplaceChild("left_fang_1", CubeListBuilder.create()
                .texOffs(-22, 90).addBox(-2.0F, 8.0F, -13.35F, 15.0F, 0.0F, 22.0F, new CubeDeformation(0.001F)),
                PartPose.offsetAndRotation(3.9F, 1.0F, 0.35F, 0.0F, -0.6109F, 0.0F));
        body1.addOrReplaceChild("left_fang_0", CubeListBuilder.create()
                .texOffs(-22, 90).addBox(-7.5F, 0.0F, -11.0F, 15.0F, 0.0F, 22.0F, new CubeDeformation(0.001F)),
                PartPose.offsetAndRotation(9.8806F, 1.0F, 0.2836F, 0.054F, -0.3892F, -0.1415F));
        body1.addOrReplaceChild("right_fang_1", CubeListBuilder.create()
                .texOffs(-22, 66).addBox(-13.0F, 8.0F, -13.0F, 15.0F, 0.0F, 22.0F, new CubeDeformation(0.001F)),
                PartPose.offsetAndRotation(-4.0F, 1.0F, 0.0F, 0.0F, 0.6109F, 0.0F));
        body1.addOrReplaceChild("right_fang_2", CubeListBuilder.create()
                .texOffs(-22, 66).addBox(-7.5F, 0.0F, -11.0F, 15.0F, 0.0F, 22.0F, new CubeDeformation(0.001F)),
                PartPose.offsetAndRotation(-9.8467F, 17.0F, 0.257F, -0.054F, 0.3892F, -0.1415F));
        body1.addOrReplaceChild("right_fang_0", CubeListBuilder.create()
                .texOffs(-22, 66).addBox(-7.5F, 0.0F, -11.0F, 15.0F, 0.0F, 22.0F, new CubeDeformation(0.001F)),
                PartPose.offsetAndRotation(-9.8467F, 1.0F, 0.257F, 0.054F, 0.3892F, 0.1415F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(1.0F)),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(1.0F)),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg_1", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(1.0F)),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg_1", CubeListBuilder.create()
                .texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(1.0F)),
                PartPose.offset(1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("body_2", CubeListBuilder.create()
                .texOffs(16, 48).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.51F)),
                PartPose.ZERO);
        root.addOrReplaceChild("right_leg_2", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.5F)),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg_2", CubeListBuilder.create()
                .texOffs(0, 48).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.5F)),
                PartPose.offset(1.9F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** 与 {@link SpiderArmorModel} 相同的人形骨架（头部与四肢的几何在子类中重建）。 */
    private static MeshDefinition createMesh() {
        MeshDefinition mesh = net.minecraft.client.model.HumanoidModel
                .createMesh(new CubeDeformation(1.0F), 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.0F))
                .texOffs(32, 0).addBox(-4.0F, -6.5F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.5F)),
                PartPose.ZERO);
        return mesh;
    }

    /** 牙爪开合：基础张角 + 行走摆动 + 受击闭合（原作 {@code setupAnim} 的简化移植）。 */
    public void animateFangs(LivingEntity entity, float limbSwingAmount) {
        float speed = Math.min(1.0F, limbSwingAmount) * 15.0F * Mth.DEG_TO_RAD;
        this.right_fang_0.yRot = 0.3892F + speed;
        this.left_fang_0.yRot = -this.right_fang_0.yRot;
        this.right_fang_1.yRot = 0.6109F + speed * 1.2F;
        this.left_fang_1.yRot = -this.right_fang_1.yRot;
        this.right_fang_2.yRot = 0.3892F + speed;
        this.left_fang_2.yRot = -this.right_fang_2.yRot;
        this.right_fang_0.zRot = 0.1415F + speed;
        this.left_fang_0.zRot = -this.right_fang_0.zRot;
        this.right_fang_2.zRot = -0.1415F - speed;
        this.left_fang_2.zRot = -this.right_fang_2.zRot;

        if (entity.hurtTime > 0) {
            float center = Math.max(1.0F, entity.hurtDuration * 0.5F);
            float k = entity.hurtTime < center
                    ? entity.hurtTime / center
                    : 1.0F - Math.min(1.0F, (entity.hurtTime - center) / center);
            float radians = k * 1.0471976F;
            this.right_fang_0.yRot -= radians;
            this.right_fang_1.yRot += radians;
            this.right_fang_2.yRot += radians;
            this.left_fang_0.yRot -= radians;
            this.left_fang_1.yRot += radians;
            this.left_fang_2.yRot += radians;
            this.right_fang_0.zRot += radians * 0.2F;
            this.left_fang_0.zRot -= radians * 0.2F;
            this.right_fang_2.zRot += radians * 0.2F;
            this.left_fang_2.zRot -= radians * 0.2F;
        }
    }
}
