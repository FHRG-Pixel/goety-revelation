package com.goetyrevelation.client.compat.epicfight;

import com.goetyrevelation.client.model.armor.ApocalyptiumArmorGeometry;
import com.goetyrevelation.client.model.armor.ArmorMesh;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.api.utils.math.Vec4f;
import yesman.epicfight.model.armature.HumanoidArmature;

final class EpicFightCapeCollisionGeometry {
   private static final float[] EMPTY = new float[0];
   private static final List<EpicFightCapeCollisionGeometry.Proxy> PROXIES = createProxies();

   private EpicFightCapeCollisionGeometry() {
   }

   static OpenMatrix4f chestSkinning(HumanoidArmature armature, OpenMatrix4f[] poses) {
      int id = armature.chest.getId();
      return id >= 0 && id < poses.length && poses[id] != null ? new OpenMatrix4f(poses[id]).mulBack(armature.chest.getToOrigin()) : null;
   }

   static float[] transform(HumanoidArmature armature, OpenMatrix4f[] poses, OpenMatrix4f chest) {
      int torsoId = armature.torso.getId();
      if (chest != null && torsoId >= 0 && torsoId < poses.length && poses[torsoId] != null) {
         float determinant = chest.determinant();
         if (Float.isFinite(determinant) && !(Math.abs(determinant) < 1.0E-7F)) {
            OpenMatrix4f inverseChest = new OpenMatrix4f(chest).invert();
            OpenMatrix4f torso = new OpenMatrix4f(poses[torsoId]).mulBack(armature.torso.getToOrigin());
            float[] result = new float[PROXIES.size() * 24];
            Vec4f bind = new Vec4f();
            Vec4f upper = new Vec4f();
            Vec4f lower = new Vec4f();
            Vec4f local = new Vec4f();
            int offset = 0;

            for (EpicFightCapeCollisionGeometry.Proxy proxy : PROXIES) {
               for (int corner = 0; corner < 8; corner++) {
                  int p = corner * 3;
                  bind.x = -proxy.corners[p] / 16.0F;
                  bind.y = (24.0F - proxy.corners[p + 1]) / 16.0F;
                  bind.z = proxy.corners[p + 2] / 16.0F;
                  bind.w = 1.0F;
                  OpenMatrix4f.transform(chest, bind, upper);
                  OpenMatrix4f.transform(torso, bind, lower);
                  float weight = proxy.weights[corner];
                  local.x = upper.x * weight + lower.x * (1.0F - weight);
                  local.y = upper.y * weight + lower.y * (1.0F - weight);
                  local.z = upper.z * weight + lower.z * (1.0F - weight);
                  local.w = 1.0F;
                  OpenMatrix4f.transform(inverseChest, local, local);
                  result[offset++] = -local.x * 16.0F;
                  result[offset++] = 24.0F - local.y * 16.0F;
                  result[offset++] = local.z * 16.0F;
               }
            }

            for (float value : result) {
               if (!Float.isFinite(value)) {
                  return EMPTY;
               }
            }

            return result;
         } else {
            return EMPTY;
         }
      } else {
         return EMPTY;
      }
   }

