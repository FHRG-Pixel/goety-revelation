package com.goetyrevelation.particle;

import com.goetyrevelation.GoetyRevelation;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 自定义粒子类型。
 * <p>
 * 断曜流光使用专属的「断曜光屑」粒子，由客户端 {@code ValetteinGlowParticle} 渲染；
 * 冰霜相关粒子对应原作的 frost_flower / hermit_death_snow / snow_gather / wind_gather。
 */
public final class ModParticleTypes {

    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, GoetyRevelation.DATA_NAMESPACE);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> VALETTEIN_GLOW =
            PARTICLES.register("valettein_glow", () -> new SimpleParticleType(false));

    /** 终末之环的紫白光屑。 */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> HALO_END_SPARK =
            PARTICLES.register("halo_end_spark", () -> new SimpleParticleType(false));

    /** 冰霜之花（绝对零度领域边界）。 */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FROST_FLOWER =
            PARTICLES.register("frost_flower", () -> new SimpleParticleType(false));

    /** 寒冰隐士消亡时的雪片。 */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> HERMIT_DEATH_SNOW =
            PARTICLES.register("hermit_death_snow", () -> new SimpleParticleType(false));

    /** 环绕汇聚的雪片。 */
    public static final DeferredHolder<ParticleType<?>, ParticleType<FreeSnowGatherParticleOption>> SNOW_GATHER =
            PARTICLES.register("snow_gather", () -> new ParticleType<>(false) {
                @Override
                public MapCodec<FreeSnowGatherParticleOption> codec() {
                    return FreeSnowGatherParticleOption.CODEC;
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, FreeSnowGatherParticleOption> streamCodec() {
                    return FreeSnowGatherParticleOption.STREAM_CODEC;
                }
            });

    /** 环绕汇聚的风暴轨迹。 */
    public static final DeferredHolder<ParticleType<?>, ParticleType<FreeWindGatherParticleOption>> WIND_GATHER =
            PARTICLES.register("wind_gather", () -> new ParticleType<>(false) {
                @Override
                public MapCodec<FreeWindGatherParticleOption> codec() {
                    return FreeWindGatherParticleOption.CODEC;
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, FreeWindGatherParticleOption> streamCodec() {
                    return FreeWindGatherParticleOption.STREAM_CODEC;
                }
            });

    private ModParticleTypes() {
    }
}
