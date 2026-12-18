package com.goetyrevelation.client.model.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/**
 * 天启护甲的自定义人形模型。
 * <p>
 * 这里只创建<b>空</b>骨部作为姿势锚点，真正的几何来自 {@link ApocalyptiumArmorGeometry}
 * 的预烘焙网格；{@link #renderToBuffer} 按槽位选择网格并逐顶点写出。
 * 普通态 / 转化态共用同一套几何，仅贴图不同。
 */
public final class ApocalyptiumArmorModel extends HumanoidModel<LivingEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(com.goetyrevelation.GoetyRevelation.DATA_NAMESPACE, "apocalyptium_armor"), "main");

    private final ModelPart[] parts;
    private final ApocalyptiumCapeRenderer capeRenderer = new ApocalyptiumCapeRenderer();
    private EquipmentSlot slot = EquipmentSlot.HEAD;
    private LivingEntity entity;
    private float bodyPitch;

    public ApocalyptiumArmorModel(ModelPart root) {
        super(root);
        this.parts = new ModelPart[]{this.head, this.body, this.rightArm, this.leftArm, this.rightLeg,
                this.leftLeg};
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public ApocalyptiumArmorModel prepare(LivingEntity entity, EquipmentSlot slot, float bodyPitch) {
        this.entity = entity;
        this.slot = slot;
        this.bodyPitch = bodyPitch;
        return this;
    }

    public EquipmentSlot armorSlot() {
        return this.slot;
    }

    @Override
    public void renderToBuffer(PoseStack poses, VertexConsumer buffer, int light, int overlay, int color) {
        if (this.entity != null && ArmorRenderContext.isEpicFightPass(this.entity)) {
            return;
        }
        ArmorMesh[] meshes = switch (this.slot) {
            case HEAD -> ApocalyptiumArmorGeometry.HEAD;
            case CHEST -> ApocalyptiumArmorGeometry.CHEST;
            case LEGS -> ApocalyptiumArmorGeometry.LEGS;
            case FEET -> ApocalyptiumArmorGeometry.FEET;
            default -> null;
        };
        if (meshes == null) {
            return;
        }

        ApocalyptiumCapeState cape = null;
        if (this.slot == EquipmentSlot.CHEST && this.entity != null) {
            ApocalyptiumCapeStore.Entry entry = ApocalyptiumCapeStore.entry(this.entity);
            cape = entry.cape;
            if (cape == null) {
                cape = new ApocalyptiumCapeState(ApocalyptiumArmorGeometry.CAPE_REST,
                        ApocalyptiumArmorGeometry.CAPE_COLLISION);
                entry.cape = cape;
            }
            if (entry.epicFightActive) {
                cape.restart();
            }
            cape.update(this.entity.level(), this.entity.tickCount, this.entity.getX(), this.entity.getY(),
                    this.entity.getZ(), this.entity.yBodyRot, this.bodyPitch, this.entity.isInWater());
        }

        poses.pushPose();
        if (this.young) {
            if (this.slot == EquipmentSlot.HEAD) {
                poses.scale(0.75F, 0.75F, 0.75F);
                poses.translate(0.0F, 1.0F, 0.0F);
            } else {
                poses.scale(0.5F, 0.5F, 0.5F);
                poses.translate(0.0F, 1.5F, 0.0F);
            }
        }

        for (ArmorMesh mesh : meshes) {
            ModelPart part = this.parts[mesh.bone()];
            if (part.visible) {
                poses.pushPose();
                part.translateAndRotate(poses);
                mesh.render(poses.last(), buffer, light, overlay, color);
                poses.popPose();
            }
        }

        if (this.slot == EquipmentSlot.CHEST && this.body.visible && cape != null) {
            poses.pushPose();
            this.body.translateAndRotate(poses);
            float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            this.capeRenderer.render(cape, partialTick, poses.last(), buffer, light, overlay, color);
            poses.popPose();
        }

        poses.popPose();
    }
}
