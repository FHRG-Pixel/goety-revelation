package com.goetyrevelation.server;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.goetyrevelation.event.ArmorEvents;
import com.goetyrevelation.item.ModArmorMaterials;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * 蜘蛛套装的攀爬开关，对应原作 {@code SpiderArmor#toggleMode}（{@code IModeToggleItem}）。
 * <p>
 * 原作把开关状态放在玩家 capability 的同步数据管理器 {@code ARMOR_CLIMBING_MODE}（默认 true）；
 * 1.21.1 移植版改用玩家持久数据 {@code SpiderClimbingEnabled}：随玩家 NBT 保存，重登、
 * 换维度都不丢失；攀爬本身仍由服务端移动判定，因此其他玩家看到的攀爬表现不受影响。
 * <p>
 * 与原作的差异：原作快捷键会扫描背包里任意 {@code IModeToggleItem} 并直接切换，不检查是否穿戴；
 * 移植版要求玩家实际穿齐蜘蛛套装（含蜘蛛暗法师）才响应，未穿戴时静默忽略、不写入任何状态。
 */
public final class SpiderClimbHandler {

    /** 玩家持久数据键；缺省视为开启（与原作 armorClimbing 默认 true 一致）。 */
    private static final String ENABLED_KEY = "SpiderClimbingEnabled";

    private SpiderClimbHandler() {
    }

    public static boolean isEnabled(Player player) {
        CompoundTag data = player.getPersistentData();
        return !data.contains(ENABLED_KEY) || data.getBoolean(ENABLED_KEY);
    }

    public static void toggle(ServerPlayer player) {
        if (!wearsSpiderSet(player)) {
            return;
        }
        boolean enabled = !isEnabled(player);
        player.getPersistentData().putBoolean(ENABLED_KEY, enabled);
        if (!enabled) {
            // 关闭时立即移除，避免已贴墙的玩家继续滑翔式上爬。
            player.removeEffect(GoetyEffects.CLIMBING);
        }
        player.displayClientMessage(Component.translatable(
                "message.goety_revelation.armor.climbing_mode",
                Component.translatable(enabled
                        ? "message.goety_revelation.true"
                        : "message.goety_revelation.false")), true);
    }

    public static boolean wearsSpiderSet(Player player) {
        return ArmorEvents.hasFullSet(player, ModArmorMaterials.SPIDER)
                || ArmorEvents.hasFullSet(player, ModArmorMaterials.SPIDER_DARKMAGE);
    }
}
