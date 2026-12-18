package com.goetyrevelation.item;

import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Rarity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

import java.util.function.UnaryOperator;

/**
 * 原作 {@code RevelationRarity} 的两个自定义稀有度（revelationfix 4.8）：
 * <ul>
 *   <li>{@code GR_SPECTRE}：{@code style.withColor(9356796)}，即 {@code #8EC5FC}；</li>
 *   <li>{@code GR_SPIDER}：{@code style.withColor(7293011)}，即 {@code #6F4853}。</li>
 * </ul>
 * 1.21.1 的 {@code Rarity} 是枚举，这里通过 NeoForge 枚举扩展（{@code EnumProxy} +
 * {@code META-INF/enumextensions.json}）在运行时注入等价常量，使 {@code getRarity()} 返回真正的自定义稀有度。
 */
public final class RevelationRarities {

    /** 注入到 {@code net.minecraft.world.item.Rarity} 的枚举常量，见 enumextensions.json。 */
    public static final EnumProxy<Rarity> SPECTRE = new EnumProxy<>(Rarity.class,
            4, "goety_revelation:gr_spectre", (UnaryOperator<Style>) style -> style.withColor(9356796));
    public static final EnumProxy<Rarity> SPIDER = new EnumProxy<>(Rarity.class,
            5, "goety_revelation:gr_spider", (UnaryOperator<Style>) style -> style.withColor(7293011));

    private RevelationRarities() {
    }

    public static Rarity spectre() {
        return SPECTRE.getValue();
    }

    public static Rarity spider() {
        return SPIDER.getValue();
    }
}
