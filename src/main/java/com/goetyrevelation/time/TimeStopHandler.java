package com.goetyrevelation.time;

import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.network.TimeStopStatePayload;
import com.goetyrevelation.util.ATAHelper;
import java.util.UUID;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 时间停止（原作 {@code SafeClass.enableTimeStop} / {@code TryTimeStopSkill}）。
 * <p>
 * 由终末之环或永恒怀表触发：除施术者及其召唤物/弹射物外，同一维度的所有实体停止 tick。
 * 持续 180 tick（9 秒），结束后自动恢复。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class TimeStopHandler {

    public static final int DURATION_TICKS = 180;
    private static final int HALO_COOLDOWN_TICKS = 1400;
    private static final int WATCH_COOLDOWN_TICKS = 1400;

    private static ServerLevel activeLevel;
    private static UUID casterId;
    private static long endGameTime;
    private static ServerPlayer casterPlayer;

    private TimeStopHandler() {
    }

    public static void toggle(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        if (isActive(level) && casterId != null && casterId.equals(player.getUUID())) {
            deactivate();
            return;
        }
        if (isActive(level)) {
            return;
        }
        Item trigger = triggerItem(player);
        if (trigger == null) {
            return;
        }
        if (player.getCooldowns().isOnCooldown(trigger)) {
            return;
        }
        activate(player, level, trigger);
    }

    private static Item triggerItem(ServerPlayer player) {
        if (ATAHelper.hasOdamane(player)) {
            return RevelationLegacyItems.HALO_OF_THE_END.get();
        }
        if (ATAHelper.hasEternalWatch(player)) {
            return RevelationLegacyItems.ETERNAL_WATCH.get();
        }
        return null;
    }

    private static void activate(ServerPlayer player, ServerLevel level, Item trigger) {
        activeLevel = level;
        casterId = player.getUUID();
        casterPlayer = player;
        endGameTime = level.getGameTime() + DURATION_TICKS;
        int cooldown = trigger == RevelationLegacyItems.HALO_OF_THE_END.get()
                ? HALO_COOLDOWN_TICKS : WATCH_COOLDOWN_TICKS;
        player.getCooldowns().addCooldown(trigger, cooldown);
        if (trigger == RevelationLegacyItems.HALO_OF_THE_END.get()) {
            // 终末之环触发：专属音效 + 紫白光屑环
            level.playSound(null, player.blockPosition(),
                    com.goetyrevelation.sound.ModSounds.HALO_OF_THE_END_ACTIVATE.get(),
                    SoundSource.PLAYERS, 1.2F, 0.9F);
            level.sendParticles(com.goetyrevelation.particle.ModParticleTypes.HALO_END_SPARK.get(),
                    player.getX(), player.getY() + 1.2D, player.getZ(),
                    60, 0.7D, 0.6D, 0.7D, 0.05D);
        } else {
            level.playSound(null, player.blockPosition(),
                    SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.5F, 0.8F);
        }
        broadcast(level, true, DURATION_TICKS);
    }

    private static void deactivate() {
        if (activeLevel != null) {
            broadcast(activeLevel, false, 0);
            activeLevel.playSound(null, casterPlayer == null ? activeLevel.getSharedSpawnPos() : casterPlayer.blockPosition(),
                    SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 1.2F);
        }
        activeLevel = null;
        casterId = null;
        casterPlayer = null;
        endGameTime = 0L;
    }

    private static void broadcast(ServerLevel level, boolean active, int ticks) {
        TimeStopStatePayload payload = new TimeStopStatePayload(active, ticks,
                level.dimension().location(), casterId == null ? UUID.randomUUID() : casterId);
        PacketDistributor.sendToAllPlayers(payload);
    }

    public static boolean isActive(Level level) {
        return activeLevel != null && activeLevel == level && level.getGameTime() < endGameTime;
    }

    /** 当前时停的施术者是否为该玩家。 */
    public static boolean isCaster(Entity entity) {
        return casterId != null && casterId.equals(entity.getUUID());
    }

    /** 提前结束时停（原作：怀表持有者在时停期间攻击后立即解除维度冻结）。 */
    public static void end() {
        if (activeLevel != null) {
            deactivate();
        }
    }

    /**
     * 该实体是否应在本 tick 被冻结。
     */
    public static boolean isFrozen(Entity entity) {
        if (activeLevel == null || !(entity.level() instanceof ServerLevel level) || !isActive(level)) {
            return false;
        }
        if (casterId != null && casterId.equals(entity.getUUID())) {
            return false;
        }
        if (entity instanceof ServerPlayer player && player.isCreative()) {
            return false;
        }
        if (casterPlayer != null) {
            if (entity instanceof Owned owned && owned.getTrueOwner() == casterPlayer) {
                return false;
            }
            if (entity instanceof Projectile projectile && projectile.getOwner() == casterPlayer) {
                return false;
            }
            if (entity.getFirstPassenger() == casterPlayer) {
                return false;
            }
        }
        return true;
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Pre event) {
        if (isFrozen(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (activeLevel != null && activeLevel.getGameTime() >= endGameTime) {
            deactivate();
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (activeLevel != null && event.getEntity() instanceof ServerPlayer player
                && player.level().dimension().equals(activeLevel.dimension())) {
            int remaining = (int) Math.max(0L, endGameTime - activeLevel.getGameTime());
            PacketDistributor.sendToPlayer(player, new TimeStopStatePayload(true, remaining,
                    activeLevel.dimension().location(), casterId == null ? UUID.randomUUID() : casterId));
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        activeLevel = null;
        casterId = null;
        casterPlayer = null;
        endGameTime = 0L;
    }
}
