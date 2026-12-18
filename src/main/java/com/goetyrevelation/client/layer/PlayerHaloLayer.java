/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.model.PlayerModel
 *  net.minecraft.client.model.geom.EntityModelSet
 *  net.minecraft.client.player.AbstractClientPlayer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.api.distmarker.OnlyIn
 */
package com.goetyrevelation.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import com.goetyrevelation.client.ModLayerAndModels;
import com.goetyrevelation.client.model.PlayerHaloModel;
import com.goetyrevelation.util.ATAHelper;
import com.goetyrevelation.util.PlayerAbilityHelper;

@OnlyIn(value=Dist.CLIENT)
public class PlayerHaloLayer<T extends AbstractClientPlayer, M extends PlayerModel<T>>
extends RenderLayer<T, M> {
    private static final ResourceLocation BROKEN_HALO = ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/player/broken_halo.png");
    private static final ResourceLocation HALO = ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/player/halo.png");
    private static final ResourceLocation HALO_SECOND = ResourceLocation.fromNamespaceAndPath("goety_revelation", "textures/entity/player/halo_second.png");
    private final PlayerHaloModel<T> model;

    public PlayerHaloLayer(RenderLayerParent<T, M> p_117346_, EntityModelSet modelSet) {
        super(p_117346_);
        this.model = new PlayerHaloModel(modelSet.bakeLayer(ModLayerAndModels.PLAYER_HEAD_MODEL), false);
    }

    public void render(PoseStack p_116924_, MultiBufferSource p_116925_, int p_116926_, T p_116927_, float p_116928_, float p_116929_, float p_116930_, float p_116931_, float p_116932_, float p_116933_) {
        p_116924_.pushPose();
        if (ATAHelper.hasBrokenHalo(p_116927_)) {
            this.model.halo.translateAndRotate(p_116924_);
            this.model.halo1.render(p_116924_, p_116925_.getBuffer(RenderType.energySwirl((ResourceLocation)BROKEN_HALO, (float)1.0f, (float)1.0f)), p_116926_, OverlayTexture.NO_OVERLAY);
        } else if (ATAHelper.hasHalo(p_116927_)) {
            this.model.halo.translateAndRotate(p_116924_);
            p_116924_.mulPose(Axis.ZP.rotationDegrees(90.0f * ((PlayerAbilityHelper)p_116927_).getSpin()));
            this.model.halo1.render(p_116924_, p_116925_.getBuffer(RenderType.energySwirl((ResourceLocation)(((PlayerAbilityHelper)p_116927_).getMeteoring() > 0 ? HALO_SECOND : HALO), (float)1.0f, (float)1.0f)), p_116926_, OverlayTexture.NO_OVERLAY);
        }
        p_116924_.popPose();
    }
}


