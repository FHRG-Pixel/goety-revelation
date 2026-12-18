package com.goetyrevelation.item.spell;

import com.Polarice3.Goety.common.magic.Spell;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.Nullable;

/**
 * 空法术（原作 {@code EmptySpell}）。
 * <p>
 * 原作中摄魂领域、龙之涅槃、龙之腾跃、乱影、流星五个聚晶都注册为这个占位法术，
 * 仅用于展示与配方材料，实际不做任何事。灵魂消耗与引导时长均为 -1，冷却 0。
 */
public class EmptySpell extends Spell {

    @Override
    public int defaultSoulCost() {
        return -1;
    }

    @Override
    public int defaultCastDuration() {
        return -1;
    }

    @Override
    public int defaultSpellCooldown() {
        return 0;
    }

    @Nullable
    @Override
    public SoundEvent CastingSound() {
        return SoundEvents.EMPTY;
    }
}
