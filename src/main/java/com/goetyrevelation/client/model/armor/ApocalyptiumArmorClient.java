package com.goetyrevelation.client.model.armor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * 天启护甲的四件共用同一个自定义模型实例。
 * <p>
 * 对应原作的 {@code ApocalyptiumArmorClient}：首次渲染时从实体模型集烘焙空骨部层，
 * 每次渲染前按当前实体/槽位准备模型；贴图仍由物品的 {@code getArmorTexture} 决定。
 */
public final class ApocalyptiumArmorClient implements IClientItemExtensions {

    public static final ApocalyptiumArmorClient INSTANCE = new ApocalyptiumArmorClient();

    private ApocalyptiumArmorModel model;

    private ApocalyptiumArmorClient() {
    }

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot,
                                                  HumanoidModel<?> original) {
        if (this.model == null) {
            this.model = new ApocalyptiumArmorModel(
                    Minecraft.getInstance().getEntityModels().bakeLayer(ApocalyptiumArmorModel.LAYER));
        }
        return this.model.prepare(entity, slot, original.body.xRot);
    }

    /** 资源重载后需要重新烘焙，避免持有旧的 ModelPart。 */
    public void clearModel() {
        this.model = null;
    }
}
