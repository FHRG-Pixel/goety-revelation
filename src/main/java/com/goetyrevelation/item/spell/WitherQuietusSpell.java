package com.goetyrevelation.item.spell;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.WitherSkeletonServant;
import com.Polarice3.Goety.common.entities.util.SummonCircle;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.utils.WandUtil;
import com.goetyrevelation.effect.ModEffects;
import com.goetyrevelation.event.QuietusEvents;
import com.goetyrevelation.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * 寂灭光束：凋灵静默法器的下界系法术。
 * <p>
 * 原作 {@code WitherQuietusSpell}：对视线内目标射出灵魂光束，造成两段无视硬直的伤害，
 * 击杀目标时召唤限时凋灵骷髅仆从，并叠加「寂灭」。参数与原作 {@code GRSpellConfig} 默认值一致：
 * 灵魂消耗 2500、无吟唱、冷却 140 tick。
 */
public class WitherQuietusSpell extends Spell {

    /** 判定期望距离（原作 8，RANGE 附魔每级 +4）。 */
    private static final double CONDITION_RANGE = 8.0D;
    /** 实际命中距离（原作 14，RANGE 附魔每级 +4）。 */
    private static final double RESULT_RANGE = 14.0D;

    @Override
    public int defaultSoulCost() {
        return 2500;
    }

    @Override
    public int defaultCastDuration() {
        return 0;
    }

    @Override
    public int defaultSpellCooldown() {
        return 140;
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.NETHER;
    }

    /** 原作在默认列表上追加射程附魔。 */
    @Override
    public List<ResourceKey<Enchantment>> acceptedEnchantments() {
        List<ResourceKey<Enchantment>> list = new ArrayList<>(super.acceptedEnchantments());
        list.add(ModEnchantments.RANGE);
        return list;
    }

    /** 吟唱与命中都播放原作的光束音效。 */
    @Override
    public SoundEvent CastingSound() {
        return ModSounds.WITHER_QUIETUS_BEAM.get();
    }

    private static int range(LivingEntity caster, double base) {
        int range = (int) base;
        if (WandUtil.enchantedFocus(caster)) {
            range += WandUtil.getLevels(ModEnchantments.RANGE, caster) * 4;
        }
        return range;
    }

    /** 目标存活且不属于施法者一方。 */
    private static boolean isValidTarget(LivingEntity target, LivingEntity caster) {
        if (target instanceof IOwned owned && owned.getTrueOwner() == caster) {
            return false;
        }
        if (target instanceof OwnableEntity ownable && ownable.getOwner() == caster) {
            return false;
        }
        return true;
    }

    /** 吟唱时围绕施法者盘旋的灵魂与灰烬粒子。 */
    @Override
    public void useParticle(Level level, LivingEntity caster, ItemStack stack) {
        if (!(level instanceof ServerLevel serverLevel) || caster.tickCount % 3 != 0) {
            return;
        }
        double angle = caster.tickCount * 0.6D;
        for (int i = 0; i < 2; i++) {
            double a = angle + i * Math.PI;
            double x = caster.getX() + Math.cos(a) * 1.1D;
            double z = caster.getZ() + Math.sin(a) * 1.1D;
            double y = caster.getY() + 1.0D + Math.sin(caster.tickCount * 0.2D) * 0.3D;
            serverLevel.sendParticles(ParticleTypes.SOUL, x, y, z, 1, 0.02D, 0.02D, 0.02D, 0.005D);
            serverLevel.sendParticles(ParticleTypes.ASH, x, y + 0.3D, z, 1, 0.02D, 0.02D, 0.02D, 0.005D);
        }
    }

    @Override
    public boolean conditionsMet(Level level, LivingEntity caster) {
        LivingEntity target = getTarget(caster, range(caster, CONDITION_RANGE));
        return target != null && target.isAlive() && isValidTarget(target, caster);
    }

    @Override
    public void SpellResult(ServerLevel level, LivingEntity caster, ItemStack stack, SpellStat stat) {
        LivingEntity target = getTarget(caster, range(caster, RESULT_RANGE));
        if (target == null || !target.isAlive() || !isValidTarget(target, caster)) {
            return;
        }
        playSound(level, caster, CastingSound(), 1.0F, 1.0F);

        Vec3 start = new Vec3(caster.getX(), caster.getY(0.5D), caster.getZ());
        Vec3 end = new Vec3(target.getX(), target.getY(0.5D), target.getZ());
        level.addFreshEntity(new com.goetyrevelation.entity.QuietusVirtualEntity(level, start, end, caster));

        // 原作：两段伤害都清空无敌帧，保证连击全额生效
        target.invulnerableTime = 0;
        target.hurt(level.damageSources().indirectMagic(caster, caster), 12.0F);
        target.invulnerableTime = 0;
        target.hurt(level.damageSources().magic(), 8.0F);

        // 原作：光束击杀时立即召唤限时凋灵骷髅仆从
        if (target.isDeadOrDying()) {
            WitherSkeletonServant servant =
                    new WitherSkeletonServant(ModEntityType.WITHER_SKELETON_SERVANT.get(), level);
            servant.setTrueOwner(caster);
            servant.setLimitedLife(6000);
            servant.finalizeSpawn(level, level.getCurrentDifficultyAt(target.blockPosition()),
                    MobSpawnType.MOB_SUMMONED, null);
            level.addFreshEntity(new SummonCircle(level, target.blockPosition(), servant, false, true, caster));
        }

        // 寂灭：叠加等级（3 级封顶），并记录施法者供死亡召唤使用
        QuietusEvents.recordCaster(target, caster);
        MobEffectInstance existing = target.getEffect(ModEffects.QUIETUS);
        int nextAmplifier = existing == null ? 0 : Math.min(3, existing.getAmplifier() + 1);
        target.addEffect(new MobEffectInstance(ModEffects.QUIETUS, 200, nextAmplifier), caster);

        level.sendParticles(ParticleTypes.SOUL,
                target.getX(), target.getY() + 1.0D, target.getZ(),
                24, 0.4D, 0.5D, 0.4D, 0.03D);
        level.sendParticles(ParticleTypes.ASH,
                target.getX(), target.getY() + 1.0D, target.getZ(),
                14, 0.35D, 0.45D, 0.35D, 0.01D);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                target.getX(), target.getY() + 1.0D, target.getZ(),
                12, 0.3D, 0.4D, 0.3D, 0.02D);
        level.sendParticles(ParticleTypes.PORTAL,
                target.getX(), target.getY() + 1.0D, target.getZ(),
                10, 0.3D, 0.4D, 0.3D, 0.02D);
    }
}
