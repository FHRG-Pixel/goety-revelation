package com.goetyrevelation.item;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.items.ISoulRepair;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.particle.ModParticleTypes;
import com.goetyrevelation.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * 断曜流光（Valettein）：神灵金级长剑。
 * <p>
 * 下界合金之上的神灵金材质（耐久 6666、攻击 +15、攻速 -2.6）。
 * 手持时不再受到坠落伤害，并周期性地治疗周围的仆从；挥砍时向前突进。
 * 命中时有三种「断曜」效果：额外魔法伤害、削减目标生命上限、施加诅咒。
 */
public class ValetteinItem extends SwordItem implements ISoulRepair {

    /** 削减生命上限的修饰符 ID，也用于 WeaponEvents 中的叠加上限（最多 -10%）。 */
    public static final ResourceLocation HEALTH_SHRED_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "valettein_health_shred");

    /** 神灵金工具材质：介于下界合金与神级之间的原作数值。 */
    private static final Tier APOCALYPTIUM_TIER = new Tier() {
        @Override
        public int getUses() {
            return 6666;
        }

        @Override
        public float getSpeed() {
            return 12.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 12.0F;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return BlockTags.NEEDS_DIAMOND_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 30;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(RevelationLegacyItems.APOCALYPTIUM_INGOT.get());
        }
    };

    public ValetteinItem() {
        super(APOCALYPTIUM_TIER, new Item.Properties()
                .rarity(Rarity.UNCOMMON)
                .fireResistant()
                .attributes(SwordItem.createAttributes(APOCALYPTIUM_TIER, 3.0F, -2.6F)));
    }

    /** 原作 {@code getSweepHitBox}：横扫判定箱水平方向额外扩大 0.3 格。 */
    @Override
    public net.minecraft.world.phys.AABB getSweepHitBox(ItemStack stack, Player player, Entity target) {
        return super.getSweepHitBox(stack, player, target).inflate(0.3D, 0.0D, 0.3D);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.goety_revelation.valettein.desc1")
                .withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable("item.goety_revelation.valettein.desc2")
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }

    /** 手持时消除坠落伤害，并每 20 tick 治疗 7 格内属于玩家的仆从。 */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!isSelected || !(level instanceof ServerLevel serverLevel) || !(entity instanceof Player player)) {
            return;
        }
        player.fallDistance = 0.0F;
        if (player.swinging) {
            if (player.tickCount % 8 == 0) {
                serverLevel.playSound(null, player.blockPosition(),
                        ModSounds.VALETTEIN_SWING.get(), SoundSource.PLAYERS, 0.7F, 1.15F);
            }
            if (player.tickCount % 2 == 0) {
                Vec3 look = player.getLookAngle();
                Vec3 side = new Vec3(-look.z, 0.0D, look.x)
                        .scale(Math.sin(player.tickCount * 0.5D) * 0.45D);
                Vec3 pos = player.getEyePosition()
                        .add(look.scale(0.85D))
                        .add(side)
                        .add(0.0D, -0.3D, 0.0D);
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                        pos.x, pos.y, pos.z, 2, 0.06D, 0.06D, 0.06D, 0.01D);
                serverLevel.sendParticles(ParticleTypes.END_ROD,
                        pos.x, pos.y, pos.z, 1, 0.04D, 0.04D, 0.04D, 0.005D);
                serverLevel.sendParticles(ModParticleTypes.VALETTEIN_GLOW.get(),
                        pos.x, pos.y, pos.z, 2, 0.08D, 0.08D, 0.08D, 0.015D);
            }
        } else if (player.tickCount % 10 == 0) {
            Vec3 tip = player.getEyePosition()
                    .add(player.getLookAngle().scale(0.9D))
                    .add(0.0D, -0.2D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    tip.x, tip.y, tip.z, 1, 0.05D, 0.05D, 0.05D, 0.01D);
            serverLevel.sendParticles(ModParticleTypes.VALETTEIN_GLOW.get(),
                    tip.x, tip.y, tip.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
        }
        if (player.tickCount % 20 != 0) {
            return;
        }
        for (LivingEntity ally : serverLevel.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(7.0D), candidate -> candidate != player && isOwnedBy(candidate, player))) {
            ally.addEffect(new MobEffectInstance(MobEffects.HEAL, 60, 1), player);
            serverLevel.sendParticles(ParticleTypes.HEART,
                    ally.getX(), ally.getY() + 1.0D, ally.getZ(),
                    2, 0.2D, 0.2D, 0.2D, 0.02D);
        }
    }

    /** 判断生物是否属于该玩家（Goety 仆从或原版驯服生物）。 */
    private static boolean isOwnedBy(LivingEntity entity, Player player) {
        if (entity instanceof IOwned owned) {
            return owned.getTrueOwner() == player;
        }
        return entity instanceof OwnableEntity ownable && ownable.getOwner() == player;
    }
}
