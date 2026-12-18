package com.goetyrevelation.event;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 破妄（原作 revelationfix 的 {@code RealityPiercerEnchantment}）。
 * <p>
 * 与原作 {@code m_7677_} 一致：命中成功后从目标的当前无敌帧中扣减，
 * 直接伤害每级 2t（上限 20t），间接伤害每级 1t（上限 9t）；
 * 亚波伦的额外无敌 tick（移植侧 {@code hitCooldown}）同样扣减并保底 1t。
 * 1.21.1 的附魔定义由 {@code data/goety_revelation/enchantment/reality_piercer.json}
 * 提供，具体行为在此事件中实现。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class RealityPiercerEvents {

    private static final ResourceKey<Enchantment> REALITY_PIERCER = ResourceKey.create(
            Registries.ENCHANTMENT,
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "reality_piercer"));

    private RealityPiercerEvents() {
    }

    @SubscribeEvent
    public static void onDamagePost(LivingDamageEvent.Post event) {
        if (com.goetyrevelation.util.ExtraDamageGuard.isActive()) {
            return;
        }
        if (event.getNewDamage() <= 0.0F
                || event.getEntity().isDamageSourceBlocked(event.getSource())) {
            return;
        }
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        if (!(source.getEntity() instanceof LivingEntity attacker) || attacker == target) {
            return;
        }
        int level = Math.max(levelOf(attacker.getMainHandItem()), levelOf(attacker.getOffhandItem()));
        if (level <= 0) {
            return;
        }
        // 原作：命中后扣减当前无敌帧；间接伤害每级 1t（上限 9t），直接伤害每级 2t（上限 20t）。
        boolean indirect = !source.isDirect();
        int maxTicks = Math.min(indirect ? 9 : 20, level * (indirect ? 1 : 2));
        target.invulnerableTime = Math.max(0, target.invulnerableTime - maxTicks);
        // 亚波伦的自定义无敌 tick 等价物：扣减后保底 1t。
        if (target instanceof ApollyonAbilityHelper helper && helper.allTitlesApostle_1_20_1$isApollyon()) {
            int cooldown = helper.allTitlesApostle_1_20_1$getHitCooldown();
            if (cooldown >= 1) {
                helper.allTitlesApostle_1_20_1$setHitCooldown(Math.max(1, cooldown - maxTicks));
            }
        }
    }

    private static int levelOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<net.minecraft.core.Holder<Enchantment>> entry
                : stack.getEnchantments().entrySet()) {
            ResourceKey<Enchantment> key = entry.getKey().unwrapKey().orElse(null);
            if (key != null && key.location().equals(REALITY_PIERCER.location())) {
                return entry.getIntValue();
            }
        }
        return 0;
    }
}
