package com.goetyrevelation.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.goetyrevelation.GoetyRevelation;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * 终末之环（原作 {@code OdamaneHalo}，注册名 {@code halo_of_the_end}）。
 * <p>
 * 装在 head 槽的终局饰品，并额外提供一个 head 槽（原作 {@code addSlotModifier("head", +1)}）。
 * 掉落/获取途径在原作中依赖天启七印谜题系统，本移植版改为以 puzzle_item 为激活物的仪式配方。
 * 具体能力见 {@link com.goetyrevelation.event.OdamaneEvents}。
 */
public class OdamaneHaloItem extends Item
        implements ICurioItem, com.goetyrevelation.api.item.IJEIInvisibleRitualResult {

    public static final String SLOT = "head";

    private static final ResourceLocation SLOT_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "odamane_halo_head_slot");

    public OdamaneHaloItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    /** 额外 +1 个 head 槽。 */
    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(
            SlotContext slotContext, ResourceLocation id, ItemStack stack) {
        HashMultimap<Holder<Attribute>, AttributeModifier> modifiers = HashMultimap.create();
        if (SLOT.equals(slotContext.identifier())) {
            CuriosApi.addSlotModifier(modifiers, SLOT, SLOT_MODIFIER_ID, 1.0D,
                    AttributeModifier.Operation.ADD_VALUE);
        }
        return modifiers;
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        if (!SLOT.equals(slotContext.identifier())) {
            return false;
        }
        return slotContext.entity() == null
                || !CuriosApi.getCuriosInventory(slotContext.entity())
                        .map(handler -> handler.isEquipped(this))
                        .orElse(false);
    }

    /** 原作行为：每 5 tick 自动附加经验修补（Mending）。 */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        ensureMending(stack, level);
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (entity != null) {
            ensureMending(stack, entity.level());
        }
    }

    private static void ensureMending(ItemStack stack, Level level) {
        if (level.isClientSide || level.getGameTime() % 5 != 0) {
            return;
        }
        Holder<Enchantment> mending = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.MENDING);
        EnchantmentHelper.updateEnchantments(stack, mutable -> mutable.set(mending, 1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (!Screen.hasShiftDown()) {
            tooltip.add(Component.translatable("item.goety_revelation.halo_of_the_end.default_1")
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("item.goety_revelation.halo_of_the_end.default_2")
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("item.goety_revelation.halo_of_the_end.default_3")
                    .withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("item.goety_revelation.halo_of_the_end.default_4")
                    .withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        for (int i = 0; i <= 25; i++) {
            tooltip.add(Component.translatable("item.goety_revelation.halo_of_the_end.desc" + i));
        }
    }
}
