package com.goetyrevelation.client.model.armor;

import com.goetyrevelation.GoetyRevelation;
import java.util.List;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/**
 * 蜘蛛护甲的自定义人形模型（128×128 UV）。
 * <p>
 * 移植自原作 RevelationFix 的 {@code SpiderArmorModel}：原版人形层按 64×32 采样，
 * 而蜘蛛护甲贴图为 128×128 且带独立 UV 区（外层胸甲、内层护腿、牙形平面），
 * 因此原作改用自定义 {@link LayerDefinition} 并按槽位切换可见部件。
 */
public class SpiderArmorModel extends HumanoidModel<LivingEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "spider_armor"), "main");

    public final ModelPart body_1;
    public final ModelPart body_2;
    public final ModelPart right_leg_1;
    public final ModelPart left_leg_1;
    public final ModelPart right_leg_2;
    public final ModelPart left_leg_2;

    public SpiderArmorModel(ModelPart root) {
        super(root);
        this.body_1 = root.getChild("body_1");
        this.body_2 = root.getChild("body_2");
        this.right_leg_1 = root.getChild("right_leg_1");
        this.left_leg_1 = root.getChild("left_leg_1");
        this.right_leg_2 = root.getChild("right_leg_2");
        this.left_leg_2 = root.getChild("left_leg_2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(1.0F), 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.0F))
                .texOffs(32, 0).addBox(-4.0F, -6.5F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.5F)),
                PartPose.ZERO);
        PartDefinition body1 = root.addOrReplaceChild("body_1", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.01F)),
                PartPose.ZERO);
        body1.addOrReplaceChild("Fang_r1", CubeListBuilder.create()
                .texOffs(1, 65).addBox(-2.0F, -16.0F, 9.0F, 15.0F, 24.0F, 0.001F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(6.0F, 8.0F, -5.0F, 0.0F, -0.3927F, 0.0F));
        body1.addOrReplaceChild("Fang_r2", CubeListBuilder.create()
                .texOffs(1, 65).mirror().addBox(-13.0F, -16.0F, 9.0F, 15.0F, 24.0F, 0.001F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-6.0F, 8.0F, -5.0F, 0.0F, 0.3927F, 0.0F));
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
                .texOffs(16, 47).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.51F)),
                PartPose.ZERO);
        root.addOrReplaceChild("right_leg_2", CubeListBuilder.create()
                .texOffs(0, 47).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.5F)),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg_2", CubeListBuilder.create()
                .texOffs(0, 47).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.5F)),
                PartPose.offset(1.9F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /**
     * 每次渲染前同步姿势与部件可见性。
     * <p>
     * 原版 {@code HumanoidArmorLayer} 只把姿势/可见性复制给原版 7 个部件，
     * 自定义部件需手动从 {@code original} 拷贝（与原作一致）。箱子/护腿的可见性按槽位切换：
     * 胸甲 → 外层胸甲；护腿 → 内层胸腹与护腿；靴子 → 外层腿。
     */
    public void prepare(HumanoidModel<?> original, EquipmentSlot slot) {
        this.body_1.copyFrom(original.body);
        this.body_2.copyFrom(original.body);
        this.right_leg_1.copyFrom(original.rightLeg);
        this.left_leg_1.copyFrom(original.leftLeg);
        this.right_leg_2.copyFrom(original.rightLeg);
        this.left_leg_2.copyFrom(original.leftLeg);
        this.body_1.visible = slot == EquipmentSlot.CHEST;
        this.body_2.visible = slot == EquipmentSlot.LEGS;
        this.right_leg_2.visible = slot == EquipmentSlot.LEGS;
        this.left_leg_2.visible = slot == EquipmentSlot.LEGS;
        this.right_leg_1.visible = slot == EquipmentSlot.FEET;
        this.left_leg_1.visible = slot == EquipmentSlot.FEET;
        this.head.visible = slot == EquipmentSlot.HEAD;
        this.hat.visible = slot == EquipmentSlot.HEAD;
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return List.of(this.head);
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return List.of(this.body_1, this.rightArm, this.leftArm, this.right_leg_1, this.left_leg_1,
                this.body_2, this.right_leg_2, this.left_leg_2, this.hat);
    }
}
