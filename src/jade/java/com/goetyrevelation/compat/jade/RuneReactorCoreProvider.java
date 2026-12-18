package com.goetyrevelation.compat.jade;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.goetyrevelation.block.RuneReactorBlock;
import com.goetyrevelation.block.RuneReactorBlockEntity;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * 符文反应堆的拥有者 / 当前核心 / 结构完整度提示（原作 {@code RuneReactorCoreProvider}）。
 * <p>
 * 拥有者 UUID、插入物名称与结构完整度由服务端写入 Jade 的 server data，
 * 客户端据此显示；服务端数据缺失时回退到客户端方块实体。
 */
public enum RuneReactorCoreProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    INSTANCE;

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "rune_reactor_id");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag serverData = accessor.getServerData();
        RuneReactorBlockEntity reactor =
                accessor.getBlockEntity() instanceof RuneReactorBlockEntity be ? be : null;

        // 拥有者
        if (serverData.hasUUID("Owner")) {
            tooltip.add(Component.translatable("tooltip.goety.blockOwner").withStyle(ChatFormatting.GRAY)
                    .append(ownerName(accessor, serverData.getUUID("Owner"))));
        } else if (reactor != null) {
            tooltip.add(Component.translatable("tooltip.goety.blockOwner").withStyle(ChatFormatting.GRAY)
                    .append(ownerName(accessor, reactor.getOwnerId())));
        }

        // 当前核心（插入物）
        if (serverData.contains("CoreName")) {
            tooltip.add(Component.translatable("tooltip.goety_revelation.jade.core",
                    serverData.getString("CoreName")));
        } else if (reactor != null && !reactor.getInsertItem().isEmpty()) {
            tooltip.add(Component.translatable("tooltip.goety_revelation.jade.core",
                    coreName(reactor.getInsertItem())));
        }

        // 结构完整度
        if (serverData.contains("StructureIntegrity")) {
            tooltip.add(Component.translatable("tooltip.goety_revelation.jade.rune_reactor_structure",
                    serverData.getInt("StructureIntegrity"), 4));
        } else if (reactor != null) {
            tooltip.add(Component.translatable("tooltip.goety_revelation.jade.rune_reactor_structure",
                    reactor.getStructureIntegrity(), 4));
        }
    }

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof RuneReactorBlockEntity reactor)) {
            return;
        }
        if (reactor.getOwnerId() != null) {
            tag.putUUID("Owner", reactor.getOwnerId());
        }
        ItemStack insert = reactor.getInsertItem();
        if (!insert.isEmpty()) {
            tag.putString("CoreName", coreName(insert));
        }
        tag.putInt("StructureIntegrity", reactor.getStructureIntegrity());
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    private static Component ownerName(BlockAccessor accessor, @Nullable UUID uuid) {
        if (uuid == null) {
            return Component.literal("<null>").withStyle(ChatFormatting.RED);
        }
        Player player = accessor.getLevel().getPlayerByUUID(uuid);
        if (player != null) {
            return Component.literal(player.getGameProfile().getName());
        }
        return Component.literal("<empty>").withStyle(ChatFormatting.RED);
    }

    /** 插入物名称 + 可用状态（原作把后缀直接拼进 server data 字符串）。 */
    private static String coreName(ItemStack stack) {
        String name = stack.getHoverName().getString();
        String suffix = isUsableCore(stack)
                ? Component.translatable("tooltip.goety_revelation.jade.available").getString()
                : Component.translatable("tooltip.goety_revelation.jade.not_available").getString();
        return name + suffix;
    }

    /**
     * 等价于原作 {@code RuneReactorBlock.isKindOfCore}：仪式核心，或带聚晶（有法术）的法杖。
     * 原作另有法术黑名单配置，移植版没有对应配置，因此不参与判断。
     */
    private static boolean isUsableCore(ItemStack stack) {
        if (RuneReactorBlock.isRitualStructureCore(stack)) {
            return true;
        }
        return stack.getItem() instanceof IWand wand && wand.getSpell(stack) != null;
    }
}
