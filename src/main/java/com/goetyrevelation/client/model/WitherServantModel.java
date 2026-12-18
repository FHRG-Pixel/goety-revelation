/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.HierarchicalModel
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.model.geom.PartPose
 *  net.minecraft.client.model.geom.builders.CubeDeformation
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 *  net.minecraft.client.model.geom.builders.LayerDefinition
 *  net.minecraft.client.model.geom.builders.MeshDefinition
 *  net.minecraft.client.model.geom.builders.PartDefinition
 *  net.minecraft.util.Mth
 */
package com.goetyrevelation.client.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import com.goetyrevelation.entity.WitherServant;

public class WitherServantModel<T extends WitherServant>
extends HierarchicalModel<T> {
    private final ModelPart root;
    private final ModelPart centerHead;
    private final ModelPart rightHead;
    private final ModelPart leftHead;
    private final ModelPart ribcage;
    private final ModelPart tail;

    public WitherServantModel(ModelPart p_171070_) {
        this.root = p_171070_;
        this.ribcage = p_171070_.getChild("ribcage");
        this.tail = p_171070_.getChild("tail");
        this.centerHead = p_171070_.getChild("center_head");
        this.rightHead = p_171070_.getChild("right_head");
        this.leftHead = p_171070_.getChild("left_head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("shoulders", CubeListBuilder.create().texOffs(0, 16).addBox(-10.0f, 3.9f, -0.5f, 20.0f, 3.0f, 3.0f, CubeDeformation.NONE), PartPose.ZERO);
        float f = 0.20420352f;
        partdefinition.addOrReplaceChild("ribcage", CubeListBuilder.create().texOffs(0, 22).addBox(0.0f, 0.0f, 0.0f, 3.0f, 10.0f, 3.0f, CubeDeformation.NONE).texOffs(24, 22).addBox(-4.0f, 1.5f, 0.5f, 11.0f, 2.0f, 2.0f, CubeDeformation.NONE).texOffs(24, 22).addBox(-4.0f, 4.0f, 0.5f, 11.0f, 2.0f, 2.0f, CubeDeformation.NONE).texOffs(24, 22).addBox(-4.0f, 6.5f, 0.5f, 11.0f, 2.0f, 2.0f, CubeDeformation.NONE), PartPose.offsetAndRotation((float)-2.0f, (float)6.9f, (float)-0.5f, (float)0.20420352f, (float)0.0f, (float)0.0f));
        partdefinition.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(12, 22).addBox(0.0f, 0.0f, 0.0f, 3.0f, 6.0f, 3.0f, CubeDeformation.NONE), PartPose.offsetAndRotation((float)-2.0f, (float)(6.9f + Mth.cos((float)0.20420352f) * 10.0f), (float)(-0.5f + Mth.sin((float)0.20420352f) * 10.0f), (float)0.83252203f, (float)0.0f, (float)0.0f));
        partdefinition.addOrReplaceChild("center_head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, -4.0f, 8.0f, 8.0f, 8.0f, CubeDeformation.NONE), PartPose.ZERO);
        CubeListBuilder cubelistbuilder = CubeListBuilder.create().texOffs(32, 0).addBox(-4.0f, -4.0f, -4.0f, 6.0f, 6.0f, 6.0f, CubeDeformation.NONE);
        partdefinition.addOrReplaceChild("right_head", cubelistbuilder, PartPose.offset((float)-8.0f, (float)4.0f, (float)0.0f));
        partdefinition.addOrReplaceChild("left_head", cubelistbuilder, PartPose.offset((float)10.0f, (float)4.0f, (float)0.0f));
        return LayerDefinition.create((MeshDefinition)meshdefinition, (int)64, (int)64);
    }

    public ModelPart root() {
        return this.root;
    }

    public void setupAnim(T p_104100_, float p_104101_, float p_104102_, float p_104103_, float p_104104_, float p_104105_) {
        float f = Mth.cos((float)(p_104103_ * 0.1f));
        this.ribcage.xRot = (0.065f + 0.05f * f) * (float)Math.PI;
        this.tail.setPos(-2.0f, 6.9f + Mth.cos((float)this.ribcage.xRot) * 10.0f, -0.5f + Mth.sin((float)this.ribcage.xRot) * 10.0f);
        this.tail.xRot = (0.265f + 0.1f * f) * (float)Math.PI;
        this.centerHead.yRot = p_104104_ * ((float)Math.PI / 180);
        this.centerHead.xRot = p_104105_ * ((float)Math.PI / 180);
    }

    public void prepareMobModel(T p_104095_, float p_104096_, float p_104097_, float p_104098_) {
        WitherServantModel.setupHeadRotation(p_104095_, this.rightHead, 0);
        WitherServantModel.setupHeadRotation(p_104095_, this.leftHead, 1);
    }

    private static <T extends WitherServant> void setupHeadRotation(T p_171072_, ModelPart p_171073_, int p_171074_) {
        p_171073_.yRot = (p_171072_.getHeadYRot(p_171074_) - p_171072_.yBodyRot) * ((float)Math.PI / 180);
        p_171073_.xRot = p_171072_.getHeadXRot(p_171074_) * ((float)Math.PI / 180);
    }
}


