package com.goetyrevelation.network;

import com.goetyrevelation.time.TimeStopHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 客户端按下时间停止快捷键时发送。
 */
public record TimeStopRequestPayload() implements CustomPacketPayload {

    public static final Type<TimeStopRequestPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("goety_revelation", "time_stop_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TimeStopRequestPayload> STREAM_CODEC =
            StreamCodec.unit(new TimeStopRequestPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TimeStopRequestPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            TimeStopHandler.toggle(player);
        }
    }
}
