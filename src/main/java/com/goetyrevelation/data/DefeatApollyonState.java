package com.goetyrevelation.data;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * 记录下界阿波利昂是否已经掉落过「凋灵静默法器」（原作 DefeatApollyonInNetherState）。
 * <p>
 * 同时保存被亚波利昂夺取的饰品水晶列表（原作 {@code BannedCurios}），按水晶内的
 * {@code OwnerName} 区分玩家。
 */
public class DefeatApollyonState extends SavedData {

    private static final String BANNED_CURIOS = "BannedCurios";

    private boolean dropped;
    private final List<ItemStack> bannedCurios = new ArrayList<>();

    public static DefeatApollyonState create(CompoundTag tag, HolderLookup.Provider provider) {
        DefeatApollyonState state = new DefeatApollyonState();
        state.dropped = tag.getBoolean("ApollyonIsDropped");
        ListTag list = tag.getList(BANNED_CURIOS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = ItemStack.parseOptional(provider, list.getCompound(i));
            if (!stack.isEmpty()) {
                state.bannedCurios.add(stack);
            }
        }
        return state;
    }

    public void setDropped(boolean dropped) {
        this.dropped = dropped;
    }

    public boolean isDropped() {
        return this.dropped;
    }

    /** 可变的饰品水晶列表，修改后由调用方 {@link #setDirty()}。 */
    public List<ItemStack> getBannedCurios() {
        return this.bannedCurios;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putBoolean("ApollyonIsDropped", this.dropped);
        ListTag list = new ListTag();
        for (ItemStack stack : this.bannedCurios) {
            if (stack.isEmpty()) {
                continue;
            }
            list.add(stack.save(provider));
        }
        tag.put(BANNED_CURIOS, list);
        return tag;
    }
}
