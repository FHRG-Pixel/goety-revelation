package com.goetyrevelation.client.compat.epicfight;

import com.goetyrevelation.client.model.armor.ApocalyptiumArmorGeometry;
import com.goetyrevelation.client.model.armor.ApocalyptiumArmorModel;
import com.goetyrevelation.client.model.armor.ArmorMesh;
import net.minecraft.client.model.HumanoidModel;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.HumanoidModelTransformer;

/**
 * 让 EpicFight 认识天启护甲的自定义几何。
 * <p>
 * 原作的 1.20.1 实现分两条路：简单网格交给 {@code HumanoidModelBaker.VANILLA_TRANSFORMER}，
 * 复杂网格交给 {@link ApocalyptiumArmorMeshBaker}。1.21.1 的 {@code ModelPart.Cube#polygons}
 * 变为私有、{@code Polygon} 变为包私有，构造“伪造 Cube”的路径无法再用；
 * 而 {@link ApocalyptiumArmorMeshBaker} 本身已覆盖全部骨骼的关节权重，因此这里统一走自定义烘焙。
 */
public final class ApocalyptiumArmorTransformer extends HumanoidModelTransformer {

    @Override
    public SkinnedMesh transformArmorModel(HumanoidModel<?> humanoidModel) {
        if (!(humanoidModel instanceof ApocalyptiumArmorModel armorModel)) {
            return null;
        }
        ArmorMesh[] meshes = switch (armorModel.armorSlot()) {
            case HEAD -> ApocalyptiumArmorGeometry.HEAD;
            case CHEST -> ApocalyptiumArmorGeometry.CHEST;
            case LEGS -> ApocalyptiumArmorGeometry.LEGS;
            case FEET -> ApocalyptiumArmorGeometry.FEET;
            default -> null;
        };
        return meshes == null ? null : ApocalyptiumArmorMeshBaker.bake(meshes);
    }
}
