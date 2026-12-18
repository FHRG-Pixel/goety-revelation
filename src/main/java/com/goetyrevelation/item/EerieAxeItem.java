package com.goetyrevelation.item;

import com.Polarice3.Goety.common.items.ModItems;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.server.TreeKillerTask;
import com.goetyrevelation.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 怪异斧：带有些许不祥气息的斧头。
 * <p>
 * 原作材质为 Goety 的 {@code ModTiers.SPECIAL}（耐久 1280、挖掘速度 8、伤害加成 3、
 * 附魔能力 22、用诅咒金属锭修复），+5 伤害；命中反馈见
 * {@link com.goetyrevelation.event.WeaponEvents}（原作没有凋零效果）。
 * 手持时斧刃飘落灰烬，挥砍时留下灰烬与灵魂残影。
 * <p>
 * 另有三项相互独立、均来自原作 {@code EerieAxeItem} 的行为：
 * 主手 +3 方块交互距离（物品属性）、潜行砍原木触发连锁伐木
 * （{@link TreeKillerTask}）、非斧可采方块额外自伤 1 点耐久，
 * 以及手持时吸附 10 格内经验球。
 */
public class EerieAxeItem extends AxeItem {

    /** 对应原作 {@code ModTiers.SPECIAL}。 */
    private static final Tier SPECIAL = new Tier() {
        @Override
        public int getUses() {
            return 1280;
        }

        @Override
        public float getSpeed() {
            return 8.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 3.0F;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 22;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ModItems.CURSED_METAL_INGOT.get());
        }
    };

    public EerieAxeItem() {
        super(SPECIAL, new Item.Properties()
                .rarity(Rarity.UNCOMMON)
                .attributes(DiggerItem.createAttributes(SPECIAL, 5.0F, -3.0F)
                        .withModifierAdded(Attributes.BLOCK_INTERACTION_RANGE,
                                new AttributeModifier(
                                        ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "eerie_axe_reach"),
                                        3.0D, AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND)));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!isSelected || !(level instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        // 原作：手持（选中）且未潜行时，吸附玩家周围 10 格内的经验球
        if (living instanceof Player player && !player.isShiftKeyDown()) {
            for (ExperienceOrb orb : serverLevel.getEntitiesOfClass(
                    ExperienceOrb.class, player.getBoundingBox().inflate(10.0D))) {
                orb.playerTouch(player);
            }
        }
        Vec3 tip = living.getEyePosition()
                .add(living.getLookAngle().scale(0.7D))
                .add(0.0D, -0.35D, 0.0D);
        if (living.swinging) {
            if (living.tickCount % 8 == 0) {
                serverLevel.playSound(null, living.blockPosition(),
                        ModSounds.EERIE_AXE_SWING.get(), SoundSource.PLAYERS, 0.55F, 0.8F);
            }
            if (living.tickCount % 2 == 0) {
                serverLevel.sendParticles(ParticleTypes.ASH,
                        tip.x, tip.y, tip.z, 2, 0.1D, 0.1D, 0.1D, 0.01D);
            }
            if (living.tickCount % 4 == 0) {
                serverLevel.sendParticles(ParticleTypes.SOUL,
                        tip.x, tip.y, tip.z, 1, 0.08D, 0.08D, 0.08D, 0.005D);
            }
            return;
        }
        if (living.tickCount % 10 == 0) {
            serverLevel.sendParticles(ParticleTypes.ASH,
                    tip.x, tip.y, tip.z, 1, 0.06D, 0.1D, 0.06D, 0.005D);
        }
    }

    /**
     * 原作 {@code EerieAxeItem#mine}：
     * <ul>
     *   <li>潜行砍原木时启动连锁伐木任务（起始原木交给 {@link TreeKillerTask}）；</li>
     *   <li>破坏非斧可采且硬度不为 0 的方块时额外消耗 1 点耐久；</li>
     *   <li>保留原版工具每破坏一格扣 1 点耐久的行为（调用 {@code super.mineBlock}）。</li>
     * </ul>
     */
    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        // 1.21.1 的普通工具耐久扣减在 Item#mineBlock 默认实现里（按 Tool.damagePerBlock），
        // 覆盖时必须调 super，否则手动挖方块不会掉耐久。
        boolean result = super.mineBlock(stack, level, state, pos, entity);
        if (!level.isClientSide && entity instanceof Player player) {
            if (state.is(BlockTags.LOGS) && player.isShiftKeyDown() && player instanceof ServerPlayer serverPlayer) {
                TreeKillerTask.start(serverPlayer, pos);
            }
            if (!state.is(BlockTags.MINEABLE_WITH_AXE) && state.getDestroySpeed(level, pos) != 0.0F) {
                stack.hurtAndBreak(1, entity, EquipmentSlot.MAINHAND);
            }
        }
        return result;
    }
}
