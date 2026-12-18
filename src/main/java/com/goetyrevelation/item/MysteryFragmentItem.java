package com.goetyrevelation.item;

import com.goetyrevelation.puzzle.MysteryFragmentIngredient;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;

/**
 * 神秘碎片（原作 {@code MysteryFragmentItem}）。
 * <p>
 * 原作通过 NBT 的 {@code fragment} 字段区分四枚封印碎片，并用四张贴图呈现外观。
 * 1.21.1 改用两个数据组件：
 * <ul>
 *   <li>{@code goety_revelation:mystery_fragment_variant} —— 真实变体数据，供
 *       {@link MysteryFragmentIngredient} 校验仪式原料；</li>
 *   <li>{@code minecraft:custom_model_data} —— 仅用于切换模型贴图。</li>
 * </ul>
 * 碎片首次出现在生物背包中时随机分配 0~3 的变体。
 */
public class MysteryFragmentItem extends Item {

    /** 可用变体数量，对应 mystery_fragment_1..4 四张贴图。 */
    public static final int VARIANTS = 4;

    public MysteryFragmentItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
    }

    /** 为物品堆指定变体（0~3），同时写入数据组件与模型组件。 */
    public static void setVariant(ItemStack stack, int variant) {
        int value = Math.floorMod(variant, VARIANTS);
        stack.set(ModDataComponents.MYSTERY_FRAGMENT_VARIANT.get(), value);
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(value));
    }

    /** 读取物品堆的变体，未分配时返回 0。 */
    public static int getVariant(ItemStack stack) {
        Integer value = stack.get(ModDataComponents.MYSTERY_FRAGMENT_VARIANT.get());
        if (value != null) {
            return Math.floorMod(value, VARIANTS);
        }
        // 兼容旧存档：早期版本只写入了 custom_model_data
        CustomModelData legacy = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        return legacy == null ? 0 : Math.floorMod(legacy.value(), VARIANTS);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (level.isClientSide) {
            return;
        }
        Integer variant = stack.get(ModDataComponents.MYSTERY_FRAGMENT_VARIANT.get());
        if (variant == null) {
            // 服务端一次性分配随机变体，随后随背包同步到客户端
            setVariant(stack, entity.getRandom().nextInt(VARIANTS));
        } else if (stack.get(DataComponents.CUSTOM_MODEL_DATA) == null) {
            // 通过指令只给了变体组件时，补齐模型外观
            stack.set(DataComponents.CUSTOM_MODEL_DATA,
                    new CustomModelData(Math.floorMod(variant, VARIANTS)));
        }
    }
}
