package com.goetyrevelation.client.compat.epicfight;

import com.goetyrevelation.client.model.armor.ApocalyptiumArmorGeometry;
import com.goetyrevelation.client.model.armor.ApocalyptiumCapeRenderer;
import com.goetyrevelation.client.model.armor.ApocalyptiumCapeState;
import com.goetyrevelation.client.model.armor.ApocalyptiumCapeStore;
import com.goetyrevelation.client.model.armor.ArmorCapeCollision;
import com.goetyrevelation.client.model.armor.ArmorRenderContext;
import com.goetyrevelation.item.ApocalyptiumArmorItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.HumanoidModelBaker;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.WearableItemLayer;
import yesman.epicfight.model.armature.HumanoidArmature;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

/**
 * EpicFight 可选兼容：让天启胸甲披风跟着 EpicFight 的骨骼动画走，并以每帧骨骼矩阵
 * 生成的动态碰撞盒替换原版静态三角碰撞。
 * <p>
 * 仅在 {@code ModList.isLoaded("epicfight")} 时由 {@code ApocalyptiumArmorClient} 调用
 * {@link #register()}；未安装 EpicFight 时该类不会被加载，原版静态路径不受影响。
 */
public final class EpicFightArmorCompat {

    private static final float[] NO_STATIC_COLLISION = new float[0];
    private static final ApocalyptiumCapeRenderer CAPE_RENDERER = new ApocalyptiumCapeRenderer();
    private static final int WHITE = 0xFFFFFFFF;

    private static boolean registered;

    private EpicFightArmorCompat() {
    }

    public static void register() {
        if (!registered) {
            HumanoidModelBaker.registerNewTransformer(new ApocalyptiumArmorTransformer());
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, EpicFightArmorCompat::tickCape);
            registered = true;
        }
    }

    private static void tickCape(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }
        if (!entity.level().isClientSide()) {
            return;
        }
        ApocalyptiumCapeStore.Entry entry = ApocalyptiumCapeStore.entry(entity);
        ApocalyptiumCapeState cape = entry.epicFightCape;
        if (cape == null || !entry.epicFightActive) {
            return;
        }
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        int elapsed = entity.tickCount - entry.epicFightRenderTick;
        if (elapsed < 0 || elapsed > 2
                || !(chest.getItem() instanceof ApocalyptiumArmorItem armor)
                || armor.getEquipmentSlot() != EquipmentSlot.CHEST) {
            cape.restart();
            entry.epicFightActive = false;
            return;
        }
        LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(entity, LivingEntityPatch.class);
        if (patch != null && patch.getArmature() instanceof HumanoidArmature armature) {
            OpenMatrix4f[] poses = armature.getPoseAsTransformMatrix(patch.getClientAnimator().getPose(1.0F), false);
            OpenMatrix4f tickChest = EpicFightCapeCollisionGeometry.chestSkinning(armature, poses);
            if (tickChest == null) {
                cape.restart();
                entry.epicFightActive = false;
            } else {
                cape.armorCollision().setTickGeometry(
                        EpicFightCapeCollisionGeometry.transform(armature, poses, tickChest));
                float pitch = (float) Math.atan2(tickChest.m21, tickChest.m11);
                cape.update(entity.level(), entity.tickCount, entity.getX(), entity.getY(), entity.getZ(),
                        patch.getYRot(), pitch, entity.isInWater());
            }
        } else {
            cape.restart();
            entry.epicFightActive = false;
        }
    }

    public static void renderCape(LivingEntityPatch<?> patch, LivingEntity entity, boolean firstPersonModel,
                                  PoseStack stack, MultiBufferSource buffers, int light, OpenMatrix4f[] poses,
                                  float partialTick) {
        ResourceLocation texture = ArmorRenderContext.chestTexture(entity);
        if (texture == null || firstPersonModel || patch.isFirstPerson() || entity.isSpectator()
                || !(patch.getArmature() instanceof HumanoidArmature armature)) {
            return;
        }
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof ApocalyptiumArmorItem armor)
                || armor.getEquipmentSlot() != EquipmentSlot.CHEST) {
            return;
        }
        SkinnedMesh mesh = WearableItemLayer.getCachedModel(chest.getItem());
        if (mesh == null || !mesh.hasPart("body") || mesh.getPart("body").isHidden()) {
            return;
        }
        int joint = armature.chest.getId();
        if (joint < 0 || joint >= poses.length || poses[joint] == null) {
            return;
        }
        OpenMatrix4f skinning = new OpenMatrix4f(poses[joint]).mulBack(armature.chest.getToOrigin());
        ApocalyptiumCapeStore.Entry entry = ApocalyptiumCapeStore.entry(entity);
        if (entry.epicFightCape == null) {
            entry.epicFightCape = new ApocalyptiumCapeState(ApocalyptiumArmorGeometry.CAPE_REST,
                    NO_STATIC_COLLISION, new ArmorCapeCollision());
        }
        ApocalyptiumCapeState cape = entry.epicFightCape;
        if (!entry.epicFightActive) {
            cape.restart();
        }
        entry.epicFightActive = true;
        cape.armorCollision().setRenderGeometry(EpicFightCapeCollisionGeometry.transform(armature, poses, skinning));
        entry.epicFightRenderTick = entity.tickCount;
        stack.pushPose();
        try {
            MathUtils.mulStack(stack, skinning);
            stack.scale(-1.0F, -1.0F, 1.0F);
            stack.translate(0.0, -1.5, 0.0);
            CAPE_RENDERER.render(cape, partialTick, stack.last(),
                    buffers.getBuffer(RenderType.entityCutout(texture)), light, OverlayTexture.NO_OVERLAY, WHITE);
            if (chest.isEnchanted()) {
                CAPE_RENDERER.render(cape, partialTick, stack.last(),
                        buffers.getBuffer(RenderType.entityGlint()), light, OverlayTexture.NO_OVERLAY, WHITE);
            }
        } finally {
            stack.popPose();
        }
    }
}
