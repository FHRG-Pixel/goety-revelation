package com.goetyrevelation.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/**
 * 饰品储存水晶。
 * <p>
 * 内部以 {@code BannedCurios} 记录存入的饰品，右键地面可逐件取出，Shift+右键一次性取出全部；
 * 取空后水晶消失（创造模式除外）。数据键名沿用原作，便于与旧存档兼容。
 */
public class CuriosStorageCrystalItem extends Item {

    public static final String ITEMS_KEY = "BannedCurios";
    public static final String OWNER_KEY = "OwnerName";

    public CuriosStorageCrystalItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    private static CompoundTag dataOf(ItemStack crystal) {
        return crystal.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static ListTag storedList(CompoundTag data) {
        return data.getList(ITEMS_KEY, Tag.TAG_COMPOUND);
    }

    /** 供死亡/其他逻辑调用：把一件饰品写入水晶。 */
    public static void store(@NotNull ItemStack crystal, @NotNull ItemStack toStore,
                             @NotNull HolderLookup.Provider registries, @NotNull String owner) {
        if (toStore.isEmpty()) {
            return;
        }
        CompoundTag data = dataOf(crystal);
        ListTag list = storedList(data);
        Tag saved = toStore.save(registries);
        if (saved instanceof CompoundTag compound) {
            list.add(compound);
        }
        data.putString(OWNER_KEY, owner);
        data.put(ITEMS_KEY, list);
        crystal.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack crystal = context.getItemInHand();
        if (player == null) {
            return InteractionResult.PASS;
        }
        CompoundTag data = dataOf(crystal);
        ListTag list = storedList(data);
        if (list.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            boolean dropAll = player.isShiftKeyDown();
            int drops = dropAll ? list.size() : 1;
            int dropped = 0;
            for (int i = 0; i < drops && !list.isEmpty(); i++) {
                CompoundTag saved = list.getCompound(list.size() - 1);
                list.remove(list.size() - 1);
                ItemStack stored = ItemStack.parseOptional(level.registryAccess(), saved);
                if (stored.isEmpty()) {
                    continue;
                }
                ItemEntity entity = new ItemEntity(level, player.getX(), player.getY() + 0.6D, player.getZ(), stored);
                entity.setPickUpDelay(10);
                entity.setDeltaMovement(
                        (player.getRandom().nextFloat() - 0.5F) * 0.2F,
                        0.15F,
                        (player.getRandom().nextFloat() - 0.5F) * 0.2F);
                level.addFreshEntity(entity);
                dropped++;
            }
            data.put(ITEMS_KEY, list);
            crystal.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
            if (list.isEmpty() && !player.getAbilities().instabuild) {
                crystal.shrink(1);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS,
                    1.0F, 1.0F + player.getRandom().nextFloat() * 0.2F);
            player.getCooldowns().addCooldown(this, 5);
            if (dropped > 0) {
                player.displayClientMessage(Component.translatable(
                        "message.goety_revelation.crystal_withdraw", dropped, list.size()), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.goety_revelation.curios_storage_crystal.desc"));
        CompoundTag data = dataOf(stack);
        if (data.contains(OWNER_KEY, Tag.TAG_STRING)) {
            tooltip.add(Component.translatable("tooltip.goety_revelation.owner",
                    Component.literal(data.getString(OWNER_KEY)).withStyle(ChatFormatting.GOLD)));
        }
        ListTag list = storedList(data);
        if (list.isEmpty()) {
            tooltip.add(Component.literal("None.").withStyle(ChatFormatting.GRAY));
            return;
        }
        int shown = Math.min(list.size(), 6);
        for (int i = 0; i < shown; i++) {
            CompoundTag saved = list.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(saved.getString("id"));
            Item item = id == null ? null : BuiltInRegistries.ITEM.get(id);
            Component name = item == null ? Component.literal("Unknown") : item.getDescription();
            tooltip.add(Component.literal("").append(name).append(" x" + saved.getInt("count"))
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
        if (list.size() > shown) {
            tooltip.add(Component.translatable("tooltip.goety_revelation.remaining", list.size() - shown)
                    .withStyle(ChatFormatting.GOLD));
        }
    }
}
