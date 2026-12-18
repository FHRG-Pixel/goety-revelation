package com.goetyrevelation.mixin.epicfight;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.goetyrevelation.client.compat.epicfight.EpicFightArmorCompat;
import com.goetyrevelation.client.model.armor.ArmorRenderContext;
import com.goetyrevelation.item.ApocalyptiumArmorItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.WearableItemLayer;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

@Pseudo
@Mixin(
   targets = {"yesman.epicfight.client.renderer.patched.layer.WearableItemLayer"},
   remap = false
)
public abstract class WearableItemLayerMixin {
   @Shadow
   @Final
   private boolean firstPersonModel;

   @WrapMethod(
      method = {"renderLayer(Lyesman/epicfight/world/capabilities/entitypatch/LivingEntityPatch;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I[Lyesman/epicfight/api/utils/math/OpenMatrix4f;FFFF)V"},
      require = 1
   )
   private void revelationfix$renderArmorAndCape(
      LivingEntityPatch<?> patch,
      LivingEntity entity,
      HumanoidArmorLayer<?, ?, ?> vanillaLayer,
      PoseStack stack,
      MultiBufferSource buffers,
      int light,
      OpenMatrix4f[] poses,
      float bob,
      float yaw,
      float pitch,
      float partialTick,
      Operation<Void> original
   ) {
      try (ArmorRenderContext.Scope ignored = ArmorRenderContext.epicFightPass(entity)) {
         original.call(new Object[]{patch, entity, vanillaLayer, stack, buffers, light, poses, bob, yaw, pitch, partialTick});
         EpicFightArmorCompat.renderCape(patch, entity, this.firstPersonModel, stack, buffers, light, poses, partialTick);
      }
   }

   @WrapOperation(
      method = {"renderLayer(Lyesman/epicfight/world/capabilities/entitypatch/LivingEntityPatch;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I[Lyesman/epicfight/api/utils/math/OpenMatrix4f;FFFF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lyesman/epicfight/client/renderer/patched/layer/WearableItemLayer;renderArmor(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILyesman/epicfight/api/client/model/SkinnedMesh;Lyesman/epicfight/api/model/Armature;FFFLnet/minecraft/resources/ResourceLocation;[Lyesman/epicfight/api/utils/math/OpenMatrix4f;)V"
      )},
      require = 1
   )
   private void revelationfix$chestWasDrawn(
      WearableItemLayer<?, ?, ?, ?> layer,
      PoseStack poses,
      MultiBufferSource buffers,
      int light,
      SkinnedMesh mesh,
      Armature armature,
      float red,
      float green,
      float blue,
      ResourceLocation texture,
      OpenMatrix4f[] transforms,
      Operation<Void> original,
      @Local EquipmentSlot slot,
      @Local ItemStack itemstack
   ) {
      original.call(new Object[]{layer, poses, buffers, light, mesh, armature, red, green, blue, texture, transforms});
      if (slot == EquipmentSlot.CHEST && itemstack.getItem() instanceof ApocalyptiumArmorItem) {
         ArmorRenderContext.chestRendered(texture);
      }
   }
}

