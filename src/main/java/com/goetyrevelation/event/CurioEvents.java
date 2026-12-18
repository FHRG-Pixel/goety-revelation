package com.goetyrevelation.event;

import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.attribute.ModAttributes;
import com.goetyrevelation.item.RevelationCurios;
import com.goetyrevelation.mechanic.FrostbiteHelper;
import com.goetyrevelation.time.TimeStopHandler;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.common.damagesource.DamageContainer;

/**
 * 饰品效果：
 * <ul>
 *   <li>凝胶护符：免疫一次致死摔落并召唤史莱姆</li>
 *   <li>黄金魔翎：使用物品时提升移动速度</li>
 *   <li>黑曜石之魂：击杀时额外获得灵魂</li>
 *   <li>冰符咒：持续清除冻结状态</li>
 * </ul>
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class CurioEvents {

    /** 是否同时佩戴教主圣冠与教主长袍（原作 {@code ATAHelper2#hasApollyonSet}）。 */
    public static boolean isWearingApollyonSet(Player player) {
        return RevelationCurios.isEquipped(player, RevelationLegacyItems.APOLLYON_HAT.get())
                && RevelationCurios.isEquipped(player, RevelationLegacyItems.APOLLYON_ROBE.get());
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        applyDimensionalWillResistance(event, player);
        if (tryDimensionalWill(event, player)) {
            return;
        }
        if (!event.getSource().is(DamageTypes.FALL)) {
            return;
        }
        if (!RevelationCurios.isEquipped(player, RevelationLegacyItems.AMULET_OF_SLIME.get())) {
            return;
        }
        if (!RevelationCurios.isAmuletReady(player)) {
            return;
        }
        if (player.getHealth() - event.getAmount() > 0.0F) {
            return;
        }
        event.setCanceled(true);
        if (player.level() instanceof ServerLevel serverLevel) {
            RevelationCurios.summonSlime(serverLevel, player);
        }
        RevelationCurios.setAmuletCooldown(player);
    }

    /** 次元意志：装备时无条件减免 70% 任意伤害。 */
    private static void applyDimensionalWillResistance(LivingIncomingDamageEvent event, Player player) {
        if (RevelationCurios.isEquipped(player, RevelationLegacyItems.DIMENSIONAL_WILL.get())) {
            event.setAmount(event.getAmount() * 0.3F);
        }
    }

    /** 次元意志：33% 概率从致死伤害中存活，留下 1 点生命，无冷却。 */
    private static boolean tryDimensionalWill(LivingIncomingDamageEvent event, Player player) {
        if (!RevelationCurios.isEquipped(player, RevelationLegacyItems.DIMENSIONAL_WILL.get())) {
            return false;
        }
        if (player.getHealth() - event.getAmount() > 0.0F) {
            return false;
        }
        if (player.getRandom().nextFloat() >= 0.33F) {
            return false;
        }
        event.setCanceled(true);
        player.setHealth(1.0F);
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.PORTAL,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    30, 0.5D, 0.7D, 0.5D, 0.05D);
            serverLevel.sendParticles(ParticleTypes.SOUL,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    14, 0.4D, 0.5D, 0.4D, 0.02D);
        }
        player.level().playSound(null, player.blockPosition(),
                SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.0F, 0.7F);
        return true;
    }

    /**
     * 永恒怀表（原作 {@code CuriosEventHandler}）：
     * <ul>
     *   <li>佩戴者处于自己施放的时停中攻击：本次伤害 +10 维度真伤，并立即解除时停；</li>
     *   <li>攻击被冻结的生物：解除其冻结并额外 +10 真伤；</li>
     *   <li>目标未被冻结时，6% 概率使其冻结 5 秒（原作单体标记分支，不要求处于时停）。</li>
     * </ul>
     */
    @SubscribeEvent
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }
        if (!(event.getEntity() instanceof LivingEntity target)) {
            return;
        }
        if (!RevelationCurios.isEquipped(player, RevelationLegacyItems.ETERNAL_WATCH.get())) {
            return;
        }
        float damage = event.getNewDamage();
        if (TimeStopHandler.isActive(player.level()) && TimeStopHandler.isCaster(player)) {
            damage += 10.0F;
            TimeStopHandler.end();
        }
        if (target instanceof Mob mob) {
            if (FrostbiteHelper.isFrozen(mob)) {
                FrostbiteHelper.thaw(mob);
                damage += 10.0F;
            }
            if (!FrostbiteHelper.isFrozen(mob) && mob.getRandom().nextInt(100) < 6) {
                FrostbiteHelper.freezeFor(mob, 100);
            }
        }
        event.setNewDamage(damage);
    }

    /**
     * 恶蝗蛰针：按比例返还被护甲 / 附魔保护减免的伤害（原作 0.7 护甲穿透、0.5 附魔穿透）。
     * <p>
     * 与原作注入 {@code getDamageAfterArmorAbsorb} 的等价实现：
     * NeoForge 会把这些减免记录在 {@link DamageContainer} 中，这里直接按比例补回。
     */
    @SubscribeEvent
    public static void onLivingDamagePrePenetration(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)
                || attacker == event.getEntity()) {
            return;
        }
        double armorFactor = Mth.clamp(attacker.getAttributeValue(ModAttributes.ARMOR_PENETRATION),
                1.0D, 2.0D) - 1.0D;
        double enchantFactor = Mth.clamp(attacker.getAttributeValue(ModAttributes.ENCHANTMENT_PIERCING),
                1.0D, 2.0D) - 1.0D;
        if (armorFactor <= 0.0D && enchantFactor <= 0.0D) {
            return;
        }
        DamageContainer container = event.getContainer();
        float bonus = 0.0F;
        if (armorFactor > 0.0D) {
            bonus += container.getReduction(DamageContainer.Reduction.ARMOR) * (float) armorFactor;
        }
        if (enchantFactor > 0.0D) {
            bonus += container.getReduction(DamageContainer.Reduction.ENCHANTMENTS) * (float) enchantFactor;
        }
        if (bonus > 0.0F) {
            event.setNewDamage(event.getNewDamage() + bonus);
        }
    }

    /** 永恒怀表：免疫缓慢与挖掘疲劳。 */
    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        Holder<MobEffect> effect = event.getEffectInstance().getEffect();
        if ((effect.is(MobEffects.MOVEMENT_SLOWDOWN) || effect.is(MobEffects.DIG_SLOWDOWN))
                && RevelationCurios.isEquipped(player, RevelationLegacyItems.ETERNAL_WATCH.get())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        // 原作 LocalPlayerMixin：佩戴金羽毛即把移动输入 ×3.0（无“使用物品中”判断）。
        boolean goldFeather = RevelationCurios.isEquipped(player, RevelationLegacyItems.GOLD_FEATHER.get());
        RevelationCurios.applyGoldFeatherSpeed(player, goldFeather);
        RevelationCurios.applyNeedleModifiers(player,
                RevelationCurios.isEquipped(player, RevelationLegacyItems.THE_NEEDLE.get()));
        RevelationCurios.applySoulOfObsidianModifiers(player,
                RevelationCurios.isEquipped(player, RevelationLegacyItems.SOUL_OF_OBSIDIAN.get()));

        if (RevelationCurios.isEquipped(player, RevelationLegacyItems.ICE_CHARM.get())) {
            tickIceCharm(player);
        }
        tickApollyonAttire(player);
    }

    /**
     * 阿波利昂之帽 / 长袍的常驻氛围：
     * <ul>
     *   <li>帽子：头顶持续逸散紫色传送门粒子；</li>
     *   <li>长袍：躯干周围缓慢飘落灰烬粒子；</li>
     *   <li>每 90 tick 播放一次低音量灵魂逸散音效，两件同时装备时音量与粒子增强。</li>
     * </ul>
     */
    private static void tickApollyonAttire(Player player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean hat = RevelationCurios.isEquipped(player, RevelationLegacyItems.APOLLYON_HAT.get());
        boolean robe = RevelationCurios.isEquipped(player, RevelationLegacyItems.APOLLYON_ROBE.get());
        if (!hat && !robe) {
            return;
        }
        if (player.tickCount % 5 == 0) {
            if (hat) {
                serverLevel.sendParticles(ParticleTypes.PORTAL,
                        player.getX(), player.getY() + 1.65D, player.getZ(),
                        2, 0.35D, 0.25D, 0.35D, 0.01D);
            }
            if (robe) {
                serverLevel.sendParticles(ParticleTypes.ASH,
                        player.getX(), player.getY() + 0.9D, player.getZ(),
                        2, 0.4D, 0.5D, 0.4D, 0.005D);
            }
        }
        if (player.tickCount % 90 == 0) {
            boolean fullSet = hat && robe;
            player.level().playSound(null, player.blockPosition(),
                    SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS,
                    fullSet ? 0.45F : 0.25F, fullSet ? 0.7F : 0.9F);
            if (fullSet) {
                serverLevel.sendParticles(ParticleTypes.PORTAL,
                        player.getX(), player.getY() + 1.0D, player.getZ(),
                        10, 0.6D, 0.8D, 0.6D, 0.03D);
            }
        }
    }

    /**
     * 冰符咒：装备期间在身周持续飘出冰晶粒子；
     * 清除冻结的瞬间播放冰裂音效，并爆发一圈碎冰与雪花。
     * <p>
     * 冻结条件在清除后立即为假，因此音效与爆发每次冻结只会触发一次。
     */
    private static void tickIceCharm(Player player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        // 常驻冰晶：每 4 tick 少量雪花，避免遮挡视野
        if (player.tickCount % 4 == 0) {
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    player.getX(), player.getY() + 0.9D, player.getZ(),
                    3, 0.45D, 0.65D, 0.45D, 0.01D);
        }
        if (player.hasEffect(GoetyEffects.FREEZING) || player.getTicksFrozen() > 0) {
            player.removeEffect(GoetyEffects.FREEZING);
            player.setTicksFrozen(0);
            // 冰裂反馈：音量压低、音调略高，避免频繁触发时刺耳
            player.level().playSound(null, player.blockPosition(),
                    SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.7F, 1.3F);
            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState()),
                    player.getX(), player.getY() + 0.3D, player.getZ(),
                    10, 0.5D, 0.35D, 0.5D, 0.03D);
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    16, 0.6D, 0.7D, 0.6D, 0.02D);
        }
    }

    private CurioEvents() {
    }
}
