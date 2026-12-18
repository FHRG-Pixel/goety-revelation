/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.Polarice3.Goety.common.entities.boss.Apostle
 *  com.Polarice3.Goety.common.entities.projectiles.DeathArrow
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.AreaEffectCloud
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.projectile.Arrow
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.Level$ExplosionInteraction
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.projectiles.DeathArrow;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import com.goetyrevelation.util.ArrowUtil;

@Mixin(value={DeathArrow.class})
public abstract class DeathArrowMixin
extends Arrow
implements ArrowUtil {
    @Unique
    private boolean allTitleApostle$isExplosive;
    @Unique
    private int goetyrevelation$inGroundTime;

    public DeathArrowMixin(EntityType<? extends Arrow> p_36858_, Level p_36859_) {
        super(p_36858_, p_36859_);
    }

    /**
     * 对应原作 2.3.6（RF 4.9）：玩家射出、带弹幕轨迹或 {@code forceAddEffect} 的死亡之箭
     * 落地超过 20 tick 后自动清除，避免滞留箭矢持续叠加效果。
     */
    @Inject(method = "tick", at = @At("HEAD"))
    private void goetyrevelation$tickInGroundCleanup(CallbackInfo ci) {
        if (this.inGround) {
            this.goetyrevelation$inGroundTime++;
        }
        if (!this.level().isClientSide() && this.goetyrevelation$inGroundTime > 20
                && (this.getOwner() instanceof Player
                || this.getTags().contains("forceAddEffect")
                || this.getTags().contains("apollyon_2phase_arrow")
                || this.getTags().contains("apollyon_doom_arrow"))) {
            this.discard();
        }
    }

    @Inject(at={@At(value="HEAD")}, method={"onHit"})
    private void createExplosion(HitResult p_37260_, CallbackInfo ci) {
        if (p_37260_ instanceof BlockHitResult) {
            Entity entity;
            if (this.allTitleApostle$isExplosive) {
                this.level().explode((Entity)(this.getOwner() == null ? this : this.getOwner()), this.getX(), this.getY(), this.getZ(), 3.0f, Level.ExplosionInteraction.NONE);
                this.discard();
            }
            if (this.getOwner() != null && (entity = this.getOwner()) instanceof Apostle) {
                Apostle apostle = (Apostle)entity;
                int i = ((ApollyonAbilityHelper)apostle).allTitleApostle$getTitleNumber();
                if (((ApollyonAbilityHelper)apostle).allTitlesApostle_1_20_1$isApollyon() && apostle.isInNether() && (i == 2 || i == 12) && this.random.nextInt(5) == 0) {
                    AreaEffectCloud areaEffectCloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
                    areaEffectCloud.setDuration(240);
                    areaEffectCloud.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
                    areaEffectCloud.setOwner((LivingEntity)apostle);
                    this.level().addFreshEntity((Entity)areaEffectCloud);
                    this.discard();
                }
            }
        }
    }

    @Override
    public void allTitleApostle$setExplosive(boolean explosive) {
        this.allTitleApostle$isExplosive = explosive;
    }

    @Override
    public boolean allTitleApostle$getExplosive() {
        return this.allTitleApostle$isExplosive;
    }
}





