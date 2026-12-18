package com.goetyrevelation.client.render;

import com.goetyrevelation.entity.ShadowPlayerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;

/**
 * 末影残影渲染器：直接用绑定玩家的皮肤模型绘制一个冻结的姿势快照，
 * 使用半透明渲染类型并按剩余寿命淡出。
 */
public class ShadowPlayerRenderer
        extends LivingEntityRenderer<ShadowPlayerEntity, ShadowPlayerRenderer.ShadowPlayerModel> {

    private final ShadowPlayerModel wideModel;
    private final ShadowPlayerModel slimModel;

    public ShadowPlayerRenderer(EntityRendererProvider.Context context) {
        super(context, new ShadowPlayerModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        this.wideModel = this.model;
        this.slimModel = new ShadowPlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
    }

    @Override
    public ResourceLocation getTextureLocation(ShadowPlayerEntity entity) {
        Player player = entity.getBind();
        return player instanceof AbstractClientPlayer clientPlayer
                ? clientPlayer.getSkin().texture()
                : DefaultPlayerSkin.getDefaultTexture();
    }

    @Override
    public void render(ShadowPlayerEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource bufferSource, int packedLight) {
        Player player = entity.getBind();
        if (!(player instanceof AbstractClientPlayer clientPlayer)) {
            return;
        }
        if (!entity.snapshotReady) {
            captureSnapshot(entity, clientPlayer);
        }
        PlayerSkin skin = clientPlayer.getSkin();
        this.model = skin.model() == PlayerSkin.Model.SLIM ? this.slimModel : this.wideModel;
        this.model.fade = Mth.clamp(1.8F - (entity.tickCount + partialTick) / 7.0F, 0.0F, 1.0F);
        this.setModelProperties(entity, clientPlayer);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, LightTexture.FULL_BRIGHT);
    }

    @Override
    protected float getBob(ShadowPlayerEntity entity, float partialTick) {
        return entity.frozenTick + partialTick;
    }

    @Override
    protected float getAttackAnim(ShadowPlayerEntity entity, float partialTick) {
        return entity.sAttackAnim;
    }

    @Override
    protected void scale(ShadowPlayerEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    protected boolean isShaking(ShadowPlayerEntity entity) {
        return false;
    }

    /** 采样绑定玩家在当前帧的姿势与动画状态，之后保持冻结。 */
    private static void captureSnapshot(ShadowPlayerEntity entity, AbstractClientPlayer player) {
        entity.snapshotReady = true;
        entity.frozenTick = player.tickCount;
        entity.sPose = player.getPose();
        entity.sXRot = player.getXRot();
        entity.sXRotOld = player.xRotO;
        entity.sYBodyRotOld = player.yBodyRotO;
        entity.sYBodyRot = player.yBodyRot;
        entity.sYHeadRotOld = player.yHeadRotO;
        entity.sYHeadRot = player.yHeadRot;
        entity.sSwimAmount = player.getSwimAmount(0.0F);
        entity.sMainArm = player.getMainArm();
        entity.crouching = player.isCrouching();
        entity.sWalkSpeed = player.walkAnimation.speed(1.0F);
        entity.sWalkPosition = player.walkAnimation.position(1.0F);
        entity.sAttackAnim = player.getAttackAnim(1.0F);
        entity.sMainHandItem = player.getMainHandItem().copy();
        entity.sOffHandItem = player.getOffhandItem().copy();
        // 同步到实体自身旋转字段，供 LivingEntityRenderer 的 setupRotations 使用
        entity.setYRot(entity.sYBodyRot);
        entity.setXRot(entity.sXRot);
        entity.yRotO = entity.sYBodyRotOld;
        entity.xRotO = entity.sXRotOld;
        entity.yBodyRot = entity.sYBodyRot;
        entity.yBodyRotO = entity.sYBodyRotOld;
        entity.yHeadRot = entity.sYHeadRot;
        entity.yHeadRotO = entity.sYHeadRotOld;
    }

    /** 按绑定玩家的皮肤部件可见性与手持情况设置模型姿态。 */
    private void setModelProperties(ShadowPlayerEntity entity, AbstractClientPlayer player) {
        ShadowPlayerModel model = this.model;
        if (player.isSpectator()) {
            model.setAllVisible(false);
            model.head.visible = true;
            model.hat.visible = true;
            return;
        }
        model.setAllVisible(true);
        model.hat.visible = player.isModelPartShown(PlayerModelPart.HAT);
        model.jacket.visible = player.isModelPartShown(PlayerModelPart.JACKET);
        model.leftPants.visible = player.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
        model.rightPants.visible = player.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
        model.leftSleeve.visible = player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
        model.rightSleeve.visible = player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
        model.crouching = entity.crouching;
        HumanoidModel.ArmPose mainPose = armPose(entity.sMainHandItem);
        HumanoidModel.ArmPose offPose = armPose(entity.sOffHandItem);
        if (entity.sMainArm == HumanoidArm.RIGHT) {
            model.rightArmPose = mainPose;
            model.leftArmPose = offPose;
        } else {
            model.rightArmPose = offPose;
            model.leftArmPose = mainPose;
        }
    }

    private static HumanoidModel.ArmPose armPose(ItemStack stack) {
        return stack.isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
    }

    /** 残影专用的玩家模型：用冻结的行走/攻击动画数据驱动，并按寿命淡出。 */
    public static final class ShadowPlayerModel extends PlayerModel<ShadowPlayerEntity> {

        private float fade = 1.0F;

        public ShadowPlayerModel(ModelPart root, boolean slim) {
            super(root, slim);
        }

        @Override
        public void setupAnim(ShadowPlayerEntity entity, float limbSwing, float limbSwingAmount,
                float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, entity.sWalkPosition, entity.sWalkSpeed, ageInTicks, netHeadYaw, headPitch);
        }

        @Override
        public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                int packedOverlay, int color) {
            int alpha = Mth.floor(Mth.clamp(this.fade, 0.0F, 1.0F) * 255.0F) << 24;
            super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay,
                    (color & 0x00FFFFFF) | alpha);
        }
    }
}
