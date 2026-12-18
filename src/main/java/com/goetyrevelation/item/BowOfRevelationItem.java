package com.goetyrevelation.item;

import com.Polarice3.Goety.api.items.ISoulRepair;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.projectiles.DeathArrow;
import com.goetyrevelation.config.BowConfig;
import com.goetyrevelation.sound.ModSounds;
import com.goetyrevelation.util.ATAHelper;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 启示录之弓。
 * <p>
 * 2.3.6 起包含自动射击、逐箭加速与使徒套装弹幕；旧版“晋升之环长蓄力附加全部负面
 * 效果”已被原作暂时禁用，这里同步移除。
 */
public class BowOfRevelationItem extends BowItem implements ISoulRepair {

    public BowOfRevelationItem() {
        super(new Item.Properties().durability(800).rarity(Rarity.EPIC));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        InteractionResultHolder<ItemStack> result = super.use(level, player, hand);
        if (!level.isClientSide() && result.getResult().consumesAction()) {
            BowOfRevelationState.get(player).beginUsing(player, stack, hand);
        }
        return result;
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remainingUseDuration) {
        if (!(living instanceof Player player) || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        BowOfRevelationState state = BowOfRevelationState.get(player);
        if (!state.advanceUse(player, stack)) {
            return;
        }
        if (!BowConfig.AUTO_FIRE_ENABLED.get()) {
            return;
        }
        boolean barrage = state.getPhase() == BowOfRevelationState.BARRAGE;
        long now = level.getGameTime();
        if (barrage ? !state.isBarrageShotDue(now) : state.getCharge() < BowOfRevelationState.FULL_CHARGE) {
            return;
        }
        if (!state.claimShot(now)) {
            return;
        }
        if (!barrage) {
            state.consumeCharge();
        }
        int spawned = this.fireVolley(stack, serverLevel, player, BowOfRevelationState.FULL_CHARGE, barrage);
        state.arrowsSpawned(player, spawned);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player) || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        BowOfRevelationState state = BowOfRevelationState.get(player);
        if (state.getPhase() != BowOfRevelationState.BARRAGE) {
            float charge = state.getCharge();
            if (charge >= 1.0F) {
                this.fireVolley(stack, serverLevel, player, charge, false);
            }
        }
        state.stopUsing();
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
        if (entity instanceof Player player && !player.level().isClientSide()) {
            BowOfRevelationState.get(player).stopUsing();
        }
    }

