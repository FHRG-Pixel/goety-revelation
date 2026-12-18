package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.entities.util.SummonApostle;
import com.Polarice3.Goety.common.ritual.SummonRitual;
import com.goetyrevelation.config.ApollyonConfig;
import com.goetyrevelation.entity.ModEntityTypes;
import com.goetyrevelation.entity.SummonApollyonEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 使徒仪式完成时，按配置概率把召唤动画实体替换为阿波利昂（原作 SummonRitualMixin）。
 */
@Mixin(SummonRitual.class)
public abstract class SummonRitualMixin {

    @Unique
    private Level revelation$level;
    @Unique
    private BlockPos revelation$blockPos;

    @Inject(method = "finish", at = @At("HEAD"), remap = false)
    private void revelation$capture(Level world, BlockPos pos, DarkAltarBlockEntity altar,
                                    Player player, ItemStack activationItem, CallbackInfo ci) {
        this.revelation$level = world;
        this.revelation$blockPos = pos;
    }

    @ModifyArg(method = "finish", remap = false, index = 1,
            at = @At(value = "INVOKE", ordinal = 1,
                    target = "Lcom/Polarice3/Goety/common/ritual/SummonRitual;spawnEntity(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/Level;)V"))
    private Entity revelation$summonApollyon(Entity entity) {
        if (!(entity instanceof LivingEntity) && entity instanceof SummonApostle
                && this.revelation$level.random.nextInt(ApollyonConfig.SUMMON_APOLLYON_RANDOM_VALUE.get()) == 0) {
            SummonApollyonEntity apollyon = new SummonApollyonEntity(ModEntityTypes.SUMMON_APOLLYON.get(), this.revelation$level);
            apollyon.setPos(this.revelation$blockPos.getX() + 0.5F,
                    this.revelation$blockPos.getY() + 0.5F,
                    this.revelation$blockPos.getZ() + 0.5F);
            apollyon.setYRot(this.revelation$level.random.nextInt(360));
            return apollyon;
        }
        return entity;
    }
}
