package com.goetyrevelation;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 启示录内容物品注册表。
 */
public class RevelationItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(GoetyRevelation.DATA_NAMESPACE);

    /** 启示录水晶 */
    public static final DeferredItem<Item> APOCALYPSE_CRYSTAL = ITEMS.registerSimpleItem(
            "apocalypse_crystal",
            new Item.Properties().rarity(Rarity.RARE).stacksTo(16));
}
