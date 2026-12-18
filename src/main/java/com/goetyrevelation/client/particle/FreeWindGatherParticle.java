package com.goetyrevelation.client.particle;

import com.goetyrevelation.particle.FreeWindGatherParticleOption;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * 围绕实体螺旋内收的风暴轨迹（原作 {@code FreeWindGatherParticle} 的贴图版简化实现）。
 */
public class FreeWindGatherParticle extends TextureSheetParticle {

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

    public FreeWindGatherParticle(ClientLevel level, double x, double y, double z,
            FreeWindGatherParticleOption options, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.lifetime = Math.max(8, options.life());
        this.hasPhysics = false;
        this.gravity = 0.0F;
        this.friction = 1.0F;
        this.quadSize = 0.6F;
        this.setColor(options.red(), options.green(), options.blue());
        this.setAlpha(0.7F);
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
        this.radiusSpeed = Math.max(0.02F, (this.radius - this.minRadius) / 20.0F);
        this.setSprite(sprites.get(0, 1));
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
        this.setAlpha(Mth.clamp((float) (this.lifetime - this.age) / 10.0F, 0.0F, 1.0F) * 0.7F);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<FreeWindGatherParticleOption> {
        @Override
        public Particle createParticle(FreeWindGatherParticleOption type, ClientLevel level,
                double x, double y, double z, double dx, double dy, double dz) {
            return new FreeWindGatherParticle(level, x, y, z, type, this.sprites);
        }
    }
}
