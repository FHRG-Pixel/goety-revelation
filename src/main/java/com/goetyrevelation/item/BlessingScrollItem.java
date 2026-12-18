package com.goetyrevelation.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.goetyrevelation.GoetyRevelation;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * 恩赐卷轴（原作 {@code BlessingScroll}）。
 * <p>
 * 装在 {@code scroll} 槽的史诗饰品：所有增益按玩家的<b>幸运值</b>线性缩放。
 * 原作参数来自 RevelationFix 的 {@code ItemConfig}，这里取用默认值：
 * <ul>
 *   <li>每点幸运：攻击伤害 +4%、攻击速度 +6%、闪避 +2%</li>
 *   <li>闪避上限 85%</li>
 *   <li>固定幸运 +1（{@code getAttributeModifiers}）</li>
 * </ul>
 * 伤害与闪避的实际结算见 {@link com.goetyrevelation.event.ScrollEvents}，
 * 攻速的幸运缩放由同处每 tick 刷新（Curios 只在装备时计算一次属性修饰符）。
 */
public class BlessingScrollItem extends Item implements ICurioItem {

    /** 装备槽标识，由 {@code data/goety_revelation/curios/slots/scroll.json} 提供。 */
    public static final String SLOT = "scroll";

    public static final double DAMAGE_BOOST_PER_LUCK = 4.0D;
    public static final double ATTACK_SPEED_BOOST_PER_LUCK = 6.0D;
    public static final double DODGE_BOOST_PER_LUCK = 2.0D;
    public static final double MAX_DODGE = 85.0D;

    /** 固定幸运 +1。 */
    public static final ResourceLocation LUCK_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "blessing_scroll_luck");
    /** 幸运缩放的攻速修饰符（事件里每 tick 刷新）。 */
    public static final ResourceLocation ATTACK_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "blessing_scroll_attack_speed");

    public BlessingScrollItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    /** 幸运 +1。攻速部分留给 ScrollEvents 动态刷新。 */
    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(
            SlotContext slotContext, ResourceLocation id, ItemStack stack) {
        HashMultimap<Holder<Attribute>, AttributeModifier> modifiers = HashMultimap.create();
        if (SLOT.equals(slotContext.identifier())) {
            modifiers.put(Attributes.LUCK, new AttributeModifier(
                    LUCK_ID, 1.0D, AttributeModifier.Operation.ADD_VALUE));
        }
        return modifiers;
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return SLOT.equals(slotContext.identifier());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("item.goety_revelation.blessing_scroll.desc0")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("item.goety_revelation.blessing_scroll.desc1")
                .withStyle(ChatFormatting.GOLD));

        if (!Screen.hasShiftDown()) {
            return;
        }

        tooltip.add(Component.translatable("item.goety_revelation.blessing_scroll.desc2")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(attributeLine("attribute.name.attack_damage", DAMAGE_BOOST_PER_LUCK));
        tooltip.add(attributeLine("attribute.name.attack_speed", ATTACK_SPEED_BOOST_PER_LUCK));
        tooltip.add(attributeLine("item.goety_revelation.blessing_scroll.attribute0",
                DODGE_BOOST_PER_LUCK, " (" + (long) MAX_DODGE + "%)"));
    }

    private static Component attributeLine(String key, double perLuck) {
        return attributeLine(key, perLuck, "");
    }

    private static Component attributeLine(String key, double perLuck, String suffix) {
        return Component.literal(" +" + formatPercent(perLuck) + suffix + " ")
                .append(Component.translatable(key))
                .withStyle(ChatFormatting.AQUA);
    }

    private static String formatPercent(double value) {
        return value == Math.floor(value) ? (long) value + "%" : String.format("%.1f%%", value);
    }
}
