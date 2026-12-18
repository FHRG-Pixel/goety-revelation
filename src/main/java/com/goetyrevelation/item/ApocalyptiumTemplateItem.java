package com.goetyrevelation.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.SmithingTemplateItem;

/**
 * 神灵金升级锻造模板：在锻造台上将黑暗金属装备升级为神灵金装备。
 */
public class ApocalyptiumTemplateItem extends SmithingTemplateItem {

    private static final Component APPLIES_TO = Component
            .translatable("item.goety_revelation.smithing_template.apocalyptium_upgrade.applies_to")
            .withStyle(ChatFormatting.BLUE);
    private static final Component INGREDIENTS = Component
            .translatable("item.goety_revelation.smithing_template.apocalyptium_upgrade.ingredients")
            .withStyle(ChatFormatting.BLUE);
    private static final Component UPGRADE = Component
            .translatable("upgrade.goety_revelation.apocalyptium_upgrade")
            .withStyle(ChatFormatting.GRAY);
    private static final Component BASE_SLOT_DESCRIPTION = Component
            .translatable("item.goety_revelation.smithing_template.apocalyptium_upgrade.base_slot_description");
    private static final Component ADDITIONS_SLOT_DESCRIPTION = Component
            .translatable("item.goety_revelation.smithing_template.apocalyptium_upgrade.additions_slot_description");

    private static final List<ResourceLocation> BASE_ICONS = List.of(
            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_helmet"),
            ResourceLocation.withDefaultNamespace("item/empty_slot_sword"),
            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_chestplate"),
            ResourceLocation.withDefaultNamespace("item/empty_slot_pickaxe"),
            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_leggings"),
            ResourceLocation.withDefaultNamespace("item/empty_slot_axe"),
            ResourceLocation.withDefaultNamespace("item/empty_armor_slot_boots"),
            ResourceLocation.withDefaultNamespace("item/empty_slot_hoe"),
            ResourceLocation.withDefaultNamespace("item/empty_slot_shovel"));

    private static final List<ResourceLocation> ADDITIONAL_ICONS = List.of(
            ResourceLocation.withDefaultNamespace("item/empty_slot_ingot"));

    public ApocalyptiumTemplateItem() {
        super(APPLIES_TO, INGREDIENTS, UPGRADE, BASE_SLOT_DESCRIPTION, ADDITIONS_SLOT_DESCRIPTION,
                BASE_ICONS, ADDITIONAL_ICONS);
    }
}
