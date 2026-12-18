package com.goetyrevelation.client.render;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.client.shader.CoreShaders;
import com.goetyrevelation.entity.GungnirSpearEntity;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

/**
 * 冈格尼尔投掷物的渲染：拉长的物品模型 + 金色渐隐光带。
 */
public class GungnirSpearRenderer extends EntityRenderer<GungnirSpearEntity> {

    private final ItemRenderer itemRenderer;
    private final ItemStack normalSpearStack = new ItemStack(RevelationLegacyItems.GUNGNIR.get());

    private static final float TRAIL_R = 1.0F;
    private static final float TRAIL_G = 0.82F;
    private static final float TRAIL_B = 0.35F;
    private static final ResourceLocation TRAIL_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            GoetyRevelation.DATA_NAMESPACE, "textures/particle/spear_trail.png");

    /**
     * 拖尾改用 {@code rendertype_light_beacon_beam} 着色器（工单 C4）：
     * UV 横向决定光带边缘辉光、纵向决定尾部渐隐，顶点色给金色。
     * 着色器缺失时回退到 position_color_tex_lightmap，保证任何情况下都能出拖尾。
     */
    private static RenderType trailType;
    private static RenderType trailFallbackType;

    private static RenderType trailType() {
        ShaderInstance shader = CoreShaders.getLightBeaconBeam();
        if (shader == null) {
            if (trailFallbackType == null) {
                trailFallbackType = RenderType.create(
                        "goety_revelation_gungnir_trail_fallback",
                        DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
                        VertexFormat.Mode.QUADS,
                        262144,
                        true,
                        true,
                        RenderType.CompositeState.builder()
                                .setShaderState(RenderStateShard.POSITION_COLOR_TEX_LIGHTMAP_SHADER)
                                .setTextureState(new RenderStateShard.TextureStateShard(TRAIL_TEXTURE, false, false))
                                .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                                .setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
                                .setCullState(RenderStateShard.NO_CULL)
                                .setLightmapState(RenderStateShard.LIGHTMAP)
                                .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                                .createCompositeState(false));
            }
            return trailFallbackType;
        }
        if (trailType == null) {
            trailType = RenderType.create(
                    "goety_revelation_gungnir_trail",
                    DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
                    VertexFormat.Mode.QUADS,
                    262144,
                    true,
                    true,
                    RenderType.CompositeState.builder()
                            .setShaderState(new RenderStateShard.ShaderStateShard(CoreShaders::getLightBeaconBeam))
                            .setTextureState(new RenderStateShard.TextureStateShard(TRAIL_TEXTURE, false, false))
                            .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                            .setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
                            .setCullState(RenderStateShard.NO_CULL)
                            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                            .createCompositeState(false));
        }
        return trailType;
    }

    public GungnirSpearRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(@NotNull GungnirSpearEntity entity, float entityYaw, float partialTick,
            @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight) {
        this.renderTrail(entity, partialTick, poseStack, bufferSource);
        // 投掷物沿用投出时的形态：直接使用实体记录的武器栈，
        // 由 GungnirItemRenderer 依据转化组件选择暗色模型（重建实体的武器栈可能为空）
        ItemStack weapon = entity.getWeaponItem();
        ItemStack spearStack = weapon != null && com.goetyrevelation.item.EquipmentAppearance.supports(weapon)
                ? weapon
                : this.normalSpearStack;
        poseStack.pushPose();
        poseStack.scale(2.0F, 2.0F, 2.3F);
        poseStack.mulPose(Axis.YP.rotationDegrees(
                Mth.lerp(partialTick, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(
                Mth.lerp(partialTick, entity.xRotO, entity.getXRot()) + 90.0F));
        this.itemRenderer.renderStatic(spearStack, ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, poseStack, bufferSource, entity.level(), entity.getId());
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    /**
     * 沿飞行轨迹铺一条面向镜头的渐隐光带。
     */
    private void renderTrail(GungnirSpearEntity entity, float partialTick,
            PoseStack poseStack, MultiBufferSource bufferSource) {
        if (entity.getDeltaMovement().lengthSqr() < 0.0025D) {
            return;
        }
        List<Vec3> points = entity.getClientTrail();
        Vec3 head = entity.getPosition(partialTick);
        if (points.isEmpty() || points.get(0).distanceToSqr(head) > 1.0E-4D) {
            points.add(0, head);
        }
        int count = Math.min(points.size(), 16);
        if (count < 2) {
            return;
        }
        Vec3 base = entity.getPosition(partialTick);
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        // 每个采样点的切线取前后邻点的方向，相邻四边形共享顶点，光带才不会断裂
        Vec3[] sides = new Vec3[count];
        for (int i = 0; i < count; i++) {
            Vec3 before = points.get(Math.max(0, i - 1));
            Vec3 after = points.get(Math.min(count - 1, i + 1));
            Vec3 direction = after.subtract(before);
            Vec3 side = direction.cross(camera.subtract(points.get(i)));
            if (side.lengthSqr() < 1.0E-8D) {
                sides[i] = Vec3.ZERO;
            } else {
                float progress = (float) i / (float) (count - 1);
                sides[i] = side.normalize().scale(0.28F * (1.0F - progress * 0.85F));
            }
        }
        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer out = bufferSource.getBuffer(trailType());
        for (int i = 0; i < count - 1; i++) {
            Vec3 side0 = sides[i];
            Vec3 side1 = sides[i + 1];
            if (side0.lengthSqr() < 1.0E-8D && side1.lengthSqr() < 1.0E-8D) {
                continue;
            }
            Vec3 offset0 = points.get(i).subtract(base);
            Vec3 offset1 = points.get(i + 1).subtract(base);
            float progress0 = (float) i / (float) (count - 1);
            float progress1 = (float) (i + 1) / (float) (count - 1);
            float alpha0 = 0.95F * (1.0F - progress0);
            float alpha1 = 0.95F * (1.0F - progress1);
            vertex(out, matrix, offset0.add(side0), 0.0F, progress0, alpha0);
            vertex(out, matrix, offset0.subtract(side0), 1.0F, progress0, alpha0);
            vertex(out, matrix, offset1.subtract(side1), 1.0F, progress1, alpha1);
            vertex(out, matrix, offset1.add(side1), 0.0F, progress1, alpha1);
        }
    }

    private static void vertex(VertexConsumer out, Matrix4f matrix, Vec3 position,
            float u, float v, float alpha) {
        out.addVertex(matrix, (float) position.x, (float) position.y, (float) position.z)
                .setColor(TRAIL_R, TRAIL_G, TRAIL_B, alpha)
                .setUv(u, v)
                .setLight(LightTexture.FULL_BRIGHT);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull GungnirSpearEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE,
                "textures/item/gungnir.png");
    }
}
