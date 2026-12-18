package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.blocks.entities.BrewCauldronBlockEntity;
import com.Polarice3.Goety.common.effects.brew.BrewEffects;
import com.Polarice3.Goety.common.effects.brew.modifiers.BrewModifier;
import com.Polarice3.Goety.common.effects.brew.modifiers.CapacityModifier;
import com.Polarice3.Goety.config.BrewConfig;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 把坩埚的容量扩展链接到圣血（{@code goety:unholy_blood}）这一级。
 * <p>
 * 3.2.1 的 {@code insertItem} 只处理 1~5 级容量物，超过 5 级会落回普通物品分支。
 * 这里在方法头拦截 6 级容量物：只有当前容量正好等于原版五级链条的上限时才生效，
 * 容量增加 8（原作 {@code Level7Capacity} 默认值），并清空坩埚内物品，与原版容量物行为一致。
 */
@Mixin(value = BrewCauldronBlockEntity.class, remap = false)
public abstract class BrewCauldronBlockEntityMixin {

    /** 圣血对应的容量层级；3.2.1 内置链条到 5 级为止。 */
    private static final int UNHOLY_BLOOD_LEVEL = 6;
    /** 原作 Level7Capacity 默认值。 */
    private static final int UNHOLY_BLOOD_EXTRA_CAPACITY = 8;

    @Shadow
    public int capacity;

    @Shadow
    public BrewCauldronBlockEntity.Mode mode;

    @Shadow
    public abstract int getCapacity();

    @Shadow
    public abstract void clearContent();

    @Shadow
    public abstract BrewCauldronBlockEntity.Mode fail();

    @Inject(method = "insertItem", at = @At("HEAD"), cancellable = true, remap = false)
    private void goetyrevelation$extendCapacity(ItemStack stack,
            CallbackInfoReturnable<BrewCauldronBlockEntity.Mode> cir) {
        if (stack.isEmpty()) {
            return;
        }
        BrewModifier modifier = BrewEffects.INSTANCE.getModifier(stack.getItem());
        if (!(modifier instanceof CapacityModifier) || modifier.getLevel() <= 5) {
            return;
        }
        if (this.mode != BrewCauldronBlockEntity.Mode.BREWING
                || modifier.getLevel() != UNHOLY_BLOOD_LEVEL
                || this.getCapacity() != maxVanillaCapacity()) {
            cir.setReturnValue(this.fail());
            return;
        }
        this.capacity += UNHOLY_BLOOD_EXTRA_CAPACITY;
        this.clearContent();
        cir.setReturnValue(BrewCauldronBlockEntity.Mode.BREWING);
    }

    /** 原版五级容量链全部完成后的容量上限。 */
    private static int maxVanillaCapacity() {
        return BrewConfig.InitialCapacity.get()
                + BrewConfig.Level1Capacity.get()
                + BrewConfig.Level2Capacity.get()
                + BrewConfig.Level3Capacity.get()
                + BrewConfig.Level4Capacity.get()
                + BrewConfig.Level5Capacity.get();
    }
}