   private static List<EpicFightCapeCollisionGeometry.Proxy> createProxies() {
      ArmorMesh primary = null;
      EpicFightCapeCollisionGeometry.Bounds primaryBounds = null;

      for (ArmorMesh mesh : ApocalyptiumArmorGeometry.CHEST) {
         if (mesh.bone() == 1) {
            EpicFightCapeCollisionGeometry.Bounds bounds = bounds(mesh);
            if (!(bounds.min[2] > 0.0F) && !(bounds.max[2] < 0.0F) && (primary == null || bounds.volume() > primaryBounds.volume())) {
               primary = mesh;
               primaryBounds = bounds;
            }
         }
      }

      if (primary == null) {
         return List.of();
      } else {
         List<EpicFightCapeCollisionGeometry.Proxy> proxies = new ArrayList<>();
         List<Double> heights = new ArrayList<>();
         heights.add((double)primaryBounds.min[1]);

         for (double plane : ApocalyptiumArmorMeshBaker.chestClipPlanes()) {
            double y = 24.0 - plane;
            if (y > (double)primaryBounds.min[1] && y < (double)primaryBounds.max[1]) {
               heights.add(y);
            }
         }

         heights.add((double)primaryBounds.max[1]);
         heights.sort(Comparator.naturalOrder());
         int attachment = attachment(primaryBounds);

         for (int i = 1; i < heights.size(); i++) {
            double minY = heights.get(i - 1);
            double maxY = heights.get(i);
            float[] corners = new float[24];
            float[] weights = new float[8];

            for (int corner = 0; corner < 8; corner++) {
               double y = (corner & 2) == 0 ? minY : maxY;
               corners[corner * 3] = (corner & 1) == 0 ? primaryBounds.min[0] : primaryBounds.max[0];
               corners[corner * 3 + 1] = (float)y;
               corners[corner * 3 + 2] = (corner & 4) == 0 ? primaryBounds.min[2] : primaryBounds.max[2];
               weights[corner] = weight(attachment, y);
            }

            proxies.add(new EpicFightCapeCollisionGeometry.Proxy(corners, weights));
         }

         for (ArmorMesh meshx : ApocalyptiumArmorGeometry.CHEST) {
            if (meshx != primary && meshx.bone() == 1) {
               EpicFightCapeCollisionGeometry.Bounds bounds = bounds(meshx);
               if (!(bounds.max[2] <= primaryBounds.max[2] + 0.5F) && !(bounds.min[2] + bounds.max[2] <= 0.0F) && !(bounds.volume() < 2.0F)) {
                  addDecoration(proxies, orientedCorners(meshx), attachment(bounds));
               }
            }
         }

         return List.copyOf(proxies);
      }
   }

   private static void addDecoration(List<EpicFightCapeCollisionGeometry.Proxy> proxies, float[] corners, int attachment) {
      if (attachment >= 0) {
         addProxy(proxies, corners, attachment);
      } else {
         int splitBit = 1;
         double largestY = 0.0;

         for (int bit = 1; bit <= 4; bit <<= 1) {
            double delta = (double)Math.abs(corners[bit * 3 + 1] - corners[1]);
            if (delta > largestY) {
               largestY = delta;
               splitBit = bit;
            }
         }

         double startY = 0.0;
         double endY = 0.0;

         for (int corner = 0; corner < 8; corner++) {
            if ((corner & splitBit) == 0) {
               startY += (double)corners[corner * 3 + 1] * 0.25;
               endY += (double)corners[(corner | splitBit) * 3 + 1] * 0.25;
            }
         }

         List<Double> cuts = new ArrayList<>();
         cuts.add(0.0);
         if (Math.abs(endY - startY) > 1.0E-5) {
            for (double plane : ApocalyptiumArmorMeshBaker.chestClipPlanes()) {
               double t = (24.0 - plane - startY) / (endY - startY);
               if (t > 1.0E-4 && t < 0.9999) {
                  cuts.add(t);
               }
            }
         }

         cuts.add(1.0);
         cuts.sort(Comparator.naturalOrder());

         for (int part = 1; part < cuts.size(); part++) {
            float[] slice = new float[24];

            for (int cornerx = 0; cornerx < 8; cornerx++) {
               int a = cornerx & ~splitBit;
               int b = a | splitBit;
               double t = cuts.get((cornerx & splitBit) == 0 ? part - 1 : part);

               for (int axis = 0; axis < 3; axis++) {
                  slice[cornerx * 3 + axis] = (float)((double)corners[a * 3 + axis] * (1.0 - t) + (double)corners[b * 3 + axis] * t);
               }
            }

            addProxy(proxies, slice, attachment);
         }
      }
   }

