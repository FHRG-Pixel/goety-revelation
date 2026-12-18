package com.goetyrevelation.client.model.armor;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public final class ArmorRenderContext {
   private static final ThreadLocal<ArmorRenderContext.Pass> CURRENT = new ThreadLocal<>();

   private ArmorRenderContext() {
   }

   public static boolean isEpicFightPass(LivingEntity entity) {
      ArmorRenderContext.Pass pass = CURRENT.get();
      return pass != null && pass.entity == entity;
   }

   public static void chestRendered(ResourceLocation texture) {
      ArmorRenderContext.Pass pass = CURRENT.get();
      if (pass != null) {
         pass.chestTexture = texture;
      }
   }

   public static ResourceLocation chestTexture(LivingEntity entity) {
      ArmorRenderContext.Pass pass = CURRENT.get();
      return pass != null && pass.entity == entity ? pass.chestTexture : null;
   }

   public static ArmorRenderContext.Scope epicFightPass(LivingEntity entity) {
      ArmorRenderContext.Pass previous = CURRENT.get();
      CURRENT.set(new ArmorRenderContext.Pass(entity));
      return () -> {
         if (previous == null) {
            CURRENT.remove();
         } else {
            CURRENT.set(previous);
         }
      };
   }

   private static final class Pass {
      private final LivingEntity entity;
      private ResourceLocation chestTexture;

      private Pass(LivingEntity entity) {
         this.entity = entity;
      }
   }

   @FunctionalInterface
   public interface Scope extends AutoCloseable {
      @Override
      void close();
   }
}

