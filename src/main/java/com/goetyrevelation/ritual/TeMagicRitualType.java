package com.goetyrevelation.ritual;

import com.Polarice3.Goety.api.ritual.IRitualType;
import com.Polarice3.Goety.api.ritual.RitualType;
import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.RitualBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 原作 revelationfix 的 {@code TheEndMagicRitualType} 对应的 {@code te_magic} 仪式类型。
 * <p>
 * Goety 3.2.1 没有内置 {@code te_magic}，但启示录的永恒怀表与四个神秘碎片配方都使用它；
 * 查不到类型的 craftType 会让 {@code RitualRequirements.getProperStructure} 直接返回 false，
 * 仪式永远无法启动。这里把它委托给与原作完全一致的 {@code magic} 类型。
 */
public final class TeMagicRitualType implements IRitualType {

    public static final String NAME = "te_magic";
    private static final String DELEGATE = "magic";

    @Nullable
    private static IRitualType delegate() {
        return RitualType.getRitualType(DELEGATE);
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public ItemStack getJeiIcon() {
        IRitualType type = delegate();
        return type == null ? ItemStack.EMPTY : type.getJeiIcon();
    }

    @Override
    @Deprecated
    public boolean getRequirement(RitualBlockEntity altar, BlockPos pos, Level level) {
        IRitualType type = delegate();
        return type != null && type.getRequirement(altar, pos, level);
    }

    @Override
    public boolean getRequirement(RitualBlockEntity altar, @Nullable Player player, BlockPos pos, Level level) {
        IRitualType type = delegate();
        return type != null && type.getRequirement(altar, player, pos, level);
    }

    @Override
    public void onPerformRitual(Level level, BlockPos pos, DarkAltarBlockEntity altar,
            Player player, ItemStack activation) {
        IRitualType type = delegate();
        if (type != null) {
            type.onPerformRitual(level, pos, altar, player, activation);
        }
    }

    @Override
    public void sendFinishRay(Level level, BlockPos pos, DarkAltarBlockEntity altar,
            Player player, ItemStack activation) {
        IRitualType type = delegate();
        if (type != null) {
            type.sendFinishRay(level, pos, altar, player, activation);
        }
    }

    @Override
    public void onFinishRitual(Level level, BlockPos pos, DarkAltarBlockEntity altar,
            Player player, ItemStack activation) {
        IRitualType type = delegate();
        if (type != null) {
            type.onFinishRitual(level, pos, altar, player, activation);
        }
    }
}
