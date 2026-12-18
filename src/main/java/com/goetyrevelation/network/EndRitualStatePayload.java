package com.goetyrevelation.network;

import com.goetyrevelation.client.EndRitualState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 同步终末仪式状态：仪式开始/结束时把祭坛位置与 running 标记发给客户端，
 * 供 G1（画面色散）和 G2（movie 后处理）做门控。
 */
public record EndRitualStatePayload(BlockPos pos, boolean running) implements CustomPacketPayload {

    public static final Type<EndRitualStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("goety_revelation", "end_ritual_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EndRitualStatePayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> {
                buf.writeBlockPos(payload.pos);
                buf.writeBoolean(payload.running);
            }, buf -> new EndRitualStatePayload(buf.readBlockPos(), buf.readBoolean()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(EndRitualStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> EndRitualState.set(payload.pos, payload.running));
    }
}
