package com.goetyrevelation.client.render;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.utils.WandUtil;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.item.spell.IceSpell;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * 绝对零度聚晶的「冬痕领域」施法圈渲染（等价于原作 {@code SpellCircleStatePacket} 的客户端表现）。
 * <p>
 * 完全客户端实现，无需自定义网络包：检测正在引导冰系聚晶魔杖的玩家，
 * 在其脚下绘制一面对缓慢旋转的冰蓝法阵（内环 + 外环 + 半透明底盘）。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class IceDomainRenderer {

    private static final int SEGMENTS = 64;
    private static final float BASE_RADIUS = 12.0F;
    private static final float RADIUS_PER_RANGE = 2.5F;
    private static final float MAX_RADIUS = 128.0F;

    private IceDomainRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (AbstractClientPlayer player : minecraft.level.players()) {
            if (!isCastingIceSpell(player)) {
                continue;
            }
            drawDomain(poseStack, camera, player, domainRadius(player), partialTick);
        }
    }

    private static boolean isCastingIceSpell(AbstractClientPlayer player) {
        if (player.isSpectator()) {
            return false;
        }
        // 聚晶本身不会进入 useItem；真正引导时 useItem 是魔杖（IWand）。
        if (!player.isUsingItem() || !(player.getUseItem().getItem() instanceof IWand)) {
            return false;
        }
        return WandUtil.getSpell(player) instanceof IceSpell;
    }

    /** 半径 = 12 + 射程附魔 × 2.5（法杖 +12 难以在客户端准确判定，略去）。 */
    private static float domainRadius(AbstractClientPlayer player) {
        int range = WandUtil.getLevels(ModEnchantments.RANGE, player);
        return Math.min(MAX_RADIUS, BASE_RADIUS + range * RADIUS_PER_RANGE);
    }

    private static void drawDomain(PoseStack poseStack, Vec3 camera, AbstractClientPlayer player,
                                   float radius, float partialTick) {
        poseStack.pushPose();
        // 用上一 tick 与当前 tick 插值，移动时法阵不再跳格。
        poseStack.translate(
                Mth.lerp(partialTick, player.xOld, player.getX()) - camera.x,
                Mth.lerp(partialTick, player.yOld, player.getY()) - camera.y + 0.06D,
                Mth.lerp(partialTick, player.zOld, player.getZ()) - camera.z);
        poseStack.mulPose(Axis.YP.rotationDegrees((player.tickCount + partialTick) * 2.0F));
        Matrix4f matrix = poseStack.last().pose();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.depthMask(false);

        // 一次 BufferBuilder 提交全部图层，减少每帧 3 次 buffer 构建。
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        addDisc(buffer, matrix, radius * 0.94F, 0.10F, 0.28F, 0.45F, 0.16F);
        addRing(buffer, matrix, radius * 0.94F, radius, 0.68F, 0.92F, 1.0F, 0.55F);
        addRing(buffer, matrix, radius * 0.48F, radius * 0.52F, 0.45F, 0.72F, 0.95F, 0.32F);
        BufferUploader.drawWithShader(buffer.buildOrThrow());

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        poseStack.popPose();
    }

    private static void addDisc(BufferBuilder buffer, Matrix4f matrix, float radius,
                                float red, float green, float blue, float alpha) {
        for (int i = 0; i < SEGMENTS; i++) {
            float theta0 = (float) (i * Math.PI * 2.0D / SEGMENTS);
            float theta1 = (float) ((i + 1) * Math.PI * 2.0D / SEGMENTS);
            buffer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(red, green, blue, alpha);
            buffer.addVertex(matrix, Mth.cos(theta1) * radius, 0.0F, Mth.sin(theta1) * radius)
                    .setColor(red, green, blue, alpha);
            buffer.addVertex(matrix, Mth.cos(theta0) * radius, 0.0F, Mth.sin(theta0) * radius)
                    .setColor(red, green, blue, alpha);
        }
    }

    private static void addRing(BufferBuilder buffer, Matrix4f matrix, float inner, float outer,
                                float red, float green, float blue, float alpha) {
        for (int i = 0; i < SEGMENTS; i++) {
            float theta0 = (float) (i * Math.PI * 2.0D / SEGMENTS);
            float theta1 = (float) ((i + 1) * Math.PI * 2.0D / SEGMENTS);
            float cos0 = Mth.cos(theta0);
            float sin0 = Mth.sin(theta0);
            float cos1 = Mth.cos(theta1);
            float sin1 = Mth.sin(theta1);
            buffer.addVertex(matrix, cos0 * inner, 0.0F, sin0 * inner).setColor(red, green, blue, alpha);
            buffer.addVertex(matrix, cos0 * outer, 0.0F, sin0 * outer).setColor(red, green, blue, alpha);
            buffer.addVertex(matrix, cos1 * inner, 0.0F, sin1 * inner).setColor(red, green, blue, alpha);
            buffer.addVertex(matrix, cos0 * outer, 0.0F, sin0 * outer).setColor(red, green, blue, alpha);
            buffer.addVertex(matrix, cos1 * outer, 0.0F, sin1 * outer).setColor(red, green, blue, alpha);
            buffer.addVertex(matrix, cos1 * inner, 0.0F, sin1 * inner).setColor(red, green, blue, alpha);
        }
    }
}
