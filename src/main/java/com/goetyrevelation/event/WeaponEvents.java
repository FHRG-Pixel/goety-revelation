package com.goetyrevelation.event;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.entity.ShadowPlayerEntity;
import com.goetyrevelation.item.BowOfRevelationItem;
import com.goetyrevelation.item.EerieAxeItem;
import com.goetyrevelation.item.EnderKeeperSwordItem;
import com.goetyrevelation.item.GungnirItem;
import com.goetyrevelation.item.ValetteinItem;
import com.goetyrevelation.particle.ModParticleTypes;
import com.goetyrevelation.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 末影守卫剑：持有者造成伤害后的虚空侵蚀与命中反馈。
 * <p>
 * 使用伤害结算完成后的 {@link LivingDamageEvent.Post}，避免被伤害流程中清除该标记。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class WeaponEvents {

    /** 断曜流光额外魔法伤害结算期间置位，避免该伤害再次触发断曜效果（对应原作 special tag 2）。 */
    private static final ThreadLocal<Boolean> EXTRA_MAGIC = ThreadLocal.withInitial(() -> Boolean.FALSE);

    @SubscribeEvent
    public static void onDamagePost(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0.0F
                || event.getEntity().isDamageSourceBlocked(event.getSource())) {
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof LivingEntity living)) {
            return;
        }
        // 反伤类饰品（如恶蝗蛰针）会用 playerAttack(player) 对自身结算伤害；
        // 此时手持武器不应把自身当作命中目标（否则会自削生命上限/自施加侵蚀）。
        if (living == event.getEntity()) {
            return;
        }
        ItemStack weapon = living.getMainHandItem();
        LivingEntity target = event.getEntity();
        if (weapon.getItem() instanceof EnderKeeperSwordItem sword) {
            // 原作只在近战命中（hurtEnemy）时施加虚空侵蚀，弓箭/魔法等伤害不触发。
            if (!event.getSource().is(DamageTypes.PLAYER_ATTACK)
                    || event.getSource().getDirectEntity() != living) {
                return;
            }
            if (sword.isBroken()) {
                playBrokenFeedback(target);
            } else {
                target.addEffect(new MobEffectInstance(GoetyEffects.VOID_TOUCHED, 100, 1), living);
                playVoidFeedback(target);
                spawnShadowTrail(living, target);
            }
            return;
        }
        if (weapon.getItem() instanceof ValetteinItem) {
            valetteinHit(living, target, event.getNewDamage(), event.getSource());
            return;
        }
        if (weapon.getItem() instanceof EerieAxeItem) {
            eerieWither(living, target);
        }
    }

    /** 断曜流光：命中时触发三种断曜效果之一，并播放重击音效。 */
    private static void valetteinHit(LivingEntity attacker, LivingEntity target, float amount, DamageSource source) {
        if (EXTRA_MAGIC.get()) {
            return;
        }
        int roll = target.getRandom().nextInt(3);
        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CRIT,
                    target.getX(), target.getY() + 1.0D, target.getZ(),
                    10, 0.3D, 0.4D, 0.3D, 0.08D);
            serverLevel.sendParticles(ParticleTypes.ENCHANT,
                    target.getX(), target.getY() + 1.0D, target.getZ(),
                    8, 0.25D, 0.35D, 0.25D, 0.03D);
            serverLevel.sendParticles(ModParticleTypes.VALETTEIN_GLOW.get(),
                    target.getX(), target.getY() + 1.0D, target.getZ(),
                    8, 0.3D, 0.4D, 0.3D, 0.02D);
            switch (roll) {
                case 0 -> serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH,
                        target.getX(), target.getY() + 1.0D, target.getZ(),
                        10, 0.3D, 0.4D, 0.3D, 0.02D);
                case 1 -> {
                    serverLevel.sendParticles(ParticleTypes.SOUL,
                            target.getX(), target.getY() + 1.0D, target.getZ(),
                            12, 0.3D, 0.4D, 0.3D, 0.02D);
                    serverLevel.sendParticles(ParticleTypes.SMOKE,
                            target.getX(), target.getY() + 1.0D, target.getZ(),
                            6, 0.25D, 0.3D, 0.25D, 0.01D);
                }
                default -> {
                    serverLevel.sendParticles(ParticleTypes.PORTAL,
                            target.getX(), target.getY() + 1.0D, target.getZ(),
                            12, 0.3D, 0.4D, 0.3D, 0.04D);
                    serverLevel.sendParticles(ParticleTypes.WITCH,
                            target.getX(), target.getY() + 1.0D, target.getZ(),
                            6, 0.25D, 0.3D, 0.25D, 0.01D);
                }
            }
        }
        target.level().playSound(null, target.blockPosition(),
                ModSounds.VALETTEIN_HIT.get(), SoundSource.PLAYERS,
                0.85F, 1.0F + target.getRandom().nextFloat() * 0.1F);
        // 原作 switch 没有 break：roll 0 贯穿执行 0→1→2，roll 1 贯穿 1→2。
        // 因此 roll 0 = 额外魔法 + 削生命 + 诅咒；roll 1 = 削生命 + 诅咒；roll 2 = 仅诅咒。
        if (roll == 0) {
            EXTRA_MAGIC.set(Boolean.TRUE);
            try {
                // 原作先清零无敌帧再补魔法伤害，否则会被本次命中的无敌帧吞掉；
                // 伤害记在攻击者名下（原作的 special tag 2 由 EXTRA_MAGIC 代替）。
                target.invulnerableTime = 0;
                target.hurt(new DamageSource(
                        target.damageSources().magic().typeHolder(), attacker, attacker),
                        amount * 0.5F);
            } finally {
                EXTRA_MAGIC.set(Boolean.FALSE);
            }
        }
        if (roll <= 1) {
            shredLife(attacker, target);
        }
        target.addEffect(new MobEffectInstance(GoetyEffects.CURSED, 40, 1), attacker);
        if (roll == 1) {
            playQuiescence(target, 1.0F);
        } else if (roll == 2) {
            playQuiescence(target, 0.75F);
        }
    }

    /** 断曜效果触发时的专属低频音效。 */
    private static void playQuiescence(LivingEntity target, float pitch) {
        target.level().playSound(null, target.blockPosition(),
                ModSounds.VALETTEIN_QUIESCENCE.get(), SoundSource.PLAYERS, 0.8F, pitch);
    }

    /** 削减目标 3% 当前生命，并永久压低其生命上限（每次 2%，最多 -10%）。 */
    private static void shredLife(LivingEntity attacker, LivingEntity target) {
        // 原作只在攻击者为玩家时生效，并使用物品的 5 tick 冷却。
        if (!(attacker instanceof Player player)) {
            return;
        }
        if (player.getCooldowns().isOnCooldown(RevelationLegacyItems.VALETTEIN.get())) {
            return;
        }
        // Post 阶段目标已结算完本次伤害；若已被打死则不能再把血量拉回 0.001 阻止 die()。
        if (target.isDeadOrDying() || target.getHealth() <= 0.0F) {
            return;
        }
        player.getCooldowns().addCooldown(RevelationLegacyItems.VALETTEIN.get(), 5);
        target.setHealth(Math.max(0.001F, target.getHealth() * 0.97F));
        AttributeInstance maxHealth = target.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }
        AttributeModifier existing = maxHealth.getModifier(ValetteinItem.HEALTH_SHRED_ID);
        double next = existing == null ? -0.02D : Math.max(-0.10D, existing.amount() - 0.02D);
        if (existing != null) {
            maxHealth.removeModifier(ValetteinItem.HEALTH_SHRED_ID);
        }
        maxHealth.addPermanentModifier(new AttributeModifier(
                ValetteinItem.HEALTH_SHRED_ID, next, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        target.setHealth(Math.min(target.getHealth(), target.getMaxHealth()));
    }

    /** 断曜流光：潜行挥砍时向前突进，冷却 15 tick。 */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        // 原作 onEntitySwing 只在服务端结算；客户端重复施加冲量会造成双倍位移。
        if (player.level().isClientSide) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof ValetteinItem)
                || !player.swinging
                // 原作 onEntitySwing 要求潜行，非潜行挥砍不突进。
                || !player.isShiftKeyDown()
                || player.getCooldowns().isOnCooldown(stack.getItem())) {
            return;
        }
        Vec3 look = player.getLookAngle();
        player.push(look.x * 3.6D, look.y * 3.6D, look.z * 3.6D);
        player.hurtMarked = true;
        player.hasImpulse = true;
        player.fallDistance = 0.0F;
        player.getCooldowns().addCooldown(stack.getItem(), 15);
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, player.blockPosition(),
                    ModSounds.VALETTEIN_DASH.get(), SoundSource.PLAYERS, 1.0F, 1.3F);
            Vec3 pos = player.position().add(0.0D, 1.0D, 0.0D).add(look.scale(0.8D));
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK,
                    pos.x, pos.y, pos.z, 2, 0.15D, 0.15D, 0.15D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    pos.x, pos.y, pos.z, 10, 0.2D, 0.2D, 0.2D, 0.03D);
            for (int i = 1; i <= 4; i++) {
                Vec3 trail = player.position().add(0.0D, 1.0D, 0.0D).add(look.scale(i * 0.7D));
                serverLevel.sendParticles(ParticleTypes.PORTAL,
                        trail.x, trail.y, trail.z, 4, 0.1D, 0.1D, 0.1D, 0.03D);
                serverLevel.sendParticles(ParticleTypes.END_ROD,
                        trail.x, trail.y, trail.z, 2, 0.1D, 0.1D, 0.1D, 0.01D);
                serverLevel.sendParticles(ModParticleTypes.VALETTEIN_GLOW.get(),
                        trail.x, trail.y, trail.z, 2, 0.12D, 0.12D, 0.12D, 0.01D);
            }
        }
    }

    /** 怪异斧：命中反馈（原作没有凋零效果，只保留灰烬/低语音效）。 */
    private static void eerieWither(LivingEntity attacker, LivingEntity target) {
        if (target.getRandom().nextFloat() >= 0.2F) {
            return;
        }
        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ASH,
                    target.getX(), target.getY() + 1.0D, target.getZ(),
                    14, 0.35D, 0.45D, 0.35D, 0.01D);
            serverLevel.sendParticles(ParticleTypes.SMOKE,
                    target.getX(), target.getY() + 1.0D, target.getZ(),
                    8, 0.3D, 0.35D, 0.3D, 0.01D);
            serverLevel.sendParticles(ParticleTypes.SOUL,
                    target.getX(), target.getY() + 1.0D, target.getZ(),
                    6, 0.25D, 0.3D, 0.25D, 0.01D);
        }
        target.level().playSound(null, target.blockPosition(),
                ModSounds.EERIE_AXE_WHISPER.get(), SoundSource.PLAYERS, 0.8F, 0.9F);
    }

    /** 启示录之弓：箭矢命中生物后令其发光并留下灵魂粒子。 */
    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (event.isCanceled() || event.getProjectile().level().isClientSide()) {
            return;
        }
        if (!(event.getProjectile() instanceof AbstractArrow arrow)) {
            return;
        }
        HitResult hit = event.getRayTraceResult();
        if (hit.getType() != HitResult.Type.ENTITY || !(hit instanceof EntityHitResult entityHit)) {
            return;
        }
        if (!(entityHit.getEntity() instanceof LivingEntity target)) {
            return;
        }
        ItemStack weapon = arrow.getWeaponItem();
        if (weapon == null || !(weapon.getItem() instanceof BowOfRevelationItem)) {
            return;
        }
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0),
                arrow.getOwner() instanceof LivingEntity owner ? owner : null);
        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SOUL,
                    target.getX(), target.getY() + 1.0D, target.getZ(),
                    10, 0.3D, 0.4D, 0.3D, 0.02D);
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    target.getX(), target.getY() + 1.0D, target.getZ(),
                    6, 0.25D, 0.3D, 0.25D, 0.02D);
            serverLevel.sendParticles(ParticleTypes.ENCHANT,
                    target.getX(), target.getY() + 1.0D, target.getZ(),
                    12, 0.3D, 0.4D, 0.3D, 0.03D);
        }
        target.level().playSound(null, target.blockPosition(),
                ModSounds.BOW_OF_REVELATION_HIT.get(), SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    /**
     * 完整剑命中时在攻击者与目标之间留下 3 个残影，
     * 复刻原作瞬移斩沿途留下的玩家残像。
     */
    private static void spawnShadowTrail(LivingEntity attacker, LivingEntity target) {
        if (!(attacker instanceof ServerPlayer player) || !(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (player.distanceToSqr(target) > 144.0D) {
            return;
        }
        Vec3 from = player.position();
        Vec3 to = target.position();
        for (int i = 1; i <= 3; i++) {
            double percent = i / 4.0D;
            Vec3 pos = new Vec3(
                    from.x + (to.x - from.x) * percent,
                    from.y + (to.y - from.y) * percent,
                    from.z + (to.z - from.z) * percent);
            ShadowPlayerEntity.spawn(serverLevel, player, pos);
        }
    }

    /** 完整剑：虚空传送门 + 灵魂 + 末影粒子，配合命中音效。 */
    private static void playVoidFeedback(LivingEntity target) {
        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.PORTAL,
                    target.getX(), target.getY() + 1.0D, target.getZ(),
                    12, 0.35D, 0.45D, 0.35D, 0.05D);
            serverLevel.sendParticles(ParticleTypes.SOUL,
                    target.getX(), target.getY() + 1.0D, target.getZ(),
                    8, 0.3D, 0.35D, 0.3D, 0.02D);
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    target.getX(), target.getY() + 1.0D, target.getZ(),
                    6, 0.25D, 0.3D, 0.25D, 0.02D);
        }
        target.level().playSound(null, target.blockPosition(),
                ModSounds.ENDER_KEEPER_HIT.get(), SoundSource.PLAYERS, 0.9F, 0.9F);
    }

    /** 破碎剑：灰烟与微弱暴击星，配合残缺挥砍声。 */
    private static void playBrokenFeedback(LivingEntity target) {
        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SMOKE,
                    target.getX(), target.getY() + 0.9D, target.getZ(),
                    6, 0.25D, 0.3D, 0.25D, 0.01D);
            serverLevel.sendParticles(ParticleTypes.CRIT,
                    target.getX(), target.getY() + 0.9D, target.getZ(),
                    4, 0.2D, 0.25D, 0.2D, 0.02D);
        }
        target.level().playSound(null, target.blockPosition(),
                ModSounds.BROKEN_ENDER_KEEPER_SWING.get(), SoundSource.PLAYERS, 0.7F, 1.0F);
    }

    /** 击杀反馈：各武器触发专属终结特效。 */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.isCanceled()) {
            return;
        }
        LivingEntity victim = event.getEntity();
        Entity direct = event.getSource().getDirectEntity();
        if (direct instanceof AbstractArrow arrow) {
            ItemStack arrowWeapon = arrow.getWeaponItem();
            if (arrowWeapon != null && arrowWeapon.getItem() instanceof BowOfRevelationItem) {
                holyNova(victim);
                return;
            }
        }
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof LivingEntity living)) {
            return;
        }
        ItemStack weapon = living.getMainHandItem();
        if (weapon.getItem() instanceof EnderKeeperSwordItem sword) {
            enderKeeperKill(victim, sword);
            return;
        }
        if (weapon.getItem() instanceof ValetteinItem) {
            valetteinKill(victim);
            return;
        }
        if (weapon.getItem() instanceof GungnirItem) {
            gungnirKill(victim);
            return;
        }
        if (weapon.getItem() instanceof EerieAxeItem) {
            eerieAxeKill(victim);
        }
    }

    /** 断曜流光击杀：暗紫灵魂与剑光四散。 */
    private static void valetteinKill(LivingEntity victim) {
        if (!(victim.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        serverLevel.sendParticles(ParticleTypes.SOUL,
                victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                24, 0.4D, 0.5D, 0.4D, 0.03D);
        serverLevel.sendParticles(ParticleTypes.CRIT,
                victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                16, 0.35D, 0.45D, 0.35D, 0.08D);
        serverLevel.sendParticles(ParticleTypes.SMOKE,
                victim.getX(), victim.getY() + 0.9D, victim.getZ(),
                10, 0.3D, 0.35D, 0.3D, 0.01D);
        serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK,
                victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                2, 0.2D, 0.2D, 0.2D, 0.0D);
        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                16, 0.35D, 0.45D, 0.35D, 0.02D);
        serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH,
                victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                10, 0.3D, 0.4D, 0.3D, 0.02D);
        serverLevel.sendParticles(ParticleTypes.PORTAL,
                victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                12, 0.35D, 0.45D, 0.35D, 0.04D);
        serverLevel.sendParticles(ModParticleTypes.VALETTEIN_GLOW.get(),
                victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                24, 0.45D, 0.55D, 0.45D, 0.03D);
        victim.level().playSound(null, victim.blockPosition(),
                ModSounds.VALETTEIN_HIT.get(), SoundSource.PLAYERS, 1.1F, 0.7F);
        victim.level().playSound(null, victim.blockPosition(),
                ModSounds.VALETTEIN_QUIESCENCE.get(), SoundSource.PLAYERS, 1.0F, 0.6F);
    }

    private static void enderKeeperKill(LivingEntity victim, EnderKeeperSwordItem sword) {
        if (sword.isBroken()) {
            if (victim.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SMOKE,
                        victim.getX(), victim.getY() + 0.9D, victim.getZ(),
                        12, 0.3D, 0.35D, 0.3D, 0.01D);
            }
            return;
        }
        if (victim.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.PORTAL,
                    victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                    36, 0.45D, 0.55D, 0.45D, 0.08D);
            serverLevel.sendParticles(ParticleTypes.SOUL,
                    victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                    18, 0.35D, 0.45D, 0.35D, 0.03D);
            serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH,
                    victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                    10, 0.25D, 0.3D, 0.25D, 0.02D);
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                    8, 0.3D, 0.4D, 0.3D, 0.03D);
        }
        victim.level().playSound(null, victim.blockPosition(),
                ModSounds.ENDER_KEEPER_KILL.get(), SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    /** 冈格尼尔击杀：目标处落雷 + 电光爆发。 */
    private static void gungnirKill(LivingEntity victim) {
        if (!(victim.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(serverLevel);
        if (bolt != null) {
            bolt.moveTo(victim.position());
            serverLevel.addFreshEntity(bolt);
        }
        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                30, 0.5D, 0.7D, 0.5D, 0.15D);
        serverLevel.sendParticles(ParticleTypes.END_ROD,
                victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                20, 0.4D, 0.6D, 0.4D, 0.08D);
        victim.level().playSound(null, victim.blockPosition(),
                ModSounds.GUNGNIR_LIGHTNING.get(), SoundSource.PLAYERS, 1.0F, 0.6F);
    }

    /** 怪异斧击杀：灵魂与灰烬四散。 */
    private static void eerieAxeKill(LivingEntity victim) {
        if (victim.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SOUL,
                    victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                    20, 0.4D, 0.5D, 0.4D, 0.02D);
            serverLevel.sendParticles(ParticleTypes.ASH,
                    victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                    20, 0.45D, 0.55D, 0.45D, 0.01D);
            serverLevel.sendParticles(ParticleTypes.SMOKE,
                    victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                    12, 0.35D, 0.45D, 0.35D, 0.01D);
        }
        victim.level().playSound(null, victim.blockPosition(),
                ModSounds.EERIE_AXE_WHISPER.get(), SoundSource.PLAYERS, 0.9F, 0.7F);
    }

    /** 启示录之弓击杀：圣光新星。 */
    private static void holyNova(LivingEntity victim) {
        if (victim.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ENCHANT,
                    victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                    24, 0.5D, 0.6D, 0.5D, 0.04D);
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                    16, 0.45D, 0.55D, 0.45D, 0.03D);
            serverLevel.sendParticles(ParticleTypes.SOUL,
                    victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                    12, 0.4D, 0.5D, 0.4D, 0.02D);
        }
        victim.level().playSound(null, victim.blockPosition(),
                ModSounds.BOW_OF_REVELATION_HIT.get(), SoundSource.PLAYERS, 1.0F, 0.9F);
    }

    private WeaponEvents() {
    }
}