   private static void addProxy(List<EpicFightCapeCollisionGeometry.Proxy> proxies, float[] corners, int attachment) {
      float[] weights = new float[8];

      for (int corner = 0; corner < 8; corner++) {
         weights[corner] = weight(attachment, (double)corners[corner * 3 + 1]);
      }

      proxies.add(new EpicFightCapeCollisionGeometry.Proxy(corners, weights));
   }

   private static int attachment(EpicFightCapeCollisionGeometry.Bounds bounds) {
      return ApocalyptiumArmorMeshBaker.chestAttachmentAt(
         (double)(-(bounds.min[0] + bounds.max[0])) * 0.5, 24.0 - (double)(bounds.min[1] + bounds.max[1]) * 0.5, (double)(bounds.min[2] + bounds.max[2]) * 0.5
      );
   }

   private static float weight(int attachment, double localY) {
      return attachment == 8 ? 1.0F : (attachment == 7 ? 0.0F : (float)ApocalyptiumArmorMeshBaker.chestWeight(24.0 - localY));
   }

   private static float[] orientedCorners(ArmorMesh mesh) {
      float[][] axes = new float[3][3];
      int count = 0;
      float[] data = mesh.vertices();

      for (int face = 0; face < data.length && count < 3; face += 32) {
         float[] axis = new float[]{data[face + 5], data[face + 6], data[face + 7]};
         double length = Math.sqrt((double)dot(axis, axis));
         if (!(length < 1.0E-6)) {
            for (int a = 0; a < 3; a++) {
               axis[a] /= (float)length;
            }

            boolean perpendicular = true;

            for (int a = 0; a < count; a++) {
               if (Math.abs(dot(axis, axes[a])) > 1.0E-4F) {
                  perpendicular = false;
               }
            }

            if (perpendicular) {
               axes[count++] = axis;
            }
         }
      }

      if (count < 3) {
         axes = new float[][]{{1.0F, 0.0F, 0.0F}, {0.0F, 1.0F, 0.0F}, {0.0F, 0.0F, 1.0F}};
      }

      float[] min = new float[]{Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY};
      float[] max = new float[]{Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY};

      for (int p = 0; p < data.length; p += 8) {
         for (int ax = 0; ax < 3; ax++) {
            float projection = data[p] * axes[ax][0] + data[p + 1] * axes[ax][1] + data[p + 2] * axes[ax][2];
            min[ax] = Math.min(min[ax], projection);
            max[ax] = Math.max(max[ax], projection);
         }
      }

      float[] corners = new float[24];

      for (int corner = 0; corner < 8; corner++) {
         for (int axis = 0; axis < 3; axis++) {
            float extent = (corner & 1 << axis) == 0 ? min[axis] : max[axis];

            for (int ax = 0; ax < 3; ax++) {
               corners[corner * 3 + ax] = corners[corner * 3 + ax] + axes[axis][ax] * extent;
            }
         }
      }

      return corners;
   }

   private static float dot(float[] a, float[] b) {
      return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
   }

   private static EpicFightCapeCollisionGeometry.Bounds bounds(ArmorMesh mesh) {
      float[] min = new float[]{Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY};
      float[] max = new float[]{Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY};
      float[] data = mesh.vertices();

      for (int p = 0; p < data.length; p += 8) {
         for (int a = 0; a < 3; a++) {
            min[a] = Math.min(min[a], data[p + a]);
            max[a] = Math.max(max[a], data[p + a]);
         }
      }

      return new EpicFightCapeCollisionGeometry.Bounds(min, max);
   }

   private static record Bounds(float[] min, float[] max) {
      float volume() {
         return (this.max[0] - this.min[0]) * (this.max[1] - this.min[1]) * (this.max[2] - this.min[2]);
      }
   }

   private static record Proxy(float[] corners, float[] weights) {
   }
}

