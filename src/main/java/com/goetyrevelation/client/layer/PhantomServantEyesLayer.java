/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.EyesLayer
 *  net.minecraft.resources.ResourceLocation
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.api.distmarker.OnlyIn
 */
package com.goetyrevelation.client.layer;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import com.goetyrevelation.client.model.PhantomServantModel;
import com.goetyrevelation.entity.PhantomServant;

@OnlyIn(value=Dist.CLIENT)
public class PhantomServantEyesLayer<T extends PhantomServant>
extends EyesLayer<T, PhantomServantModel<T>> {
    private static final RenderType PHANTOM_EYES = RenderType.eyes((ResourceLocation)ResourceLocation.withDefaultNamespace("textures/entity/phantom_eyes.png"));

    public PhantomServantEyesLayer(RenderLayerParent<T, PhantomServantModel<T>> p_117342_) {
        super(p_117342_);
    }

    public RenderType renderType() {
        return PHANTOM_EYES;
    }
}


