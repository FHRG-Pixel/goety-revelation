package com.goetyrevelation.client;

import com.Polarice3.Goety.client.events.ClientEvents;
import com.Polarice3.Goety.utils.MiscCapHelper;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.entity.IceHermitEntity;
import com.goetyrevelation.sound.ModSounds;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * 冰霜隐士专属 BGM。
 * <p>
 * 复用 Goety 的 {@code BossLoopMusic} 体系：BOSS 锁定玩家时播放主题曲，
 * 死亡后自动淡出并接上 {@code ice_hermit_post}。客户端无法直接读取
 * {@code Mob#getTarget()}，因此依赖 Goety 同步的 {@code MiscCapHelper} 目标 ID，
 * 服务端在 {@link IceHermitEntity#tick()} 中调用 {@code updateMobTarget} 维护该数据。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, value = Dist.CLIENT)
public final class IceHermitMusicHandler {

    private IceHermitMusicHandler() {
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof IceHermitEntity hermit)) {
            return;
        }
        if (!(hermit.level() instanceof ClientLevel) || !hermit.isAlive()) {
            return;
        }
        Entity target = MiscCapHelper.getMobTarget(hermit);
        boolean playerTarget = target instanceof Player
                || (target instanceof OwnableEntity ownable && ownable.getOwner() instanceof Player);
        if (!playerTarget) {
            return;
        }
        ClientEvents.playBossMusic(ModSounds.ICE_HERMIT_THEME.get(),
                ModSounds.ICE_HERMIT_POST.get(), hermit, 1.0F, 1.0F);
    }
}
