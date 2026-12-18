package com.goetyrevelation.compat.tetra;

import com.goetyrevelation.advancement.ModCriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import se.mickelus.tetra.TetraToolActions;
import se.mickelus.tetra.blocks.forged.hammer.HammerBaseBlock;
import se.mickelus.tetra.blocks.salvage.InteractiveBlockOverlay;
import se.mickelus.tetra.items.modular.impl.ModularDoubleHeadedItem;
import se.mickelus.tetra.properties.PropertyHelper;

/**
 * 黑暗锭锻造锤强化机制的交互入口（工单 A5 衍生项）。
 * <p>
 * 1.21.1 的 Tetra 移植版对 {@code HammerBaseBlock} 的右键交互并不经过方块自身的
 * {@code use}，而是被物品/交互系统提前处理，因此不能只依赖方块 Mixin。这里在
 * {@link PlayerInteractEvent.RightClickBlock} 阶段以最高优先级先行拦截：
 * 条件满足时推进强化并取消事件，阻止 Tetra 的拆解逻辑把方块移除；
 * 条件不满足时不做任何处理，交还原版逻辑。
 * <p>
 * 仅在安装 Tetra 时由 {@code GoetyRevelation} 主类注册。
 */
public final class DarkIngotHammerHandler {

    private DarkIngotHammerHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState blockState = level.getBlockState(pos);
        if (!(blockState.getBlock() instanceof HammerBaseBlock)) {
            return;
        }

        Player player = event.getEntity();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof HammerBaseEntityAccess access)) {
            return;
        }

        ItemStack heldStack = player.getMainHandItem();
        if (!(heldStack.getItem() instanceof ModularDoubleHeadedItem) || !isHoldingHammer(heldStack)) {
            return;
        }

        // 已完成的黑暗锭锻造锤：继续拦截右键，避免 Tetra 的拆解逻辑把底座移除
        if (access.goetyRevelation$isDarkIngot()) {
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            event.setCanceled(true);
            return;
        }

        ItemStack otherStack = player.getOffhandItem();
        if (otherStack.isEmpty()) {
            return;
        }

        int index = DarkIngotHammerContext.indexOf(otherStack.getItem());
        if (index < 0 || index != access.goetyRevelation$getImproved()) {
            return;
        }

        access.goetyRevelation$setImproved(index + 1);
        level.playSound(player, pos, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 0.5F);

        if (level.isClientSide) {
            player.swing(InteractionHand.MAIN_HAND);
            InteractiveBlockOverlay.markDirty();
        } else {
            if (heldStack.isDamageableItem()) {
                heldStack.setDamageValue(heldStack.getDamageValue() + 1);
            }
            otherStack.shrink(1);
            level.sendBlockUpdated(pos, blockState, blockState, 3);
            blockEntity.setChanged();
            if (access.goetyRevelation$isDarkIngot() && player instanceof ServerPlayer serverPlayer) {
                ModCriteriaTriggers.DARK_INGOT_HAMMER_IMPROVE.get().trigger(serverPlayer);
            }
        }

        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        event.setCanceled(true);
    }

    /**
     * 判断手持物是否提供锤子动作。
     * <p>
     * Tetra 3.x 把锤头的工具动作注册为 {@code hammer}，1.21.1 的 Tetra 6.x 改为
     * {@code hammer_dig}，这里同时接受两者。
     */
    private static boolean isHoldingHammer(ItemStack stack) {
        var tools = PropertyHelper.getItemTools(stack);
        return tools.contains(TetraToolActions.hammer) || tools.contains(DarkIngotHammerContext.HAMMER_DIG);
    }
}
