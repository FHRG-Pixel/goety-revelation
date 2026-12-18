package com.goetyrevelation.item.spell;

import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.entities.projectiles.IceSpear;
import com.Polarice3.Goety.common.entities.projectiles.IceSpike;
import com.Polarice3.Goety.common.magic.EverChargeSpell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.Polarice3.Goety.utils.WandUtil;
import com.goetyrevelation.mechanic.FrostbiteHelper;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 绝对零度聚晶的法术（原作 {@code IceSpell}）。
 * <p>
 * 持续施法期间在施法者周围展开「冬痕领域」：
 * <ul>
 *   <li>每 20 tick 对领域内敌人造成 3 + 效力 点冻结伤害，附缓慢 II 并刷新冻结值</li>
 *   <li>每 20 tick（法杖施法）或 40 tick（聚晶施法）从上方落下冰锥 / 冰矛雨</li>
 *   <li>领域半径 = 12 + 射程 × 2.5，用法杖施法再 +12，上限 128</li>
 * </ul>
 * 原作依赖的自定义网络包（施法圈、专属粒子）、霜蚀机制与 endinglib 伤害源未移植，
 * 这里以原版粒子 + Goety 冻结伤害近似。
 */
public class IceSpell extends EverChargeSpell {

    private static final float BASE_RADIUS = 12.0F;
    private static final float RADIUS_PER_RANGE = 2.5F;
    private static final float STAFF_BONUS = 12.0F;
    private static final float MAX_RADIUS = 128.0F;

    @Override
    public int Cooldown() {
        return 200;
    }

    @Override
    public int defaultSoulCost() {
        return 100;
    }

    @Override
    public int defaultSpellCooldown() {
        return 200;
    }

    @Override
    public SpellStat defaultStats() {
        return super.defaultStats().setRange(0).setVelocity(1.0F);
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.FROST;
    }

    @Nullable
    @Override
    public SoundEvent CastingSound() {
        return ModSounds.FROST_PREPARE_SPELL.get();
    }

    @Override
    public List<ResourceKey<Enchantment>> acceptedEnchantments() {
        return List.of(ModEnchantments.POTENCY, ModEnchantments.RANGE, ModEnchantments.VELOCITY);
    }

    @Override
    public void useSpell(ServerLevel level, LivingEntity caster, ItemStack staff, int castTime, SpellStat stat) {
        int potency = stat.getPotency();
        int range = stat.getRange();
        float velocity = stat.getVelocity();
        boolean rightStaff = this.rightStaff(staff);
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getLevels(ModEnchantments.POTENCY, caster);
            range += WandUtil.getLevels(ModEnchantments.RANGE, caster);
            velocity += Math.min(WandUtil.getLevels(ModEnchantments.VELOCITY, caster) / 2.0F, 10.0F);
        }
        float radius = Math.min(MAX_RADIUS,
                BASE_RADIUS + range * RADIUS_PER_RANGE + (rightStaff ? STAFF_BONUS : 0.0F));

