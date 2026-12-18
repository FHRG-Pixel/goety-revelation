package com.goetyrevelation.network;

import com.goetyrevelation.client.BowHudState;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 同步启示录之弓的阶段与剩余时间，供施放者本人的 HUD 使用。
 */
public record BowStatePayload(int phase, int remaining, int duration, float rate, boolean drawing)
        implements CustomPacketPayload {

    public static final Type<BowStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("goety_revelation", "bow_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BowStatePayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> {
                buf.writeVarInt(payload.phase);
                buf.writeVarInt(payload.remaining);
                buf.writeVarInt(payload.duration);
                buf.writeFloat(payload.rate);
                buf.writeBoolean(payload.drawing);
            }, buf -> new BowStatePayload(
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readFloat(), buf.readBoolean()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BowStatePayload payload, IPayloadContext context) {
        BowHudState.set(payload.phase, payload.remaining, payload.duration, payload.rate, payload.drawing);
    }
}
