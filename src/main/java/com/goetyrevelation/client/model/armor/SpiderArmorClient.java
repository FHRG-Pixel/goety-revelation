package com.goetyrevelation.client.model.armor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * 蜘蛛 / 蜘蛛暗法师护甲的客户端扩展。
 * <p>
 * 对应原作 {@code SpiderArmor#initializeClient} 与 {@code SpiderDarkmageArmor#initializeClient}：
 * 首次渲染时烘焙自定义 128×128 模型，之后每帧按槽位同步姿势与部件可见性。
 */
public final class SpiderArmorClient implements IClientItemExtensions {

    public static final SpiderArmorClient SPIDER = new SpiderArmorClient(false);
    public static final SpiderArmorClient DARKMAGE = new SpiderArmorClient(true);

    private final boolean darkmageModel;
    private SpiderArmorModel model;

    private SpiderArmorClient(boolean darkmageModel) {
        this.darkmageModel = darkmageModel;
    }

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot,
                                                  HumanoidModel<?> original) {
        if (this.model == null) {
            var entityModels = Minecraft.getInstance().getEntityModels();
            this.model = this.darkmageModel
                    ? new SpiderDarkmageArmorModel(
                            entityModels.bakeLayer(SpiderDarkmageArmorModel.LAYER))
                    : new SpiderArmorModel(entityModels.bakeLayer(SpiderArmorModel.LAYER));
        }
        this.model.prepare(original, slot);
        return this.model;
    }

    @Override
    public void setupModelAnimations(LivingEntity entity, ItemStack stack, EquipmentSlot slot, Model model,
                                     float limbSwing, float limbSwingAmount, float partialTick,
                                     float ageInTicks, float netHeadYaw, float headPitch) {
        if (model instanceof SpiderDarkmageArmorModel darkmage) {
            darkmage.animateFangs(entity, limbSwingAmount);
        }
    }

    /** 资源重载后重新烘焙，避免持有旧的 ModelPart。 */
    public void clearModel() {
        this.model = null;
    }
}
