package com.goetyrevelation.event;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.item.BowOfRevelationState;
import com.goetyrevelation.network.BowStatePayload;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 弓状态服务端 tick 与同步（死亡之箭的落地清理见 {@code DeathArrowMixin}）。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class BowEvents {

    private static final Set<UUID> SYNCED = new HashSet<>();

    private BowEvents() {
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            BowOfRevelationState.remove(player);
            SYNCED.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }
        BowOfRevelationState state = BowOfRevelationState.get(player);
        state.tick(player);
        boolean active = state.isDrawing() || state.getPhase() != BowOfRevelationState.NORMAL;
        UUID id = player.getUUID();
        if (active) {
            SYNCED.add(id);
            PacketDistributor.sendToPlayer(player, new BowStatePayload(
                    state.getPhase(), state.getRemainingTicks(), state.getPhaseDurationTicks(),
                    state.getRate(), state.isDrawing()));
        } else if (SYNCED.remove(id)) {
            PacketDistributor.sendToPlayer(player, new BowStatePayload(0, 0, 0, 1.0F, false));
        }
    }
}
