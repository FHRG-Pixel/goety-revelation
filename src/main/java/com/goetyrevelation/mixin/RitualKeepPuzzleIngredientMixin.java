package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.blocks.entities.PedestalBlockEntity;
import com.Polarice3.Goety.common.ritual.Ritual;
import com.goetyrevelation.puzzle.PuzzleIngredient;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 封印原料保留（原作 revelationfix 的 {@code remainingInRitual}）。
 * <p>
 * 神秘碎片仪式的原料是本世界抽取到的封印物品，属于玩家的珍贵藏品。
 * 在基座抽取阶段直接返回成功而不实际移除物品，使封印物品留在基座上不被消耗。
 */
@Mixin(Ritual.class)
public abstract class RitualKeepPuzzleIngredientMixin {

    @Inject(method = "consumeAdditionalIngredientFromPedestal", at = @At("HEAD"), cancellable = true)
    private void revelation$keepPuzzleIngredient(Level world, PedestalBlockEntity pedestal,
            Ingredient ingredient, List<ItemStack> consumedIngredients, CallbackInfoReturnable<Boolean> cir) {
        if (PuzzleIngredient.isPuzzleIngredient(ingredient)
                && !pedestal.itemStackHandler.getStackInSlot(0).isEmpty()) {
            cir.setReturnValue(true);
        }
    }
}
