/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.MobRenderer
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.core.BlockPos
 *  net.minecraft.resources.ResourceLocation
 */
package com.goetyrevelation.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import com.goetyrevelation.client.ModLayerAndModels;
import com.goetyrevelation.client.layer.WitherServantArmorLayer;
import com.goetyrevelation.client.model.WitherServantModel;
import com.goetyrevelation.entity.WitherServant;

public class WitherServantRenderer
extends MobRenderer<WitherServant, WitherServantModel<WitherServant>> {
    private static final ResourceLocation WITHER_INVULNERABLE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/wither/wither_invulnerable.png");
    private static final ResourceLocation WITHER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/wither/wither.png");

    public WitherServantRenderer(EntityRendererProvider.Context p_174445_) {
        super(p_174445_, new WitherServantModel(p_174445_.bakeLayer(ModLayerAndModels.WITHER_SERVANT_MODEL)), 1.0f);
        this.addLayer((RenderLayer)new WitherServantArmorLayer((RenderLayerParent<WitherServant, WitherServantModel<WitherServant>>)this, p_174445_.getModelSet()));
    }

    protected int getBlockLightLevel(WitherServant p_116443_, BlockPos p_116444_) {
        return 15;
    }

    public ResourceLocation getTextureLocation(WitherServant p_116437_) {
        int i = p_116437_.getInvulnerableTicks();
        return i > 0 && (i > 80 || i / 5 % 2 != 1) ? WITHER_INVULNERABLE_LOCATION : WITHER_LOCATION;
    }

    protected void scale(WitherServant p_116439_, PoseStack p_116440_, float p_116441_) {
        float f = 2.0f;
        int i = p_116439_.getInvulnerableTicks();
        if (i > 0) {
            f -= ((float)i - p_116441_) / 220.0f * 0.5f;
        }
        p_116440_.scale(f, f, f);
    }
}


