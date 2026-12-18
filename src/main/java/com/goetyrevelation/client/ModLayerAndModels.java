/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Sets
 *  net.minecraft.client.model.geom.ModelLayerLocation
 *  net.minecraft.resources.ResourceLocation
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.api.distmarker.OnlyIn
 */
package com.goetyrevelation.client;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(value=Dist.CLIENT)
public class ModLayerAndModels {
    private static final Set<ModelLayerLocation> ALL_MODELS = Sets.newHashSet();
    public static final ModelLayerLocation PHANTOM_SERVANT_MODEL = ModLayerAndModels.register("phantom_servant");
    public static final ModelLayerLocation WITHER_SERVANT_MODEL = ModLayerAndModels.register("wither_servant");
    public static final ModelLayerLocation PLAYER_HEAD_MODEL = ModLayerAndModels.register("player", "headlayer");

    public static void ModModelLayer() {
    }

    private static ModelLayerLocation register(String p_171294_) {
        return ModLayerAndModels.register(p_171294_, "main");
    }

    private static ModelLayerLocation register(String p_171296_, String p_171297_) {
        ModelLayerLocation modellayerlocation = ModLayerAndModels.createLocation(p_171296_, p_171297_);
        if (!ALL_MODELS.add(modellayerlocation)) {
            throw new IllegalStateException("Duplicate registration for " + modellayerlocation);
        }
        return modellayerlocation;
    }

    private static ModelLayerLocation createLocation(String p_171301_, String p_171302_) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("goety_revelation", p_171301_), p_171302_);
    }
}


