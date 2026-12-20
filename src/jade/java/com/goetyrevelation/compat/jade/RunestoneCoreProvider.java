package com.goetyrevelation.compat.jade;

import com.goetyrevelation.block.RunestoneEngravedTableBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * 符文雕刻台的核心提示（原作 {@code RunestoneCoreProvider}）。
 * <p>
 * 核心种类保存在方块状态 {@link RunestoneEngravedTableBlock#CORE} 中，方块状态会同步到客户端，
 * 因此这里直接读取状态即可，无需额外的服务端数据。
 */
public enum RunestoneCoreProvider implements IBlockComponentProvider {

    INSTANCE;

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "runestone_id");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockState state = accessor.getBlockState();
        if (!state.hasProperty(RunestoneEngravedTableBlock.CORE)) {
            return;
        }
        int core = state.getValue(RunestoneEngravedTableBlock.CORE);
        // 与原作一致：只要方块带 CORE 属性就输出一行，空台会显示「当前核心: Air」
        // （原作 getCore(0) 返回 Items.AIR 的描述名）。曾在此处提前 return，
        // 导致「非空台也不显示」时无法区分是状态未写回还是 provider 未触发。
        if (accessor.getBlock() instanceof RunestoneEngravedTableBlock table) {
            Item item = table.getCore(core);
            tooltip.add(Component.translatable("tooltip.goety_revelation.jade.core",
                    item.getDescription().getString()));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
