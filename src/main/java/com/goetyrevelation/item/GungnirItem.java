package com.goetyrevelation.item;

import com.Polarice3.Goety.api.items.ISoulRepair;
import com.goetyrevelation.entity.GungnirSpearEntity;
import com.goetyrevelation.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 冈格尼尔：永恒之枪。
 * <p>
 * 原作近战面板为 +21 伤害 / -2.9 攻速（总值 22 / 1.1），耐久 6666，附魔能力 30。
 * 落雷只来自投掷枪的引雷附魔，近战命中不触发落雷。
 * 手持时枪尖逸散电火花，挥砍时拖出电光与末影轨迹。
 * 电火花只在挥砍时生成，待机时不再产生粒子，避免枪尖前方出现白色残留。
 */
public class GungnirItem extends SwordItem implements ISoulRepair {

    public GungnirItem() {
        super(Tiers.NETHERITE, new Item.Properties()
                .rarity(Rarity.UNCOMMON)
                .fireResistant()
                // 原作耐久 6666；同时保证右键蓄力判定与耐久消耗能正常工作
                .durability(6666)
                // 下界合金自带 +4，因此这里传 17 才能得到原作的 +21（总值 22）
                .attributes(SwordItem.createAttributes(Tiers.NETHERITE, 17.0F, -2.9F)));
    }

    @Override
    public int getEnchantmentValue() {
        // 原作 getEnchantmentValue 为 30
        return 30;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!isSelected || !(level instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        // 只有挥砍时才在枪尖撒电火花；待机时不再生成，避免粒子停在枪尖前方形成白色残留
        if (!living.swinging) {
            return;
        }
        Vec3 tip = living.getEyePosition()
                .add(living.getLookAngle().scale(1.0D))
                .add(0.0D, -0.2D, 0.0D);
        if (living.tickCount % 8 == 0) {
            serverLevel.playSound(null, living.blockPosition(),
                    ModSounds.GUNGNIR_SWING.get(), SoundSource.PLAYERS, 0.6F, 1.1F);
        }
        if (living.tickCount % 3 == 0) {
            // 带一点向外速度，让火花迅速散开而不是悬停在枪尖
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    tip.x, tip.y, tip.z, 1, 0.1D, 0.1D, 0.1D, 0.15D);
        }
    }

    /** 右键蓄力，松开后投掷长枪（潜行为真实投掷，非潜行为虚影枪）。 */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage() - 1) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player) || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int draw = this.getUseDuration(stack, player) - timeLeft;
        if (draw < 7) {
            return;
        }
        boolean real = player.isShiftKeyDown();
        GungnirSpearEntity spear = new GungnirSpearEntity(serverLevel, player, stack, !real);
        spear.setBaseDamage(real ? 5.0D : 0.0D);
        spear.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.5F, 1.0F);
        serverLevel.addFreshEntity(spear);
        stack.hurtAndBreak(real ? 6 : 1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
        // 投掷物保存的是投掷前的副本；结算耐久后同步一次，否则返回的枪会恢复满耐久。
        if (!stack.isEmpty()) {
            spear.setPickupStack(stack.copy());
        }
        if (real && !player.hasInfiniteMaterials()) {
            stack.shrink(1);
        }
        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
        // 投掷瞬间的电火花朝枪尖前方飞散，不再堆在玩家身上
        Vec3 tip = player.getEyePosition()
                .add(player.getLookAngle().scale(1.0D))
                .add(0.0D, -0.2D, 0.0D);
        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                tip.x, tip.y, tip.z, 6, 0.12D, 0.12D, 0.12D, 0.2D);
        player.awardStat(Stats.ITEM_USED.get(this));
    }
}
