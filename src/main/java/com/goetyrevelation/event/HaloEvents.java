package com.goetyrevelation.event;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.item.ApocalyptiumArmorItem;
import com.goetyrevelation.util.ATAHelper;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/**
 * 晋升之环（Ascension Halo）的附加事件。
 * <p>
 * 减伤、复活、陨石、灼烧魔印、下界回血等主体逻辑已在
 * {@link ApollyonEvents} 与 {@code PlayerApollyonMixin}/{@code LivingEntityApollyonMixin} 中实现；
 * 这里只处理熔岩免疫、投射物/魔法额外减免、亡灵中立与药水免疫。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class HaloEvents {

    private HaloEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (event.getAmount() <= 0.0F) {
            return;
        }

        boolean halo = ATAHelper.hasHalo(entity);
        boolean broken = !halo && ATAHelper.hasBrokenHalo(entity);
        if (!halo && !broken) {
            return;
        }

        // 熔岩免疫（破碎光环也享有）
        if (event.getSource().is(DamageTypes.LAVA)) {
            event.setAmount(0.0F);
            return;
        }

        if (!halo) {
            return;
        }

        // 投射物/魔法额外减免
        if (event.getSource().is(DamageTypeTags.IS_PROJECTILE)) {
            event.setAmount(event.getAmount() * 0.15F);
        } else if (event.getSource().is(DamageTypes.MAGIC)) {
            event.setAmount(event.getAmount() * 0.34F);
        }
    }

    /** 亡灵生物不主动盯上光环持有者（使徒/亚波伦除外）。 */
    @SubscribeEvent
    public static void onMobChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getNewAboutToBeSetTarget() instanceof Player player)) {
            return;
        }
        if (!ATAHelper.hasHalo(player)) {
            return;
        }
        LivingEntity mob = event.getEntity();
        if (mob instanceof Apostle) {
            return;
        }
        if (!mob.getType().is(EntityTypeTags.UNDEAD)) {
            return;
        }
        event.setCanceled(true);
    }

    /**
     * 药水免疫：夜视保留；穿戴全套神灵金护甲时只屏蔽负面效果。
     */
    @SubscribeEvent
    public static void onMobEffectApplicable(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof Player player) || !ATAHelper.hasHalo(player)) {
            return;
        }
        MobEffect effect = event.getEffectInstance().getEffect().value();
        if (effect == MobEffects.NIGHT_VISION) {
            return;
        }
        if (hasFullApocalyptium(player) && effect.getCategory() == MobEffectCategory.BENEFICIAL) {
            return;
        }
        event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    private static boolean hasFullApocalyptium(Player player) {
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!(player.getItemBySlot(slot).getItem() instanceof ApocalyptiumArmorItem)) {
                return false;
            }
        }
        return true;
    }
}
