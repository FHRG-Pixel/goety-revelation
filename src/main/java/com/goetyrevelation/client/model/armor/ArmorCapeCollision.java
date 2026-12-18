package com.goetyrevelation.client.model.armor;

public final class ArmorCapeCollision {
   private static final int BOX_COMPONENTS = 24;
   private static final double MARGIN = 0.18;
   private static final double SKIN = 0.001;
   private static final double EPSILON = 1.0E-8;
   private static final double MAX_PROJECTION_TRAVEL = 64.0;
   private static final int[][] FACES = new int[][]{{0, 4, 6, 2}, {1, 3, 7, 5}, {0, 1, 5, 4}, {2, 6, 7, 3}, {0, 2, 3, 1}, {4, 5, 7, 6}};
   private static final ArmorCapeCollision.Geometry EMPTY = new ArmorCapeCollision.Geometry(new float[0]);
   private ArmorCapeCollision.Geometry tick = EMPTY;
   private ArmorCapeCollision.Geometry render = EMPTY;
   private ArmorCapeCollision.Geometry history;
   private ArmorCapeCollision.Geometry activeTick;
   private ArmorCapeCollision.Geometry activeStart;
   private ArmorCapeCollision.Geometry stepStart = EMPTY;
   private ArmorCapeCollision.Geometry stepEnd = EMPTY;

   public void setTickGeometry(float[] corners) {
      this.tick = copyGeometry(corners);
   }

   public void setRenderGeometry(float[] corners) {
      this.render = copyGeometry(corners);
   }

   public void resetHistory() {
      this.history = null;
      this.activeTick = null;
      this.activeStart = null;
      this.stepStart = EMPTY;
      this.stepEnd = EMPTY;
   }

   private static ArmorCapeCollision.Geometry copyGeometry(float[] corners) {
      if (corners != null && corners.length != 0) {
         if (corners.length % 24 != 0) {
            throw new IllegalArgumentException("Cape collision geometry must contain complete 24-float boxes");
         } else {
            return new ArmorCapeCollision.Geometry((float[])corners.clone());
         }
      } else {
         return EMPTY;
      }
   }

   int beginTick(double maximumPointMotion) {
      this.activeTick = this.tick;
      this.activeStart = this.history != null && this.history.corners.length == this.activeTick.corners.length ? this.history : null;
      double maximum = Double.isFinite(maximumPointMotion) ? Math.max(0.0, maximumPointMotion) : 0.0;
      if (this.activeStart != null) {
         for (int box = 0; box < this.activeTick.boxes.length; box++) {
            if (this.activeStart.boxes[box] != null && this.activeTick.boxes[box] != null) {
               for (int corner = 0; corner < 24; corner += 3) {
                  int i = box * 24 + corner;
                  double dx = (double)this.activeTick.corners[i] - (double)this.activeStart.corners[i];
                  double dy = (double)this.activeTick.corners[i + 1] - (double)this.activeStart.corners[i + 1];
                  double dz = (double)this.activeTick.corners[i + 2] - (double)this.activeStart.corners[i + 2];
                  maximum = Math.max(maximum, Math.sqrt(dx * dx + dy * dy + dz * dz));
               }
            }
         }
      }

      return (int)Math.max(1.0, Math.min(4.0, Math.ceil(maximum / 1.5)));
   }

   void prepareStep(int step, int steps) {
      this.stepStart = step == 0 ? (this.activeStart == null ? this.activeTick : this.activeStart) : this.stepEnd;
      this.stepEnd = step + 1 != steps && this.activeStart != null
         ? interpolate(this.activeStart, this.activeTick, (double)(step + 1) / (double)steps)
         : this.activeTick;
   }

   void finishTick() {
      this.history = this.activeTick == null ? this.tick : this.activeTick;
      this.activeTick = null;
      this.activeStart = null;
   }

   private static ArmorCapeCollision.Geometry interpolate(ArmorCapeCollision.Geometry from, ArmorCapeCollision.Geometry to, double fraction) {
      float[] corners = new float[to.corners.length];

      for (int box = 0; box < to.boxes.length; box++) {
         int offset = box * 24;

         for (int j = 0; j < 24; j++) {
            int i = offset + j;
            corners[i] = from.boxes[box] != null && to.boxes[box] != null
               ? (float)((double)from.corners[i] * (1.0 - fraction) + (double)to.corners[i] * fraction)
               : to.corners[i];
         }
      }

      return new ArmorCapeCollision.Geometry(corners);
   }

