package com.goetyrevelation.network;

import com.goetyrevelation.time.TimeStopState;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 同步时间停止的启停状态。
 */
public record TimeStopStatePayload(boolean active, int ticks, ResourceLocation dimension,
                                   UUID caster) implements CustomPacketPayload {

    public static final Type<TimeStopStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("goety_revelation", "time_stop_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TimeStopStatePayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> {
                buf.writeBoolean(payload.active);
                buf.writeVarInt(payload.ticks);
                buf.writeResourceLocation(payload.dimension);
                buf.writeUUID(payload.caster);
            }, buf -> new TimeStopStatePayload(
                    buf.readBoolean(), buf.readVarInt(),
                    buf.readResourceLocation(), buf.readUUID()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TimeStopStatePayload payload, IPayloadContext context) {
        TimeStopState.set(payload.active, payload.ticks, payload.dimension, payload.caster);
    }
}
