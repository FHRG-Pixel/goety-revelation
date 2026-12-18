package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.util.FireBlastTrap;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 玩家释放的炎爆陷阱伤害提升（原作 FireBlastTrapMixin）。
 */
@Mixin(FireBlastTrap.class)
public abstract class FireBlastTrapMixin extends Entity {

    @Shadow
    public LivingEntity owner;

    @Shadow
    public abstract float getAreaOfEffect();

    public FireBlastTrapMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Redirect(method = "tick",
            at = @At(value = "INVOKE", ordinal = 1,
                    target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean revelation$hurtByBlast(Entity instance, DamageSource source, float amount) {
        if (this.owner instanceof Player) {
            amount = 35.625F + this.getAreaOfEffect() * 1.235F;
        }
        return instance.hurt(this.damageSources().indirectMagic(this, this.owner), amount);
    }
}
