/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.EntityModel
 *  net.minecraft.client.model.geom.EntityModelSet
 *  net.minecraft.client.model.geom.ModelLayers
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.EnergySwirlLayer
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 */
package com.goetyrevelation.client.layer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import com.goetyrevelation.client.model.WitherServantModel;
import com.goetyrevelation.entity.WitherServant;

public class WitherServantArmorLayer
extends EnergySwirlLayer<WitherServant, WitherServantModel<WitherServant>> {
    private static final ResourceLocation WITHER_ARMOR_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/wither/wither_armor.png");
    private final WitherServantModel<WitherServant> model;

    public WitherServantArmorLayer(RenderLayerParent<WitherServant, WitherServantModel<WitherServant>> p_174554_, EntityModelSet p_174555_) {
        super(p_174554_);
        this.model = new WitherServantModel(p_174555_.bakeLayer(ModelLayers.WITHER_ARMOR));
    }

    protected float xOffset(float p_117702_) {
        return Mth.cos((float)(p_117702_ * 0.02f)) * 3.0f;
    }

    protected ResourceLocation getTextureLocation() {
        return WITHER_ARMOR_LOCATION;
    }

    protected EntityModel<WitherServant> model() {
        return this.model;
    }
}


