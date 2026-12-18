package com.goetyrevelation.client.compat.epicfight;

import com.goetyrevelation.client.model.armor.ApocalyptiumArmorModel;
import com.goetyrevelation.client.model.armor.ArmorMesh;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import yesman.epicfight.api.client.model.MeshPartDefinition;
import yesman.epicfight.api.client.model.SingleGroupVertexBuilder;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.VanillaModelTransformer.VanillaMeshPartDefinition;
import yesman.epicfight.api.utils.math.QuaternionUtils;
import yesman.epicfight.api.utils.math.Vec2f;
import yesman.epicfight.api.utils.math.Vec3f;

final class ApocalyptiumArmorMeshBaker {
   private static final String[] BONES = new String[]{"head", "body", "right_arm", "left_arm", "right_leg", "left_leg"};
   private static final String[] PARTS = new String[]{"head", "body", "rightArm", "leftArm", "rightLeg", "leftLeg"};
   private static final int[] UPPER = new int[]{9, 8, 11, 16, 1, 4};
   private static final int[] LOWER = new int[]{9, 7, 12, 17, 2, 5};
   private static final int[] MIDDLE = new int[]{9, 7, 14, 19, 3, 6};
   private static final double[] CHEST_Y = new double[]{13.6666F, 15.8333F, 18.0, 20.1666F, 22.3333F};
   private static final double[] CHEST_WEIGHT = new double[]{0.23F, 0.254F, 0.5, 0.744F, 0.77F};
   private final List<SingleGroupVertexBuilder> vertices = new ArrayList<>();
   private final Map<MeshPartDefinition, IntList> indices = new LinkedHashMap<>();

   private ApocalyptiumArmorMeshBaker() {
   }

   static SkinnedMesh bake(ArmorMesh[] meshes) {
      ApocalyptiumArmorMeshBaker baker = new ApocalyptiumArmorMeshBaker();
      ModelPart root = ApocalyptiumArmorModel.createLayer().bakeRoot();

      for (ArmorMesh mesh : meshes) {
         validate(mesh);
         PartPose initial = root.getChild(BONES[mesh.bone()]).storePose();
         PoseStack pose = new PoseStack();
         pose.mulPose(QuaternionUtils.YP.rotationDegrees(180.0F));
         pose.mulPose(QuaternionUtils.XP.rotationDegrees(180.0F));
         pose.translate(0.0F, -24.0F, 0.0F);
         pose.translate(initial.x, initial.y, initial.z);
         pose.mulPose(new Quaternionf().rotationZYX(initial.zRot, initial.yRot, initial.xRot));
         List<ApocalyptiumArmorMeshBaker.Vertex> transformed = new ArrayList<>();
         float[] data = mesh.vertices();

         for (int i = 0; i < data.length; i += 8) {
            Vector4f p = new Vector4f(data[i], data[i + 1], data[i + 2], 1.0F).mul(pose.last().pose());
            Vector3f n = new Vector3f(data[i + 5], data[i + 6], data[i + 7]).mul(pose.last().normal());
            transformed.add(
               new ApocalyptiumArmorMeshBaker.Vertex(
                  (double)p.x(), (double)p.y(), (double)p.z(), (double)data[i + 3], (double)data[i + 4], (double)n.x(), (double)n.y(), (double)n.z()
               )
            );
         }

         IntList partIndices = baker.indices.computeIfAbsent(VanillaMeshPartDefinition.of(PARTS[mesh.bone()]), key -> new IntArrayList());
         int attachment = mesh.bone() == 1 ? chestAttachment(transformed) : -1;

         for (int i = 0; i < transformed.size(); i += 4) {
            List<ApocalyptiumArmorMeshBaker.Vertex> face = transformed.subList(i, i + 4);
            if (mesh.bone() != 0 && attachment < 0) {
               if (mesh.bone() == 1) {
                  baker.chest(face, partIndices);
               } else {
                  baker.limb(face, mesh.bone(), partIndices);
               }
            } else {
               baker.emit(face, attachment >= 0 ? attachment : 9, false, partIndices);
            }
         }
      }

      return SingleGroupVertexBuilder.loadVertexInformation(baker.vertices, baker.indices);
   }

