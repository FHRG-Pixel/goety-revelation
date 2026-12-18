package com.goetyrevelation.client.particle;

import com.goetyrevelation.particle.FreeSnowGatherParticleOption;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * 围绕某个实体螺旋内收的雪片（原作 {@code FreeSnowGatherParticle}）。
 */
public class FreeSnowGatherParticle extends TextureSheetParticle {

    private static final int FRAME_TICKS = 4;

    private final SpriteSet sprites;
    private final Entity owner;
    private double centerX;
    private double centerY;
    private double centerZ;
    private final double heightOffset;
    private final float yawSpeed;
    private final float radiusSpeed;
    private final float minRadius;
    private float yaw;
    private float radius;
    private float rollDelta;

    public FreeSnowGatherParticle(ClientLevel level, double x, double y, double z,
            FreeSnowGatherParticleOption options, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.lifetime = 16;
        this.hasPhysics = false;
        this.quadSize = options.size();
        this.setColor(options.red(), options.green(), options.blue());
        this.owner = level.getEntity(options.ownerId());
        this.centerX = this.owner == null ? x : this.owner.getX();
        this.centerY = this.owner == null ? y : this.owner.getY();
        this.centerZ = this.owner == null ? z : this.owner.getZ();
        this.heightOffset = y - this.centerY;
        this.yaw = (float) Math.atan2(z - this.centerZ, x - this.centerX);
        this.radius = (float) Math.sqrt((x - this.centerX) * (x - this.centerX)
                + (z - this.centerZ) * (z - this.centerZ));
        this.yawSpeed = (this.random.nextBoolean() ? 1.0F : -1.0F) * (0.15F + this.random.nextFloat() * 0.1F);
        this.minRadius = Math.min(this.radius, 0.75F + this.random.nextFloat() * 0.2F);
        this.radiusSpeed = (this.radius - this.minRadius) / (float) this.lifetime;
        this.roll = this.random.nextFloat() * 360.0F;
        this.rollDelta = this.random.nextFloat() * 2.0F - 1.0F;
        this.setAlpha(0.7F);
        this.setSprite(sprites.get(0, 3));
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (++this.age >= this.lifetime || (this.owner != null && this.owner.isRemoved())) {
            this.remove();
            return;
        }
        this.yaw += this.yawSpeed;
        this.roll += this.rollDelta;
        this.radius = Math.max(this.minRadius, this.radius - this.radiusSpeed);
        if (this.owner != null) {
            this.centerX = this.owner.getX();
            this.centerY = this.owner.getY();
            this.centerZ = this.owner.getZ();
        }
        this.setPos(
                this.centerX + this.radius * Math.cos(this.yaw),
                this.centerY + Mth.sin((float) this.age / (float) this.lifetime * 1.5707964F + 1.5707964F)
                        * this.heightOffset - 2.0D,
                this.centerZ + this.radius * Math.sin(this.yaw));
        this.setSprite(this.sprites.get(this.age / FRAME_TICKS, 3));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<FreeSnowGatherParticleOption> {
        @Override
        public Particle createParticle(FreeSnowGatherParticleOption type, ClientLevel level,
                double x, double y, double z, double dx, double dy, double dz) {
            return new FreeSnowGatherParticle(level, x, y, z, type, this.sprites);
        }
    }
}
