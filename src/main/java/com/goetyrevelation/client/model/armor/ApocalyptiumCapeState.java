package com.goetyrevelation.client.model.armor;

public final class ApocalyptiumCapeState {
   public static final int COLUMNS = 5;
   public static final int ROWS = 15;
   private static final int COMPONENTS = 225;
   private final float[] rest = new float[225];
   private final float[] positions = new float[225];
   private final float[] previous = new float[225];
   private final float[] renderPrevious = new float[225];
   private final int[] edgeA = new int[450];
   private final int[] edgeB = new int[this.edgeA.length];
   private final float[] lengths = new float[this.edgeA.length];
   private final float[] chestTriangles;
   private final ArmorCapeCollision armorCollision;
   private final float[] tickMotion;
   private final float[] collisionStart;
   private final float[] edgeSweepStart;
   private final float[] constraintStart;
   private final float[] collisionPoint;
   private static final float COLLISION_MARGIN = 0.15F;
   private int edges;
   private int lastTick = Integer.MIN_VALUE;
   private double lastX;
   private double lastY;
   private double lastZ;
   private float lastYaw;
   private float lastPitch;
   private int lastLevel;

   public ApocalyptiumCapeState(float[] restGrid, float[] chestTriangles) {
      this(restGrid, chestTriangles, null);
   }

   public ApocalyptiumCapeState(float[] restGrid, float[] chestTriangles, ArmorCapeCollision armorCollision) {
      this.chestTriangles = chestTriangles;
      this.armorCollision = armorCollision;
      this.tickMotion = armorCollision == null ? null : new float[225];
      this.collisionStart = armorCollision == null ? null : new float[225];
      this.edgeSweepStart = armorCollision == null ? null : new float[225];
      this.constraintStart = armorCollision == null ? null : new float[225];
      this.collisionPoint = armorCollision == null ? null : new float[3];
      if (restGrid.length != 225) {
         throw new IllegalArgumentException("Cape rest grid size mismatch");
      } else {
         System.arraycopy(restGrid, 0, this.rest, 0, 225);

         for (int index = armorCollision == null ? 0 : 15; index < 225; index += 3) {
            this.collideChest(this.rest, index);
         }

         for (int row = 0; row < 15; row++) {
            for (int column = 0; column < 5; column++) {
               int index = (row * 5 + column) * 3;
               if (column > 0) {
                  this.edge(index, index - 3);
               }

               if (row > 0) {
                  this.edge(index, index - 15);
               }

               if (row > 0 && column > 0) {
                  this.edge(index, index - 18);
               }

               if (row > 0 && column < 4) {
                  this.edge(index, index - 12);
               }

               if (row > 1) {
                  this.edge(index, index - 30);
               }

               if (column > 1) {
                  this.edge(index, index - 6);
               }
            }
         }

         this.reset();
      }
   }

   public ArmorCapeCollision armorCollision() {
      return this.armorCollision;
   }

   private void edge(int a, int b) {
      this.edgeA[this.edges] = a;
      this.edgeB[this.edges] = b;
      float x = this.rest[a] - this.rest[b];
      float y = this.rest[a + 1] - this.rest[b + 1];
      float z = this.rest[a + 2] - this.rest[b + 2];
      this.lengths[this.edges++] = (float)Math.sqrt((double)(x * x + y * y + z * z));
   }

   private void reset() {
      System.arraycopy(this.rest, 0, this.positions, 0, 225);
      System.arraycopy(this.rest, 0, this.previous, 0, 225);
      System.arraycopy(this.rest, 0, this.renderPrevious, 0, 225);
      if (this.armorCollision != null) {
         this.armorCollision.resetHistory();
      }
   }

   public void restart() {
      this.lastTick = Integer.MIN_VALUE;
      this.reset();
   }

