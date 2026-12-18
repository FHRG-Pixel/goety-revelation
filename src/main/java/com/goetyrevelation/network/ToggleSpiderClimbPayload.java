package com.goetyrevelation.network;

import com.goetyrevelation.server.SpiderClimbHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 客户端按下护甲技能键（默认 N）时发送。
 * 状态由服务端判定并保存，客户端不携带任何参数。
 */
public record ToggleSpiderClimbPayload() implements CustomPacketPayload {

    public static final Type<ToggleSpiderClimbPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("goety_revelation", "toggle_spider_climb"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleSpiderClimbPayload> STREAM_CODEC =
            StreamCodec.unit(new ToggleSpiderClimbPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ToggleSpiderClimbPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            SpiderClimbHandler.toggle(player);
        }
    }
}
