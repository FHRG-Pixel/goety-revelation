package com.goetyrevelation.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/**
 * 寒冰隐士消亡时的旋转雪片（原作 {@code IceHermitDeathSnowParticle}）。
 */
public final class IceHermitDeathSnowParticle extends TextureSheetParticle {

    private final SpriteSet sprites;
    private final float spin;

    private IceHermitDeathSnowParticle(ClientLevel level, double x, double y, double z,
            double dx, double dy, double dz, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
        this.lifetime = 20 + this.random.nextInt(11);
        this.hasPhysics = false;
        this.gravity = 0.0F;
        this.friction = 1.0F;
        this.quadSize = 0.08F + this.random.nextFloat() * 0.06F;
        this.oRoll = this.roll = this.random.nextFloat() * (float) (Math.PI * 2.0D);
        this.spin = (this.random.nextFloat() - 0.5F) * 0.12F;
        this.setColor(0.8F, 0.95F, 1.0F);
        this.setSprite(sprites.get(0, 3));
    }

    @Override
    public void tick() {
        super.tick();
        this.oRoll = this.roll;
        this.roll += this.spin;
        this.setSprite(this.sprites.get(this.age / 4 % 4, 3));
        this.setAlpha(Mth.clamp((float) (this.lifetime - this.age) / 10.0F, 0.0F, 1.0F));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                double x, double y, double z, double dx, double dy, double dz) {
            return new IceHermitDeathSnowParticle(level, x, y, z, dx, dy, dz, this.sprites);
        }
    }
}