   public void update(Object level, int tick, double x, double y, double z, float yaw, float pitch, boolean inWater) {
      int levelId = System.identityHashCode(level);
      if (tick != this.lastTick || levelId != this.lastLevel) {
         double dx = x - this.lastX;
         double dy = y - this.lastY;
         double dz = z - this.lastZ;
         float turn = wrapDegrees(yaw - this.lastYaw);
         if (this.lastTick != Integer.MIN_VALUE
            && levelId == this.lastLevel
            && tick - this.lastTick == 1
            && !(dx * dx + dy * dy + dz * dz > 16.0)
            && !(Math.abs(turn) > 100.0F)) {
            System.arraycopy(this.positions, 0, this.renderPrevious, 0, 225);
            double radians = Math.toRadians((double)yaw);
            float sideways = (float)(dx * Math.cos(radians) - dz * Math.sin(radians)) * 16.0F;
            float backwards = (float)(dx * Math.sin(radians) - dz * Math.cos(radians)) * 16.0F;
            float accelerationX = clamp(-sideways * 0.28F - turn * 0.035F, -1.2F, 1.2F);
            float accelerationZ = clamp(-backwards * 0.35F + (pitch - this.lastPitch) * 2.0F, -1.0F, 1.5F);
            float accelerationY = clamp((float)dy * 3.0F, -0.8F, 0.8F);
            float damping = inWater ? 0.65F : 0.88F;
            if (this.armorCollision != null) {
               this.advanceArmor(accelerationX, accelerationY, accelerationZ, damping);
            } else {
               for (int index = 15; index < 225; index += 3) {
                  float weight = (float)(index / 15) / 14.0F;

                  for (int axis = 0; axis < 3; axis++) {
                     float current = this.positions[index + axis];
                     float inertia = (current - this.previous[index + axis]) * damping;
                     this.previous[index + axis] = current;
                     float force = axis == 0 ? accelerationX : (axis == 1 ? accelerationY + 0.12F : accelerationZ);
                     this.positions[index + axis] = this.positions[index + axis] + inertia + force * weight + (this.rest[index + axis] - current) * 0.012F;
                  }
               }

               for (int iteration = 0; iteration < 10; iteration++) {
                  for (int edge = 0; edge < this.edges; edge++) {
                     this.solve(edge);
                  }

                  for (int index = 15; index < 225; index += 3) {
                     if (this.chestTriangles.length > 0
                        && Math.abs(this.positions[index]) < 6.5F
                        && this.positions[index + 1] > 0.0F
                        && this.positions[index + 1] < 28.0F) {
                        this.positions[index + 2] = Math.max(3.4F, this.positions[index + 2]);
                     }

                     this.collideChest(this.positions, index);
                  }
               }
            }
         } else {
            this.reset();
         }

         if (this.armorCollision != null) {
            this.armorCollision.finishTick();
         }

         this.lastLevel = levelId;
         this.lastTick = tick;
         this.lastX = x;
         this.lastY = y;
         this.lastZ = z;
         this.lastYaw = yaw;
         this.lastPitch = pitch;
      }
   }

   private void advanceArmor(float accelerationX, float accelerationY, float accelerationZ, float damping) {
      double maximumPointMotion = 0.0;

      for (int index = 15; index < 225; index += 3) {
         float weight = (float)(index / 15) / 14.0F;

         for (int axis = 0; axis < 3; axis++) {
            int i = index + axis;
            float current = this.positions[i];
            float inertia = (current - this.previous[i]) * damping;
            float force = axis == 0 ? accelerationX : (axis == 1 ? accelerationY + 0.12F : accelerationZ);
            this.tickMotion[i] = inertia + force * weight + (this.rest[i] - current) * 0.012F;
            this.previous[i] = current;
         }

         double mx = (double)this.tickMotion[index];
         double my = (double)this.tickMotion[index + 1];
         double mz = (double)this.tickMotion[index + 2];
         double motion = Math.sqrt(mx * mx + my * my + mz * mz);
         if (Double.isFinite(motion)) {
            maximumPointMotion = Math.max(maximumPointMotion, motion);
         }
      }

      int steps = this.armorCollision.beginTick(maximumPointMotion);

      for (int step = 0; step < steps; step++) {
         this.armorCollision.prepareStep(step, steps);
         System.arraycopy(this.positions, 0, this.collisionStart, 0, 225);
         System.arraycopy(this.positions, 0, this.edgeSweepStart, 0, 225);

         for (int i = 15; i < 225; i++) {
            this.positions[i] = this.positions[i] + this.tickMotion[i] / (float)steps;
         }

         for (int iteration = 0; iteration < 10; iteration++) {
            System.arraycopy(this.positions, 0, this.constraintStart, 0, 225);

            for (int edge = 0; edge < this.edges; edge++) {
               this.solve(edge);
            }

            for (int i = 15; i < 225; i++) {
               this.previous[i] = this.previous[i] + (this.positions[i] - this.constraintStart[i]);
            }

            this.projectArmorNodes(this.positions, this.collisionStart, this.previous, iteration == 0);
            if (iteration >= 8) {
               System.arraycopy(this.positions, 0, this.constraintStart, 0, 225);
               this.projectArmorEdges(this.positions, this.edgeSweepStart, this.previous, true);
               this.projectArmorNodes(this.positions, this.constraintStart, this.previous, false);
            }

            System.arraycopy(this.positions, 0, this.collisionStart, 0, 225);
         }
      }
   }

