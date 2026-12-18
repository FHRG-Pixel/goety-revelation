package com.goetyrevelation.data;

import com.goetyrevelation.puzzle.Puzzle;
import com.goetyrevelation.puzzle.PuzzleContext;
import com.goetyrevelation.puzzle.TheEndPuzzleItems;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * 每个存档固定的四个谜题物品与「终末合成物」（原作 {@code GRSavedDataEC} 中的 PUZZLE1-4 / TheEndCraftItem）。
 */
public class TheEndPuzzleState extends SavedData {

    private static final String NAME = "goety_revelation_the_end_puzzle";

    private ResourceLocation puzzle1;
    private ResourceLocation puzzle2;
    private ResourceLocation puzzle3;
    private ResourceLocation puzzle4;
    private ResourceLocation theEndCraft;

    public static TheEndPuzzleState create(CompoundTag tag) {
        TheEndPuzzleState state = new TheEndPuzzleState();
        state.puzzle1 = readId(tag, "Puzzle1");
        state.puzzle2 = readId(tag, "Puzzle2");
        state.puzzle3 = readId(tag, "Puzzle3");
        state.puzzle4 = readId(tag, "Puzzle4");
        state.theEndCraft = readId(tag, "TheEndCraft");
        return state;
    }

    private static ResourceLocation readId(CompoundTag tag, String key) {
        return tag.contains(key) ? ResourceLocation.tryParse(tag.getString(key)) : null;
    }

    public static TheEndPuzzleState get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<TheEndPuzzleState>(TheEndPuzzleState::new,
                        (tag, provider) -> TheEndPuzzleState.create(tag)), NAME);
    }

    /**
     * 若存档中尚未抽取（或抽取到的物品已不可用），从可用谜题池中补齐四个互不相同的条目，
     * 并从原版物品池中抽取「终末合成物」。
     */
    public void ensure(MinecraftServer server) {
        TheEndPuzzleItems.bake();
        List<Puzzle> pool = new ArrayList<>(TheEndPuzzleItems.puzzleItems.values());
        Collections.shuffle(pool, new java.util.Random(server.overworld().getSeed()));
        List<ResourceLocation> used = new ArrayList<>();
        this.puzzle1 = keepOrPick(this.puzzle1, used, pool);
        this.puzzle2 = keepOrPick(this.puzzle2, used, pool);
        this.puzzle3 = keepOrPick(this.puzzle3, used, pool);
        this.puzzle4 = keepOrPick(this.puzzle4, used, pool);
        if (!isUsable(this.theEndCraft)) {
            List<Item> vanilla = TheEndPuzzleItems.vanillaItems();
            Item craft = vanilla.get(server.overworld().getRandom().nextInt(vanilla.size()));
            this.theEndCraft = BuiltInRegistries.ITEM.getKey(craft);
        }
        this.setDirty();
    }

    private ResourceLocation keepOrPick(ResourceLocation current, List<ResourceLocation> used,
                                        List<Puzzle> pool) {
        if (isUsable(current) && !used.contains(current)) {
            used.add(current);
            return current;
        }
        for (Puzzle puzzle : pool) {
            ResourceLocation id = puzzle.id();
            if (!used.contains(id)) {
                used.add(id);
                return id;
            }
        }
        return current;
    }

    private boolean isUsable(ResourceLocation id) {
        return id != null && BuiltInRegistries.ITEM.containsKey(id);
    }

    /** 把存档中的物品写入 {@link PuzzleContext}（服务端逻辑侧）。 */
    public void applyToContext() {
        PuzzleContext.set(item(this.puzzle1), item(this.puzzle2), item(this.puzzle3),
                item(this.puzzle4), item(this.theEndCraft));
    }

    private Item item(ResourceLocation id) {
        return id == null ? null : BuiltInRegistries.ITEM.get(id);
    }

    public ResourceLocation puzzle1() {
        return this.puzzle1;
    }

    public ResourceLocation puzzle2() {
        return this.puzzle2;
    }

    public ResourceLocation puzzle3() {
        return this.puzzle3;
    }

    public ResourceLocation puzzle4() {
        return this.puzzle4;
    }

    public ResourceLocation theEndCraft() {
        return this.theEndCraft;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        putId(tag, "Puzzle1", this.puzzle1);
        putId(tag, "Puzzle2", this.puzzle2);
        putId(tag, "Puzzle3", this.puzzle3);
        putId(tag, "Puzzle4", this.puzzle4);
        putId(tag, "TheEndCraft", this.theEndCraft);
        return tag;
    }

    private static void putId(CompoundTag tag, String key, ResourceLocation id) {
        if (id != null) {
            tag.putString(key, id.toString());
        }
    }
}
