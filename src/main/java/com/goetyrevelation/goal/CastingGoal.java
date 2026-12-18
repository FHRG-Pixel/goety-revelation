package com.goetyrevelation.goal;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.hostile.cultists.SpellCastingCultist;
import com.Polarice3.Goety.init.ModSounds;
import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvent;

/**
 * 使徒施法目标基类（原作 CastingGoal）。
 */
public abstract class CastingGoal extends UseSpellGoal {

    protected final Apostle apostle;

    protected CastingGoal(SpellCastingCultist mob) {
        super(mob);
        this.apostle = (Apostle) mob;
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && !this.apostle.isSettingUpSecond();
    }

    @Override
    public void start() {
        super.start();
        this.apostle.setCasting(true);
    }

    @Override
    public void stop() {
        super.stop();
        this.apostle.setCasting(false);
    }

    @Override
    protected float castingVolume() {
        return 2.0F;
    }

    @Override
    protected int getCastingTime() {
        return 60;
    }

    @Override
    protected int getCastingInterval() {
        return 0;
    }

    @Nullable
    @Override
    protected SoundEvent getSpellPrepareSound() {
        return ModSounds.APOSTLE_PREPARE_SUMMON.get();
    }

    @Override
    protected SpellCastingCultist.SpellType getSpellType() {
        return SpellCastingCultist.SpellType.RANGED;
    }
}
