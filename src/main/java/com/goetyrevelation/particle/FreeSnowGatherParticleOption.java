package com.goetyrevelation.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * 冰霜汇聚粒子参数（原作 {@code FreeSnowGatherParticleOption}）。
 */
public record FreeSnowGatherParticleOption(float red, float green, float blue, float size, int ownerId)
        implements ParticleOptions {

    public static final MapCodec<FreeSnowGatherParticleOption> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("red").forGetter(FreeSnowGatherParticleOption::red),
                    Codec.FLOAT.fieldOf("green").forGetter(FreeSnowGatherParticleOption::green),
                    Codec.FLOAT.fieldOf("blue").forGetter(FreeSnowGatherParticleOption::blue),
                    Codec.FLOAT.fieldOf("size").forGetter(FreeSnowGatherParticleOption::size),
                    Codec.INT.fieldOf("ownerId").forGetter(FreeSnowGatherParticleOption::ownerId)
            ).apply(instance, FreeSnowGatherParticleOption::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FreeSnowGatherParticleOption> STREAM_CODEC =
            StreamCodec.of(
                    (buffer, option) -> {
                        buffer.writeFloat(option.red);
                        buffer.writeFloat(option.green);
                        buffer.writeFloat(option.blue);
                        buffer.writeFloat(option.size);
                        buffer.writeInt(option.ownerId);
                    },
                    buffer -> new FreeSnowGatherParticleOption(buffer.readFloat(), buffer.readFloat(),
                            buffer.readFloat(), buffer.readFloat(), buffer.readInt()));

    public FreeSnowGatherParticleOption(int ownerId) {
        this(1.0F, 1.0F, 1.0F, 0.15F, ownerId);
    }

    @Override
    public ParticleType<FreeSnowGatherParticleOption> getType() {
        return ModParticleTypes.SNOW_GATHER.get();
    }
}
