package com.goetyrevelation.mixin;

import com.Polarice3.Goety.client.render.HuskServantRenderer;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieServant;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 亚波利昂仆从（尸壳）贴图替换，对应原作 revelationfix 的 {@code HuskServantRendererMixin}。
 * <p>
 * 仅当主人的化身是亚波利昂且身在下界时，随机选用四套专属贴图之一。
 */
@Mixin(HuskServantRenderer.class)
public abstract class HuskServantRendererMixin {

    @Unique
    private static final ResourceLocation[] REVELATION_APOLLYON_HUSK = new ResourceLocation[]{
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/apollyon/servant/husk/husk.png"),
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/apollyon/servant/husk/husk2.png"),
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/apollyon/servant/husk/husk3.png"),
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/apollyon/servant/husk/husk4.png")
    };

    @Unique
    private final int revelation$apollyonHuskIndex =
            RandomSource.create().nextInt(REVELATION_APOLLYON_HUSK.length);

    @Inject(method = "getTextureLocation(Lcom/Polarice3/Goety/common/entities/ally/undead/zombie/ZombieServant;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void revelation$apollyonHuskTexture(ZombieServant servant, CallbackInfoReturnable<ResourceLocation> cir) {
        LivingEntity owner = servant.getMasterOwner();
        if (owner instanceof Apostle apostle
                && ((ApollyonAbilityHelper) apostle).allTitlesApostle_1_20_1$isApollyon()
                && apostle.isInNether()) {
            cir.setReturnValue(REVELATION_APOLLYON_HUSK[this.revelation$apollyonHuskIndex]);
        }
    }
}
