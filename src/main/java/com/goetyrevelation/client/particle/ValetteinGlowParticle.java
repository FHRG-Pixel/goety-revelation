package com.goetyrevelation.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * 断曜光屑：金白色的细小光点，缓慢上浮并在短时间内淡出。
 */
public class ValetteinGlowParticle extends TextureSheetParticle {

    private final SpriteSet sprites;

    protected ValetteinGlowParticle(ClientLevel level, double x, double y, double z,
                                    double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        this.sprites = sprites;
        this.lifetime = 8 + this.random.nextInt(7);
        this.quadSize = 0.06F + this.random.nextFloat() * 0.08F;
        this.gravity = -0.02F;
        this.friction = 0.96F;
        this.hasPhysics = false;
        this.setSpriteFromAge(sprites);
        this.setColor(1.0F, 0.86F, 0.58F);
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteFromAge(this.sprites);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    /** 粒子工厂：由 {@code RegisterParticleProvidersEvent} 注册。 */
    public static final class Provider implements ParticleProvider<SimpleParticleType> {

        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed) {
            return new ValetteinGlowParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
