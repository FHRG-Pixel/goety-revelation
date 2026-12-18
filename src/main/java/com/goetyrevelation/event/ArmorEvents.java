package com.goetyrevelation.event;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.neutral.AbstractBroodMother;
import com.Polarice3.Goety.init.ModAttributes;
import com.Polarice3.Goety.utils.SEHelper;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.item.ModArmorMaterials;
import com.goetyrevelation.server.SpiderClimbHandler;
import com.goetyrevelation.sound.ModSounds;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 幽魂 / 蜘蛛 / 天启 / 暗法师护甲的套装与单件效果。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class ArmorEvents {

    private static final ResourceLocation SPECTRE_SET_DAMAGE_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "spectre_set_attack_damage");
    private static final ResourceLocation DARKMAGE_SET_DAMAGE_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "darkmage_set_attack_damage");
    private static final ResourceLocation SPECTRE_DARKMAGE_SET_CAST_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "spectre_darkmage_set_cast_duration");

    /**
     * 逐件属性（原作 EndingLibrary {@code ArmorModifiersBuilder} 注入，见 ApocalyptiumArmor /
     * SpectreDarkmageArmor / SpiderDarkmageArmor 的 injectExtraArmorAttributes）。
     */
    private static final double APOCALYPTIUM_SOUL_EFFICIENCY = 0.0825D;
    private static final double DARKMAGE_SPELL_POWER = 0.35D;
    private static final double DARKMAGE_SPELL_MULTIPLIER = 0.15D;
    private static final double DARKMAGE_CAST_DURATION = 0.1D;
    private static final double DARKMAGE_SPELL_COOLDOWN = 0.1D;
    private static final double SPIDER_DARKMAGE_BOOTS_STEP_HEIGHT = 1.0D;
    private static final double SPECTRE_DARKMAGE_SET_CAST_DURATION = 0.15D;
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    /** 幽魂暗法师护盾：冷却 30 秒、消耗 30 灵魂、提供相同于原作 2000 tick 的护盾。 */
    private static final String SPECTRE_DARKMAGE_SHIELD_KEY = "SpectreDarkmageShieldCooldown";
    private static final long SPECTRE_DARKMAGE_SHIELD_COOLDOWN = 600L;
    private static final int SPECTRE_DARKMAGE_SHIELD_COST = 30;

    /** 头盔：幽魂免疫失明+黑暗，蜘蛛免疫失明；天启头盔免疫失明/黑暗/反胃，天启护腿免疫缓慢。 */
    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        LivingEntity entity = event.getEntity();
        Holder<MobEffect> effect = event.getEffectInstance().getEffect();
        if (wears(entity, EquipmentSlot.HEAD, ModArmorMaterials.APOCALYPTIUM, ArmorItem.Type.HELMET)
                && (effect.is(MobEffects.BLINDNESS)
                || effect.is(MobEffects.DARKNESS)
                || effect.is(MobEffects.CONFUSION))) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            return;
        }
        if (wears(entity, EquipmentSlot.LEGS, ModArmorMaterials.APOCALYPTIUM, ArmorItem.Type.LEGGINGS)
                && effect.is(MobEffects.MOVEMENT_SLOWDOWN)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            return;
        }
        if (effect.is(MobEffects.BLINDNESS)
                && (wears(entity, EquipmentSlot.HEAD, ModArmorMaterials.SPIDER, ArmorItem.Type.HELMET)
                || wears(entity, EquipmentSlot.HEAD, ModArmorMaterials.SPECTRE, ArmorItem.Type.HELMET)
                || wears(entity, EquipmentSlot.HEAD, ModArmorMaterials.SPIDER_DARKMAGE, ArmorItem.Type.HELMET)
                || wears(entity, EquipmentSlot.HEAD, ModArmorMaterials.SPECTRE_DARKMAGE, ArmorItem.Type.HELMET))) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            return;
        }
        if (effect.is(MobEffects.DARKNESS)
                && (wears(entity, EquipmentSlot.HEAD, ModArmorMaterials.SPECTRE, ArmorItem.Type.HELMET)
                || wears(entity, EquipmentSlot.HEAD, ModArmorMaterials.SPECTRE_DARKMAGE, ArmorItem.Type.HELMET))) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    /** 蜘蛛靴子（含暗法师）与天启靴子：免疫摔落伤害。 */
    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (wears(event.getEntity(), EquipmentSlot.FEET, ModArmorMaterials.SPIDER, ArmorItem.Type.BOOTS)
                || wears(event.getEntity(), EquipmentSlot.FEET, ModArmorMaterials.SPIDER_DARKMAGE, ArmorItem.Type.BOOTS)
                || wears(event.getEntity(), EquipmentSlot.FEET, ModArmorMaterials.APOCALYPTIUM, ArmorItem.Type.BOOTS)) {
            event.setCanceled(true);
        }
    }

    /**
     * 幽魂胸甲免疫音波伤害；暗法师套装免疫爆炸与火焰；天启护腿 50% 概率取消投掷物伤害；
     * 蜘蛛套装受伤时 30% 概率在攻击者脚下放置蛛网；蜘蛛暗法师套装攻击时有 20% 概率回血并重置攻击冷却。
     */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        // 被盾牌格挡或目标本身免疫时伤害不会落地，攻击者的回血/织网套装效果也不应触发。
        if (entity.isDamageSourceBlocked(event.getSource())
                || entity.isInvulnerableTo(event.getSource())) {
            return;
        }
        if (wears(entity, EquipmentSlot.LEGS, ModArmorMaterials.APOCALYPTIUM, ArmorItem.Type.LEGGINGS)
                && (event.getSource().is(DamageTypeTags.IS_PROJECTILE)
                || event.getSource().getDirectEntity() instanceof Projectile)
                && entity.getRandom().nextBoolean()) {
            event.setCanceled(true);
            playDeflectFeedback(entity);
            return;
        }
        if (event.getSource().is(DamageTypes.SONIC_BOOM)
                && (wears(entity, EquipmentSlot.CHEST, ModArmorMaterials.SPECTRE, ArmorItem.Type.CHESTPLATE)
                || wears(entity, EquipmentSlot.CHEST, ModArmorMaterials.SPECTRE_DARKMAGE, ArmorItem.Type.CHESTPLATE))) {
            event.setCanceled(true);
            return;
        }
        if ((hasFullSet(entity, ModArmorMaterials.SPIDER_DARKMAGE)
                || hasFullSet(entity, ModArmorMaterials.SPECTRE_DARKMAGE))
                && (event.getSource().is(DamageTypeTags.IS_EXPLOSION)
                || event.getSource().is(DamageTypeTags.IS_FIRE))) {
            event.setCanceled(true);
            return;
        }
    }

    /**
     * 攻击者侧的套装触发（蜘蛛暗法师回血、蜘蛛套装织网）。
     * <p>
     * 必须放在 {@link LivingDamageEvent.Post}：IncomingDamage 早于格挡与无敌帧判定，
     * 会在被丢弃的命中上白耗触发（原作也只在伤害落地后结算）。
     */
    @SubscribeEvent
    public static void onDamagePost(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0.0F) {
            return;
        }
        LivingEntity entity = event.getEntity();
        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof LivingEntity living && living != entity && living.level() == entity.level()
                && hasFullSet(living, ModArmorMaterials.SPIDER_DARKMAGE)
                && living.getRandom().nextFloat() < 0.2F) {
            float heal = Math.max(2.0F, (float) living.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.1F);
            living.heal(heal);
            if (living.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.ITEM_SLIME,
                        living.getX(), living.getY() + 1.0D, living.getZ(),
                        10, 0.35D, 0.5D, 0.35D, 0.02D);
                serverLevel.sendParticles(ParticleTypes.CRIT,
                        living.getX(), living.getY() + 1.0D, living.getZ(),
                        6, 0.3D, 0.35D, 0.3D, 0.02D);
            }
            living.level().playSound(null, living.blockPosition(),
                    ModSounds.DARKMAGE_HEAL.get(), SoundSource.PLAYERS, 0.7F, 1.1F);
        }
        if (!hasFullSet(entity, ModArmorMaterials.SPIDER)
                && !hasFullSet(entity, ModArmorMaterials.SPIDER_DARKMAGE)) {
            return;
        }
        if (!(attacker instanceof LivingEntity living) || living.level() != entity.level()) {
            return;
        }
        if (living.getRandom().nextFloat() >= 0.3F) {
            return;
        }
        BlockPos pos = living.blockPosition();
        if (living.level().isEmptyBlock(pos)) {
            living.level().setBlockAndUpdate(pos, Blocks.COBWEB.defaultBlockState());
        }
    }

    /** 天启胸甲：15% 概率免死，血量置为 1 后回复 7 点并获得短暂抗性。 */
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        // 其它监听器（如终末之环的 HIGHEST 复活）已取消死亡时，不得再把血量改写为 1。
        if (event.isCanceled()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (!wears(entity, EquipmentSlot.CHEST, ModArmorMaterials.APOCALYPTIUM, ArmorItem.Type.CHESTPLATE)) {
            return;
        }
        if (entity.getRandom().nextFloat() >= 0.15F) {
            return;
        }
        event.setCanceled(true);
        entity.setHealth(1.0F);
        entity.heal(7.0F);
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 126, false, false));
        entity.level().broadcastEntityEvent(entity, (byte) 35);
        if (entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                    entity.getX(), entity.getY() + 1.0D, entity.getZ(),
                    30, 0.5D, 0.75D, 0.5D, 0.25D);
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    entity.getX(), entity.getY() + 0.9D, entity.getZ(),
                    18, 0.45D, 0.6D, 0.45D, 0.03D);
        }
        entity.level().playSound(null, entity.blockPosition(),
                ModSounds.APOCALYPTIUM_WARD.get(), SoundSource.PLAYERS, 1.0F, 0.85F);
    }

    /** 穿戴任意天启护甲或暗法师护甲时，在装备者身上散开对应主题的粒子（音效由材质自带）。 */
    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        EquipmentSlot slot = event.getSlot();
        if (slot != EquipmentSlot.HEAD && slot != EquipmentSlot.CHEST
                && slot != EquipmentSlot.LEGS && slot != EquipmentSlot.FEET) {
            return;
        }
        ItemStack stack = event.getTo();
        if (!(stack.getItem() instanceof ArmorItem armor)) {
            return;
        }
        ArmorMaterial material = armor.getMaterial().value();
        if (material != ModArmorMaterials.SPIDER_DARKMAGE.value()
                && material != ModArmorMaterials.SPECTRE_DARKMAGE.value()
                && material != ModArmorMaterials.APOCALYPTIUM.value()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (material == ModArmorMaterials.SPIDER_DARKMAGE.value()) {
            serverLevel.sendParticles(ParticleTypes.ITEM_SLIME,
                    entity.getX(), entity.getY() + 1.0D, entity.getZ(),
                    12, 0.4D, 0.6D, 0.4D, 0.02D);
            serverLevel.sendParticles(ParticleTypes.CRIT,
                    entity.getX(), entity.getY() + 1.0D, entity.getZ(),
                    8, 0.35D, 0.45D, 0.35D, 0.02D);
        } else if (material == ModArmorMaterials.SPECTRE_DARKMAGE.value()) {
            serverLevel.sendParticles(ParticleTypes.SOUL,
                    entity.getX(), entity.getY() + 1.0D, entity.getZ(),
                    12, 0.4D, 0.6D, 0.4D, 0.02D);
            serverLevel.sendParticles(ParticleTypes.PORTAL,
                    entity.getX(), entity.getY() + 0.9D, entity.getZ(),
                    8, 0.35D, 0.45D, 0.35D, 0.04D);
        } else {
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    entity.getX(), entity.getY() + 1.0D, entity.getZ(),
                    12, 0.4D, 0.6D, 0.4D, 0.02D);
            serverLevel.sendParticles(ParticleTypes.PORTAL,
                    entity.getX(), entity.getY() + 0.9D, entity.getZ(),
                    8, 0.35D, 0.45D, 0.35D, 0.04D);
        }
    }

    /** 护腿弹开投掷物：灵魂火环 + 护盾音效。 */
    private static void playDeflectFeedback(LivingEntity entity) {
        if (entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    entity.getX(), entity.getY() + 0.8D, entity.getZ(),
                    10, 0.3D, 0.35D, 0.3D, 0.02D);
            serverLevel.sendParticles(ParticleTypes.PORTAL,
                    entity.getX(), entity.getY() + 0.8D, entity.getZ(),
                    8, 0.25D, 0.25D, 0.25D, 0.05D);
        }
        entity.level().playSound(null, entity.blockPosition(),
                ModSounds.APOCALYPTIUM_DEFLECT.get(), SoundSource.PLAYERS, 0.8F, 1.1F);
    }

    /** 蜘蛛套装（含暗法师）：蜘蛛类生物不主动以你为目标。 */
    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (!isSpiderMob(event.getEntity())) {
            return;
        }
        if (!(event.getNewAboutToBeSetTarget() instanceof Player player)) {
            return;
        }
        if (!hasFullSet(player, ModArmorMaterials.SPIDER)
                && !hasFullSet(player, ModArmorMaterials.SPIDER_DARKMAGE)) {
            return;
        }
        event.setCanceled(true);
    }

    /** 天启胸甲：任意穿戴者持续获得抗性提升 I 与速度 II（原作 ArmorTick 行为）。 */
    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity) || entity.level().isClientSide()) {
            return;
        }
        if (entity.tickCount % 5 == 0
                && wears(entity, EquipmentSlot.CHEST, ModArmorMaterials.APOCALYPTIUM, ArmorItem.Type.CHESTPLATE)) {
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, false, false));
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1, false, false));
        }
    }

    /** 蜘蛛头盔夜视、蜘蛛套装攀爬与友好、幽魂套装 +3.5 攻击伤害、暗法师套装属性加成、幽魂暗法师护盾。 */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        // 套装效果、魂量扣除与属性同步均以服务端持久数据为准；客户端复算会造成 HUD/效果漂移。
        if (player.level().isClientSide()) {
            return;
        }
        if (wears(player, EquipmentSlot.HEAD, ModArmorMaterials.SPIDER, ArmorItem.Type.HELMET)
                || wears(player, EquipmentSlot.HEAD, ModArmorMaterials.SPIDER_DARKMAGE, ArmorItem.Type.HELMET)) {
            MobEffectInstance nightVision = player.getEffect(MobEffects.NIGHT_VISION);
            if (nightVision == null || nightVision.getDuration() < 200) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1360, 0, false, false, false));
            }
        }
        boolean spiderSet = hasFullSet(player, ModArmorMaterials.SPIDER)
                || hasFullSet(player, ModArmorMaterials.SPIDER_DARKMAGE);
        boolean spectreSet = hasFullSet(player, ModArmorMaterials.SPECTRE)
                || hasFullSet(player, ModArmorMaterials.SPECTRE_DARKMAGE);
        boolean apocalyptiumSet = hasFullSet(player, ModArmorMaterials.APOCALYPTIUM);
        boolean spiderDarkmageSet = hasFullSet(player, ModArmorMaterials.SPIDER_DARKMAGE);
        boolean spectreDarkmageSet = hasFullSet(player, ModArmorMaterials.SPECTRE_DARKMAGE);
        boolean darkmageSet = spiderDarkmageSet || spectreDarkmageSet;
        ServerLevel serverLevel = player.level() instanceof ServerLevel level ? level : null;
        if (spiderSet) {
            // 只在服务端加效果：玩家持久数据不同步到客户端，客户端读取恒为“开启”，
            // 若两端都加会让关闭开关后客户端继续自行补效果、绕过门控。
            if (!player.level().isClientSide() && SpiderClimbHandler.isEnabled(player)) {
                player.addEffect(new MobEffectInstance(GoetyEffects.CLIMBING, 40, 0, false, false, false));
            }
            if (player.tickCount % 10 == 0) {
                clearSpiderTargets(player);
            }
        }
        if (spectreDarkmageSet && player.tickCount % 20 == 0 && !player.hasEffect(MobEffects.ABSORPTION)
                && player.getPersistentData().getLong(SPECTRE_DARKMAGE_SHIELD_KEY) <= player.level().getGameTime()
                && SEHelper.getSoulsAmount(player, SPECTRE_DARKMAGE_SHIELD_COST)) {
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2000, 4, false, false));
            // 晋升之环等效果免疫可能拒绝吸收；只有实际获得吸收后才扣魂与进入冷却。
            if (player.hasEffect(MobEffects.ABSORPTION)) {
                SEHelper.decreaseSouls(player, SPECTRE_DARKMAGE_SHIELD_COST);
                player.getPersistentData().putLong(SPECTRE_DARKMAGE_SHIELD_KEY,
                        player.level().getGameTime() + SPECTRE_DARKMAGE_SHIELD_COOLDOWN);
                if (serverLevel != null) {
                    serverLevel.sendParticles(ParticleTypes.SOUL,
                            player.getX(), player.getY() + 1.0D, player.getZ(),
                            18, 0.5D, 0.8D, 0.5D, 0.02D);
                    serverLevel.sendParticles(ParticleTypes.PORTAL,
                            player.getX(), player.getY() + 1.0D, player.getZ(),
                            14, 0.55D, 0.75D, 0.55D, 0.04D);
                    serverLevel.playSound(null, player.blockPosition(),
                            ModSounds.DARKMAGE_SHIELD.get(), SoundSource.PLAYERS, 0.7F, 1.1F);
                }
            }
        }
        if (serverLevel != null) {
            if (spiderDarkmageSet) {
                if (player.tickCount % 10 == 0) {
                    serverLevel.sendParticles(ParticleTypes.ITEM_SLIME,
                            player.getX(), player.getY() + 0.15D, player.getZ(),
                            3, 0.45D, 0.05D, 0.45D, 0.01D);
                }
                if (player.tickCount % 40 == 0) {
                    serverLevel.sendParticles(ParticleTypes.CRIT,
                            player.getX(), player.getY() + 1.0D, player.getZ(),
                            8, 0.5D, 0.55D, 0.5D, 0.03D);
                }
            }
            if (spectreDarkmageSet) {
                if (player.tickCount % 10 == 0) {
                    serverLevel.sendParticles(ParticleTypes.SOUL,
                            player.getX(), player.getY() + 0.3D, player.getZ(),
                            3, 0.4D, 0.15D, 0.4D, 0.01D);
                }
                if (player.tickCount % 40 == 0) {
                    serverLevel.sendParticles(ParticleTypes.PORTAL,
                            player.getX(), player.getY() + 1.0D, player.getZ(),
                            8, 0.5D, 0.6D, 0.5D, 0.03D);
                }
            }
        }
        if (apocalyptiumSet) {
            if (player.tickCount % 20 == 0) {
                player.heal(2.0F);
                if (serverLevel != null) {
                    serverLevel.sendParticles(ParticleTypes.SOUL,
                            player.getX(), player.getY() + 1.0D, player.getZ(),
                            3, 0.3D, 0.45D, 0.3D, 0.01D);
                }
            }
            if (serverLevel != null) {
                if (player.tickCount % 10 == 0) {
                    serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                            player.getX(), player.getY() + 0.15D, player.getZ(),
                            4, 0.55D, 0.05D, 0.55D, 0.01D);
                }
                if (player.tickCount % 40 == 0) {
                    serverLevel.sendParticles(ParticleTypes.PORTAL,
                            player.getX(), player.getY() + 1.0D, player.getZ(),
                            10, 0.5D, 0.6D, 0.5D, 0.03D);
                }
            }
        }
        if (serverLevel == null) {
            return;
        }
        syncPerPieceAttributes(player);
        AttributeInstance attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) {
            if (spectreSet) {
                attack.addOrUpdateTransientModifier(new AttributeModifier(
                        SPECTRE_SET_DAMAGE_ID, 3.5D, AttributeModifier.Operation.ADD_VALUE));
            } else if (attack.hasModifier(SPECTRE_SET_DAMAGE_ID)) {
                attack.removeModifier(SPECTRE_SET_DAMAGE_ID);
            }
            if (darkmageSet) {
                attack.addOrUpdateTransientModifier(new AttributeModifier(
                        DARKMAGE_SET_DAMAGE_ID, 0.1D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (attack.hasModifier(DARKMAGE_SET_DAMAGE_ID)) {
                attack.removeModifier(DARKMAGE_SET_DAMAGE_ID);
            }
        }
        AttributeInstance castDuration =
                player.getAttribute(com.goetyrevelation.attribute.ModAttributes.CAST_DURATION);
        if (castDuration != null) {
            if (spectreDarkmageSet) {
                castDuration.addOrUpdateTransientModifier(new AttributeModifier(
                        SPECTRE_DARKMAGE_SET_CAST_ID, SPECTRE_DARKMAGE_SET_CAST_DURATION,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            } else if (castDuration.hasModifier(SPECTRE_DARKMAGE_SET_CAST_ID)) {
                castDuration.removeModifier(SPECTRE_DARKMAGE_SET_CAST_ID);
            }
        }
    }

    /**
     * 逐件同步原作 {@code injectExtraArmorAttributes} 的属性修饰符。
     * 只处理玩家：这些施法属性仅注册到玩家与符文反应堆施法者。
     */
    private static void syncPerPieceAttributes(Player player) {
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ArmorMaterial material = player.getItemBySlot(slot).getItem() instanceof ArmorItem armor
                    ? armor.getMaterial().value() : null;
            boolean apocalyptium = material == ModArmorMaterials.APOCALYPTIUM.value();
            boolean darkmage = material == ModArmorMaterials.SPECTRE_DARKMAGE.value()
                    || material == ModArmorMaterials.SPIDER_DARKMAGE.value();
            boolean spiderDarkmageBoots = slot == EquipmentSlot.FEET
                    && material == ModArmorMaterials.SPIDER_DARKMAGE.value();
            syncModifier(player, slot, com.goetyrevelation.attribute.ModAttributes.SOUL_INCREASE_EFFICIENCY,
                    "apocalyptium_soul_increase", APOCALYPTIUM_SOUL_EFFICIENCY,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE, apocalyptium);
            syncModifier(player, slot, com.goetyrevelation.attribute.ModAttributes.SOUL_DECREASE_REDUCTION,
                    "apocalyptium_soul_decrease", APOCALYPTIUM_SOUL_EFFICIENCY,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE, apocalyptium);
            syncModifier(player, slot, com.goetyrevelation.attribute.ModAttributes.SPELL_POWER,
                    "darkmage_spell_power", DARKMAGE_SPELL_POWER,
                    AttributeModifier.Operation.ADD_VALUE, darkmage);
            syncModifier(player, slot, com.goetyrevelation.attribute.ModAttributes.SPELL_POWER_MULTIPLIER,
                    "darkmage_spell_multiplier", DARKMAGE_SPELL_MULTIPLIER,
                    AttributeModifier.Operation.ADD_VALUE, darkmage);
            syncModifier(player, slot, com.goetyrevelation.attribute.ModAttributes.CAST_DURATION,
                    "darkmage_cast_duration", DARKMAGE_CAST_DURATION,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE, darkmage);
            syncModifier(player, slot, com.goetyrevelation.attribute.ModAttributes.SPELL_COOLDOWN,
                    "darkmage_spell_cooldown", DARKMAGE_SPELL_COOLDOWN,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE, darkmage);
            syncModifier(player, slot, Attributes.STEP_HEIGHT, "spider_darkmage_step_height",
                    SPIDER_DARKMAGE_BOOTS_STEP_HEIGHT, AttributeModifier.Operation.ADD_VALUE,
                    spiderDarkmageBoots);
        }
    }

    private static void syncModifier(Player player, EquipmentSlot slot, Holder<Attribute> attribute,
                                     String idBase, double amount,
                                     AttributeModifier.Operation operation, boolean shouldApply) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                GoetyRevelation.DATA_NAMESPACE, idBase + "_" + slot.getName());
        if (shouldApply) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, operation));
        } else if (instance.hasModifier(id)) {
            instance.removeModifier(id);
        }
    }

    /**
     * 蜘蛛类生物判定：原版蜘蛛（含洞穴蜘蛛）与 Goety 的育母蜘蛛系列。
     * Goety 的 BoneSpider / IcySpider / WebSpider / 蜘蛛仆从均继承原版 Spider，已被 instanceof 覆盖。
     */
    private static boolean isSpiderMob(LivingEntity entity) {
        return entity instanceof Spider || entity instanceof AbstractBroodMother;
    }

    /** 清空附近蜘蛛对玩家的仇恨，避免套装穿上后仍被已锁定的蜘蛛追击。 */
    private static void clearSpiderTargets(Player player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        for (Mob mob : serverLevel.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(16.0D),
                mob -> isSpiderMob(mob) && mob.getTarget() == player)) {
            mob.setTarget(null);
        }
    }

    private static boolean wears(LivingEntity entity, EquipmentSlot slot, Holder<ArmorMaterial> material,
                                 ArmorItem.Type type) {
        ItemStack stack = entity.getItemBySlot(slot);
        return stack.getItem() instanceof ArmorItem armor
                && armor.getType() == type
                && armor.getMaterial().value() == material.value();
    }

    public static boolean hasFullSet(LivingEntity entity, Holder<ArmorMaterial> material) {
        return wears(entity, EquipmentSlot.HEAD, material, ArmorItem.Type.HELMET)
                && wears(entity, EquipmentSlot.CHEST, material, ArmorItem.Type.CHESTPLATE)
                && wears(entity, EquipmentSlot.LEGS, material, ArmorItem.Type.LEGGINGS)
                && wears(entity, EquipmentSlot.FEET, material, ArmorItem.Type.BOOTS);
    }

    /** 蜘蛛胸甲：蛛网内自由行动（供 mixin 调用）。 */
    public static boolean hasSpiderChestplate(LivingEntity entity) {
        return wears(entity, EquipmentSlot.CHEST, ModArmorMaterials.SPIDER, ArmorItem.Type.CHESTPLATE);
    }

    /** 幽魂靴：屏蔽幽匿振动（供 mixin 调用）。 */
    public static boolean hasSpectreBoots(LivingEntity entity) {
        return wears(entity, EquipmentSlot.FEET, ModArmorMaterials.SPECTRE, ArmorItem.Type.BOOTS);
    }

    private ArmorEvents() {
    }
}
