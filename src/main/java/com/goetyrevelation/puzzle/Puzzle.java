package com.goetyrevelation.puzzle;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * 天启七印谜题条目（原作 {@code com.mega.revelationfix.common.odamane.common.Puzzle}）。
 * <p>
 * 每条谜题对应一个跨模组物品。未安装对应模组的条目会被标记为 disabled，
 * 世界只会从可用条目中抽取。
 */
public final class Puzzle {

    private final ResourceLocation id;
    private final int index;
    private final boolean disabled;
    private Item item;

    public Puzzle(String id, int index) {
        this(ResourceLocation.tryParse(id), index);
    }

    public Puzzle(ResourceLocation id, int index) {
        this.id = id;
        this.index = index;
        this.disabled = id == null || !BuiltInRegistries.ITEM.containsKey(id);
        TheEndPuzzleItems.index2Puzzles.put(index, this);
    }

    public ResourceLocation id() {
        return this.id;
    }

    public int index() {
        return this.index;
    }

    public boolean isDisabled() {
        return this.disabled;
    }

    public Item item() {
        if (this.disabled) {
            return null;
        }
        if (this.item == null) {
            this.item = BuiltInRegistries.ITEM.get(this.id);
        }
        return this.item;
    }

    @Override
    public String toString() {
        return "Puzzle[" + this.id + ", disabled=" + this.disabled + "]";
    }
}
