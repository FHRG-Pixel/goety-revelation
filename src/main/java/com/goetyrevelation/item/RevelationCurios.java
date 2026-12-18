package com.goetyrevelation.item;

import com.Polarice3.Goety.init.ModSounds;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.attribute.ModAttributes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;
import java.util.Locale;

/**
 * 可装备的 charm 槽位饰品。
 * <p>
 * 具体效果由 {@link com.goetyrevelation.event.CurioEvents} 统一驱动。
 */
public final class RevelationCurios {

    public static final int AMULET_COOLDOWN_TICKS = 60 * 20;
    public static final String AMULET_COOLDOWN_KEY = "goetyrevelation_amulet_cooldown";
    /** 恶蝗蛰针：标记该物品为「真品」，只有真品才能被使用。 */
    public static final String NEEDLE_REAL_KEY = "isRealNeedle";
    /** 恶蝗蛰针：单件物品已使用次数。 */
    public static final String NEEDLE_USED_COUNT_KEY = "usedCount";
    /** 恶蝗蛰针：玩家账号层面的累计使用次数，防止反复刷取永久成长。 */
    public static final String NEEDLE_TOTAL_KEY = "goetyrevelation_needle_total";
    /** 原作：每件蛰针最多成长 14 次。 */
    public static final int NEEDLE_MAX_USES = 14;
    /** 原作：每次使用后 20 tick 冷却。 */
    public static final int NEEDLE_COOLDOWN_TICKS = 20;
    /** 原作：护甲穿透 0.7 / 附魔穿透 0.5。 */
    public static final double NEEDLE_ARMOR_PENETRATION = 0.7D;
    public static final double NEEDLE_ENCHANTMENT_PIERCING = 0.5D;
    /** 原作：每次永久成长的倍率区间。 */
    public static final double NEEDLE_INCREASE_MIN = 0.0666D;
    public static final double NEEDLE_INCREASE_MAX = 0.176D;
    /** 原作：生命、攻击伤害、攻击速度、伤害抗性的稀有度权重。 */
    private static final double[] NEEDLE_WEIGHTS = {0.12D, 0.12D, 0.4D, 3.5D};
    private static final ResourceLocation GOLD_FEATHER_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "gold_feather_use_speed");
    private static final ResourceLocation NEEDLE_DAMAGE_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "needle_attack_damage");
    private static final ResourceLocation NEEDLE_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "needle_attack_speed");
    private static final ResourceLocation NEEDLE_HEALTH_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "needle_max_health");
    private static final ResourceLocation NEEDLE_RESISTANCE_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "needle_resistance");
    private static final ResourceLocation NEEDLE_ARMOR_PENETRATION_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "needle_armor_penetration");
    private static final ResourceLocation NEEDLE_ENCHANTMENT_PIERCING_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "needle_enchantment_piercing");
    /**
     * 黑曜石之魂：原作 {@code SoulOfObsidianItem} 把两个配置写反了 ——
     * {@code SOUL_DECREASE_EFFICIENCY} 拿到 {@code soulOfObsidianSoulStealing}=10，
     * {@code SOUL_STEALING} 拿到 {@code soulOfObsidianSoulDecreaseEfficiency}=5。
     * 此处按原作实际生效值实现：减耗 +10%、夺魂 +5%。
     */
    private static final double SOUL_OF_OBSIDIAN_SOUL_DECREASE = 0.10D;
    private static final double SOUL_OF_OBSIDIAN_SOUL_STEALING = 0.05D;
    private static final ResourceLocation SOUL_OF_OBSIDIAN_SOUL_DECREASE_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "soul_of_obsidian_soul_decrease");
    private static final ResourceLocation SOUL_OF_OBSIDIAN_SOUL_STEALING_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "soul_of_obsidian_soul_stealing");

    /** 判断实体是否装备了指定饰品。 */
    public static boolean isEquipped(LivingEntity entity, Item item) {
        return CuriosApi.getCuriosInventory(entity).map(handler -> handler.isEquipped(item)).orElse(false);
    }

    /** 凝胶护符：免疫一次致死摔落伤害并召唤史莱姆。 */
    public static class AmuletOfSlimeItem extends Item implements ICurioItem {
        public AmuletOfSlimeItem() {
            super(new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
        }

        @Override
        public boolean canEquip(SlotContext slotContext, ItemStack stack) {
            return true;
        }
    }

    /** 黄金魔翎：使用物品期间提升移动速度。 */
    public static class GoldFeatherItem extends Item implements ICurioItem {
        public GoldFeatherItem() {
            super(new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
        }
    }

    /** 黑曜石之魂：击杀生物时额外获得灵魂。 */
    public static class SoulOfObsidianItem extends Item implements ICurioItem {
        public SoulOfObsidianItem() {
            super(new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
        }
    }

    /**
     * 冰符咒：装备时持续清除冻结状态。
     * <p>
     * 原作通过 {@code FrostProvenance} 让持有者免疫自身冰霜法术的反噬；
     * 本移植版没有该冷量机制，因此落地为等价的冻结免疫：
     * 每 tick 清除原版冻结值与 Goety 的冰霜效果。
     */
    public static class IceCharmItem extends Item implements ICurioItem {
        public IceCharmItem() {
            super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
        }

        @Override
        public boolean canEquip(SlotContext slotContext, ItemStack stack) {
            return true;
        }

        @Override
        public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                    @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
            tooltip.add(Component.translatable("item.goety_revelation.ice_charm.desc")
                    .withStyle(ChatFormatting.GRAY));
            super.appendHoverText(stack, context, tooltip, flag);
        }
    }

    public static void applyGoldFeatherSpeed(Player player, boolean active) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        if (active) {
            // 原作 goldFeatherSpeedMultiplier = 3.0（移动速度 ×3），折算为 ADD_MULTIPLIED_TOTAL 的 +2.0。
            speed.addOrUpdateTransientModifier(
                    new AttributeModifier(GOLD_FEATHER_SPEED_ID, 2.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else if (speed.hasModifier(GOLD_FEATHER_SPEED_ID)) {
            speed.removeModifier(GOLD_FEATHER_SPEED_ID);
        }
    }

    /** 次元意志：15% 概率从致死伤害中留下 1 点生命，冷却 2 分钟。 */
    public static class DimensionalWillItem extends Item implements ICurioItem {
        public DimensionalWillItem() {
            super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
        }

        @Override
        public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                    @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
            tooltip.add(Component.translatable("item.goety_revelation.dimensional_will.desc")
                    .withStyle(ChatFormatting.GRAY));
            super.appendHoverText(stack, context, tooltip, flag);
        }
    }

    /** 永恒怀表：装备时免疫缓慢与挖掘疲劳。 */
    public static class EternalWatchItem extends Item implements ICurioItem {
        public EternalWatchItem() {
            super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
        }

        @Override
        public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                    @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
            tooltip.add(Component.translatable("item.goety_revelation.eternal_watch.desc")
                    .withStyle(ChatFormatting.GRAY));
            super.appendHoverText(stack, context, tooltip, flag);
        }
    }

    /**
     * 恶蝗蛰针（原作 {@code TheNeedleItem}）：
     * <ul>
     *   <li>佩戴时提供 0.7 护甲穿透与 0.5 附魔穿透；</li>
     *   <li>手持长按右键蓄力 1 秒后松开，刺伤自身（最大生命的一半）；</li>
     *   <li>随机永久提升生命 / 攻击伤害 / 攻击速度 / 伤害抗性之一，幅度 6.66%~17.60%，抗性为三分之一；</li>
     *   <li>每件最多 14 次，用尽后失去能力；玩家累计 14 次后不再获得成长。</li>
     * </ul>
     */
    public static class TheNeedleItem extends Item implements ICurioItem {
        public TheNeedleItem() {
            super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
        }

        /** 真假判定：只有带 {@code isRealNeedle} 标记的蛰针才能使用。 */
        public static boolean isFake(ItemStack stack) {
            CustomData data = stack.get(DataComponents.CUSTOM_DATA);
            return data == null || !data.copyTag().getBoolean(NEEDLE_REAL_KEY);
        }

        public static int getUsedCount(ItemStack stack) {
            CustomData data = stack.get(DataComponents.CUSTOM_DATA);
            return data == null ? 0 : data.copyTag().getInt(NEEDLE_USED_COUNT_KEY);
        }

        /** 标记为真品（原作由下界阿波利昂掉落 / 创造模式物品栏提供）。 */
        public static void markReal(ItemStack stack) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack,
                    tag -> tag.putBoolean(NEEDLE_REAL_KEY, true));
        }

        @Override
        public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
            return UseAnim.SPEAR;
        }

        @Override
        public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
            return 72000;
        }

        @Override
        public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player,
                                                               @NotNull InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (isFake(stack)) {
                return InteractionResultHolder.pass(stack);
            }
            player.startUsingItem(hand);
            player.playSound(ModSounds.ALTAR_START.get(), 1.0F,
                    1.0F + player.getRandom().nextFloat() * 0.1F);
            return InteractionResultHolder.consume(stack);
        }

        @Override
        public void releaseUsing(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity,
                                 int timeLeft) {
            if (!(entity instanceof ServerPlayer player) || level.isClientSide()) {
                return;
            }
            if (isFake(stack)) {
                return;
            }
            int used = getUsedCount(stack);
            int total = player.getPersistentData().getInt(NEEDLE_TOTAL_KEY);
            if (used >= NEEDLE_MAX_USES || total >= NEEDLE_MAX_USES) {
                return;
            }
            if (getUseDuration(stack, entity) - timeLeft < 20) {
                return;
            }
            CustomData.update(DataComponents.CUSTOM_DATA, stack,
                    tag -> tag.putInt(NEEDLE_USED_COUNT_KEY, used + 1));

            double increase = NEEDLE_INCREASE_MIN
                    + (NEEDLE_INCREASE_MAX - NEEDLE_INCREASE_MIN) * player.getRandom().nextDouble();
            switch (rollNeedleAttribute(player)) {
                case 0 -> growAttribute(player, Attributes.MAX_HEALTH, NEEDLE_HEALTH_ID, increase);
                case 1 -> growAttribute(player, Attributes.ATTACK_DAMAGE, NEEDLE_DAMAGE_ID, increase);
                case 2 -> growAttribute(player, Attributes.ATTACK_SPEED, NEEDLE_SPEED_ID, increase);
                default -> growAttribute(player, ModAttributes.DAMAGE_RESISTANCE,
                        NEEDLE_RESISTANCE_ID, increase / 3.0D);
            }
            player.getPersistentData().putInt(NEEDLE_TOTAL_KEY, total + 1);

            level.playSound(null, player.blockPosition(), ModSounds.ABYSS_PREPARE_SPELL.get(),
                    SoundSource.PLAYERS, 1.0F, 1.0F + player.getRandom().nextFloat() * 0.15F);
            level.playSound(null, player.blockPosition(), ModSounds.BIOMINE_SPAWN.get(),
                    SoundSource.PLAYERS, 1.0F, 1.0F + player.getRandom().nextFloat() * 0.15F);
            // 原作：以当前生命的一半自伤（不是最大生命）。
            player.hurt(player.damageSources().playerAttack(player), player.getHealth() / 2.0F);
            player.getCooldowns().addCooldown(this, NEEDLE_COOLDOWN_TICKS);

            if (used + 1 >= NEEDLE_MAX_USES) {
                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                    tag.putBoolean(NEEDLE_REAL_KEY, false);
                    tag.remove(NEEDLE_USED_COUNT_KEY);
                });
            }
        }

        @Override
        public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                    @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
            if (isFake(stack)) {
                tooltip.add(Component.translatable("item.goety_revelation.the_needle.desc0")
                        .withStyle(ChatFormatting.GRAY));
            } else {
                tooltip.add(Component.translatable("item.goety_revelation.the_needle.real_desc0")
                        .withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("item.goety_revelation.the_needle.real_desc1",
                        Component.translatable("attribute.name.generic.max_health"),
                        Component.translatable("attribute.name.generic.attack_damage"),
                        Component.translatable("attribute.name.generic.attack_speed"),
                        Component.translatable("attribute.name.goety_revelation.resistance"))
                        .withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("item.goety_revelation.the_needle.real_desc2",
                        formatPercent(NEEDLE_INCREASE_MIN), formatPercent(NEEDLE_INCREASE_MAX))
                        .withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("item.goety_revelation.the_needle.real_desc3",
                        Component.translatable("attribute.name.goety_revelation.resistance"),
                        formatPercent(NEEDLE_INCREASE_MIN / 3.0D),
                        formatPercent(NEEDLE_INCREASE_MAX / 3.0D)).withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("item.goety_revelation.the_needle.real_desc4",
                        NEEDLE_MAX_USES).withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("item.goety_revelation.the_needle.real_desc5",
                        NEEDLE_MAX_USES - getUsedCount(stack)).withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("item.goety_revelation.the_needle.desc0")
                        .withStyle(ChatFormatting.GRAY));
            }
            super.appendHoverText(stack, context, tooltip, flag);
        }

        /** 原作权重：基础 25% 均分，再按幸运值加权，归一化后取累计区间。 */
        private static int rollNeedleAttribute(Player player) {
            float luck = Mth.clamp(player.getLuck(), 0.0F, 20.0F) / 20.0F;
            float[] adjusted = new float[4];
            float total = 0.0F;
            for (int i = 0; i < 4; i++) {
                adjusted[i] = Math.max(0.0F, 0.25F + luck * (float) NEEDLE_WEIGHTS[i]);
                total += adjusted[i];
            }
            if (total <= 0.0F) {
                return 2;
            }
            float random = player.getRandom().nextFloat();
            float cumulative = 0.0F;
            for (int i = 0; i < 4; i++) {
                cumulative += adjusted[i] / total;
                if (random < cumulative) {
                    return i;
                }
            }
            return 3;
        }

        /** 以持久化修饰符累加永久成长（原作 MULTIPLY_BASE）。 */
        private static void growAttribute(Player player, Holder<Attribute> attribute, ResourceLocation id,
                                          double amount) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null) {
                return;
            }
            AttributeModifier old = instance.getModifier(id);
            double base = old == null ? 0.0D : old.amount();
            instance.removeModifier(id);
            instance.addPermanentModifier(new AttributeModifier(id, base + amount,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }

        private static String formatPercent(double value) {
            return String.format(Locale.ROOT, "%.2f%%", value * 100.0D);
        }
    }

    /**
     * 恶蝗蛰针的穿透加成（原作 0.7 护甲穿透 / 0.5 附魔穿透）。
     * <p>
     * 穿透的实际结算在 {@code CurioEvents.onLivingDamagePrePenetration} 中完成。
     */
    public static void applyNeedleModifiers(Player player, boolean active) {
        applyPercentModifier(player, ModAttributes.ARMOR_PENETRATION,
                NEEDLE_ARMOR_PENETRATION_ID, NEEDLE_ARMOR_PENETRATION, active);
        applyPercentModifier(player, ModAttributes.ENCHANTMENT_PIERCING,
                NEEDLE_ENCHANTMENT_PIERCING_ID, NEEDLE_ENCHANTMENT_PIERCING, active);
    }

    /** 黑曜石之魂：原作通过属性修饰符实现夺魂/减耗，此处同样处理（生效逻辑见 SEHelperMixin）。 */
    public static void applySoulOfObsidianModifiers(Player player, boolean active) {
        applyPercentModifier(player, ModAttributes.SOUL_DECREASE_REDUCTION,
                SOUL_OF_OBSIDIAN_SOUL_DECREASE_ID, SOUL_OF_OBSIDIAN_SOUL_DECREASE, active);
        applyPercentModifier(player, ModAttributes.SOUL_STEALING,
                SOUL_OF_OBSIDIAN_SOUL_STEALING_ID, SOUL_OF_OBSIDIAN_SOUL_STEALING, active);
    }

    private static void applyPercentModifier(Player player, Holder<Attribute> attribute, ResourceLocation id,
                                             double amount, boolean active) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        if (active) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(
                    id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        } else if (instance.hasModifier(id)) {
            instance.removeModifier(id);
        }
    }

    public static void summonSlime(ServerLevel level, Player player) {
        Slime slime = EntityType.SLIME.create(level);
        if (slime == null) {
            return;
        }
        slime.setSize(1 + level.random.nextInt(3), true);
        slime.moveTo(player.getX(), player.getY() + 1.0D, player.getZ(),
                level.random.nextFloat() * 360.0F, 0.0F);
        slime.setPersistenceRequired();
        level.addFreshEntity(slime);
    }

    /**
     * 阿波利昂服饰的装备反馈：灵魂逸散音效 + 一圈紫色传送门粒子。
     * 帽子与长袍共用，只在服务端广播一次。
     */
    public static void playApollyonEquipEffect(Player player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        player.level().playSound(null, player.blockPosition(),
                SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 0.6F, 0.8F);
        serverLevel.sendParticles(ParticleTypes.PORTAL,
                player.getX(), player.getY() + 1.1D, player.getZ(),
                16, 0.55D, 0.8D, 0.55D, 0.03D);
    }

    public static boolean isAmuletReady(Player player) {
        return player.getPersistentData().getLong(AMULET_COOLDOWN_KEY) <= player.level().getGameTime();
    }

    public static void setAmuletCooldown(Player player) {
        player.getPersistentData().putLong(AMULET_COOLDOWN_KEY,
                player.level().getGameTime() + AMULET_COOLDOWN_TICKS);
    }

    private RevelationCurios() {
    }
}
