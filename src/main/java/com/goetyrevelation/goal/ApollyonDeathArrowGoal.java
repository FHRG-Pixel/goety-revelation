package com.goetyrevelation.goal;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.hostile.cultists.SpellCastingCultist;
import com.Polarice3.Goety.init.ModSounds;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvent;

/**
 * 阿波利昂死亡之箭目标：进入「射击」状态，由 {@code ApostleApollyonMixin#aiStep} 持续放箭。
 */
public class ApollyonDeathArrowGoal extends CastingGoal {

    private final Apostle apostle;

    public ApollyonDeathArrowGoal(Apostle apostle) {
        super(apostle);
        this.apostle = apostle;
    }

    @Override
    protected void castSpell() {
    }

    @Override
    protected int getCastingTime() {
        return 100;
    }

    @Override
    protected int getCastingInterval() {
        return 1600;
    }

    @Override
    protected int getCastWarmupTime() {
        return 100;
    }

    @Override
    public boolean canUse() {
        if (!super.canUse()) {
            return false;
        }
        if (this.apostle.getTarget() == null) {
            return false;
        }
        return ((ApollyonAbilityHelper) this.apostle).allTitlesApostle_1_20_1$isApollyon()
                && this.apostle.isInNether();
    }

    @Override
    public void start() {
        super.start();
        ((ApollyonAbilityHelper) this.apostle).allTitlesApostle_1_20_1$setShooting(true);
    }

    @Override
    public void stop() {
        super.stop();
        ((ApollyonAbilityHelper) this.apostle).allTitlesApostle_1_20_1$setShooting(false);
    }

    @Nullable
    @Override
    protected SoundEvent getSpellPrepareSound() {
        return ModSounds.APOSTLE_PREPARE_SPELL.get();
    }

    @Override
    protected SpellCastingCultist.SpellType getSpellType() {
        return SpellCastingCultist.SpellType.FIRE;
    }
}
