package com.goetyrevelation;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 启示录专属创造模式标签页。
 * <p>
 * 封面使用模组同名物品「天启七印」（{@link RevelationLegacyItems#REVELATION}），
 * 仅作用于该标签页图标，不修改游戏主菜单背景。
 */
public final class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GoetyRevelation.DATA_NAMESPACE);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> REVELATION =
            CREATIVE_MODE_TABS.register("revelation", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.goety_revelation.revelation"))
                    .icon(() -> new ItemStack(RevelationLegacyItems.REVELATION.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(RevelationItems.APOCALYPSE_CRYSTAL);
                        // 原作顺序：两件光环排在最前（原作位于黑书/女巫酿之后）
                        output.accept(RevelationLegacyItems.ASCENSION_HALO);
                        output.accept(RevelationLegacyItems.BROKEN_HALO);
                        output.accept(RevelationLegacyItems.ICE_HEART);
                        output.accept(RevelationLegacyItems.ICE_CHARM);
                        output.accept(RevelationLegacyItems.FROSTBLOOM_STAFF);
                        output.accept(RevelationLegacyItems.DISC_ICE_DISC);
                        output.accept(RevelationLegacyItems.DISC_ARCH_ILLAGER);
                        output.accept(RevelationLegacyItems.DISC_ARCH_ILLAGER_REMIX);
                        output.accept(RevelationLegacyItems.DISC_DECISIVE_MOMENT);
                        output.accept(RevelationLegacyItems.APOLLYON_HAT);
                        output.accept(RevelationLegacyItems.APOLLYON_ROBE);
                        output.accept(RevelationLegacyItems.SOUL_OF_OBSIDIAN);
                        output.accept(RevelationLegacyItems.AMULET_OF_SLIME);
                        output.accept(RevelationLegacyItems.GOLD_FEATHER);
                        output.accept(RevelationLegacyItems.GOD_FORGING_SCROLL);
                        output.accept(RevelationLegacyItems.APOCALYPTIUM_INGOT);
                        output.accept(RevelationLegacyItems.APOCALYPTIUM_HELMET);
                        output.accept(RevelationLegacyItems.APOCALYPTIUM_CHESTPLATE);
                        output.accept(RevelationLegacyItems.APOCALYPTIUM_LEGGINGS);
                        output.accept(RevelationLegacyItems.APOCALYPTIUM_BOOTS);
                        // 原作在 apocalyptium_boots 之后插入 6 个外观转化态；冈格尼尔在移植版是独立物品
                        // （GUNGNIR_TRANSFORMED 已单独收录），此处补其余 5 件的转化态。
                        for (net.minecraft.world.item.Item appearanceItem : java.util.List.of(
                                RevelationLegacyItems.VALETTEIN.get(),
                                RevelationLegacyItems.APOCALYPTIUM_HELMET.get(),
                                RevelationLegacyItems.APOCALYPTIUM_CHESTPLATE.get(),
                                RevelationLegacyItems.APOCALYPTIUM_LEGGINGS.get(),
                                RevelationLegacyItems.APOCALYPTIUM_BOOTS.get())) {
                            output.accept(com.goetyrevelation.item.EquipmentAppearance.copyWithState(
                                    new ItemStack(appearanceItem), true));
                        }
                        output.accept(RevelationLegacyItems.PUZZLE_ITEM);
                        output.accept(RevelationLegacyItems.CURIOS_STORAGE_CRYSTAL);
                        output.accept(RevelationLegacyItems.SPIDER_DARKMAGE_HELMET);
                        output.accept(RevelationLegacyItems.SPIDER_DARKMAGE_CHESTPLATE);
                        output.accept(RevelationLegacyItems.SPIDER_DARKMAGE_LEGGINGS);
                        output.accept(RevelationLegacyItems.SPIDER_DARKMAGE_BOOTS);
                        output.accept(RevelationLegacyItems.SPECTRE_DARKMAGE_HELMET);
                        output.accept(RevelationLegacyItems.SPECTRE_DARKMAGE_CHESTPLATE);
                        output.accept(RevelationLegacyItems.SPECTRE_DARKMAGE_LEGGINGS);
                        output.accept(RevelationLegacyItems.SPECTRE_DARKMAGE_BOOTS);
                        output.accept(RevelationLegacyItems.ENDER_KEEPER_SWORD);
                        output.accept(RevelationLegacyItems.BROKEN_ENDER_KEEPER);
                        output.accept(RevelationLegacyItems.GUNGNIR);
                        output.accept(RevelationLegacyItems.GUNGNIR_TRANSFORMED);
                        output.accept(RevelationLegacyItems.EERIE_AXE);
                        output.accept(RevelationLegacyItems.BOW_OF_REVELATION);
                        output.accept(RevelationLegacyItems.VALETTEIN);
                        output.accept(RevelationLegacyItems.APOCALYPTIUM_UPGRADE_SMITHING_TEMPLATE);
                        output.accept(RevelationLegacyItems.QUIETUS_STAR);
                        // 原作在 quietus_star 之后插入灾厄勋章
                        output.accept(RevelationLegacyItems.DOOM_MEDAL);
                        output.accept(RevelationLegacyItems.ATONEMENT_VOUCHER);
                        output.accept(RevelationLegacyItems.ETERNAL_WAYSTONE);
                        output.accept(RevelationLegacyItems.REVELATION_FOCUS);
                        output.accept(RevelationLegacyItems.WITHER_QUIETUS_FOCUS);
                        output.accept(RevelationLegacyItems.HERETIC_FOCUS);
                        output.accept(RevelationLegacyItems.DIMENSIONAL_WILL);
                        output.accept(RevelationLegacyItems.ETERNAL_WATCH);
                        net.minecraft.world.item.ItemStack realNeedle =
                                new net.minecraft.world.item.ItemStack(RevelationLegacyItems.THE_NEEDLE.get());
                        com.goetyrevelation.item.RevelationCurios.TheNeedleItem.markReal(realNeedle);
                        output.accept(realNeedle);
                        output.accept(RevelationLegacyItems.ASCENSION_HARD_CANDY);
                        output.accept(RevelationLegacyItems.SPIDER_FANG);
                        output.accept(RevelationLegacyItems.HAUNTED_WHIP_HILT);
                        output.accept(RevelationLegacyItems.VENOMOUS_SPIDER_WHIP);
                        output.accept(RevelationLegacyItems.SPIDER_HELMET);
                        output.accept(RevelationLegacyItems.SPIDER_CHESTPLATE);
                        output.accept(RevelationLegacyItems.SPIDER_LEGGINGS);
                        output.accept(RevelationLegacyItems.SPIDER_BOOTS);
                        output.accept(RevelationLegacyItems.SPECTRE_WHIP);
                        output.accept(RevelationLegacyItems.SPECTRE_HELMET);
                        output.accept(RevelationLegacyItems.SPECTRE_CHESTPLATE);
                        output.accept(RevelationLegacyItems.SPECTRE_LEGGINGS);
                        output.accept(RevelationLegacyItems.SPECTRE_BOOTS);
                        output.accept(RevelationLegacyItems.THE_TIP_OF_THE_LONGINUS);
                        output.accept(RevelationLegacyItems.THE_TIP_OF_THE_AEGLOS);
                        output.accept(RevelationLegacyItems.APOLLYON_STAFF);
                        output.accept(RevelationLegacyItems.BLESSING_SCROLL);
                        output.accept(RevelationLegacyItems.EDEN_SCROLL);
                        output.accept(RevelationLegacyItems.ICE_HERMIT_SPAWN_EGG);
                        output.accept(RevelationLegacyItems.ICE_FOCUS);
                        output.accept(RevelationLegacyItems.DEMENTOR_FOCUS);
                        output.accept(com.goetyrevelation.block.ModBlocks.RUNE_REACTOR_ITEM);
                        output.accept(com.goetyrevelation.block.ModBlocks.RUNESTONE_ENGRAVED_TABLE_ITEM);
                        output.accept(RevelationLegacyItems.DRAGON_NIRVANA_FOCUS);
                        output.accept(RevelationLegacyItems.DRAGON_SKYROCKET_FOCUS);
                        output.accept(RevelationLegacyItems.SHADOW_CLONE_FOCUS);
                        output.accept(RevelationLegacyItems.NETHER_METEOR_FOCUS);
                    })
                    .build());

    /**
     * 把使徒刷怪蛋注入 Goety 的「仆从」创造页，对齐原作
     * {@code com.mega.revelationfix.mixin.goety.ModCreativeTabMixin} 往 {@code SERVANT_TAB} 追加显示项的做法。
     */
    public static void onBuildTabContents(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == com.Polarice3.Goety.init.ModCreativeTab.SERVANT_TAB.get()) {
            event.accept(RevelationLegacyItems.APOSTLE_SERVANT_SPAWN_EGG.get());
            GoetyRevelation.LOGGER.info("[tab-inject] 使徒刷怪蛋已注入 Goety 仆从页");
        }
    }

    private ModCreativeTabs() {
    }
}