   private void projectArmorNodes(float[] points, float[] source, float[] velocityHistory, boolean sweepGeometry) {
      for (int index = 15; index < 225; index += 3) {
         float x = points[index];
         float y = points[index + 1];
         float z = points[index + 2];
         if (this.chestTriangles.length > 0 && Math.abs(x) < 6.5F && y > 0.0F && y < 28.0F) {
            points[index + 2] = Math.max(3.4F, points[index + 2]);
         }

         this.collideChest(points, index);
         if (source == null) {
            this.armorCollision.projectRender(points, index);
         } else {
            this.armorCollision.projectTick(points, index, source[index], source[index + 1], source[index + 2], sweepGeometry);
         }

         if (velocityHistory != null) {
            velocityHistory[index] += points[index] - x;
            velocityHistory[index + 1] = velocityHistory[index + 1] + (points[index + 1] - y);
            velocityHistory[index + 2] = velocityHistory[index + 2] + (points[index + 2] - z);
         }
      }
   }

   private void projectArmorEdges(float[] points, float[] source, float[] velocityHistory, boolean sweepGeometry) {
      for (int edge = 0; edge < this.edges; edge++) {
         int a = this.edgeA[edge];
         int b = this.edgeB[edge];
         boolean fixedA = a < 15;
         boolean fixedB = b < 15;
         if (!fixedA || !fixedB) {
            double dx = (double)points[b] - (double)points[a];
            double dy = (double)points[b + 1] - (double)points[a + 1];
            double dz = (double)points[b + 2] - (double)points[a + 2];
            double length = Math.max((double)this.lengths[edge], Math.sqrt(dx * dx + dy * dy + dz * dz));
            if (Double.isFinite(length) && !(length <= 1.5)) {
               int samples = length > 3.0 ? 3 : 1;

               for (int sample = 1; sample <= samples; sample++) {
                  float t = (float)sample / (float)(samples + 1);
                  float u = 1.0F - t;
                  float x = points[a] * u + points[b] * t;
                  float y = points[a + 1] * u + points[b + 1] * t;
                  float z = points[a + 2] * u + points[b + 2] * t;
                  this.collisionPoint[0] = x;
                  this.collisionPoint[1] = y;
                  this.collisionPoint[2] = z;
                  if (source == null) {
                     this.armorCollision.projectRender(this.collisionPoint, 0);
                  } else {
                     this.armorCollision
                        .projectTick(
                           this.collisionPoint,
                           0,
                           source[a] * u + source[b] * t,
                           source[a + 1] * u + source[b + 1] * t,
                           source[a + 2] * u + source[b + 2] * t,
                           sweepGeometry
                        );
                  }

                  float cx = this.collisionPoint[0] - x;
                  float cy = this.collisionPoint[1] - y;
                  float cz = this.collisionPoint[2] - z;
                  double correction = Math.sqrt((double)cx * (double)cx + (double)cy * (double)cy + (double)cz * (double)cz);
                  if (Double.isFinite(correction) && correction != 0.0) {
                     float limit = (float)Math.min(1.0, 1.5 / correction);
                     float divisor = (fixedA ? 0.0F : u * u) + (fixedB ? 0.0F : t * t);
                     if (!fixedA) {
                        movePoint(points, velocityHistory, a, cx, cy, cz, u * limit / divisor);
                     }

                     if (!fixedB) {
                        movePoint(points, velocityHistory, b, cx, cy, cz, t * limit / divisor);
                     }
                  }
               }
            }
         }
      }
   }

