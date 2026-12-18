package com.goetyrevelation.mixin;

import com.Polarice3.Goety.client.render.MalghastRenderer;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.hostile.servants.Malghast;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 亚波利昂仆从（恶魂）贴图替换，对应原作 revelationfix 的 {@code MalghastRendererMixin}。
 * <p>
 * 仅当主人的化身是亚波利昂且身在下界时替换为专属贴图。原作在此之后无条件再设置一次基础贴图，
 * 导致先前的充能/尖啸分支实际不可达；此处保持同一行为以保证观感与原作一致。
 */
@Mixin(MalghastRenderer.class)
public abstract class MalghastRendererMixin {

    @Unique
    private static final ResourceLocation REVELATION_APOLLYON_GHAST =
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/apollyon/servant/malghast/malghast.png");
    @Unique
    private static final ResourceLocation REVELATION_APOLLYON_GHAST_SHOOTING =
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/apollyon/servant/malghast/malghast_scream.png");
    @Unique
    private static final ResourceLocation REVELATION_APOLLYON_GHAST_SCREAMING =
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/apollyon/servant/malghast/malghast_shooting.png");

    @Inject(method = "getTextureLocation(Lcom/Polarice3/Goety/common/entities/hostile/servants/Malghast;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void revelation$apollyonMalghastTexture(Malghast malghast, CallbackInfoReturnable<ResourceLocation> cir) {
        LivingEntity owner = malghast.getMasterOwner();
        if (owner instanceof Apostle apostle
                && ((ApollyonAbilityHelper) apostle).allTitlesApostle_1_20_1$isApollyon()
                && apostle.isInNether()) {
            if (malghast.isCharging()) {
                cir.setReturnValue(REVELATION_APOLLYON_GHAST_SHOOTING);
            } else if (malghast.attackAnim > 0.0F || malghast.oAttackAnim > 0.0F) {
                cir.setReturnValue(REVELATION_APOLLYON_GHAST_SCREAMING);
            }
            cir.setReturnValue(REVELATION_APOLLYON_GHAST);
        }
    }
}
