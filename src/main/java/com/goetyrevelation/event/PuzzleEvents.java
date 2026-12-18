package com.goetyrevelation.event;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.data.TheEndPuzzleState;
import com.goetyrevelation.network.TheEndPuzzlePayload;
import com.goetyrevelation.puzzle.TheEndPuzzleItems;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 服务端谜题初始化与同步（原作 {@code CommonEventsHandler#onLevelLoader}）。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class PuzzleEvents {

    private PuzzleEvents() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        TheEndPuzzleItems.bake();
        TheEndPuzzleState state = TheEndPuzzleState.get(server);
        state.ensure(server);
        state.applyToContext();
        TheEndPuzzlePayload payload = payload(state);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        TheEndPuzzleItems.bake();
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        TheEndPuzzleState state = TheEndPuzzleState.get(player.getServer());
        state.ensure(player.getServer());
        state.applyToContext();
        PacketDistributor.sendToPlayer(player, payload(state));
    }

    private static TheEndPuzzlePayload payload(TheEndPuzzleState state) {
        return new TheEndPuzzlePayload(state.puzzle1(), state.puzzle2(),
                state.puzzle3(), state.puzzle4(), state.theEndCraft());
    }
}
