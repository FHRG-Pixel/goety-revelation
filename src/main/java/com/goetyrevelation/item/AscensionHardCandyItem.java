package com.goetyrevelation.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/**
 * 升天硬糖：史诗级食物，可直接食用并获得抗性提升。
 */
public class AscensionHardCandyItem extends Item {

    public AscensionHardCandyItem() {
        super(new Item.Properties()
                .rarity(Rarity.EPIC)
                .food(new FoodProperties.Builder()
                        .nutrition(1)
                        .saturationModifier(0.5F)
                        .alwaysEdible()
                        .fast()
                        .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 3), 1.0F)
                        .build()));
    }
}
