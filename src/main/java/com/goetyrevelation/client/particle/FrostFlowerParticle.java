package com.goetyrevelation.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.NotNull;

/**
 * 冰霜之花：绝对零度领域边界处泛起的蓝白花瓣（原作 {@code FrostFlowerParticle}）。
 */
public class FrostFlowerParticle extends TextureSheetParticle {

    private final SpriteSet sprites;

    protected FrostFlowerParticle(ClientLevel level, double x, double y, double z,
            double dx, double dy, double dz, SpriteSet sprites) {
        super(level, x, y, z);
        this.gravity = 0.225F;
        this.friction = 1.0F;
        this.sprites = sprites;
        this.xd = dx + (Math.random() * 2.0D - 1.0D) * 0.05D;
        this.yd = dy + (Math.random() * 2.0D - 1.0D) * 0.05D;
        this.zd = dz + (Math.random() * 2.0D - 1.0D) * 0.05D;
        this.quadSize = 0.1F * (this.random.nextFloat() * this.random.nextFloat() + 1.0F);
        this.lifetime = (int) (16.0D / (this.random.nextFloat() * 0.8D + 0.2D)) + 2;
        this.setColor(0.62F, 0.83F, 0.98F);
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteFromAge(this.sprites);
        this.xd *= 0.95D;
        this.yd *= 0.9D;
        this.zd *= 0.95D;
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                double x, double y, double z, double dx, double dy, double dz) {
            return new FrostFlowerParticle(level, x, y, z, dx, dy, dz, this.sprites);
        }
    }
}