   private static void validate(ArmorMesh mesh) {
      if (mesh.bone() >= 0 && mesh.bone() < BONES.length && mesh.vertices().length != 0 && mesh.vertices().length % 32 == 0) {
         for (float value : mesh.vertices()) {
            if (!Float.isFinite(value)) {
               throw new IllegalArgumentException("Non-finite armor vertex");
            }
         }
      } else {
         throw new IllegalArgumentException("Invalid Apocalyptium armor quad mesh");
      }
   }

   private static int chestAttachment(List<ApocalyptiumArmorMeshBaker.Vertex> mesh) {
      double[] min = new double[]{Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
      double[] max = new double[]{Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY};

      for (ApocalyptiumArmorMeshBaker.Vertex v : mesh) {
         for (int axis = 0; axis < 3; axis++) {
            min[axis] = Math.min(min[axis], v.coordinate(axis));
            max[axis] = Math.max(max[axis], v.coordinate(axis));
         }
      }

      double x = (min[0] + max[0]) * 0.5;
      double y = (min[1] + max[1]) * 0.5;
      double z = (min[2] + max[2]) * 0.5;
      return chestAttachmentAt(x, y, z);
   }

   static int chestAttachmentAt(double x, double y, double z) {
      return x >= -6.0 && x < 6.0 && y >= 11.0 && y < 25.0 && z >= -3.0 && z < 3.0 ? -1 : (y < 18.0 ? 7 : 8);
   }

   private void chest(List<ApocalyptiumArmorMeshBaker.Vertex> face, IntList target) {
      for (List<ApocalyptiumArmorMeshBaker.Vertex> half : split(face, 0, 0.0)) {
         List<ApocalyptiumArmorMeshBaker.Vertex> remaining = half;

         for (double plane : CHEST_Y) {
            List<List<ApocalyptiumArmorMeshBaker.Vertex>> pieces = split(remaining, 1, plane);
            this.emit(pieces.get(0), 8, true, target);
            remaining = pieces.get(1);
         }

         this.emit(remaining, 8, true, target);
      }
   }

   static double[] chestClipPlanes() {
      return (double[])CHEST_Y.clone();
   }

   static double chestWeight(double y) {
      if (y < CHEST_Y[0]) {
         return 0.0;
      } else {
         for (int i = 1; i < CHEST_Y.length; i++) {
            if (y <= CHEST_Y[i]) {
               double t = (y - CHEST_Y[i - 1]) / (CHEST_Y[i] - CHEST_Y[i - 1]);
               return CHEST_WEIGHT[i - 1] + t * (CHEST_WEIGHT[i] - CHEST_WEIGHT[i - 1]);
            }
         }

         return 1.0;
      }
   }

   private void limb(List<ApocalyptiumArmorMeshBaker.Vertex> face, int bone, IntList target) {
      double plane = bone < 4 ? 19.0 : 6.0;
      boolean above = false;
      boolean below = false;

      for (ApocalyptiumArmorMeshBaker.Vertex v : face) {
         above |= v.y > plane;
         below |= v.y < plane;
      }

      if (above && below) {
         List<List<ApocalyptiumArmorMeshBaker.Vertex>> pieces = split(face, 1, plane);
         this.emit(pieces.get(0), LOWER[bone], false, target);
         List<ApocalyptiumArmorMeshBaker.Vertex> upper = pieces.get(1);
         this.emit(upper, UPPER[bone], false, target);
         boolean nativePairedCut = face.get(0).y > plane != face.get(1).y > plane && face.get(3).y > plane != face.get(2).y > plane;
         boolean nativeEdgeRises = face.get(1).y > face.get(0).y;

         for (int i = 0; i < upper.size(); i++) {
            ApocalyptiumArmorMeshBaker.Vertex a = upper.get(i);
            ApocalyptiumArmorMeshBaker.Vertex b = upper.get((i + 1) % upper.size());
            if (a.y == plane && b.y == plane && !a.samePosition(b)) {
               if (nativePairedCut && nativeEdgeRises) {
                  this.seam(a, b, bone, target);
               } else {
                  this.seam(b, a, bone, target);
               }
            }
         }
      } else {
         this.emit(face, above ? UPPER[bone] : LOWER[bone], false, target);
      }
   }

   private void seam(ApocalyptiumArmorMeshBaker.Vertex a, ApocalyptiumArmorMeshBaker.Vertex b, int bone, IntList target) {
      boolean crossesZ = a.z < 0.0 && b.z > 0.0 || a.z > 0.0 && b.z < 0.0;
      if (crossesZ) {
         ApocalyptiumArmorMeshBaker.Vertex cut = intersection(a, b, 2, 0.0);
         this.seamSegment(a, cut, bone, true, target);
         this.seamSegment(cut, b, bone, true, target);
      } else {
         this.seamSegment(a, b, bone, false, target);
      }
   }

   private void seamSegment(ApocalyptiumArmorMeshBaker.Vertex a, ApocalyptiumArmorMeshBaker.Vertex b, int bone, boolean crossedZ, IntList target) {
      boolean front = (a.z + b.z) * 0.5 < 0.0 == bone >= 4;
      if (front) {
         this.bridge(a, b, MIDDLE[bone], UPPER[bone], target);
         this.bridge(a, b, LOWER[bone], MIDDLE[bone], target);
      } else if (crossedZ) {
         this.bridge(a, b, LOWER[bone], UPPER[bone], target);
      }
   }

   private void bridge(ApocalyptiumArmorMeshBaker.Vertex a, ApocalyptiumArmorMeshBaker.Vertex b, int firstJoint, int secondJoint, IntList target) {
      int start = this.vertices.size();
      this.addVertex(a, firstJoint, false);
      this.addVertex(b, firstJoint, false);
      this.addVertex(b, secondJoint, false);
      this.addVertex(a, secondJoint, false);
      triangle(target, start, start + 1, start + 3);
      triangle(target, start + 3, start + 1, start + 2);
   }

   private static List<List<ApocalyptiumArmorMeshBaker.Vertex>> split(List<ApocalyptiumArmorMeshBaker.Vertex> face, int axis, double plane) {
      boolean above = false;
      boolean below = false;

      for (ApocalyptiumArmorMeshBaker.Vertex v : face) {
         above |= v.coordinate(axis) > plane;
         below |= v.coordinate(axis) < plane;
      }

      if (!above) {
         return List.of(face, List.of());
      } else {
         return !below ? List.of(List.of(), face) : List.of(clip(face, axis, plane, false), clip(face, axis, plane, true));
      }
   }

   private static List<ApocalyptiumArmorMeshBaker.Vertex> clip(List<ApocalyptiumArmorMeshBaker.Vertex> input, int axis, double plane, boolean positive) {
      List<ApocalyptiumArmorMeshBaker.Vertex> result = new ArrayList<>();
      if (input.isEmpty()) {
         return result;
      } else {
         ApocalyptiumArmorMeshBaker.Vertex previous = input.get(input.size() - 1);
         boolean previousInside = positive ? previous.coordinate(axis) >= plane : previous.coordinate(axis) <= plane;

         for (ApocalyptiumArmorMeshBaker.Vertex current : input) {
            boolean inside = positive ? current.coordinate(axis) >= plane : current.coordinate(axis) <= plane;
            if (inside != previousInside) {
               append(result, intersection(previous, current, axis, plane));
            }

            if (inside) {
               append(result, current);
            }

            previous = current;
            previousInside = inside;
         }

         if (result.size() > 1 && result.get(0).samePosition(result.get(result.size() - 1))) {
            result.remove(result.size() - 1);
         }

         return result;
      }
   }

   private static void append(List<ApocalyptiumArmorMeshBaker.Vertex> result, ApocalyptiumArmorMeshBaker.Vertex v) {
      if (result.isEmpty() || !result.get(result.size() - 1).samePosition(v)) {
         result.add(v);
      }
   }

   private static ApocalyptiumArmorMeshBaker.Vertex intersection(
      ApocalyptiumArmorMeshBaker.Vertex a, ApocalyptiumArmorMeshBaker.Vertex b, int axis, double plane
   ) {
      double t = (plane - a.coordinate(axis)) / (b.coordinate(axis) - a.coordinate(axis));
      ApocalyptiumArmorMeshBaker.Vertex v = a.interpolate(b, Math.max(0.0, Math.min(1.0, t)));
      return new ApocalyptiumArmorMeshBaker.Vertex(axis == 0 ? plane : v.x, axis == 1 ? plane : v.y, axis == 2 ? plane : v.z, v.u, v.v, v.nx, v.ny, v.nz);
   }

   private void emit(List<ApocalyptiumArmorMeshBaker.Vertex> polygon, int joint, boolean chest, IntList target) {
      if (polygon.size() >= 3) {
         int start = this.vertices.size();

         for (ApocalyptiumArmorMeshBaker.Vertex v : polygon) {
            this.addVertex(v, joint, chest);
         }

         for (int i = 1; i + 1 < polygon.size(); i++) {
            if (hasArea(polygon.get(0), polygon.get(i), polygon.get(i + 1))) {
               triangle(target, start, start + i, start + i + 1);
            }
         }
      }
   }

   private void addVertex(ApocalyptiumArmorMeshBaker.Vertex v, int joint, boolean chest) {
      double weight = chest ? chestWeight(v.y) : 1.0;
      int firstJoint = chest && weight == 0.0 ? 7 : joint;
      int count = chest && weight > 0.0 && weight < 1.0 ? 2 : 1;
      this.vertices
         .add(
            new SingleGroupVertexBuilder()
               .setPosition(new Vec3f((float)(v.x / 16.0), (float)(v.y / 16.0), (float)(v.z / 16.0)))
               .setNormal(new Vec3f((float)v.nx, (float)v.ny, (float)v.nz))
               .setTextureCoordinate(new Vec2f((float)v.u, (float)v.v))
               .setEffectiveJointIDs(new Vec3f((float)firstJoint, count == 2 ? 7.0F : 0.0F, 0.0F))
               .setEffectiveJointWeights(new Vec3f(count == 2 ? (float)weight : 1.0F, count == 2 ? (float)(1.0 - weight) : 0.0F, 0.0F))
               .setEffectiveJointNumber(count)
         );
   }

   private static void triangle(IntList target, int a, int b, int c) {
      for (int index : new int[]{a, b, c}) {
         target.add(index);
         target.add(index);
         target.add(index);
      }
   }

   private static boolean hasArea(ApocalyptiumArmorMeshBaker.Vertex a, ApocalyptiumArmorMeshBaker.Vertex b, ApocalyptiumArmorMeshBaker.Vertex c) {
      double ux = b.x - a.x;
      double uy = b.y - a.y;
      double uz = b.z - a.z;
      double vx = c.x - a.x;
      double vy = c.y - a.y;
      double vz = c.z - a.z;
      return uy * vz - uz * vy != 0.0 || uz * vx - ux * vz != 0.0 || ux * vy - uy * vx != 0.0;
   }

   private static record Vertex(double x, double y, double z, double u, double v, double nx, double ny, double nz) {
      double coordinate(int axis) {
         return axis == 0 ? this.x : (axis == 1 ? this.y : this.z);
      }

      boolean samePosition(ApocalyptiumArmorMeshBaker.Vertex other) {
         return this.x == other.x && this.y == other.y && this.z == other.z;
      }

      ApocalyptiumArmorMeshBaker.Vertex interpolate(ApocalyptiumArmorMeshBaker.Vertex other, double t) {
         if (t == 0.0) {
            return this;
         } else {
            return t == 1.0
               ? other
               : new ApocalyptiumArmorMeshBaker.Vertex(
                  this.x + (other.x - this.x) * t,
                  this.y + (other.y - this.y) * t,
                  this.z + (other.z - this.z) * t,
                  this.u + (other.u - this.u) * t,
                  this.v + (other.v - this.v) * t,
                  this.nx + (other.nx - this.nx) * t,
                  this.ny + (other.ny - this.ny) * t,
                  this.nz + (other.nz - this.nz) * t
               );
         }
      }
   }
}

