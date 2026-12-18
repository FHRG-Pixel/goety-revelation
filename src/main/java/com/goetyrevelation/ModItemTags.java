package com.goetyrevelation;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * 物品标签常量。
 *
 * <p>{@link #INVULNERABLE_ITEM} 对应原作通过 EndingLibrary 声明的
 * {@code ending_library:invulnerable_item}：命中该标签的掉落物不会因 age 到点消失、
 * 也不会被火焰/岩浆烧毁。1.21 没有 EndingLibrary，标签改挂本模组命名空间，
 * 行为由 {@code com.goetyrevelation.mixin.ItemEntityInvulnerableMixin} 还原。</p>
 */
public final class ModItemTags {
    public static final TagKey<Item> INVULNERABLE_ITEM = TagKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "invulnerable_item"));

    private ModItemTags() {
    }
}
