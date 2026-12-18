package com.goetyrevelation.goal;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.hostile.cultists.SpellCastingCultist;
import com.goetyrevelation.mixin.SpellCastingCultistAccessor;
import com.goetyrevelation.mixin.SpellCastingCultistInvoker;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * 施法目标基类（原作 z1gned.goetyrevelation.goal.UseSpellGoal）。
 */
public abstract class UseSpellGoal extends Goal {

    protected int spellWarmup;
    protected int spellCooldown;
    private final SpellCastingCultist mob;

    protected UseSpellGoal(SpellCastingCultist mob) {
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        if (this.mob instanceof Apostle apostle
                && ((ApollyonAbilityHelper) apostle).allTitlesApostle_1_20_1$isSilent()) {
            return false;
        }
        LivingEntity target = this.mob.getTarget();
        if (target != null && target.isAlive()) {
            if (this.mob.isSpellcasting()) {
                return false;
            }
            return this.mob.tickCount >= this.spellCooldown;
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive() && this.spellWarmup > 0;
    }

    @Override
    public void start() {
        this.spellWarmup = this.getCastWarmupTime();
        ((SpellCastingCultistAccessor) this.mob).setSpellTick(this.getCastingTime());
        this.spellCooldown = this.mob.tickCount + this.getCastingInterval();
        SoundEvent sound = this.getSpellPrepareSound();
        if (sound != null) {
            this.mob.playSound(sound, this.castingVolume(), 1.0F);
        }
        this.mob.setSpellType(this.getSpellType());
    }

    @Override
    public void tick() {
        --this.spellWarmup;
        if (this.spellWarmup == 0) {
            this.castSpell();
            this.mob.setSpellType(SpellCastingCultist.SpellType.NONE);
            this.mob.playSound(((SpellCastingCultistInvoker) this.mob).getSound(), 1.0F, 1.0F);
        }
    }

    protected float castingVolume() {
        return 1.0F;
    }

    protected abstract void castSpell();

    protected int getCastWarmupTime() {
        return 20;
    }

    protected abstract int getCastingTime();

    protected abstract int getCastingInterval();

    @Nullable
    protected abstract SoundEvent getSpellPrepareSound();

    protected abstract SpellCastingCultist.SpellType getSpellType();
}
