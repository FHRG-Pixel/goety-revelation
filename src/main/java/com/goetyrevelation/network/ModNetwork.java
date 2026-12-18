package com.goetyrevelation.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * 网络包注册（在 {@code GoetyRevelation} 构造器中挂到 mod 事件总线）。
 */
public final class ModNetwork {

    private ModNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToClient(BowStatePayload.TYPE, BowStatePayload.STREAM_CODEC,
                        BowStatePayload::handle)
                .playToClient(TheEndPuzzlePayload.TYPE, TheEndPuzzlePayload.STREAM_CODEC,
                        TheEndPuzzlePayload::handle)
                .playToClient(EndRitualStatePayload.TYPE, EndRitualStatePayload.STREAM_CODEC,
                        EndRitualStatePayload::handle)
                .playToClient(TimeStopStatePayload.TYPE, TimeStopStatePayload.STREAM_CODEC,
                        TimeStopStatePayload::handle)
                .playToServer(TimeStopRequestPayload.TYPE, TimeStopRequestPayload.STREAM_CODEC,
                        TimeStopRequestPayload::handle)
                .playToServer(ToggleSpiderClimbPayload.TYPE, ToggleSpiderClimbPayload.STREAM_CODEC,
                        ToggleSpiderClimbPayload::handle);
    }
}
