package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.effects.brew.BrewEffect;
import com.Polarice3.Goety.common.effects.brew.BrewEffects;
import com.Polarice3.Goety.common.effects.brew.PotionBrewEffect;
import com.Polarice3.Goety.common.effects.brew.modifiers.BrewModifier;
import com.Polarice3.Goety.common.effects.brew.modifiers.CapacityModifier;
import com.goetyrevelation.effect.ModEffects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让坩埚识别启示录的圣血（{@code goety:unholy_blood}）为容量扩展物，并让反制药剂的图鉴页能查到效果。
 * <p>
 * 容量：Goety 3.2.1 的容量物是 {@code BrewEffects} 内部硬编码的（暗影疣 0、绯红菌 1、下界疣块 2、
 * 魔法绿宝石 3、灵魂绿宝石 4、灵魂红宝石 5），不再有 1.20 的 {@code goety_brew} 数据加载器，
 * 因此这里直接注入 {@code getModifier} 返回 {@link CapacityModifier}。
 * <p>
 * 3.2.1 的容量链只到 5 级，原作插件里的 {@code level: 7} 依赖 1.20 内置的第 6 级；
 * 本移植版没有第 6 级内容，故把圣血接在下一个可用层级 6 上（实际容量增量见
 * {@code BrewCauldronBlockEntityMixin}，采用原作 Level7Capacity 默认值 8）。
 * <p>
 * 图鉴：酿造配方里的 {@code effect} 写的是 {@code goety_revelation:counterspell}，而
 * {@code BrewEffects} 只注册了 Goety 自带的药水效果，查表键为
 * {@code BrewEffect.getDescriptionId()}（即 {@code effect.goety_revelation.counterspell}）。
 * 不补这两处，Patchouli 的 {@code BrewingCatalystProcessor} 会拿到 null 并让整页空白。
 */
@Mixin(value = BrewEffects.class, remap = false)
public class BrewEffectsMixin {

    private static final int UNHOLY_BLOOD_LEVEL = 6;

    private static final ResourceLocation UNHOLY_BLOOD_ID =
            ResourceLocation.fromNamespaceAndPath("goety", "unholy_blood");

    /** 与 {@code data/goety_revelation/recipe/brewing/counterspell.json} 保持一致。 */
    private static final int COUNTERSPELL_SOUL_COST = 50;
    private static final int COUNTERSPELL_CAPACITY_EXTRA = 4;
    private static final int COUNTERSPELL_DURATION = 900;

    private static final ResourceLocation COUNTERSPELL_CATALYST_ID =
            ResourceLocation.fromNamespaceAndPath("goety", "empty_focus");

    /** 与 {@code data/goety_revelation/recipe/brewing/wither_sickness.json} 保持一致。 */
    private static final int WITHER_SOUL_COST = 10;
    private static final int WITHER_CAPACITY_EXTRA = 10;
    private static final int WITHER_DURATION = 12000;

    @Inject(method = "getModifier", at = @At("HEAD"), cancellable = true, remap = false)
    private void goetyrevelation$unholyBloodCapacity(Item item, CallbackInfoReturnable<BrewModifier> cir) {
        if (item == BuiltInRegistries.ITEM.get(UNHOLY_BLOOD_ID)) {
            cir.setReturnValue(new CapacityModifier(UNHOLY_BLOOD_LEVEL));
        }
    }

    @Inject(method = "getBrewEffect(Ljava/lang/String;)Lcom/Polarice3/Goety/common/effects/brew/BrewEffect;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void goetyrevelation$counterspellBrewEffect(String id, CallbackInfoReturnable<BrewEffect> cir) {
        if (goetyrevelation$counterspellId().equals(id)) {
            cir.setReturnValue(new PotionBrewEffect(ModEffects.COUNTERSPELL,
                    COUNTERSPELL_SOUL_COST, COUNTERSPELL_CAPACITY_EXTRA, COUNTERSPELL_DURATION));
        }
    }

    @Inject(method = "getCatalystFromEffect(Ljava/lang/String;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void goetyrevelation$counterspellCatalyst(String id, CallbackInfoReturnable<ItemStack> cir) {
        if (goetyrevelation$counterspellId().equals(id)) {
            cir.setReturnValue(new ItemStack(BuiltInRegistries.ITEM.get(COUNTERSPELL_CATALYST_ID)));
        }
    }

    /**
     * 凋零病：上游 witherstormmod 未接入 Goety 的 {@code BrewEffects} 硬编码表，
     * 不补这一处，图鉴页会拿到 null 而空白。只在效果与催化剂物品都已注册时接管。
     */
    @Inject(method = "getBrewEffect(Ljava/lang/String;)Lcom/Polarice3/Goety/common/effects/brew/BrewEffect;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void goetyrevelation$witherSicknessBrewEffect(String id, CallbackInfoReturnable<BrewEffect> cir) {
        if (!ModEffects.isWitherSicknessAvailable() || !goetyrevelation$witherSicknessId().equals(id)) {
            return;
        }
        MobEffect effect = BuiltInRegistries.MOB_EFFECT.get(ModEffects.WITHER_SICKNESS_ID);
        if (effect != null) {
            cir.setReturnValue(new PotionBrewEffect(effect,
                    WITHER_SOUL_COST, WITHER_CAPACITY_EXTRA, WITHER_DURATION));
        }
    }

    @Inject(method = "getCatalystFromEffect(Ljava/lang/String;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void goetyrevelation$witherSicknessCatalyst(String id, CallbackInfoReturnable<ItemStack> cir) {
        if (!ModEffects.isWitherSicknessAvailable() || !goetyrevelation$witherSicknessId().equals(id)) {
            return;
        }
        Item item = BuiltInRegistries.ITEM.get(ModEffects.WITHER_SICKNESS_CATALYST_ID);
        if (item != null) {
            cir.setReturnValue(new ItemStack(item));
        }
    }

    /** 上游效果的描述 id，即图鉴与图鉴模板使用的查表键；上游缺席时返回空串。 */
    private static String goetyrevelation$witherSicknessId() {
        MobEffect effect = BuiltInRegistries.MOB_EFFECT.get(ModEffects.WITHER_SICKNESS_ID);
        return effect == null ? "" : effect.getDescriptionId();
    }

    /** 注册表 key {@code goety_revelation:counterspell} 对应的描述 id，即图鉴里使用的查表键。 */
    private static String goetyrevelation$counterspellId() {
        return ModEffects.COUNTERSPELL.get().getDescriptionId();
    }
}
