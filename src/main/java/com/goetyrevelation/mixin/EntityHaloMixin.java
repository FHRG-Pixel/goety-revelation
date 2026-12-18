/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.goetyrevelation.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.goetyrevelation.util.ATAHelper;

@Mixin(value={Entity.class})
public class EntityHaloMixin {
    @Inject(at={@At(value="HEAD")}, method={"isOnFire"}, cancellable=true)
    private void canFire(CallbackInfoReturnable<Boolean> cir) {
        Player player;
        Entity entity = (Entity)(Object)this;
        if (entity instanceof Player && ATAHelper.hasHalo((LivingEntity)(player = (Player)entity))) {
            cir.setReturnValue(false);
        }
    }
}



