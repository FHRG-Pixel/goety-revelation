package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.util.SummonApostle;
import com.goetyrevelation.entity.SummonApollyonEntity;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 当召唤动画实体是 {@link SummonApollyonEntity} 时，把即将生成的 Apostle 替换为阿波利昂版本。
 */
@Mixin(SummonApostle.class)
public abstract class SummonApostleMixin extends Entity {

    protected SummonApostleMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean revelation$apollyon(ServerLevel level, Entity entity) {
        if ((Object) this instanceof SummonApollyonEntity) {
            Apostle apostle = new Apostle(ModEntityType.APOSTLE.get(), this.level());
            apostle.setPos(this.getX(), this.getY(), this.getZ());
            ((ApollyonAbilityHelper) apostle).allTitlesApostle_1_20_1$setApollyon(true);
            apostle.finalizeSpawn(level, level.getCurrentDifficultyAt(this.blockPosition()),
                    MobSpawnType.MOB_SUMMONED, null);
            ((ApollyonAbilityHelper) apostle).allTitlesApostle_1_20_1$setApollyon(true);
            apostle.setTitleNumber(1);
            return level.addFreshEntity(apostle);
        }
        return level.addFreshEntity(entity);
    }
}
