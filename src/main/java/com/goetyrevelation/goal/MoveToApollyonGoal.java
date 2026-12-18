/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.entities.ally.Summoned$FollowOwnerGoal
 *  com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieServant
 *  com.Polarice3.Goety.common.entities.boss.Apostle
 *  net.minecraft.world.entity.LivingEntity
 */
package com.goetyrevelation.goal;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieServant;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import net.minecraft.world.entity.LivingEntity;
import com.goetyrevelation.util.ApollyonAbilityHelper;

public class MoveToApollyonGoal<T extends ZombieServant>
extends Summoned.FollowOwnerGoal<T> {
    ZombieServant zombieServant;

    public MoveToApollyonGoal(T summonedEntity, double speed, float startDistance, float stopDistance) {
        super(summonedEntity, speed, startDistance, stopDistance);
        this.zombieServant = summonedEntity;
    }

    public boolean canUse() {
        Apostle apostle;
        LivingEntity livingEntity;
        if (!super.canUse()) {
            return false;
        }
        return this.zombieServant.isBaby() && (livingEntity = this.zombieServant.getTrueOwner()) instanceof Apostle && ((ApollyonAbilityHelper)(apostle = (Apostle)livingEntity)).allTitlesApostle_1_20_1$isApollyon();
    }
}




