package com.goetyrevelation.compat.tetra.effect;

import com.Polarice3.Goety.api.items.ISoulRepair;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.IModularItem;

/**
 * 灵魂修复（goety_revelation.soul_repair）：Tetra 模块化武器用灵魂按每秒 level 点修复耐久。
 * <p>
 * 对应原作 1.20.1 {@code SoulRepairEffect} + {@code ModularItemMixin#repairTick}：
 * 每 20 tick 消耗 {@code ItemsRepairAmount * (1 + 附魔数)} 灵魂，修复 level 点耐久。
 * 原作类里的 {@code init()} 仅注册客户端统计条，本次未迁移。
 */
public final class SoulRepairEffect {

    public static final ItemEffect ITEM_EFFECT = ItemEffect.get("goety_revelation.soul_repair");

    private SoulRepairEffect() {
    }

    /**
     * 供 {@code TetraModularItemMixin} 在 ModularItem 实现 {@link ISoulRepair} 后调用。
     */
    public static void repairTick(IModularItem item, ItemStack stack, Entity entityIn, boolean isSelected) {
        int level = item.getEffectLevel(stack, ITEM_EFFECT);
        if (level <= 0) {
            return;
        }
        if (!ItemConfig.SoulRepair.get() || !(entityIn instanceof Player player)) {
            return;
        }
        if ((player.swinging && isSelected) || !stack.isDamaged() || !SEHelper.getSoulsContainer(player)) {
            return;
        }
        int i = 1;
        ItemEnchantments enchantments = stack.getEnchantments();
        if (!enchantments.isEmpty() && ItemConfig.SoulRepairEnchant.get()) {
            i += enchantments.size();
        }
        int cost = ItemConfig.ItemsRepairAmount.get() * i;
        if (SEHelper.getSoulsAmount(player, cost) && player.tickCount % 20 == 0) {
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - level));
            SEHelper.decreaseSouls(player, cost);
        }
    }
}
