package com.goetyrevelation.item;

import net.minecraft.world.item.Item;

/**
 * 天启锭（Apocalyptium Ingot）。
 * <p>
 * 原作中用于合成阿波利昂装备的高阶材料；这里落地为不可燃的基础物品，
 * 便于后续装备配方与战利品表引用。
 */
public class ApocalyptiumIngotItem extends Item {

    public ApocalyptiumIngotItem() {
        super(new Item.Properties().fireResistant());
    }
}
