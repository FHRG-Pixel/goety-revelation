package com.goetyrevelation.client.model.curio;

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
import net.minecraft.world.entity.LivingEntity;

/**
 * 亚波伦长袍的佩戴模型。
 * <p>
 * 移植自原作 RevelationFix 的 {@code ApollyonRobeModel}：长袍本体挂在躯干上，
 * 袖管挂在双臂枢轴上，并按玩家皮肤模型（经典/纤细）切换袖管几何。
 */
public class ApollyonRobeModel extends HumanoidModel<LivingEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "apollyon_robe"), "main");

    public final ModelPart robe;
    private final ModelPart rightSleeve;
    private final ModelPart leftSleeve;
    private final ModelPart rightSlimSleeve;
    private final ModelPart leftSlimSleeve;

    public ApollyonRobeModel(ModelPart root) {
        super(root);
        this.robe = root.getChild("robe_layer");
        this.rightSleeve = this.rightArm.getChild("sleeve");
        this.leftSleeve = this.leftArm.getChild("sleeve");
        this.rightSlimSleeve = this.rightArm.getChild("slim_sleeve");
        this.leftSlimSleeve = this.leftArm.getChild("slim_sleeve");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("robe_layer", CubeListBuilder.create()
                .texOffs(0, 38)
                .addBox(-4.0F, 0.0F, -3.0F, 8.0F, 18.0F, 6.0F, new CubeDeformation(0.125F, 0.125F, -0.5F))
                .texOffs(29, 45)
                .addBox(-4.0F, 0.0F, -2.5F, 8.0F, 12.0F, 1.0F, new CubeDeformation(0.1F, 0.1F, -0.3F)),
                PartPose.ZERO);
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        CubeDeformation sleeve = new CubeDeformation(0.3F);
        rightArm.addOrReplaceChild("sleeve", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F, sleeve), PartPose.ZERO);
        leftArm.addOrReplaceChild("sleeve", CubeListBuilder.create()
                .texOffs(0, 0).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F, sleeve), PartPose.ZERO);
        rightArm.addOrReplaceChild("slim_sleeve", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2.0F, -2.0F, -2.0F, 3.0F, 9.0F, 4.0F, sleeve), PartPose.ZERO);
        leftArm.addOrReplaceChild("slim_sleeve", CubeListBuilder.create()
                .texOffs(0, 16).mirror().addBox(-1.0F, -2.0F, -2.0F, 3.0F, 9.0F, 4.0F, sleeve), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** 同步穿戴者姿势与可见性，并只在对应皮肤模型下显示一套袖管。 */
    public void copyWearerPose(HumanoidModel<?> source, boolean slim) {
        // EntityModel 默认 young = true；若不清掉，AgeableListModel 会走幼年分支把整件袍子下移 24px
        this.young = false;
        this.crouching = source.crouching;
        this.robe.copyFrom(source.body);
        this.rightArm.copyFrom(source.rightArm);
        this.leftArm.copyFrom(source.leftArm);
        this.robe.visible = source.body.visible;
        this.rightArm.visible = source.rightArm.visible;
        this.leftArm.visible = source.leftArm.visible;
        this.leftSleeve.visible = !slim;
        this.rightSleeve.visible = this.leftSleeve.visible;
        this.rightSlimSleeve.visible = slim;
        this.leftSlimSleeve.visible = slim;
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return List.of();
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return List.of(this.robe, this.rightArm, this.leftArm);
    }
}
