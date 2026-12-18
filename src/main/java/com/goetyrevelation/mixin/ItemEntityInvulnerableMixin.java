package com.goetyrevelation.mixin;

import com.goetyrevelation.ModItemTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 还原原作 EndingLibrary {@code ItemEntityMixin} 对
 * {@code ending_library:invulnerable_item} 的两条行为：
 *
 * <ul>
 *   <li>tick 末尾把 {@code lifespan} 拉到 {@link Integer#MAX_VALUE}，使
 *       {@code age >= lifespan} 永远不成立，掉落物不会在 5 分钟后消失；</li>
 *   <li>hurt 头部拦截 {@link DamageTypeTags#IS_FIRE} 伤害，掉落物不会被火焰/岩浆烧毁。</li>
 * </ul>
 *
 * <p>只影响命中 {@code goety_revelation:invulnerable_item} 的掉落物；拾取、合并、
 * 主动丢弃仍走原版流程。虚空（{@code onBelowWorld}）、爆炸、{@code /kill} 不走
 * IS_FIRE 分支，因此不免疫，与原作一致。</p>
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityInvulnerableMixin {
    @Shadow
    public int lifespan;

    @Unique
    private boolean goetyRevelation$isInvulnerableItem() {
        return ((ItemEntity) (Object) this).getItem().is(ModItemTags.INVULNERABLE_ITEM);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void goetyRevelation$keepFromDespawn(CallbackInfo ci) {
        if (this.goetyRevelation$isInvulnerableItem()) {
            this.lifespan = Integer.MAX_VALUE;
        }
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void goetyRevelation$fireImmune(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (source.is(DamageTypeTags.IS_FIRE) && this.goetyRevelation$isInvulnerableItem()) {
            cir.setReturnValue(false);
        }
    }
}