        if (caster.tickCount % 20 == 0) {
            applyEnvironmentalCold(level, caster, radius);
        }
        // 原作：领域伤害节奏法杖 20 tick、聚晶 40 tick
        if (caster.tickCount % (rightStaff ? 20 : 40) == 0) {
            domainPulse(level, caster, radius, potency);
        }
        // 原作：冰锥每 tick 都会生成
        summonIceSpikes(level, caster, potency, velocity, rightStaff, radius);
        if (caster.tickCount % 10 == 0) {
            spawnDomainParticles(level, caster, radius);
        }
    }

    /** 领域边界圆环 + 内部飘雪（等价于原作的与属粒子包）。 */
    private static void spawnDomainParticles(ServerLevel level, LivingEntity caster, float radius) {
        double ringRadius = Math.min(radius, 24.0F);
        for (int i = 0; i < 16; i++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double distance = ringRadius * (0.85D + level.random.nextDouble() * 0.15D);
            level.sendParticles(ParticleTypes.SNOWFLAKE,
                    caster.getX() + Math.cos(angle) * distance,
                    caster.getY() + 0.2D + level.random.nextDouble() * 1.2D,
                    caster.getZ() + Math.sin(angle) * distance,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
            if ((i & 1) == 0) {
                level.sendParticles(com.goetyrevelation.particle.ModParticleTypes.FROST_FLOWER.get(),
                        caster.getX() + Math.cos(angle) * ringRadius,
                        caster.getY() + 0.3D,
                        caster.getZ() + Math.sin(angle) * ringRadius,
                        1, 0.08D, 0.1D, 0.08D, 0.02D);
            }
        }
        level.sendParticles(ParticleTypes.SNOWFLAKE,
                caster.getX(), caster.getY() + 1.0D, caster.getZ(),
                12, ringRadius * 0.5D, 1.0D, ringRadius * 0.5D, 0.01D);
    }

    /** 每 20 tick 的环境寒冷：只累积霜蚀，不结算伤害（原作 applyEnvironmentalCold）。 */
    private static void applyEnvironmentalCold(ServerLevel level, LivingEntity caster, float radius) {
        AABB area = caster.getBoundingBox().inflate(radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                candidate -> isValidVictim(caster, candidate))) {
            if (target.distanceToSqr(caster) > (double) radius * radius) {
                continue;
            }
            FrostbiteHelper.addEnvironmental(target, 2.0F);
        }
    }

    /** 领域伤害脉冲：缓慢 + 冻结伤害 + 附魔命中效果。 */
    private static void domainPulse(ServerLevel level, LivingEntity caster, float radius, int potency) {
        DamageSource source = ModDamageSource.indirectFreeze(caster, caster);
        AABB area = caster.getBoundingBox().inflate(radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                candidate -> isValidVictim(caster, candidate))) {
            if (target.distanceToSqr(caster) > (double) radius * radius) {
                continue;
            }
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2), caster);
            if (FrostbiteHelper.hurt(target, caster, caster, 3.0F + potency, 5.0F, true)) {
                // 原作对每次命中追加攻击者的附魔效果（火焰、击退等）
                EnchantmentHelper.doPostAttackEffects(level, target, source);
                // 原作清空受击无敌帧，让领域伤害稳定触发
                target.invulnerableTime = 0;
            }
        }
    }

    /** 从上方落下冰锥 / 冰矛（原作散布 ±2×领域半径，并带随机高度）。 */
    private static void summonIceSpikes(ServerLevel level, LivingEntity caster, int potency,
                                        float velocity, boolean rightStaff, float radius) {
        BlockPos ceiling = findCeiling(level, BlockPos.containing(caster.getX(), caster.getY() + 1.5D, caster.getZ()), 15);
        int count = Math.min(potency + 1, 8);
        for (int i = 0; i < count; i++) {
            IceSpike spike = rightStaff ? new IceSpear(caster, level) : new IceSpike(caster, level);
            spike.setExtraDamage(spike.getExtraDamage() + (rightStaff ? 6.0F : 3.0F + potency));

            double x = ceiling.getX() + 0.5D + (level.random.nextDouble() * 4.0D - 2.0D) * radius;
            double y = ceiling.getY() + (level.random.nextDouble() * 4.0D - 2.0D) * radius;
            double z = ceiling.getZ() + 0.5D + (level.random.nextDouble() * 4.0D - 2.0D) * radius;
            spike.setPos(x, y, z);
            spike.setRain(true);

            // 原作朝施法者所在位置发射
            Vec3 target = caster.position();
            float randomness = 20.0F + level.random.nextFloat() * 10.0F;
            if (level.random.nextFloat() < 0.25F) {
                randomness = level.random.nextFloat();
            }
            spike.shoot(target.x - x, target.y - y, target.z - z,
                    velocity + 1.5F * level.random.nextFloat(), randomness);

            if (level.addFreshEntity(spike)) {
                level.playSound(null, spike.blockPosition(), ModSounds.ICE_SPIKE_CAST.get(),
                        SoundSource.PLAYERS, 2.0F,
                        1.0F / (level.random.nextFloat() * 0.4F + 1.2F) + 0.5F);
            }
        }
    }

    /**
     * 向上寻找天花板，返回可生成冰锥的位置。
     * 找不到实心方块时退回到上方 13 格处。
     */
    private static BlockPos findCeiling(ServerLevel level, BlockPos base, int maxHeight) {
        BlockPos.MutableBlockPos pos = base.mutable();
        int limit = base.getY() + maxHeight;
        while (pos.getY() < limit && !level.getBlockState(pos).isSolidRender(level, pos)) {
            pos.move(Direction.UP);
        }
        if (pos.getY() >= limit) {
            return base.above(maxHeight - 2);
        }
        return pos.below();
    }

    private static boolean isValidVictim(LivingEntity caster, LivingEntity target) {
        if (target == caster || !target.isAlive() || target.isSpectator() || !target.isPickable()) {
            return false;
        }
        if (target instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        if (target instanceof OwnableEntity ownable) {
            UUID owner = ownable.getOwnerUUID();
            if (owner != null && owner.equals(caster.getUUID())) {
                return false;
            }
        }
        return caster.getTeam() == null || target.getTeam() == null
                || !caster.getTeam().isAlliedTo(target.getTeam());
    }
}
