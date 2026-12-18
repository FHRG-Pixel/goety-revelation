package com.goetyrevelation.client.layer;

import com.goetyrevelation.util.PlayerAbilityHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * 升天光环触发「无敌」时，在玩家身上叠加一层能量漩涡护甲（原作 {@code PlayerInvulLayer}）。
 * <p>
 * 贴图直接复用 Goety 的使徒灵光 {@code goety:textures/entity/cultist/apostle_aura.png}。
 */
@OnlyIn(Dist.CLIENT)
public class PlayerInvulLayer<T extends AbstractClientPlayer, M extends PlayerModel<T>>
        extends RenderLayer<T, M> {

    private static final ResourceLocation ARMOR = ResourceLocation.fromNamespaceAndPath(
            "goety", "textures/entity/cultist/apostle_aura.png");
    /** 与原作 0.5/0.5/0.5/1.0 的顶点色等价。 */
    private static final int AURA_COLOR = 0xFF808080;

    private final PlayerModel<T> model;

    public PlayerInvulLayer(RenderLayerParent<T, M> parent, EntityModelSet modelSet, boolean slim) {
        super(parent);
        this.model = new PlayerModel<>(
                modelSet.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int packedLight, T player,
                       float limbSwing, float limbSwingAmount, float partialTick,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        if (((PlayerAbilityHelper) player).getInvulTick() <= 0 || player.isDeadOrDying()) {
            return;
        }
        float time = (float) player.tickCount + partialTick;
        this.model.prepareMobModel(player, limbSwing, limbSwingAmount, partialTick);
        this.getParentModel().copyPropertiesTo(this.model);
        VertexConsumer consumer = buffers.getBuffer(RenderType.energySwirl(
                ARMOR, this.xOffset(time) % 1.0F, time * 0.01F % 1.0F));
        this.model.setupAnim(player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.model.renderToBuffer(pose, consumer, packedLight, OverlayTexture.NO_OVERLAY, AURA_COLOR);
    }

    private float xOffset(float time) {
        return Mth.cos(time * 0.02F) * 3.0F;
    }
}
