package com.goetyrevelation.client.model.entity;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

/**
 * 终末之环（{@code halo_of_the_end}）的佩戴模型。
 * <p>
 * 逐块移植原作 {@code com.mega.revelationfix.common.odamane.client.OdamaneHaloModel}：
 * 以原版 {@link PlayerModel} 的人形网格为底，在 {@code head} 下挂一个 {@code Halo} 骨部
 * （偏移 0,-5,10），其下再挂 5 个骨部：
 * <ul>
 *   <li>{@code bone}：中间 18×18 大环 + 左右延伸臂 + 上下两对小翼，只做上下浮动；</li>
 *   <li>{@code bone2} / {@code bone3}：左右两翼，同向匀速旋转；</li>
 *   <li>{@code bone4} / {@code bone5}：上下两端，反向同速旋转。</li>
 * </ul>
 * 整体翼展 -27.5..27.5 px = 55 px = 3.4375 格，与原作一致。
 */
public class OdamaneHaloModel extends PlayerModel<AbstractClientPlayer> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "halo_of_the_end"), "main");

    public final ModelPart Halo;
    public final ModelPart bone;
    public final ModelPart bone2;
    public final ModelPart bone3;
    public final ModelPart bone4;
    public final ModelPart bone5;

    public OdamaneHaloModel(ModelPart root, boolean slim) {
        super(root, slim);
        this.Halo = this.head.getChild("Halo");
        this.bone = this.Halo.getChild("bone");
        this.bone2 = this.Halo.getChild("bone2");
        this.bone3 = this.Halo.getChild("bone3");
        this.bone4 = this.Halo.getChild("bone4");
        this.bone5 = this.Halo.getChild("bone5");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = PlayerModel.createMesh(CubeDeformation.NONE, true);
        PartDefinition halo = mesh.getRoot().getChild("head").addOrReplaceChild("Halo",
                CubeListBuilder.create(), PartPose.offset(0.0F, -5.0F, 10.0F));

        // 中间大环 + 左右延伸臂 + 上下小翼
        halo.addOrReplaceChild("bone", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-9.0F, -9.0F, 0.0F, 18, 18, 0, new CubeDeformation(0.0F))
                        .texOffs(0, 18).addBox(9.0F, -3.0F, 0.0F, 8, 6, 0, new CubeDeformation(0.0F))
                        .texOffs(16, 18).addBox(-17.0F, -3.0F, 0.0F, 8, 6, 0, new CubeDeformation(0.0F))
                        .texOffs(0, 24).addBox(-1.5F, 9.0F, 0.0F, 4, 6, 0, new CubeDeformation(0.0F))
                        .texOffs(8, 24).addBox(-1.5F, -15.0F, 0.0F, 4, 6, 0, new CubeDeformation(0.0F))
                        .texOffs(8, 24).mirror()
                        .addBox(-2.5F, -15.0F, 0.0F, 4, 6, 0, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(0, 24).mirror()
                        .addBox(-2.5F, 9.0F, 0.0F, 4, 6, 0, new CubeDeformation(0.0F)).mirror(false),
                PartPose.ZERO);

        // 右侧两翼
        PartDefinition bone2 = halo.addOrReplaceChild("bone2", CubeListBuilder.create()
                        .texOffs(16, 31).addBox(20.5F, -1.5F, 0.0F, 7, 3, 0, new CubeDeformation(0.0F)),
                PartPose.ZERO);
        bone2.addOrReplaceChild("cube_r1", CubeListBuilder.create()
                        .texOffs(3, 35).addBox(0.2164F, -0.9763F, 0.0F, 2, 1, 0, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(21.0237F, -0.7836F, 0.0F, 0.0F, 0.0F, -1.789F));
        bone2.addOrReplaceChild("cube_r2", CubeListBuilder.create()
                        .texOffs(5, 34).addBox(-1.0F, 0.0F, 0.0F, 2, 1, 0, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(19.7456F, 1.653F, 0.0F, 0.0F, 0.0F, -1.2654F));
        bone2.addOrReplaceChild("cube_r3", CubeListBuilder.create()
                        .texOffs(1, 34).addBox(1.0F, 19.0F, 0.0F, 2, 1, 0, new CubeDeformation(5.0E-4F)),
                PartPose.offsetAndRotation(1.0F, 2.0F, 0.0F, 0.0F, 0.0F, -1.5708F));

        // 左侧两翼
        PartDefinition bone3 = halo.addOrReplaceChild("bone3", CubeListBuilder.create()
                        .texOffs(16, 31).addBox(-27.5F, -1.5F, 0.0F, 7, 3, 0, new CubeDeformation(0.0F)),
                PartPose.ZERO);
        bone3.addOrReplaceChild("cube_r4", CubeListBuilder.create()
                        .texOffs(7, 35).addBox(-1.0F, 0.0F, 0.0F, 2, 1, 0, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-19.7456F, 1.653F, 0.0F, 0.0F, 0.0F, 1.2654F));
        bone3.addOrReplaceChild("cube_r5", CubeListBuilder.create()
                        .texOffs(1, 36).addBox(-3.0F, 19.0F, 0.0F, 2, 1, 0, new CubeDeformation(5.0E-4F)),
                PartPose.offsetAndRotation(-1.0F, 2.0F, 0.0F, 0.0F, 0.0F, 1.5708F));
        bone3.addOrReplaceChild("cube_r6", CubeListBuilder.create()
                        .texOffs(1, 35).addBox(-2.2164F, -0.9763F, 0.0F, 2, 1, 0, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-21.0237F, -0.7836F, 0.0F, 0.0F, 0.0F, 1.789F));

        // 下端
        PartDefinition bone4 = halo.addOrReplaceChild("bone4", CubeListBuilder.create()
                        .texOffs(16, 36).addBox(-0.5F, 17.5F, 0.0F, 1, 1, 0, new CubeDeformation(-0.005F)),
                PartPose.ZERO);
        bone4.addOrReplaceChild("cube_r7", CubeListBuilder.create()
                        .texOffs(16, 29).mirror()
                        .addBox(-1.0F, 0.0F, -1.0F, 2, 1, 0, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-0.7218F, 17.0F, 1.0F, 0.0F, 0.0F, 0.2182F));
        bone4.addOrReplaceChild("cube_r8", CubeListBuilder.create()
                        .texOffs(17, 29).mirror()
                        .addBox(-1.0F, 0.0F, -1.0F, 2, 1, 0, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(0.7218F, 17.0F, 1.0F, 0.0F, 0.0F, -0.2182F));

        // 上端
        PartDefinition bone5 = halo.addOrReplaceChild("bone5", CubeListBuilder.create()
                        .texOffs(16, 36).addBox(-0.5F, -18.5F, 0.0F, 1, 1, 0, new CubeDeformation(-9.0E-4F)),
                PartPose.ZERO);
        bone5.addOrReplaceChild("cube_r9", CubeListBuilder.create()
                        .texOffs(16, 29).addBox(-1.0F, -1.0F, -1.0F, 2, 1, 0, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.7218F, -17.0F, 1.0F, 0.0F, 0.0F, 0.2182F));
        bone5.addOrReplaceChild("cube_r10", CubeListBuilder.create()
                        .texOffs(18, 29).addBox(-1.0F, -1.0F, -1.0F, 2, 1, 0, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-0.7218F, -17.0F, 1.0F, 0.0F, 0.0F, -0.2182F));

        return LayerDefinition.create(mesh, 64, 64);
    }
}
