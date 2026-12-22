package com.goetyrevelation.ritual;

import com.Polarice3.Goety.api.ritual.IRitualType;
import com.Polarice3.Goety.common.blocks.entities.RitualBlockEntity;
import com.Polarice3.Goety.common.ritual.Ritual;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.puzzle.PuzzleContext;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 终末仪式类型（原作 revelationfix 的 {@code TheEndRitualType}，craftType 为 {@code the_end}）。
 * <p>
 * 终末之环的获取仪式只能在末地进行，且需要把本世界的四件封印物品
 * （{@link PuzzleContext} 记录的四件谜题物品）分别陈列在祭坛附近的物品展示框里，
 * 以此对应「天启七印」的设定。
 */
public class TheEndRitualType implements IRitualType {

    public static final String NAME = "the_end";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public ItemStack getJeiIcon() {
        return new ItemStack(RevelationLegacyItems.DIMENSIONAL_WILL.get());
    }

    @Override
    public boolean getRequirement(RitualBlockEntity tileEntity, @Nullable Player player,
            BlockPos pos, Level level) {
        if (level.dimension() != Level.END) {
            if (player != null) {
                player.displayClientMessage(
                        Component.translatable("info.goety_revelation.ritual.the_end.dimension"), true);
            }
            return false;
        }
        boolean[] found = new boolean[4];
        List<ItemFrame> frames = level.getEntitiesOfClass(ItemFrame.class,
                net.minecraft.world.phys.AABB.ofSize(
                        net.minecraft.world.phys.Vec3.atCenterOf(pos),
                        Ritual.range() * 2 + 1, Ritual.range() * 2 + 1, Ritual.range() * 2 + 1));
        for (ItemFrame frame : frames) {
            ItemStack displayed = frame.getItem();
            for (int i = 0; i < found.length; i++) {
                if (found[i]) {
                    continue;
                }
                Item seal = PuzzleContext.get(i);
                if (seal != null && displayed.is(seal)) {
                    found[i] = true;
                }
            }
        }
        for (boolean value : found) {
            if (!value) {
                if (player != null) {
                    player.displayClientMessage(
                            Component.translatable("info.goety_revelation.ritual.the_end.seals"), true);
                }
                return false;
            }
        }
        // 仪式就绪：在祭坛位置生成方块震动虚影（原作 BlockShakingEntity）
        com.goetyrevelation.entity.BlockShakingEntity.spawnAt(level, pos, level.getBlockState(pos), 120);
        return true;
    }

    @Override
    @Deprecated
    public boolean getRequirement(RitualBlockEntity tileEntity, BlockPos pos, Level level) {
        return this.getRequirement(tileEntity, null, pos, level);
    }
}
