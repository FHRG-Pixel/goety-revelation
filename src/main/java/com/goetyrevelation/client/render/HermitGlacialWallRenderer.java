package com.goetyrevelation.client.render;

import com.Polarice3.Goety.client.render.GlacialWallRenderer;
import com.Polarice3.Goety.common.entities.neutral.AbstractMonolith;
import com.goetyrevelation.entity.HermitGlacialWall;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/**
 * 冰霜隐士的冰川之墙渲染器。
 * <p>
 * 移植自原作 RevelationFix 的 {@code HermitGlacialWallRenderer}：在 Goety 的蓝冰碑体渲染之上，
 * 仪式冰柱（{@link HermitGlacialWall#getPillarScale()} &gt; 1）改用原作贴图，
 * 并在主人与冰柱之间绘制一条流动的锁链。
 */
public final class HermitGlacialWallRenderer extends GlacialWallRenderer<HermitGlacialWall> {

    private static final ResourceLocation PILLAR_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "goety_revelation", "textures/entity/ice_hermit/glacial_wall/glacial_wall.png");
    private static final RenderType CHAIN_RENDER_TYPE = RenderType.entityTranslucent(
            ResourceLocation.fromNamespaceAndPath(
                    "goety_revelation", "textures/entity/ice_hermit/glacial_wall/chain.png"));

    public HermitGlacialWallRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(@NotNull HermitGlacialWall entity, float yaw, float partialTick,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        float scale = entity.getPillarScale();
        poseStack.scale(scale, scale, scale);
        super.render(entity, yaw, partialTick, poseStack, buffers, light);
        poseStack.popPose();

        LivingEntity trueOwner = entity.getTrueOwner();
        if (trueOwner == null || entity.getPillarScale() <= 1.0F || entity.isEmerging()) {
            return;
        }

        poseStack.pushPose();
        Vec3 camPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vec3 start = new Vec3(
                Mth.lerp(partialTick, entity.xo, entity.getX()),
                Mth.lerp(partialTick, entity.yo, entity.getY()) + entity.getBbHeight() / 2.0D,
                Mth.lerp(partialTick, entity.zo, entity.getZ()));
        poseStack.translate(-start.x, -(start.y - entity.getBbHeight() / 2.0D), -start.z);
        Vec3 end = new Vec3(
                Mth.lerp(partialTick, trueOwner.xo, trueOwner.getX()),
                Mth.lerp(partialTick, trueOwner.yo, trueOwner.getY()) + trueOwner.getBbHeight() / 2.0D,
                Mth.lerp(partialTick, trueOwner.zo, trueOwner.getZ()));

        VertexConsumer consumer = buffers.getBuffer(CHAIN_RENDER_TYPE);
        Vec3 offset = end.subtract(start);
        Vec3 sight = camPos.subtract(start).scale(-1.0D);
        Vec3 sideOffset = offset.cross(sight).normalize().scale(0.25D);
        float age = (float) entity.tickCount + partialTick;
        float uOffset = -age * 0.06F;
        PoseStack.Pose pose = poseStack.last();
        vertex(consumer, pose, start.add(sideOffset), uOffset, 0.0F);
        vertex(consumer, pose, start.add(sideOffset.scale(-1.0D)), uOffset, 1.0F);
        vertex(consumer, pose, end.add(sideOffset.scale(-1.0D)),
                (float) (offset.length() * 2.0D) + uOffset, 1.0F);
        vertex(consumer, pose, end.add(sideOffset), (float) (offset.length() * 2.0D) + uOffset, 0.0F);
        poseStack.popPose();
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 position, float u, float v) {
        consumer.addVertex(pose.pose(), (float) position.x, (float) position.y, (float) position.z)
                .setColor(-1)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull AbstractMonolith entity) {
        if (entity instanceof HermitGlacialWall) {
            // 全部隐士冰墙统一使用原作冰川贴图：
            // Goety 默认贴图的大面积透明孔洞在远距离 mipmap 下会与内部背面混成黑白棋盘格，
            // 这正是仪式期间看到的“黑白格冰柱”。仪式冰柱仍按 1.3 倍缩放区分。
            return PILLAR_TEXTURE;
        }
        return super.getTextureLocation(entity);
    }
}
