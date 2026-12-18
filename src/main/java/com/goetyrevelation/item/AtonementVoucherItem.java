package com.goetyrevelation.item;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * 赎罪券：右键使用，清除周围 72 格内的亚波伦使徒（原作 AtonementVoucher）。
 */
public class AtonementVoucherItem extends Item {

    public AtonementVoucherItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            player.getItemInHand(hand).shrink(1);
            for (Apostle apostle : level.getEntitiesOfClass(Apostle.class,
                    new AABB(player.blockPosition()).inflate(72.0),
                    entity -> ((ApollyonAbilityHelper) entity).allTitlesApostle_1_20_1$isApollyon())) {
                apostle.hurt(apostle.damageSources().generic(), 1.0F);
                apostle.discard();
            }
        }
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.goety_revelation.atonement_voucher.desc"));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