   private static void movePoint(float[] points, float[] velocityHistory, int index, float x, float y, float z, float scale) {
      float oldX = points[index];
      float oldY = points[index + 1];
      float oldZ = points[index + 2];
      float newX = oldX + x * scale;
      float newY = oldY + y * scale;
      float newZ = oldZ + z * scale;
      if (Float.isFinite(newX) && Float.isFinite(newY) && Float.isFinite(newZ)) {
         points[index] = newX;
         points[index + 1] = newY;
         points[index + 2] = newZ;
         if (velocityHistory != null) {
            velocityHistory[index] += newX - oldX;
            velocityHistory[index + 1] = velocityHistory[index + 1] + (newY - oldY);
            velocityHistory[index + 2] = velocityHistory[index + 2] + (newZ - oldZ);
         }
      }
   }

   private void solve(int edge) {
      int a = this.edgeA[edge];
      int b = this.edgeB[edge];
      float dx = this.positions[b] - this.positions[a];
      float dy = this.positions[b + 1] - this.positions[a + 1];
      float dz = this.positions[b + 2] - this.positions[a + 2];
      float distance = (float)Math.sqrt((double)(dx * dx + dy * dy + dz * dz));
      if (!(distance < 1.0E-5F)) {
         boolean fixedA = a < 15;
         boolean fixedB = b < 15;
         if (!fixedA || !fixedB) {
            float scale = (distance - this.lengths[edge]) / distance / (float)(!fixedA && !fixedB ? 2 : 1);
            if (!fixedA) {
               this.positions[a] = this.positions[a] + dx * scale;
               this.positions[a + 1] = this.positions[a + 1] + dy * scale;
               this.positions[a + 2] = this.positions[a + 2] + dz * scale;
            }

            if (!fixedB) {
               this.positions[b] = this.positions[b] - dx * scale;
               this.positions[b + 1] = this.positions[b + 1] - dy * scale;
               this.positions[b + 2] = this.positions[b + 2] - dz * scale;
            }
         }
      }
   }

   private void collideChest(float[] points, int index) {
      float x = points[index];
      float y = points[index + 1];
      float back = points[index + 2];

      for (int i = 0; i < this.chestTriangles.length; i += 9) {
         float ax = this.chestTriangles[i];
         float ay = this.chestTriangles[i + 1];
         float bx = this.chestTriangles[i + 3];
         float by = this.chestTriangles[i + 4];
         float cx = this.chestTriangles[i + 6];
         float cy = this.chestTriangles[i + 7];
         if (!(x < Math.min(ax, Math.min(bx, cx)))
            && !(x > Math.max(ax, Math.max(bx, cx)))
            && !(y < Math.min(ay, Math.min(by, cy)))
            && !(y > Math.max(ay, Math.max(by, cy)))) {
            float determinant = (by - cy) * (ax - cx) + (cx - bx) * (ay - cy);
            float u = ((by - cy) * (x - cx) + (cx - bx) * (y - cy)) / determinant;
            float v = ((cy - ay) * (x - cx) + (ax - cx) * (y - cy)) / determinant;
            float w = 1.0F - u - v;
            if (u >= -1.0E-5F && v >= -1.0E-5F && w >= -1.0E-5F) {
               float surface = u * this.chestTriangles[i + 2] + v * this.chestTriangles[i + 5] + w * this.chestTriangles[i + 8];
               back = Math.max(back, surface + 0.15F);
            }
         }
      }

      points[index + 2] = back;
   }

   public void sample(float partialTick, float[] result) {
      for (int i = 0; i < 225; i++) {
         result[i] = this.renderPrevious[i] + (this.positions[i] - this.renderPrevious[i]) * partialTick;
      }

      if (this.armorCollision == null) {
         for (int index = 0; index < 225; index += 3) {
            this.collideChest(result, index);
         }
      } else {
         for (int pass = 0; pass < 2; pass++) {
            this.projectArmorNodes(result, null, null, false);
            this.projectArmorEdges(result, null, null, false);
         }

         this.projectArmorNodes(result, null, null, false);
      }
   }

   private static float clamp(float value, float min, float max) {
      return Math.max(min, Math.min(max, value));
   }

   private static float wrapDegrees(float value) {
      value %= 360.0F;
      if (value >= 180.0F) {
         value -= 360.0F;
      }

      if (value < -180.0F) {
         value += 360.0F;
      }

      return value;
   }
}

