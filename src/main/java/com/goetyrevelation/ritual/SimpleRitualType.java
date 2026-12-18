package com.goetyrevelation.ritual;

import com.Polarice3.Goety.api.ritual.IRitualType;
import com.Polarice3.Goety.common.blocks.entities.RitualBlockEntity;
import com.goetyrevelation.RevelationLegacyItems;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 原作 {@code simple} 仪式类型（无结构门槛，图标为永恒路标）。
 * <p>
 * 原作以数据文件 {@code goety_ritual/ritual/simple.json} 定义，但 Goety 3.2.1
 * 已改为纯代码注册（jar 内不存在该数据目录，也没有对应的 reload 监听器），
 * 因此这里按原定义在代码中注册：图标 {@code goety_revelation:eternal_waystone}，
 * 结构要求为空气，即始终满足。
 */
public final class SimpleRitualType implements IRitualType {

    public static final String NAME = "simple";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public ItemStack getJeiIcon() {
        return new ItemStack(RevelationLegacyItems.ETERNAL_WAYSTONE.get());
    }

    @Override
    @Deprecated
    public boolean getRequirement(RitualBlockEntity altar, BlockPos pos, Level level) {
        return true;
    }

    @Override
    public boolean getRequirement(RitualBlockEntity altar, @Nullable Player player, BlockPos pos, Level level) {
        return true;
    }
}
