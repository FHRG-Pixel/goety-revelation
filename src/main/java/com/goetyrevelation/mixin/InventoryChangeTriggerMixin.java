package com.goetyrevelation.mixin;

import com.goetyrevelation.advancement.ModCriteriaTriggers;
import com.goetyrevelation.item.DisplayItem;
import com.goetyrevelation.puzzle.PuzzleContext;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 背包变化时补发终末合成触发器（原作 {@code InventoryChangeTriggerMixin}）。
 * <p>
 * 背包变动的物品若是带 {@code isTERitualCraft} 标记的终末合成物，
 * 或任意谜题展示物品，则触发 {@code goety_revelation:te_craft}。
 */
@Mixin(InventoryChangeTrigger.class)
public abstract class InventoryChangeTriggerMixin {

    @Inject(method = "trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"))
    private void revelation$triggerTeCraft(ServerPlayer player, Inventory inventory, ItemStack stack,
                                           CallbackInfo ci) {
        Item craft = PuzzleContext.THE_END_CRAFT;
        boolean crafted = craft != null && stack.is(craft) && PuzzleContext.isCraftTagged(stack);
        if (crafted || stack.getItem() instanceof DisplayItem) {
            ModCriteriaTriggers.TE_CRAFT.get().trigger(player);
        }
    }
}
