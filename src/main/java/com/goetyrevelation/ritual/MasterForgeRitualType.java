package com.goetyrevelation.ritual;

import com.Polarice3.Goety.api.ritual.IRitualType;
import com.Polarice3.Goety.api.ritual.RitualType;
import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.RitualBlockEntity;
import com.Polarice3.Goety.common.ritual.Ritual;
import com.goetyrevelation.block.ModBlocks;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 原版 {@code master_forge} 仪式类型（神锻仪式）。
 * <p>
 * Goety 3.2.1 已从内置类型中移除 {@code master_forge}，导致原版启示录的
 * 盔甲/鞭类仪式因 {@code RitualType.getRitualType("master_forge")} 为 null 而无法启动。
 * 这里按原作注册该类型：图标为锻造台，结构门槛为祭坛周围同时存在
 * 锻造台、铁砧（{@code #minecraft:anvil}）、符文雕刻台与熔岩锅
 * （原作数据文件 requirements.blocks 的四项，1.21.1 的 Goety 已不再读取该数据文件，
 * 因此改在代码里实现同样的判定）。
 * <p>
 * 仪式动画与结算仍委托给 {@code forge} 类型，保持与原 Forge 仪式一致的演出。
 */
public final class MasterForgeRitualType implements IRitualType {

    public static final String NAME = "master_forge";
    private static final String DELEGATE = "forge";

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
        return new ItemStack(Blocks.SMITHING_TABLE);
    }

    @Override
    @Deprecated
    public boolean getRequirement(RitualBlockEntity altar, BlockPos pos, Level level) {
        return this.getRequirement(altar, null, pos, level);
    }

    @Override
    public boolean getRequirement(RitualBlockEntity altar, @Nullable Player player, BlockPos pos, Level level) {
        Block[] required = {Blocks.SMITHING_TABLE, Blocks.ANVIL,
                ModBlocks.RUNESTONE_ENGRAVED_TABLE.get(), Blocks.LAVA_CAULDRON};
        for (Block block : required) {
            boolean found = scanFor(level, pos, block);
            if (!found) {
                if (player != null) {
                    player.displayClientMessage(Component.translatable(
                            "info.goety.ritual.structure.noBlocks", block.getName()), true);
                }
                return false;
            }
        }
        return true;
    }

    /** 在仪式范围内查找方块；铁砧按 {@code #minecraft:anvil} 标签判定（含受损/开裂铁砧）。 */
    private static boolean scanFor(Level level, BlockPos center, Block block) {
        int radius = Ritual.range();
        for (BlockPos cursor : BlockPos.betweenClosed(
                center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            BlockState state = level.getBlockState(cursor);
            if (block == Blocks.ANVIL ? state.is(BlockTags.ANVIL) : state.is(block)) {
                return true;
            }
        }
        return false;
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
