package com.goetyrevelation.client.model.armor;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.mixin.ModelPartAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import net.minecraft.world.entity.player.Player;

/**
 * 幽魂暗法师头盔的自定义模型。
 * <p>
 * 逐条移植自原作 RevelationFix 的 {@code SpectreDarkmageHatModel}：
 * 原作的 {@code SpectreDarkmageArmor#getArmorTexture} 只在 {@code HEAD} 槽返回
 * {@code textures/models/armor/spectre_darkmage_hat.png}（文件 64×64），
 * 并通过 {@code IClientItemExtensions#getHumanoidArmorModel} 在头部槽换上本模型；
 * 64×32 的 {@code spectre_darkmage_armor_layer_1/2.png} 头部区域本来就是透明的，
 * 只有躯干/腿/靴由原版分层贴图负责。
 * <p>
 * <b>UV 空间是 100×100</b>（原作 {@code LayerDefinition.create(mesh, 100, 100)}，字节码为
 * {@code bipush 100, bipush 100}），贴图文件只有 64×64，等于按 64% 缩放采样；若误按 64×64
 * 声明，帽檐 {@code texOffs(0,64)} 的 v 会等于 1.0 落到贴图外而整块透明。
 * <p>
 * 部件层级（与原作一致）：
 * <pre>
 * root
 * └── hat2                      (PartPose.offset(0, 0, 0))
 *     ├── bottom                (texOffs 0,64  箱子 -7,-8.55,-7 / 14,1,14，膨胀 1,0,1)
 *     └── top                   (texOffs 3,22  箱子 -2.5368,-11.3879,-2.5669 / 5,4,5，旋转 -0.0524,0,0.0262)
 *         ├── core              (texOffs 0,51  箱子 -0.9368,-12.8879,-3.4669 / 2,4,2)
 *         └── top_top           (texOffs 0,37  箱子 -2.5168,-14.879,-3.0064 / 4,4,4，旋转 -0.1047,0,0.0524)
 *             └── hat4          (texOffs 22,37 箱子 -2.4662,-16.1457,-4.3375 / 1,2,1，膨胀 0.25，旋转 -0.2094,0,0.1047)
 * </pre>
 */
public class SpectreDarkmageHatModel extends HumanoidModel<LivingEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "spectre_darkmage_hat"), "main");

    /** 原作 {@code LAYER_LOCATION_VILLAGER}：村民护甲模型使用的第二套层（几何相同）。 */
    public static final ModelLayerLocation LAYER_VILLAGER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "spectre_darkmage_hat_villager"), "main");

    public final ModelPart hat2;
    public final ModelPart top;
    public final ModelPart bottom;
    public final ModelPart topTop;
    public final ModelPart hat4;

    public SpectreDarkmageHatModel(ModelPart root) {
        super(root);
        this.hat2 = root.getChild("hat2");
        this.top = this.hat2.getChild("top");
        this.bottom = this.hat2.getChild("bottom");
        this.topTop = this.top.getChild("top_top");
        this.hat4 = this.topTop.getChild("hat4");
    }

    public static LayerDefinition createHatLayer() {
        // 原作局部变量 f = 0.0F，只作为 top 初始姿态的 Y 分量（prepare 中会被重新计算覆盖）
        float f = 0.0F;
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition hat2 = root.addOrReplaceChild("hat2",
                CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        hat2.addOrReplaceChild("bottom", CubeListBuilder.create()
                        .texOffs(0, 64)
                        .addBox(-7.0F, -8.55F, -7.0F, 14.0F, 1.0F, 14.0F,
                                new CubeDeformation(1.0F, 0.0F, 1.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition top = hat2.addOrReplaceChild("top", CubeListBuilder.create()
                        .texOffs(3, 22)
                        .addBox(-2.5368F, -11.3879F, -2.5669F, 5.0F, 4.0F, 5.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, f, 0.0F, -0.0524F, 0.0F, 0.0262F));
        top.addOrReplaceChild("core", CubeListBuilder.create()
                        .texOffs(0, 51)
                        .addBox(-0.9368F, -12.8879F, -3.4669F, 2.0F, 4.0F, 2.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition topTop = top.addOrReplaceChild("top_top", CubeListBuilder.create()
                        .texOffs(0, 37)
                        .addBox(-2.5168F, -14.879F, -3.0064F, 4.0F, 4.0F, 4.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1047F, 0.0F, 0.0524F));
        topTop.addOrReplaceChild("hat4", CubeListBuilder.create()
                        .texOffs(22, 37)
                        .addBox(-2.4662F, -16.1457F, -4.3375F, 1.0F, 2.0F, 1.0F,
                                new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2094F, 0.0F, 0.1047F));
        return LayerDefinition.create(mesh, 100, 100);
    }

    /**
     * 按原作 {@code SpectreDarkmageHatModel#prepare(LivingEntity, HumanoidModel)} 复刻：
     * 先把头部姿态整体复制到 {@code hat2}，再按头部方块宽度计算 {@code top} / {@code bottom}
     * 的初始 Y 偏移（原作公式 {@code -(maxX - minX - 8)}，村民 -2，玩家再 -1）。
     * <p>
     * 原作此处用 endinglib 的 {@code AccessorModelPart} 读取 {@code ModelPart.cubes}，
     * 移植端改由 {@link ModelPartAccessor} 等价读取。
     * 原作以 {@code instanceof com.Polarice3.Goety.client.render.model.VillagerArmorModel}
     * 判断村民护甲模型；移植端不硬链接 Goety 客户端包，改为按类名等价判断。
     */
    public void prepare(LivingEntity entity, HumanoidModel<?> original) {
        this.hat2.copyFrom(original.getHead());
        float offset = 0.0F;
        List<ModelPart.Cube> cubes = ((ModelPartAccessor) (Object) original.getHead()).goetyrevelation$cubes();
        for (ModelPart.Cube cube : cubes) {
            offset = -(cube.maxX - cube.minX - 8.0F);
        }
        if (original.getClass().getName().endsWith("VillagerArmorModel")) {
            offset = -2.0F;
        }
        if (entity instanceof Player) {
            offset -= 1.0F;
        }
        this.top.setInitialPose(withY(this.top.getInitialPose(), offset));
        this.top.loadPose(this.top.getInitialPose());
        this.bottom.setInitialPose(withY(this.bottom.getInitialPose(), offset));
        this.bottom.loadPose(this.bottom.getInitialPose());
    }

    private static PartPose withY(PartPose pose, float y) {
        return PartPose.offsetAndRotation(pose.x, y, pose.z, pose.xRot, pose.yRot, pose.zRot);
    }

    /** 原作同名为空实现：姿态完全由 {@link #prepare} 从实体原模型复制，禁止再次覆写。 */
    @Override
    public void setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    }

    /**
     * 原作通过 {@code bodyParts() -> [hat]} / {@code headParts() -> []} 只渲染帽子子树；
     * 移植端按本工程既有自定义护甲模型的写法直接覆写 {@code renderToBuffer}，效果等价：
     * 只画 {@code hat2} 子树，原版 head/body/arms/legs 一律不画。
     */
    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, int color) {
        this.hat2.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
