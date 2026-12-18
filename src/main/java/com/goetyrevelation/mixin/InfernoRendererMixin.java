package com.goetyrevelation.mixin;

import com.Polarice3.Goety.client.render.InfernoRenderer;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.hostile.servants.Inferno;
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
 * 亚波利昂仆从（狱火）贴图替换，对应原作 revelationfix 的 {@code InfernoRendererMixin}。
 * <p>
 * 仅当主人的化身是亚波利昂且身在下界时，随机选用七套专属贴图之一。
 */
@Mixin(InfernoRenderer.class)
public abstract class InfernoRendererMixin {

    @Unique
    private static final ResourceLocation[] REVELATION_APOLLYON_INFERNO = new ResourceLocation[]{
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/apollyon/servant/inferno/inferno1.png"),
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/apollyon/servant/inferno/inferno2.png"),
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/apollyon/servant/inferno/inferno3.png"),
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/apollyon/servant/inferno/inferno4.png"),
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/apollyon/servant/inferno/inferno5.png"),
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/apollyon/servant/inferno/inferno6.png"),
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/apollyon/servant/inferno/inferno7.png")
    };

    @Unique
    private final int revelation$apollyonInfernoIndex =
            RandomSource.create().nextInt(REVELATION_APOLLYON_INFERNO.length);

    @Inject(method = "getTextureLocation(Lcom/Polarice3/Goety/common/entities/hostile/servants/Inferno;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void revelation$apollyonInfernoTexture(Inferno inferno, CallbackInfoReturnable<ResourceLocation> cir) {
        LivingEntity owner = inferno.getMasterOwner();
        if (owner instanceof Apostle apostle
                && ((ApollyonAbilityHelper) apostle).allTitlesApostle_1_20_1$isApollyon()
                && apostle.isInNether()) {
            cir.setReturnValue(REVELATION_APOLLYON_INFERNO[this.revelation$apollyonInfernoIndex]);
        }
    }
}