    /**
     * 射出一轮死亡之箭；{@code charge} 为 0~10 的蓄力值。
     *
     * @return 实际生成的箭矢数量
     */
    private int fireVolley(ItemStack bow, ServerLevel level, Player player, float charge, boolean barrage) {
        if (!player.isAlive()) {
            return 0;
        }
        ItemStack ammo = player.getProjectile(bow);
        if (ammo.isEmpty()) {
            // 没有箭时不生成“虚空箭”；原来的临时箭栈只会被本地 shrink，无法从背包扣除，
            // 会让生存玩家无限射击。
            return 0;
        }
        int eventCharge = net.neoforged.neoforge.event.EventHooks.onArrowLoose(bow, level, player, (int) charge, true);
        if (eventCharge < 0 || player.level() != level) {
            return 0;
        }
        float power = getPowerForCharge(eventCharge == Math.round(charge) ? charge : eventCharge);
        if (power < 0.1F) {
            return 0;
        }
        boolean infinite = player.hasInfiniteMaterials()
                || (ammo.getItem() instanceof ArrowItem arrowItem && arrowItem.isInfinite(ammo, bow, player));
        boolean odamane = ATAHelper.hasOdamane(player);
        boolean halo = ATAHelper.hasHalo(player);
        int repeats = odamane ? 3 : 1;
        int spawned = 0;
        int powerLevel = getEnchantmentLevel(player, Enchantments.POWER, bow);
        int flameLevel = getEnchantmentLevel(player, Enchantments.FLAME, bow);
        for (int index = 0; index < repeats; index++) {
            DeathArrow arrow = new DeathArrow(level, player, ammo.copyWithCount(1), bow.copy());
            arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            arrow.setBaseDamage(arrow.getBaseDamage() + 2.0D);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
                    power * 3.2F * (halo || odamane ? 2.0F : 1.0F), index == 0 ? 1.0F : 5.0F);
            if (odamane) {
                arrow.addEffect(new MobEffectInstance(GoetyEffects.DOOM, 400, 19));
            }
            Holder<MobEffect> effect = selectBadEffect();
            if (effect != null) {
                arrow.addEffect(new MobEffectInstance(effect,
                        60 + player.getRandom().nextInt(21), player.getRandom().nextInt(4)));
            }
            if (power >= 1.0F) {
                arrow.setCritArrow(true);
            }
            if (powerLevel > 0) {
                arrow.setBaseDamage(arrow.getBaseDamage() + powerLevel * 0.75D + 1.0D);
            }
            if (flameLevel > 0) {
                arrow.setRemainingFireTicks(100);
            }
            if (barrage || player.isShiftKeyDown()) {
                arrow.addTag("apollyon_2phase_arrow");
            }
            if (!level.addFreshEntity(arrow)) {
                continue;
            }
            spawned++;
            bow.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
        }
        if (spawned > 0) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.BOW_OF_REVELATION_SHOOT.get(), SoundSource.PLAYERS, 1.0F,
                    1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);
            if (!infinite) {
                ammo.shrink(1);
                if (ammo.isEmpty()) {
                    player.getInventory().removeItem(ammo);
                }
            }
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return spawned;
    }

    private static int getEnchantmentLevel(Player player, net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> key, ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(
                player.registryAccess().holderOrThrow(key), stack);
    }

    private static float getPowerForCharge(float charge) {
        float fraction = charge / 10.0F;
        return net.minecraft.util.Mth.clamp((fraction * fraction + fraction * 2.0F) / 3.0F, 0.0F, 1.0F);
    }

    /** 随机负面效果；黑名单默认排除末影通量，凋零/伤害改为发光。 */
    private static Holder<MobEffect> selectBadEffect() {
        Set<ResourceLocation> banned = BowConfig.EFFECT_BLACK_LIST.get().stream()
                .map(ResourceLocation::tryParse)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
        List<Holder<MobEffect>> candidates = BuiltInRegistries.MOB_EFFECT.holders()
                .filter(holder -> holder.value().getCategory() == MobEffectCategory.HARMFUL)
                .filter(holder -> {
                    String namespace = holder.key().location().getNamespace();
                    return namespace.equals("minecraft") || namespace.equals("goety");
                })
                .filter(holder -> {
                    MobEffect effect = holder.value();
                    return effect != GoetyEffects.DOOM.get()
                            && effect != GoetyEffects.EVIL_EYE.get()
                            && effect != GoetyEffects.WILD_RAGE.get()
                            && effect != GoetyEffects.STORMS_WRATH.get();
                })
                .filter(holder -> !banned.contains(holder.key().location()))
                .map(holder -> {
                    MobEffect effect = holder.value();
                    return effect == MobEffects.WITHER.value() || effect == MobEffects.HARM.value()
                            ? MobEffects.GLOWING : holder;
                })
                .filter(holder -> !holder.unwrapKey().map(key -> banned.contains(key.location())).orElse(false))
                .toList();
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(candidates.size()));
    }

    /** 拉弓时的附魔光点与闲置时的末影微光。 */
    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!isSelected || !(level instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        Vec3 pos = living.getEyePosition()
                .add(living.getLookAngle().scale(0.6D))
                .add(0.0D, -0.25D, 0.0D);
        if (living.isUsingItem() && living.getUseItem().is(this)) {
            if (living.tickCount % 5 == 0) {
                serverLevel.sendParticles(ParticleTypes.ENCHANT,
                        pos.x, pos.y, pos.z, 3, 0.15D, 0.2D, 0.15D, 0.02D);
            }
            return;
        }
        if (living.tickCount % 15 == 0) {
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    pos.x, pos.y, pos.z, 1, 0.05D, 0.05D, 0.05D, 0.01D);
        }
    }
}
