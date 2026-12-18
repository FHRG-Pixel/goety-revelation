package com.goetyrevelation.mixin.tetra;

import com.goetyrevelation.advancement.ModCriteriaTriggers;
import com.goetyrevelation.compat.tetra.DarkIngotHammerContext;
import com.goetyrevelation.compat.tetra.HammerBaseEntityAccess;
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
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.tetra.TetraToolActions;
import se.mickelus.tetra.blocks.forged.hammer.HammerBaseBlock;
import se.mickelus.tetra.blocks.forged.hammer.HammerBaseBlockEntity;
import se.mickelus.tetra.blocks.forged.hammer.HammerEffect;
import se.mickelus.tetra.blocks.salvage.InteractiveBlockOverlay;
import se.mickelus.tetra.items.modular.impl.ModularDoubleHeadedItem;
import se.mickelus.tetra.module.ItemModuleMajor;
import se.mickelus.tetra.properties.PropertyHelper;
import se.mickelus.tetra.toolaction.ToolAction;

/**
 * 黑暗锭锻造锤强化机制（原作 revelationfix 的 HammerBaseBlockMixin）。
 * <p>
 * 玩家手持模块化双头锤、副手按顺序放入强化材料并敲击锻造锤底座时：
 * <ul>
 *   <li>每次消耗一件副手材料并把方块实体的强化次数 +1；</li>
 *   <li>第 7 次（暗金属块）完成后触发 {@code goety_revelation:dark_ingot_hammer_improved} 进度；</li>
 *   <li>黑暗锭锻造锤不消耗燃料、替换部件时额外获得 quality/settled 改进，且有效锤等级至少为 9。</li>
 * </ul>
 * 仅在安装 Tetra 时由 {@code GoetyRevelationMixinPlugin} 应用。
 */
@Mixin(HammerBaseBlock.class)
public abstract class TetraHammerBaseBlockMixin {

    @Shadow(remap = false)
    public abstract void consumeFuel(Level world, BlockPos pos);

    /**
     * 敲击强化：在主手锤子有效、副手材料与当前强化阶段匹配时推进一次强化。
     * 对应原作 1.20.1 的 {@code HammerBaseBlock#use} 注入。
     */
    @Inject(method = "use", at = @At("HEAD"), cancellable = true, remap = false)
    private void goetyRevelation$tryImprove(BlockState blockState, Level world, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (!(blockEntity instanceof HammerBaseEntityAccess access)) {
            return;
        }

        ItemStack heldStack = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!(heldStack.getItem() instanceof ModularDoubleHeadedItem) || !goetyRevelation$isHoldingHammer(heldStack)) {
            return;
        }

        // 已完成的黑暗锭锻造锤：不再走 Tetra 的拆解逻辑，避免底座被移除
        if (access.goetyRevelation$isDarkIngot()) {
            cir.setReturnValue(InteractionResult.sidedSuccess(world.isClientSide));
            return;
        }

        ItemStack otherStack = player.getItemInHand(InteractionHand.OFF_HAND);
        if (otherStack.isEmpty()) {
            return;
        }

        int index = DarkIngotHammerContext.indexOf(otherStack.getItem());
        if (index < 0 || index != access.goetyRevelation$getImproved()) {
            return;
        }

        access.goetyRevelation$setImproved(index + 1);
        world.playSound(player, pos, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 0.5F);

        if (world.isClientSide) {
            player.swing(InteractionHand.MAIN_HAND);
            InteractiveBlockOverlay.markDirty();
        } else {
            if (heldStack.isDamageableItem()) {
                heldStack.setDamageValue(heldStack.getDamageValue() + 1);
            }
            otherStack.shrink(1);
            world.sendBlockUpdated(pos, blockState, blockState, 3);
            blockEntity.setChanged();
            if (access.goetyRevelation$isDarkIngot() && player instanceof ServerPlayer serverPlayer) {
                ModCriteriaTriggers.DARK_INGOT_HAMMER_IMPROVE.get().trigger(serverPlayer);
            }
        }

        cir.setReturnValue(InteractionResult.sidedSuccess(world.isClientSide));
    }

    /**
     * 判断手持物是否提供锤子动作。
     * <p>
     * Tetra 3.x 把锤头的工具动作注册为 {@code hammer}，1.21.1 的 Tetra 6.x 改为
     * {@code hammer_dig}，这里同时接受两者，避免强化分支在移植版中永远不触发。
     */
    @Unique
    private static boolean goetyRevelation$isHoldingHammer(ItemStack stack) {
        var tools = PropertyHelper.getItemTools(stack);
        return tools.contains(TetraToolActions.hammer) || tools.contains(DarkIngotHammerContext.HAMMER_DIG);
    }

    /**
     * 黑暗锭锻造锤的加工加成：替换部件时额外获得 2 级 quality 与 settled 改进，并且不消耗燃料。
     * 对应原作对 {@code applyCraftEffects} 的整体改写。
     */
    @Inject(method = "applyCraftEffects", at = @At("HEAD"), cancellable = true, remap = false)
    private void goetyRevelation$applyDarkIngotEffects(Level world, BlockPos pos, BlockState blockState,
            ItemStack targetStack, String slot, boolean isReplacing, Player player, ToolAction requiredTool,
            int requiredLevel, boolean consumeResources, CallbackInfoReturnable<ItemStack> cir) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        boolean darkIngot = blockEntity instanceof HammerBaseEntityAccess access
                && access.goetyRevelation$isDarkIngot();

        if (consumeResources && !darkIngot) {
            consumeFuel(world, pos);
        }

        if (isReplacing) {
            if (darkIngot) {
                ItemStack upgradedStack = targetStack.copy();
                ItemModuleMajor.addImprovement(upgradedStack, slot, "quality", 2);
                ItemModuleMajor.addImprovement(upgradedStack, slot, "settled", 2);
                cir.setReturnValue(upgradedStack);
                return;
            }

            int preciseLevel = blockEntity instanceof HammerBaseBlockEntity hammer
                    ? hammer.getEffectLevel(HammerEffect.precise)
                    : 0;
            if (preciseLevel > 0) {
                ItemStack upgradedStack = targetStack.copy();
                ItemModuleMajor.addImprovement(upgradedStack, slot, "quality", preciseLevel);
                cir.setReturnValue(upgradedStack);
                return;
            }
        }

        cir.setReturnValue(targetStack);
    }

    /**
     * 黑暗锭锻造锤的有效锤等级至少为 9（原作行为）。
     */
    @Inject(method = "getHammerLevel", at = @At("RETURN"), cancellable = true, remap = false)
    private void goetyRevelation$boostHammerLevel(Level world, BlockPos pos,
            CallbackInfoReturnable<Integer> cir) {
        if (world.getBlockEntity(pos) instanceof HammerBaseEntityAccess access
                && access.goetyRevelation$isDarkIngot()) {
            cir.setReturnValue(Math.max(9, cir.getReturnValue()));
        }
    }
}
