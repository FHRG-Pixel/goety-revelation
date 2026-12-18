package com.goetyrevelation.mixin;

import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.items.WaystoneItem;
import com.Polarice3.Goety.common.ritual.RitualRequirements;
import com.Polarice3.Goety.common.ritual.TeleportRitual;
import com.goetyrevelation.item.EternalWaystoneItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Set;

/**
 * 永恒指路石：传送仪式允许跨维度，并把仪式范围内的生物按相对祭坛的位置一起传送
 * （原作 TeleportRitualMixin）。仪式结束后返还原指路石，实现“永恒”不消耗。
 */
@Mixin(TeleportRitual.class)
public abstract class TeleportRitualMixin {

    @WrapOperation(method = "isValid", remap = false,
            at = @At(value = "INVOKE", remap = false,
                    target = "Lcom/Polarice3/Goety/common/items/WaystoneItem;isSameDimension(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean revelation$eternalWaystoneOverDimensional(LivingEntity entity, ItemStack stack,
                                                              Operation<Boolean> original) {
        if (stack.getItem() instanceof EternalWaystoneItem) {
            return true;
        }
        return original.call(entity, stack);
    }

    @Inject(method = "finish", remap = false, cancellable = true,
            at = @At(value = "INVOKE", shift = At.Shift.AFTER, remap = false,
                    target = "Lcom/Polarice3/Goety/common/ritual/Ritual;finish(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lcom/Polarice3/Goety/common/blocks/entities/DarkAltarBlockEntity;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V"))
    private void revelation$eternalWaystoneUse(Level world, BlockPos blockPos, DarkAltarBlockEntity tileEntity,
                                               Player castingPlayer, ItemStack activationItem, CallbackInfo ci) {
        if (!(activationItem.getItem() instanceof EternalWaystoneItem)) {
            return;
        }
        ci.cancel();
        if (!(world instanceof ServerLevel source)) {
            return;
        }
        GlobalPos bound = WaystoneItem.getPosition(activationItem);
        if (bound == null) {
            return;
        }
        ServerLevel destination = source.getServer().getLevel(bound.dimension());
        if (destination == null) {
            return;
        }
        BlockPos altarPos = tileEntity.getBlockPos();
        Vec3 origin = Vec3.atLowerCornerOf(altarPos);
        Vec3 center = Vec3.atLowerCornerOf(bound.pos()).add(0.0, 1.0, 0.0);
        Vec3 translation = center.subtract(origin);
        List<LivingEntity> entities = source.getEntitiesOfClass(LivingEntity.class,
                new AABB(altarPos).inflate(RitualRequirements.range()),
                entity -> entity.isAlive() && (entity instanceof Mob || entity instanceof Player));
        if (entities.isEmpty()) {
            return;
        }
        Vec3[] landings = new Vec3[entities.size()];
        for (int i = 0; i < entities.size(); ++i) {
            landings[i] = entities.get(i).position().add(translation);
        }
        for (LivingEntity entity : entities) {
            entity.stopRiding();
            entity.ejectPassengers();
        }
        boolean moved = false;
        for (int i = 0; i < entities.size(); ++i) {
            LivingEntity entity = entities.get(i);
            Vec3 landing = landings[i];
            ChunkPos chunk = new ChunkPos(BlockPos.containing(landing));
            destination.getChunkSource().addRegionTicket(TicketType.PORTAL, chunk, 1, BlockPos.containing(landing));
            destination.getChunk(chunk.x, chunk.z);
            if (entity instanceof Mob mob) {
                mob.getNavigation().stop();
            }
            moved |= entity.teleportTo(destination, landing.x, landing.y, landing.z,
                    Set.of(), entity.getYRot(), entity.getXRot());
        }
        if (!moved) {
            return;
        }
        source.sendParticles(ParticleTypes.PORTAL, origin.x, origin.y, origin.z, 1, 0.0, 0.0, 0.0, 0.0);
        source.playSound(null, origin.x, origin.y, origin.z, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 1.0F, 1.0F);
        destination.playSound(null, center.x, center.y, center.z, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 1.0F, 1.0F);
        ItemStack copied = activationItem.copy();
        if (!castingPlayer.addItem(copied)) {
            castingPlayer.drop(copied, false);
        }
        activationItem.shrink(1);
    }
}