   void projectTick(float[] points, int index, float oldX, float oldY, float oldZ, boolean sweepGeometry) {
      project(points, index, oldX, oldY, oldZ, this.stepEnd, sweepGeometry ? this.stepStart : this.stepEnd, true);
   }

   void projectRender(float[] points, int index) {
      project(points, index, points[index], points[index + 1], points[index + 2], this.render, this.render, false);
   }

   private static void project(
      float[] points,
      int index,
      float oldX,
      float oldY,
      float oldZ,
      ArmorCapeCollision.Geometry geometry,
      ArmorCapeCollision.Geometry oldGeometry,
      boolean sweep
   ) {
      double x = (double)points[index];
      double y = (double)points[index + 1];
      double z = (double)points[index + 2];
      if (Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)) {
         boolean inside = geometry.contains(x, y, z);
         boolean finiteOld = Float.isFinite(oldX) && Float.isFinite(oldY) && Float.isFinite(oldZ);
         if (sweep && finiteOld) {
            ArmorCapeCollision.Hit[] hits = null;
            int count = 0;
            double coveredUntil = -1.0;

            for (int i = 0; i < geometry.boxes.length; i++) {
               ArmorCapeCollision.Box box = geometry.boxes[i];
               if (box != null) {
                  ArmorCapeCollision.Hit hit = box.interval((double)oldX, (double)oldY, (double)oldZ, x, y, z, box.oldBox(oldGeometry, i));
                  if (hit != null) {
                     if (hits == null) {
                        hits = new ArmorCapeCollision.Hit[geometry.boxes.length];
                     }

                     int insert;
                     for (insert = count++; insert > 0 && hits[insert - 1].time > hit.time; insert--) {
                        hits[insert] = hits[insert - 1];
                     }

                     hits[insert] = hit;
                     if (hit.plane == null) {
                        coveredUntil = Math.max(coveredUntil, hit.leave);
                     }
                  }
               }
            }

            ArmorCapeCollision.Hit first = null;

            for (int ix = 0; ix < count; ix++) {
               ArmorCapeCollision.Hit hit = hits[ix];
               if (!(hit.time <= coveredUntil)) {
                  first = hit;
                  break;
               }

               coveredUntil = Math.max(coveredUntil, hit.leave);
            }

            if (first != null && first.plane != null) {
               double correction = 0.001 - ArmorCapeCollision.Box.distance(first.plane, x, y, z);
               if (correction > 0.0) {
                  float[] candidate = new float[3];
                  if (geometry.escape(x, y, z, first.plane, correction, candidate)) {
                     System.arraycopy(candidate, 0, points, index, 3);
                     return;
                  }
               }
            }
         }

         if (inside) {
            geometry.projectOutside(points, index, x, y, z);
         }
      }
   }

   private static final class Box {
      final double[][] planes = new double[12][];

      static ArmorCapeCollision.Box create(float[] corners, int offset) {
         double[][] vertices = new double[8][3];
         double[] center = new double[3];

         for (int i = 0; i < 8; i++) {
            for (int axis = 0; axis < 3; axis++) {
               float value = corners[offset + i * 3 + axis];
               if (!Float.isFinite(value)) {
                  return null;
               }

               vertices[i][axis] = (double)value;
               center[axis] += (double)value / 8.0;
            }
         }

         double[][] axes = new double[3][3];
         double product = 1.0;

         for (int axis = 0; axis < 3; axis++) {
            int bit = 1 << axis;

            for (int i = 0; i < 8; i++) {
               if ((i & bit) == 0) {
                  for (int j = 0; j < 3; j++) {
                     axes[axis][j] = axes[axis][j] + (vertices[i | bit][j] - vertices[i][j]) / 4.0;
                  }
               }
            }

            double length = Math.sqrt(dot(axes[axis], axes[axis]));
            if (length < 1.0E-5) {
               return null;
            }

            product *= length;
         }

         double determinant = dot(axes[0], cross(axes[1], axes[2]));
         if (Double.isFinite(determinant) && !(Math.abs(determinant) < product * 1.0E-5)) {
            ArmorCapeCollision.Box box = new ArmorCapeCollision.Box();

            for (int face = 0; face < ArmorCapeCollision.FACES.length; face++) {
               int[] cornersOnFace = ArmorCapeCollision.FACES[face];

               for (int triangle = 0; triangle < 2; triangle++) {
                  double[] a = vertices[cornersOnFace[0]];
                  double[] b = vertices[cornersOnFace[triangle + 1]];
                  double[] c = vertices[cornersOnFace[triangle + 2]];
                  double[] ab = subtract(b, a);
                  double[] ac = subtract(c, a);
                  double[] normal = cross(ab, ac);
                  double length = Math.sqrt(dot(normal, normal));
                  if (Double.isFinite(length) && !(length < 1.0E-8)) {
                     for (int axis = 0; axis < 3; axis++) {
                        normal[axis] /= length;
                     }

                     double outward = dot(normal, subtract(a, center));
                     if (!(Math.abs(outward) < 1.0E-8)) {
                        if (outward < 0.0) {
                           for (int axis = 0; axis < 3; axis++) {
                              normal[axis] = -normal[axis];
                           }
                        }

                        double support = -Double.MAX_VALUE;

                        for (double[] vertex : vertices) {
                           support = Math.max(support, dot(normal, vertex));
                        }

                        support += 0.18;
                        if (Double.isFinite(support)) {
                           box.planes[face * 2 + triangle] = new double[]{normal[0], normal[1], normal[2], support};
                        }
                     }
                  }
               }

               if (box.planes[face * 2] == null && box.planes[face * 2 + 1] == null) {
                  return null;
               }
            }

            return box;
         } else {
            return null;
         }
      }

      boolean contains(double x, double y, double z) {
         for (double[] plane : this.planes) {
            if (plane != null && distance(plane, x, y, z) > 0.0) {
               return false;
            }
         }

         return true;
      }

      ArmorCapeCollision.Box oldBox(ArmorCapeCollision.Geometry geometry, int index) {
         ArmorCapeCollision.Box old = index < geometry.boxes.length ? geometry.boxes[index] : null;
         if (old == null) {
            return this;
         } else {
            for (int i = 0; old != this && i < this.planes.length; i++) {
               if (this.planes[i] == null != (old.planes[i] == null)) {
                  return this;
               }
            }

            return old;
         }
      }

      ArmorCapeCollision.Hit interval(double oldX, double oldY, double oldZ, double x, double y, double z, ArmorCapeCollision.Box old) {
         double enter = 0.0;
         double leave = 1.0;
         double[] entryPlane = null;

         for (int i = 0; i < this.planes.length; i++) {
            double[] plane = this.planes[i];
            if (plane != null) {
               double end = distance(plane, x, y, z);
               double start = distance(old.planes[i], oldX, oldY, oldZ);
               if (start > 0.0 && end > 0.0) {
                  return null;
               }

               if (start > 0.0 && end <= 0.0) {
                  double time = start / (start - end);
                  if (time >= enter) {
                     enter = time;
                     entryPlane = plane;
                  }
               } else if (start <= 0.0 && end > 0.0) {
                  leave = Math.min(leave, start / (start - end));
               }

               if (enter > leave) {
                  return null;
               }
            }
         }

         return new ArmorCapeCollision.Hit(enter, leave, entryPlane);
      }

      double rayExit(double x, double y, double z, double[] direction) {
         double exit = Double.POSITIVE_INFINITY;

         for (double[] plane : this.planes) {
            if (plane != null) {
               double rate = plane[0] * direction[0] + plane[1] * direction[1] + plane[2] * direction[2];
               if (rate > 1.0E-8) {
                  exit = Math.min(exit, (0.001 - distance(plane, x, y, z)) / rate);
               }
            }
         }

         return exit;
      }

      private static double distance(double[] plane, double x, double y, double z) {
         return plane[0] * x + plane[1] * y + plane[2] * z - plane[3];
      }

      private static double dot(double[] a, double[] b) {
         return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
      }

      private static double[] subtract(double[] a, double[] b) {
         return new double[]{a[0] - b[0], a[1] - b[1], a[2] - b[2]};
      }

      private static double[] cross(double[] a, double[] b) {
         return new double[]{a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
      }
   }

   private static final class Geometry {
      final float[] corners;
      final ArmorCapeCollision.Box[] boxes;

      Geometry(float[] corners) {
         this.corners = corners;
         this.boxes = new ArmorCapeCollision.Box[corners.length / 24];

         for (int i = 0; i < this.boxes.length; i++) {
            this.boxes[i] = ArmorCapeCollision.Box.create(corners, i * 24);
         }
      }

      boolean contains(double x, double y, double z) {
         for (ArmorCapeCollision.Box box : this.boxes) {
            if (box != null && box.contains(x, y, z)) {
               return true;
            }
         }

         return false;
      }

      private boolean outsideCandidate(double x, double y, double z, float[] candidate) {
         float fx = (float)x;
         float fy = (float)y;
         float fz = (float)z;
         if (Float.isFinite(fx) && Float.isFinite(fy) && Float.isFinite(fz) && !this.contains((double)fx, (double)fy, (double)fz)) {
            candidate[0] = fx;
            candidate[1] = fy;
            candidate[2] = fz;
            return true;
         } else {
            return false;
         }
      }

      void projectOutside(float[] points, int index, double x, double y, double z) {
         float[] candidate = new float[3];
         float[] best = new float[3];
         double shortest = Double.POSITIVE_INFINITY;

         for (int fallback = 0; fallback < 2; fallback++) {
            for (ArmorCapeCollision.Box box : this.boxes) {
               if (box != null && box.contains(x, y, z)) {
                  for (double[] plane : box.planes) {
                     if (plane != null) {
                        double correction = 0.001 - ArmorCapeCollision.Box.distance(plane, x, y, z);
                        if (Double.isFinite(correction) && !(correction < 0.0) && !(correction > 64.0)) {
                           boolean valid = fallback == 0
                              ? this.outsideCandidate(x + plane[0] * correction, y + plane[1] * correction, z + plane[2] * correction, candidate)
                              : this.escape(x, y, z, plane, correction, candidate);
                           if (valid) {
                              double dx = (double)candidate[0] - x;
                              double dy = (double)candidate[1] - y;
                              double dz = (double)candidate[2] - z;
                              double squared = dx * dx + dy * dy + dz * dz;
                              if (!(squared > 4096.0) && squared < shortest) {
                                 shortest = squared;
                                 System.arraycopy(candidate, 0, best, 0, 3);
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (Double.isFinite(shortest)) {
               System.arraycopy(best, 0, points, index, 3);
               return;
            }
         }
      }

      boolean escape(double x, double y, double z, double[] direction, double minimum, float[] candidate) {
         double travel = minimum;

         for (int pass = 0; pass <= this.boxes.length; pass++) {
            if (!Double.isFinite(travel) || travel < 0.0 || travel > 64.0) {
               return false;
            }

            double cx = x + direction[0] * travel;
            double cy = y + direction[1] * travel;
            double cz = z + direction[2] * travel;
            if (this.outsideCandidate(cx, cy, cz, candidate)) {
               double dx = (double)candidate[0] - x;
               double dy = (double)candidate[1] - y;
               double dz = (double)candidate[2] - z;
               return dx * dx + dy * dy + dz * dz <= 4096.0;
            }

            cx = (double)((float)cx);
            cy = (double)((float)cy);
            cz = (double)((float)cz);
            double extension = 0.0;

            for (ArmorCapeCollision.Box box : this.boxes) {
               if (box != null && box.contains(cx, cy, cz)) {
                  double exit = box.rayExit(cx, cy, cz, direction);
                  if (!Double.isFinite(exit)) {
                     return false;
                  }

                  extension = Math.max(extension, exit);
               }
            }

            if (!(extension > 0.0)) {
               return false;
            }

            travel += extension + 0.001;
            if (travel > 64.0) {
               return false;
            }
         }

         return false;
      }
   }

   private static final class Hit {
      final double time;
      final double leave;
      final double[] plane;

      Hit(double time, double leave, double[] plane) {
         this.time = time;
         this.leave = leave;
         this.plane = plane;
      }
   }
}

