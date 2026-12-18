package com.goetyrevelation.event;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.LichdomHelper;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.RevelationLegacyItems;
import com.goetyrevelation.config.ApollyonConfig;
import com.goetyrevelation.data.DefeatApollyonState;
import com.goetyrevelation.death.DeathPerformance;
import com.goetyrevelation.entity.FakeItemEntity;
import com.goetyrevelation.item.CuriosStorageCrystalItem;
import com.goetyrevelation.util.ATAHelper;
import com.goetyrevelation.util.ApollyonAbilityHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 阿波利昂与光环饰品的服务端逻辑（原作 LivingDeathListener / LivingEntityHurtEvent / LivingTickEvent）。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class ApollyonEvents {

    private static final String STATE_NAME = "killed_apollyon_in_nether";

    private ApollyonEvents() {
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        // 其它复活/免死监听器已取消死亡时，不得再发放结局奖励。
        if (event.isCanceled()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Apostle apostle) || !(entity.level() instanceof ServerLevel level)) {
            return;
        }
        ApollyonAbilityHelper helper = (ApollyonAbilityHelper) apostle;
        if (!helper.allTitlesApostle_1_20_1$isApollyon() || !apostle.isInNether()) {
            return;
        }
        // 结局演出只在最终死亡时掉落；演出期间 die() 已被拦截，这里再做一次防御性校验。
        if (!DeathPerformance.isFinalKill(apostle)) {
            return;
        }
        level.addFreshEntity(new ItemEntity(level, apostle.getX(), apostle.getY(), apostle.getZ(),
                new ItemStack(RevelationLegacyItems.DOOM_MEDAL.get())));
        DefeatApollyonState state = doomState(level);
        if (!state.isDropped()) {
            state.setDropped(true);
            state.setDirty();
            level.addFreshEntity(new ItemEntity(level, apostle.getX(), apostle.getY(), apostle.getZ(),
                    new ItemStack(RevelationLegacyItems.REVELATION.get())));
        }
    }

    /** 死亡结界：禁疗期间（原作 {@code banHealingTime}）取消一切治疗。 */
    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        if (event.getEntity().getPersistentData().getInt(DeathPerformance.NBT_BAN_HEALING) > 0) {
            event.setAmount(0.0F);
            event.setCanceled(true);
        }
    }

    /** 死亡结界：递减禁疗计时。 */
    @SubscribeEvent
    public static void onLivingTickBanHealing(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity) || entity.level().isClientSide) {
            return;
        }
        var data = entity.getPersistentData();
        int time = data.getInt(DeathPerformance.NBT_BAN_HEALING);
        if (time <= 0) {
            return;
        }
        if (time == 1) {
            data.remove(DeathPerformance.NBT_BAN_HEALING);
        } else {
            data.putInt(DeathPerformance.NBT_BAN_HEALING, time - 1);
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();

        if (entity instanceof Player player) {
            if (ATAHelper.hasBrokenHalo(player) && !event.getSource().is(DamageTypes.GENERIC_KILL)) {
                event.setAmount(event.getAmount() * (player.level().dimension() == Level.NETHER ? 0.7F : 0.85F));
            }
            if (ATAHelper.hasHalo(player) && !event.getSource().is(DamageTypes.GENERIC_KILL)) {
                // 官方资料：主世界 25% 减伤（×0.75），下界 50% 减伤（×0.5）
                event.setAmount(event.getAmount() * (player.level().dimension() == Level.NETHER ? 0.5F : 0.75F));
                DamageSource source = event.getSource();
                if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypes.IN_WALL)
                        || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypes.CRAMMING)
                        || source.is(DamageTypeTags.IS_DROWNING)) {
                    event.setAmount(0.0F);
                }
                // 玩家限伤：单次不超过 20 点
                event.setAmount(Math.min(event.getAmount(), 20.0F));
            }
        }

        if (ATAHelper.hasHalo(entity) && event.getSource().is(DamageTypeTags.IS_EXPLOSION)) {
            event.setAmount(0.0F);
        }

        if (entity instanceof Apostle apostle) {
            ApollyonAbilityHelper helper = (ApollyonAbilityHelper) apostle;
            if (!helper.allTitlesApostle_1_20_1$isApollyon()) {
                return;
            }
            // 创造模式的“强制击杀”使用 generic_kill，直接放行
            if (event.getSource().is(DamageTypes.GENERIC_KILL)) {
                return;
            }
            helper.setApollyonTime(30);
            if (apostle.isInNether() && helper.allTitlesApostle_1_20_1$getHitCooldown() > 0) {
                event.setCanceled(true);
            }
        }
    }

    /**
     * 亚波伦限伤：改在 {@link LivingDamageEvent.Pre} 应用，此时护甲/抗性已结算，
     * 并且只在伤害真正生效前才写入受击冷却，避免被取消的命中白白消耗冷却。
     */
    @SubscribeEvent
    public static void onApollyonDamageLimit(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof Apostle apostle)) {
            return;
        }
        if (event.getSource().is(DamageTypes.GENERIC_KILL)) {
            return;
        }
        ApollyonAbilityHelper helper = (ApollyonAbilityHelper) apostle;
        if (!helper.allTitlesApostle_1_20_1$isApollyon()) {
            return;
        }
        float damage = Math.min(event.getNewDamage(),
                ApollyonConfig.APOLLYON_HURT_LIMIT.get().floatValue());
        if (apostle.isInNether() && damage > 0.0F) {
            helper.allTitlesApostle_1_20_1$setHitCooldown(30);
        }
        event.setNewDamage(damage);
    }

    /**
     * 创造模式左键亚波伦：普通左键扣一半当前生命，潜行左键强制击杀（官方资料中的调试能力）。
     */
    @SubscribeEvent
    public static void onCreativeAttackApollyon(
            net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
        Player player = event.getEntity();
        if (!player.isCreative() || player.level().isClientSide()) {
            return;
        }
        if (!(event.getTarget() instanceof Apostle apostle)) {
            return;
        }
        ApollyonAbilityHelper helper = (ApollyonAbilityHelper) apostle;
        if (!helper.allTitlesApostle_1_20_1$isApollyon()) {
            return;
        }
        event.setCanceled(true);
        if (player.isShiftKeyDown()) {
            apostle.hurt(player.damageSources().genericKill(), Float.MAX_VALUE);
        } else {
            apostle.setHealth(Math.max(1.0F, apostle.getHealth() * 0.5F));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) {
            return;
        }
        tickDoom(player);
        if (ATAHelper.hasHalo(player)) {
            player.clearFire();
        }
        if (LichdomHelper.isInLichMode(player)) {
            ItemStack halo = CuriosFinder.findCurio(player, RevelationLegacyItems.ASCENSION_HALO.get());
            if (!halo.isEmpty()) {
                halo.shrink(1);
            }
        }
    }

    // ---------------------------------------------------------------- 亚波伦夺取饰品链

    /** 各玩家当前 tick 的 doom 态（原作 {@code revelationfix$baseAttributeMode} 的缓存部分）。 */
    private static final Map<UUID, Boolean> DOOM_MODE = new HashMap<>();

    public static DefeatApollyonState doomState(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<DefeatApollyonState>(DefeatApollyonState::new,
                        DefeatApollyonState::create),
                STATE_NAME);
    }

    /** 玩家登出后清理 doom 缓存，避免 UUID 在后续登录时误用旧状态。 */
    @SubscribeEvent
    public static void onPlayerLoggedOut(
            net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        DOOM_MODE.remove(event.getEntity().getUUID());
    }

    /** 服务器停止时清空全局缓存。 */
    @SubscribeEvent
    public static void onServerStopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        DOOM_MODE.clear();
    }

    /**
     * 原作 {@code PlayerTickrateExecutor#playerTick}：计算玩家 doom 态，并在 doom 期间每 5 tick 剥夺一次装备。
     */
    private static void tickDoom(Player player) {
        boolean lastMode = DOOM_MODE.getOrDefault(player.getUUID(), false);
        boolean mode = lastMode;
        boolean immune = ATAHelper.hasOdamane(player);
        boolean exempt = player.isCreative() || player.isSpectator();
        if (immune || exempt || !player.isAlive() || player.level().dimension() != Level.NETHER) {
            mode = false;
        } else if (player.tickCount % 20 == 0 || player.tickCount <= 1) {
            mode = !player.level().getEntitiesOfClass(Apostle.class,
                    player.getBoundingBox().inflate(128.0D), ApollyonEvents::isDoomApollyon).isEmpty();
        }
        if (mode && player.isUsingItem()) {
            player.stopUsingItem();
        }
        if (mode && player instanceof ServerPlayer serverPlayer
                && (player.tickCount % 5 == 0 || !lastMode)) {
            processDoomInventory(serverPlayer);
        }
        DOOM_MODE.put(player.getUUID(), mode);
    }

    private static boolean isDoomApollyon(Apostle apostle) {
        ApollyonAbilityHelper helper = (ApollyonAbilityHelper) apostle;
        return helper.allTitlesApostle_1_20_1$isApollyon()
                && apostle.isInNether()
                && !apostle.isRemoved()
                && (apostle.isAlive() || apostle.deathTime < 200)
                && helper.getDoom();
    }

    /**
     * 原作 {@code PlayerTickrateExecutor#processInventory}：剥夺盔甲槽与全部 curio 槽，
     * 写入按玩家名索引的饰品水晶并落盘，随后上 70t 冷却并生成最多 5 个假掉落。
     */
    private static void processDoomInventory(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        DefeatApollyonState state = doomState(player.serverLevel());
        List<ItemStack> crystals = state.getBannedCurios();
        String owner = player.getGameProfile().getName();
        ItemStack crystal = findStorageCrystal(crystals, owner);
        boolean newCrystal = crystal.isEmpty();
        if (newCrystal) {
            crystal = new ItemStack(RevelationLegacyItems.CURIOS_STORAGE_CRYSTAL.get());
        }

        List<ItemStack> stolen = new ArrayList<>();
        boolean[] armorStolen = {false};
        for (int slot = 0; slot < inventory.armor.size(); slot++) {
            ItemStack stack = inventory.armor.get(slot);
            if (stack.isEmpty() || inWhitelist(stack.getItem())) {
                continue;
            }
            CuriosStorageCrystalItem.store(crystal, stack.copy(), player.registryAccess(), owner);
            inventory.armor.set(slot, ItemStack.EMPTY);
            stolen.add(stack);
            armorStolen[0] = true;
        }

        ItemStack crystalRef = crystal;
        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
            for (ICurioStacksHandler slots : handler.getCurios().values()) {
                IDynamicStackHandler stacks = slots.getStacks();
                for (int slot = stacks.getSlots() - 1; slot >= 0; slot--) {
                    ItemStack stack = stacks.getStackInSlot(slot);
                    if (stack.isEmpty() || inWhitelist(stack.getItem())) {
                        continue;
                    }
                    CuriosStorageCrystalItem.store(crystalRef, stack.copy(), player.registryAccess(), owner);
                    stacks.setStackInSlot(slot, ItemStack.EMPTY);
                    stolen.add(stack);
                }
            }
        });

        if (!stolen.isEmpty()) {
            if (newCrystal) {
                crystals.add(crystal);
            }
            state.setDirty();
            if (armorStolen[0]) {
                inventory.setChanged();
            }
            player.inventoryMenu.broadcastChanges();
            player.containerMenu.broadcastChanges();
        }

        Set<Item> cooled = new HashSet<>();
        for (ItemStack stack : stolen) {
            coolDown(player, stack, cooled);
        }
        for (ItemStack stack : inventory.items) {
            coolDown(player, stack, cooled);
        }
        for (ItemStack stack : inventory.offhand) {
            coolDown(player, stack, cooled);
        }

        int fakeCount = Math.min(5, stolen.size());
        for (int i = 0; i < fakeCount; i++) {
            FakeItemEntity itemEntity = new FakeItemEntity(player.level(),
                    player.getX(), player.getY() + 0.5D, player.getZ(), stolen.get(i).copy(),
                    0.0D, 0.0D, 0.0D);
            itemEntity.setGlowingTag(true);
            player.level().addFreshEntity(itemEntity);
            itemEntity.setDeltaMovement(
                    Mth.nextDouble(player.getRandom(), 0.0D, 0.6D),
                    0.0D,
                    Mth.nextDouble(player.getRandom(), 0.0D, 0.6D));
        }
        if (!stolen.isEmpty()) {
            player.playNotifySound(SoundEvents.ARMOR_EQUIP_GENERIC.value(),
                    SoundSource.PLAYERS, 10.0F, 1.0F);
        }
    }

    private static void coolDown(Player player, ItemStack stack, Set<Item> cooled) {
        if (stack.isEmpty()) {
            return;
        }
        Item item = stack.getItem();
        if (!cooled.add(item) || inWhitelist(item)) {
            return;
        }
        player.getCooldowns().addCooldown(item, 70);
    }

    private static ItemStack findStorageCrystal(List<ItemStack> crystals, String owner) {
        for (ItemStack crystal : crystals) {
            if (!crystal.is(RevelationLegacyItems.CURIOS_STORAGE_CRYSTAL.get())) {
                continue;
            }
            var data = crystal.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
            if (data != null && data.copyTag().getString(CuriosStorageCrystalItem.OWNER_KEY).equals(owner)) {
                return crystal;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean inWhitelist(Item item) {
        return item == RevelationLegacyItems.HALO_OF_THE_END.get()
                || item == RevelationLegacyItems.ATONEMENT_VOUCHER.get();
    }

    /**
     * 原作 {@code ApollyonMixin#remove}：下界亚波伦被 KILLED 移除时，原地生成箱子倒出被夺饰品，
     * 装不下的散落在地，没有物品时不生成箱子。
     */
    public static void dropBannedCuriosOnDeath(Apostle apostle) {
        if (!(apostle.level() instanceof ServerLevel level) || level.isClientSide
                || !apostle.isInNether()
                || !((ApollyonAbilityHelper) apostle).allTitlesApostle_1_20_1$isApollyon()) {
            return;
        }
        BlockPos pos = apostle.blockPosition();
        DefeatApollyonState state = doomState(level);
        List<ItemStack> stacks = state.getBannedCurios();
        // 没有物品就不放箱子，避免无条件改写世界。
        if (stacks.isEmpty()) {
            return;
        }

        boolean canPlace = level.getBlockState(pos).isAir();
        List<ItemStack> remaining = new ArrayList<>(stacks);
        List<ItemStack> placed = new ArrayList<>();
        if (canPlace) {
            ChestBlock chest = (ChestBlock) Blocks.CHEST;
            BlockState blockState = chest.defaultBlockState();
            level.setBlock(pos, blockState, 3);
            Container container = ChestBlock.getContainer(chest, blockState, level, pos, true);
            if (container != null) {
                for (int i = 0; i < container.getContainerSize() && i < remaining.size(); i++) {
                    ItemStack stack = remaining.get(i);
                    container.setItem(i, stack);
                    placed.add(stack);
                }
            }
        }
        remaining.removeAll(placed);
        for (ItemStack stack : remaining) {
            level.addFreshEntity(new ItemEntity(level,
                    apostle.getX() + apostle.getRandom().nextDouble() * 2.0D - 1.0D,
                    apostle.getY() + 2.0D,
                    apostle.getZ() + apostle.getRandom().nextDouble() * 2.0D - 1.0D, stack));
        }
        stacks.clear();
        state.setDirty();
    }
}
