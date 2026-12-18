/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.MobRenderer
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.LivingEntity
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.api.distmarker.OnlyIn
 */
package com.goetyrevelation.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import com.goetyrevelation.client.ModLayerAndModels;
import com.goetyrevelation.client.layer.PhantomServantEyesLayer;
import com.goetyrevelation.client.model.PhantomServantModel;
import com.goetyrevelation.entity.PhantomServant;

@OnlyIn(value=Dist.CLIENT)
public class PhantomServantRenderer
extends MobRenderer<PhantomServant, PhantomServantModel<PhantomServant>> {
    private static final ResourceLocation PHANTOM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/phantom.png");

    public PhantomServantRenderer(EntityRendererProvider.Context p_174338_) {
        super(p_174338_, new PhantomServantModel(p_174338_.bakeLayer(ModLayerAndModels.PHANTOM_SERVANT_MODEL)), 0.75f);
        this.addLayer((RenderLayer)new PhantomServantEyesLayer(this));
    }

    public ResourceLocation getTextureLocation(PhantomServant p_115679_) {
        return PHANTOM_LOCATION;
    }

    protected void scale(PhantomServant p_115681_, PoseStack p_115682_, float p_115683_) {
        int i = p_115681_.getPhantomServantSize();
        float f = 1.0f + 0.15f * (float)i;
        p_115682_.scale(f, f, f);
        p_115682_.translate(0.0f, 1.3125f, 0.1875f);
    }

    protected void setupRotations(PhantomServant p_115685_, PoseStack p_115686_, float p_115687_, float p_115688_, float p_115689_) {
        super.setupRotations(p_115685_, p_115686_, p_115687_, p_115688_, p_115689_, 1.0F);
        p_115686_.mulPose(Axis.XP.rotationDegrees(p_115685_.getXRot()));
    }
}


