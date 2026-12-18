package com.goetyrevelation.item;

import com.goetyrevelation.client.ClientPuzzleHelper;
import com.goetyrevelation.puzzle.PuzzleContext;
import com.goetyrevelation.puzzle.TheEndPuzzleItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * 终末启示之语（原作 {@code PuzzleItem}）。
 * <p>
 * 右键拉弓 72000 tick，拉弓过程中客户端会显示对应封印的谜面。
 * 带有 {@code isTERitualPuzzleN} 标记的物品在 tooltip 中显示谜面；
 * 未佩戴终末之环时谜面以混淆样式显示。
 */
public class PuzzleItem extends Item {

    public PuzzleItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        int seal = PuzzleContext.tagIndex(stack);
        if (seal >= 0) {
            appendPuzzleHint(tooltip, PuzzleContext.get(seal));
        }
    }

    private static void appendPuzzleHint(List<Component> tooltip, Item target) {
        int index = TheEndPuzzleItems.indexOf(target);
        if (index < 0) {
            return;
        }
        Component hint = Component.translatable("item.goety_revelation.puzzle." + index);
        boolean revealed = FMLEnvironment.dist.isClient() && ClientPuzzleHelper.hasOdamane();
        Component styled = hint.copy().withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY);
        if (revealed) {
            tooltip.add(styled);
        } else {
            tooltip.add(styled.copy().withStyle(ChatFormatting.OBFUSCATED));
        }
    }
}
