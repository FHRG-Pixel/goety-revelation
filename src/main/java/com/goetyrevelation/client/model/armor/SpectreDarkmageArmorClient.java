package com.goetyrevelation.client.model.armor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * 幽魂暗法师护甲的客户端扩展。
 * <p>
 * 对应原作 {@code SpectreDarkmageArmor$1}：只有 {@code HEAD} 槽返回自定义帽子模型
 * （{@link SpectreDarkmageHatModel}），其它槽返回传入的 {@code original} 交还原版分层贴图。
 */
public final class SpectreDarkmageArmorClient implements IClientItemExtensions {

    public static final SpectreDarkmageArmorClient INSTANCE = new SpectreDarkmageArmorClient();

    private SpectreDarkmageHatModel model;

    private SpectreDarkmageArmorClient() {
    }

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot,
                                                  HumanoidModel<?> original) {
        // 非 HEAD 槽必须返回传入的 original：NeoForge 的 getGenericArmorModel 会把返回值
        // 直接交给 ClientHooks.copyModelProperties，返回 null 会在 copyPropertiesTo 里 NPE。
        if (slot != EquipmentSlot.HEAD) {
            return original;
        }
        if (this.model == null) {
            ModelPart baked = Minecraft.getInstance().getEntityModels()
                    .bakeLayer(SpectreDarkmageHatModel.LAYER);
            if (baked == null) {
                return original;
            }
            this.model = new SpectreDarkmageHatModel(baked);
        }
        this.model.prepare(entity, original);
        return this.model;
    }

    /** 资源重载后重新烘焙，避免持有旧的 ModelPart。 */
    public void clearModel() {
        this.model = null;
    }
}
