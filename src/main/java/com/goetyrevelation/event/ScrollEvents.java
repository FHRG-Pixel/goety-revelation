package com.goetyrevelation.event;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.item.BlessingScrollItem;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * 恩赐卷轴（{@link BlessingScrollItem}）的幸运缩放效果。
 * <p>
 * 移植自原作 {@code BlessingScroll.CuriosHandler}：
 * <ul>
 *   <li>持有者造成伤害：{@code 1 + 幸运 × 4%}</li>
 *   <li>持有者受到伤害：{@code min(85%, 幸运 × 2%)} 概率完全闪避（穿甲伤害不可闪避）</li>
 *   <li>攻击速度：每 tick 以 {@code 幸运 × 6%} 刷新瞬态修饰符（Curios 只在装备时计算一次属性）</li>
 * </ul>
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class ScrollEvents {

    private ScrollEvents() {
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        // ---- 攻击加成 ----
        Entity attacker = event.getSource().getEntity();
        // 反伤/自伤（攻击者与受害者相同）不应被卷轴放大。
        if (attacker instanceof Player player && player != event.getEntity() && isWearingScroll(player)) {
            int luck = luckOf(player);
            event.setAmount(event.getAmount() * (float) (1.0D + luck * BlessingScrollItem.DAMAGE_BOOST_PER_LUCK / 100.0D));
        }

        // ---- 闪避（穿甲伤害不可闪避）----
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (!isWearingScroll(player)) {
            return;
        }
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        int luck = luckOf(player);
        float chance = (float) Math.min(BlessingScrollItem.MAX_DODGE,
                luck * BlessingScrollItem.DODGE_BOOST_PER_LUCK) / 100.0F;
        if (chance > 0.0F && player.getRandom().nextFloat() < chance) {
            event.setCanceled(true);
        }
    }

    /**
     * 每 tick 刷新幸运缩放的攻速修饰符。
     * <p>
     * 用瞬态修饰符（每 tick 由实体清空），与 {@code RevelationCurios.applyNeedleModifiers} 同一模式。
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }
        AttributeInstance attackSpeed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (attackSpeed == null) {
            return;
        }
        if (isWearingScroll(player)) {
            double amount = luckOf(player) * BlessingScrollItem.ATTACK_SPEED_BOOST_PER_LUCK / 100.0D;
            if (amount > 0.0D) {
                attackSpeed.addOrUpdateTransientModifier(new AttributeModifier(
                        BlessingScrollItem.ATTACK_SPEED_ID, amount,
                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        } else if (attackSpeed.hasModifier(BlessingScrollItem.ATTACK_SPEED_ID)) {
            attackSpeed.removeModifier(BlessingScrollItem.ATTACK_SPEED_ID);
        }
    }

    private static boolean isWearingScroll(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.isEquipped(RevelationLegacyItems.BLESSING_SCROLL.get()))
                .orElse(false);
    }

    private static int luckOf(Player player) {
        return (int) player.getAttributeValue(Attributes.LUCK);
    }
}
