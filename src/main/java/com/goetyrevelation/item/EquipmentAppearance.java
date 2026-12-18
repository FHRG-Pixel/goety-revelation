package com.goetyrevelation.item;

import com.goetyrevelation.RevelationLegacyItems;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 装备外观转化状态的读写（原作 {@code EquipmentAppearance}）。
 * <p>
 * 支持转化外观的物品：冈格尼尔、瓦莱汀、天启合金四件套。
 * 原作使用 NBT 标签 {@code revelationfix:transformed}，移植版改用同名数据组件
 * {@code goety_revelation:transformed}；旧物品 {@code gungnir_transformed} 仍视为转化态。
 */
public final class EquipmentAppearance {

    private EquipmentAppearance() {
    }

    public static List<Item> items() {
        return List.of(
                RevelationLegacyItems.GUNGNIR.get(),
                RevelationLegacyItems.VALETTEIN.get(),
                RevelationLegacyItems.APOCALYPTIUM_HELMET.get(),
                RevelationLegacyItems.APOCALYPTIUM_CHESTPLATE.get(),
                RevelationLegacyItems.APOCALYPTIUM_LEGGINGS.get(),
                RevelationLegacyItems.APOCALYPTIUM_BOOTS.get());
    }

    public static boolean supports(ItemStack stack) {
        Item item = stack.getItem();
        return item == RevelationLegacyItems.GUNGNIR.get()
                || item == RevelationLegacyItems.GUNGNIR_TRANSFORMED.get()
                || item == RevelationLegacyItems.VALETTEIN.get()
                || item == RevelationLegacyItems.APOCALYPTIUM_HELMET.get()
                || item == RevelationLegacyItems.APOCALYPTIUM_CHESTPLATE.get()
                || item == RevelationLegacyItems.APOCALYPTIUM_LEGGINGS.get()
                || item == RevelationLegacyItems.APOCALYPTIUM_BOOTS.get();
    }

    public static boolean isTransformed(ItemStack stack) {
        if (stack.is(RevelationLegacyItems.GUNGNIR_TRANSFORMED.get())) {
            return true;
        }
        return stack.getOrDefault(ModDataComponents.TRANSFORMED.get(), false);
    }

    public static void setTransformed(ItemStack stack, boolean transformed) {
        if (transformed) {
            stack.set(ModDataComponents.TRANSFORMED.get(), true);
        } else {
            stack.remove(ModDataComponents.TRANSFORMED.get());
        }
    }

    public static ItemStack copyWithState(ItemStack stack, boolean transformed) {
        ItemStack copy = stack.copy();
        setTransformed(copy, transformed);
        return copy;
    }
}
