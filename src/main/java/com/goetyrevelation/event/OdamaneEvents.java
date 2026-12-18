package com.goetyrevelation.event;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.util.ATAHelper;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * 终末之环（{@link com.goetyrevelation.item.OdamaneHaloItem}）的服务端能力。
 * <p>
 * 移植自原作 {@code OdamanePlayerExpandedContext} / {@code AbilityEvents} / {@code HaloEvents}：
 * <ul>
 *   <li>伤害上限 {@code min(20, 最大生命 × 25%)}，受击后 30 tick 无敌帧</li>
 *   <li>弹射物 85% 减免、虚空 66.6% 减免、维度减伤 50%/75%/99%</li>
 *   <li>免疫：魔法/燃烧/坠落/仙人掌/溺水/闪电/爆炸/岩浆/挤压/铁砧/动能/冰冻/窒息</li>
 *   <li>死亡复活：满血 75%、600 秒无敌光环、1800 秒冷却</li>
 *   <li>负面药水持续清除、可自由飞行、绑定诅咒失效</li>
 *   <li>维度常驻效果（主世界昼夜 / 下界 / 末地）</li>
 *   <li>除最近攻击过的 Boss 外，所有 Mob 都不会盯上你</li>
 * </ul>
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class OdamaneEvents {

    private static final String NBT_INVUL = "OdamaneInvul";
    private static final String NBT_REVIVE_INVUL = "OdamaneReviveInvul";
    private static final String NBT_REVIVE_CD = "OdamaneReviveCd";
    private static final String NBT_BOSS_UUID = "OdamaneBossUuid";
    private static final String NBT_BOSS_TIME = "OdamaneBossTime";
    private static final String NBT_FLIGHT = "OdamaneFlightGranted";

    /** 受击后无敌帧（原作 30）。 */
    private static final int HIT_INVUL_TICKS = 30;
    /** 复活后无敌时长（原作 12000 = 600 秒）。 */
    private static final int REVIVE_INVUL_TICKS = 12000;
    /** 复活冷却（原作 36000 = 1800 秒）。 */
    private static final int REVIVE_COOLDOWN_TICKS = 36000;
    /** Boss 记忆有效时间。 */
    private static final long BOSS_MEMORY_TICKS = 600L;

    private OdamaneEvents() {
    }

    // ---------------------------------------------------------------- 伤害

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        // 破防：终末之环持有者的攻击无视普通护甲
        applyArmorPiercing(event);

        if (!(event.getEntity() instanceof Player player) || !ATAHelper.hasOdamane(player)) {
            return;
        }
        if (event.getAmount() <= 0.0F) {
            return;
        }
        if (event.getSource().is(DamageTypes.GENERIC_KILL)) {
            return;
        }

        CompoundTag nbt = player.getPersistentData();
        boolean reviveInvulnerable = nbt.getInt(NBT_REVIVE_INVUL) > 10800;
        if (nbt.getInt(NBT_INVUL) > 0 || reviveInvulnerable) {
            event.setCanceled(true);
            return;
        }
        if (isImmuneType(event.getSource())) {
            event.setCanceled(true);
            return;
        }

        float amount = event.getAmount();

        // 维度减伤：主世界 50%、下界 75%、末地 99%
        Level level = player.level();
        if (level.dimension() == Level.NETHER) {
            amount *= 0.25F;
        } else if (level.dimension() == Level.END) {
            amount *= 0.01F;
        } else {
            amount *= 0.5F;
        }

        // 弹射物 85% 减免，虚空 66.6% 减免
        if (event.getSource().is(DamageTypeTags.IS_PROJECTILE)) {
            amount *= 0.15F;
        } else if (event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)) {
            amount *= 0.334F;
        }

        // 单次伤害上限：min(20, 最大生命 × 25%)
        amount = Math.min(amount, Math.min(20.0F, player.getMaxHealth() * 0.25F));
        event.setAmount(amount);

        nbt.putInt(NBT_INVUL, HIT_INVUL_TICKS);
    }

    /**
     * 攻击破防（原作 {@code FeDamage} / {@code BypassHurtMethodDamageEvents}）：
     * 终末之环持有者造成的伤害忽略目标的护甲减免。
     * <p>
     * 用原版护甲公式反推"减免前的等效伤害"，让护甲减免后仍等于原始伤害。
     * 对本身不受护甲影响的伤害（魔法等）系数为 1，不产生额外增幅。
     */
    private static void applyArmorPiercing(LivingIncomingDamageEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof Player player) || !ATAHelper.hasOdamane(player)) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (target == player || target.level().isClientSide()) {
            return;
        }
        float damage = event.getAmount();
        if (damage <= 0.0F) {
            return;
        }
        // 原版的"破甲"伤害类型本身已无视护甲，无需处理
        if (event.getSource().is(DamageTypeTags.BYPASSES_ARMOR)) {
            return;
        }
        float armor = target.getArmorValue();
        if (armor <= 0.0F) {
            return;
        }
        float toughness = (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        float absorbed = CombatRules.getDamageAfterAbsorb(target, damage, event.getSource(), armor, toughness);
        if (absorbed <= 0.0F || absorbed >= damage) {
            return;
        }
        event.setAmount(damage * damage / absorbed);
    }

    private static boolean isImmuneType(net.minecraft.world.damagesource.DamageSource source) {
        return source.is(DamageTypes.MAGIC)
                || source.is(DamageTypeTags.IS_FIRE)
                || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypeTags.IS_DROWNING)
                || source.is(DamageTypeTags.IS_LIGHTNING)
                || source.is(DamageTypeTags.IS_EXPLOSION)
                || source.is(DamageTypeTags.IS_FREEZING)
                || source.is(DamageTypes.CACTUS)
                || source.is(DamageTypes.LAVA)
                || source.is(DamageTypes.CRAMMING)
                || source.is(DamageTypes.FALLING_ANVIL)
                || source.is(DamageTypes.FLY_INTO_WALL)
                || source.is(DamageTypes.IN_WALL);
    }

    // ---------------------------------------------------------------- 复活

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player) || !ATAHelper.hasOdamane(player)) {
            return;
        }
        if (player.level().isClientSide()) {
            return;
        }
        CompoundTag nbt = player.getPersistentData();
        if (nbt.getInt(NBT_REVIVE_CD) > 0) {
            return;
        }

        event.setCanceled(true);
        player.setHealth(player.getMaxHealth() * 0.75F);
        nbt.putInt(NBT_REVIVE_INVUL, REVIVE_INVUL_TICKS);
        nbt.putInt(NBT_REVIVE_CD, REVIVE_COOLDOWN_TICKS);

        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    60, 0.6D, 1.0D, 0.6D, 0.05D);
            // 终末之环复活：紫白光屑爆发
            serverLevel.sendParticles(com.goetyrevelation.particle.ModParticleTypes.HALO_END_SPARK.get(),
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    80, 0.9D, 1.3D, 0.9D, 0.06D);
        }
        player.level().playSound(null, player.blockPosition(),
                com.goetyrevelation.sound.ModSounds.HALO_OF_THE_END_REVIVE.get(),
                SoundSource.PLAYERS, 1.2F, 0.9F);
        player.level().playSound(null, player.blockPosition(),
                SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    // ---------------------------------------------------------------- tick

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }
        CompoundTag nbt = player.getPersistentData();

        // 计时器递减
        decrement(nbt, NBT_INVUL);
        decrement(nbt, NBT_REVIVE_INVUL);
        decrement(nbt, NBT_REVIVE_CD);

        boolean halo = ATAHelper.hasOdamane(player);
        applyFlight(player, nbt, halo);
        if (!halo) {
            return;
        }

        // 终末之环专属表现：环绕玩家的紫白光屑 + 周期性低鸣
        if (player.level() instanceof ServerLevel serverLevel) {
            if (player.tickCount % 3 == 0) {
                double angle = (player.tickCount % 90) / 90.0D * Math.PI * 2.0D;
                serverLevel.sendParticles(
                        com.goetyrevelation.particle.ModParticleTypes.HALO_END_SPARK.get(),
                        player.getX() + Math.cos(angle) * 0.45D,
                        player.getY() + 1.55D,
                        player.getZ() + Math.sin(angle) * 0.45D,
                        1, 0.0D, 0.02D, 0.0D, 0.01D);
            }
            if (player.tickCount % 100 == 0) {
                serverLevel.playSound(null, player.blockPosition(),
                        com.goetyrevelation.sound.ModSounds.HALO_OF_THE_END_AMBIENT.get(),
                        SoundSource.PLAYERS, 0.35F, 1.0F);
            }
        }

        // 复活无敌期：生命维持在 45% 并保持短无敌帧
        if (nbt.getInt(NBT_REVIVE_INVUL) > 10800) {
            player.setHealth(Math.max(player.getHealth(), player.getMaxHealth() * 0.45F));
        }

        // 复活伤害光环：3 格内敌人受到魔法伤害并被击退
        if (nbt.getInt(NBT_REVIVE_INVUL) > 0) {
            damageAura(player);
        }

        // 负面药水持续清除
        clearHarmfulEffects(player);

        // 绑定诅咒失效（每 20 tick 检查一次）
        if (player.tickCount % 20 == 0) {
            stripBindingCurse(player);
        }

        // 冷却缩短（原作每 5 tick 把冷却压缩到剩余 2 tick）
        if (player.tickCount % 5 == 0) {
            shortenCooldowns(player);
        }

        // 维度常驻效果（每 20 tick 刷新）
        if (player.tickCount % 20 == 0) {
            applyDimensionEffects(player);
        }
    }

    private static void decrement(CompoundTag nbt, String key) {
        int value = nbt.getInt(key);
        if (value > 0) {
            nbt.putInt(key, value - 1);
        }
    }

    /** 装备时授予飞行；卸下时回收（除非玩家本身就能飞）。 */
    private static void applyFlight(Player player, CompoundTag nbt, boolean halo) {
        if (halo) {
            if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                nbt.putBoolean(NBT_FLIGHT, true);
                player.onUpdateAbilities();
            }
            return;
        }
        if (nbt.getBoolean(NBT_FLIGHT)) {
            nbt.putBoolean(NBT_FLIGHT, false);
            if (!player.isCreative() && !player.isSpectator()) {
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
        }
    }

    private static void damageAura(Player player) {
        AABB area = new AABB(player.blockPosition()).inflate(3.0D);
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, area,
                candidate -> candidate != player
                        && candidate.isAlive()
                        && !isOwnedBy(candidate, player));
        for (LivingEntity target : targets) {
            if (target.isSpectator() || !target.isPickable()) {
                continue;
            }
            double dx = target.getX() - player.getX();
            double dz = target.getZ() - player.getZ();
            double length = Math.sqrt(dx * dx + dz * dz);
            if (length > 0.01D) {
                target.push(dx / length * 0.6D, 0.15D, dz / length * 0.6D);
                target.hurtMarked = true;
            }
            target.hurt(player.damageSources().magic(), 10.0F);
        }
    }

    private static boolean isOwnedBy(LivingEntity candidate, Player player) {
        if (candidate instanceof OwnableEntity ownable) {
            UUID owner = ownable.getOwnerUUID();
            return owner != null && owner.equals(player.getUUID());
        }
        return false;
    }

    private static void clearHarmfulEffects(Player player) {
        for (var effect : List.copyOf(player.getActiveEffects())) {
            if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                player.removeEffect(effect.getEffect());
            }
        }
    }

    private static void stripBindingCurse(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            removeBindingCurse(stack);
        }
        for (ItemStack stack : player.getInventory().armor) {
            removeBindingCurse(stack);
        }
        for (ItemStack stack : player.getInventory().offhand) {
            removeBindingCurse(stack);
        }
    }

    private static void removeBindingCurse(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        boolean hasBindingCurse = false;
        for (var entry : stack.getEnchantments().entrySet()) {
            if (entry.getKey().is(Enchantments.BINDING_CURSE)) {
                hasBindingCurse = true;
                break;
            }
        }
        if (!hasBindingCurse) {
            return;
        }
        EnchantmentHelper.updateEnchantments(stack, mutable ->
                mutable.removeIf(holder -> holder.is(Enchantments.BINDING_CURSE)));
    }

    // ---------------------------------------------------------------- 冷却缩短

    /**
     * 冷却缩短（原作 {@code CooldownsManager.odamaneDecreaseCooldowns}）。
     * <p>
     * 原作每 5 tick 把处于冷却的物品压缩到剩余 2 tick；本移植版直接结束冷却，
     * 二者实际体验仅差 0.1 秒，且无需访问 {@code ItemCooldowns} 的内部结构。
     */
    private static void shortenCooldowns(Player player) {
        ItemCooldowns cooldowns = player.getCooldowns();
        for (ItemStack stack : player.getInventory().items) {
            shortenCooldown(cooldowns, stack);
        }
        for (ItemStack stack : player.getInventory().armor) {
            shortenCooldown(cooldowns, stack);
        }
        for (ItemStack stack : player.getInventory().offhand) {
            shortenCooldown(cooldowns, stack);
        }
        CuriosApi.getCuriosInventory(player).ifPresent(handler ->
                handler.getCurios().values().forEach(slotHandler -> {
                    for (int i = 0; i < slotHandler.getSlots(); i++) {
                        shortenCooldown(cooldowns, slotHandler.getStacks().getStackInSlot(i));
                    }
                }));
    }

    private static void shortenCooldown(ItemCooldowns cooldowns, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        Item item = stack.getItem();
        // 原作同样排除终末之环自身
        if (item == RevelationLegacyItems.HALO_OF_THE_END.get()) {
            return;
        }
        if (cooldowns.isOnCooldown(item)) {
            cooldowns.removeCooldown(item);
        }
    }

    // ---------------------------------------------------------------- 维度效果

    private static void applyDimensionEffects(Player player) {
        Level level = player.level();
        if (level.dimension() == Level.END) {
            AABB area = new AABB(player.blockPosition()).inflate(6.0D);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                    candidate -> candidate != player && !(candidate instanceof Apostle))) {
                give(target, GoetyEffects.CURSED, 200, 3);
                give(target, GoetyEffects.SPASMS, 200, 3);
                give(target, MobEffects.MOVEMENT_SLOWDOWN, 200, 3);
                give(target, MobEffects.WEAKNESS, 200, 3);
            }
            return;
        }
        if (level.dimension() == Level.NETHER) {
            give(player, GoetyEffects.CORPSE_EATER, 200, 3);
            give(player, MobEffects.DAMAGE_BOOST, 200, 3);
            give(player, GoetyEffects.REPULSIVE, 200, 3);
            return;
        }
        // 主世界：白天 / 夜晚
        if (level.getDayTime() % 24000L < 12000L) {
            give(player, MobEffects.SATURATION, 200, 1);
            give(player, MobEffects.DAMAGE_RESISTANCE, 200, 1);
            give(player, MobEffects.REGENERATION, 200, 1);
        } else {
            give(player, MobEffects.NIGHT_VISION, 1360, 2);
            give(player, MobEffects.MOVEMENT_SPEED, 200, 1);
            give(player, MobEffects.DIG_SPEED, 200, 2);
            give(player, MobEffects.GLOWING, 200, 2);
        }
    }

    private static void give(LivingEntity target, net.minecraft.core.Holder<MobEffect> effect, int ticks, int amp) {
        target.addEffect(new MobEffectInstance(effect, ticks, amp, false, false));
    }

    // ---------------------------------------------------------------- 仇恨 / 首领记忆

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (!event.getEntity().level().isClientSide()
                && event.getTarget() instanceof LivingEntity target
                && isBoss(target)) {
            CompoundTag nbt = event.getEntity().getPersistentData();
            nbt.putUUID(NBT_BOSS_UUID, target.getUUID());
            nbt.putLong(NBT_BOSS_TIME, event.getEntity().level().getGameTime());
        }
    }

    @SubscribeEvent
    public static void onMobChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getNewAboutToBeSetTarget() instanceof Player player) || !ATAHelper.hasOdamane(player)) {
            return;
        }
        LivingEntity mob = event.getEntity();
        if (isBoss(mob) && isRecentlyAttackedBoss(player, mob)) {
            return;
        }
        event.setCanceled(true);
    }

    private static boolean isRecentlyAttackedBoss(Player player, LivingEntity boss) {
        CompoundTag nbt = player.getPersistentData();
        if (!nbt.hasUUID(NBT_BOSS_UUID)) {
            return false;
        }
        long elapsed = player.level().getGameTime() - nbt.getLong(NBT_BOSS_TIME);
        return elapsed <= BOSS_MEMORY_TICKS && nbt.getUUID(NBT_BOSS_UUID).equals(boss.getUUID());
    }

    private static boolean isBoss(LivingEntity entity) {
        return entity instanceof WitherBoss
                || entity instanceof EnderDragon
                || entity instanceof Apostle;
    }

    // ---------------------------------------------------------------- 药水免疫（负面）

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof Player player) || !ATAHelper.hasOdamane(player)) {
            return;
        }
        if (event.getEffectInstance().getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }
}
