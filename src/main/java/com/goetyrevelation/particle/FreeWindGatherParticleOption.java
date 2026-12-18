package com.goetyrevelation.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * 风暴汇聚粒子参数（原作 {@code FreeWindGatherParticleOption}）。
 */
public record FreeWindGatherParticleOption(float red, float green, float blue, int width, float height,
        int life, int ownerId) implements ParticleOptions {

    public static final MapCodec<FreeWindGatherParticleOption> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("red").forGetter(FreeWindGatherParticleOption::red),
                    Codec.FLOAT.fieldOf("green").forGetter(FreeWindGatherParticleOption::green),
                    Codec.FLOAT.fieldOf("blue").forGetter(FreeWindGatherParticleOption::blue),
                    Codec.INT.fieldOf("width").forGetter(FreeWindGatherParticleOption::width),
                    Codec.FLOAT.fieldOf("height").forGetter(FreeWindGatherParticleOption::height),
                    Codec.INT.fieldOf("life").forGetter(FreeWindGatherParticleOption::life),
                    Codec.INT.fieldOf("ownerId").forGetter(FreeWindGatherParticleOption::ownerId)
            ).apply(instance, FreeWindGatherParticleOption::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FreeWindGatherParticleOption> STREAM_CODEC =
            StreamCodec.of(
                    (buffer, option) -> {
                        buffer.writeFloat(option.red);
                        buffer.writeFloat(option.green);
                        buffer.writeFloat(option.blue);
                        buffer.writeVarInt(option.width);
                        buffer.writeFloat(option.height);
                        buffer.writeVarInt(option.life);
                        buffer.writeVarInt(option.ownerId);
                    },
                    buffer -> new FreeWindGatherParticleOption(buffer.readFloat(), buffer.readFloat(),
                            buffer.readFloat(), buffer.readVarInt(), buffer.readFloat(),
                            buffer.readVarInt(), buffer.readVarInt()));

    @Override
    public ParticleType<FreeWindGatherParticleOption> getType() {
        return ModParticleTypes.WIND_GATHER.get();
    }
}
