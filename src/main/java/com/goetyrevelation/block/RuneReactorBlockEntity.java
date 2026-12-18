package com.goetyrevelation.block;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.IBlockSpell;
import com.Polarice3.Goety.api.magic.IBreathingSpell;
import com.Polarice3.Goety.api.magic.IChargingSpell;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.common.blocks.entities.CursedCageBlockEntity;
import com.Polarice3.Goety.common.events.spell.GoetyEventFactory;
import com.Polarice3.Goety.common.items.SoulTransferItem;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.Polarice3.Goety.common.items.magic.TotemOfSouls;
import com.Polarice3.Goety.common.magic.SummonSpell;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.utils.WandUtil;
import com.goetyrevelation.config.RuneReactorConfig;
import com.goetyrevelation.entity.ReactorCaster;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 符文反应堆方块实体（原作 {@code RuneReactorBlockEntity} 的移植）。
 * <p>
 * 负责：读取周围雕刻台的核心组合、消耗被诅咒之笼中的灵魂、
 * 执行十种符文仪式，并在插入带聚晶的法杖时由 {@link ReactorCaster} 代理自动施法。
 * <p>
 * 自动施法行为对齐原作 {@code runAutoSpellingEvents}：
 * 方块法术每 10 tick 扫描仪式范围，非方块且非召唤法术按施法时长逐 tick 推进，
 * 召唤法术不自动施放；每次实际施法通过 {@code canCastTouch} 扣除
 * {@code wand.SoulUse + soulCost_as} 并给聚晶上冷却。
 */
public class RuneReactorBlockEntity extends BlockEntity {

    private static final int STRUCTURE_RANGE = 9;
    /** 方块法术的扫描间隔。 */
    private static final int BLOCK_SPELL_INTERVAL = 10;

    private ItemStack insertItem = ItemStack.EMPTY;
    private final BlockPos[] runestonePoses = {
            BlockPos.ZERO, BlockPos.ZERO, BlockPos.ZERO, BlockPos.ZERO
    };
    /** 核心数量，索引 1-4 对应生机 / 饥饿 / 秘法 / 风。 */
    private final int[] coreCounts = new int[5];
    private int tickCount;
    private boolean using;
    /** 当前法术剩余施法时长，-1 表示需要重新读取。 */
    public int spellUseTimeRemaining = -1;
    @Nullable
    private LivingEntity currentSpellTarget;
    /** 聚晶充能计数（原作用法杖 NBT "Cool"）。 */
    private int chargeCool;
    /** 可蓄力法术的灵魂消耗计数（原作用法杖 NBT "Seconds"）。 */
    private int soulChargeCounter;
    @Nullable
    private UUID ownerId;
    @Nullable
    private UUID casterId;

    public RuneReactorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.RUNE_REACTOR_ENTITY.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RuneReactorBlockEntity reactor) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        reactor.tickCount++;
        ItemStack insert = reactor.insertItem;
        if (insert.isEmpty()) {
            reactor.using = false;
            reactor.spellUseTimeRemaining = -1;
            reactor.currentSpellTarget = null;
            return;
        }
        if (reactor.tickCount % 20 == 0) {
            reactor.checkStructure(serverLevel);
        }
        if (!reactor.canUseStructure(serverLevel, state)) {
            reactor.using = false;
            reactor.spellUseTimeRemaining = -1;
            return;
        }
        if (RuneReactorBlock.isRitualStructureCore(insert)) {
            reactor.tickRitualCore(serverLevel);
        } else if (insert.getItem() instanceof IWand wandItem) {
            ISpell spell = wandItem.getSpell(insert);
            if (spell != null && reactor.structureCoreCount() >= 4) {
                reactor.runAutoSpellingEvents(spell, serverLevel, pos, state);
            } else {
                reactor.using = false;
                reactor.spellUseTimeRemaining = -1;
            }
        } else {
            reactor.using = false;
            reactor.spellUseTimeRemaining = -1;
        }
    }

    private void tickRitualCore(ServerLevel level) {
        if (this.tickCount % 20 == 0) {
            CursedCageBlockEntity cage = this.getSoulCage(level);
            if (cage != null && cage.getSouls() > 0) {
                cage.decreaseSouls(Math.min(cage.getSouls(), this.soulCost_ns()));
            }
        }
        if (this.tickCount % this.getRitualDelay() == 0) {
            int code = this.getSimpleCode();
            CursedCageBlockEntity cage = this.getSoulCage(level);
            if (code > 0 && cage != null && cage.getSouls() > 0) {
                ReactorRituals.run(code, level, this);
                this.using = true;
            }
        }
    }

    /**
     * 原作 {@code runAutoSpellingEvents}：用代理施法者执行自动施法。
     * <p>
     * 首次调用只创建代理并返回，之后按法术类型分流：
     * 方块法术每 10 tick 扫描一次仪式范围；非方块且非召唤法术逐 tick 推进施法时长；
     * 召唤法术被排除。
     */
    public void runAutoSpellingEvents(ISpell spell, Level level, BlockPos reactorPos, BlockState reactorState) {
        Player player = this.getOwner();
        ReactorCaster speller = this.getSpeller(level);
        ItemStack wand = this.insertItem;
        if (speller != null) {
            // 插入物可能已被替换；代理施法者的手持栈必须同步，否则会继续用旧法杖/聚晶施法。
            speller.setWand(wand);
        }
        if (speller == null) {
            speller = ReactorCaster.create(level, reactorPos, wand.copy(), player);
            level.addFreshEntity(speller);
            this.casterId = speller.getUUID();
            this.setChanged();
            return;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (player != null && player.isAlive() && wand.getItem() instanceof DarkWand wandItem) {
            wandItem.inventoryTick(wand, level, player, 0, true);
            if (spell instanceof IBlockSpell blockSpell) {
                if (this.tickCount % BLOCK_SPELL_INTERVAL == 0) {
                    AABB aabb = this.getRitualRange();
                    int casts = 0;
                    for (int x = (int) aabb.minX; x <= (int) aabb.maxX; x++) {
                        for (int z = (int) aabb.minZ; z <= (int) aabb.maxZ; z++) {
                            for (int y = (int) aabb.maxY - 6; y > (int) aabb.minY + 6; y--) {
                                BlockPos pos = new BlockPos(x, y, z);
                                if (!blockSpell.rightBlock(serverLevel, speller, pos, WandUtil.getStats(speller, blockSpell))
                                        || !this.canCastTouch(wandItem, spell, wand, level, speller, player)) {
                                    continue;
                                }
                                blockSpell.blockResult(serverLevel, speller, pos, WandUtil.getStats(speller, blockSpell));
                                casts++;
                            }
                        }
                    }
                    this.using = casts > 0;
                }
            } else if (!(spell instanceof SummonSpell)) {
                this.simulateOnUseTick(wandItem, spell, level, speller, wand);
            } else {
                this.using = false;
            }
        }
    }

    public int spellerSoulUse(DarkWand wand, LivingEntity speller, ItemStack stack) {
        return wand.SoulUse(speller, stack) + this.soulCost_as();
    }

    /**
     * 原作 {@code canCastTouch}：扣魂并给聚晶上冷却，创造模式只上冷却。
     */
    public boolean canCastTouch(DarkWand wand, ISpell spell, ItemStack stack, Level level, LivingEntity speller, Player player) {
        if (!level.isClientSide && spell != null && !this.cannotCast(wand, speller, stack)) {
            ItemStack focus = IWand.getFocus(stack);
            if (player.isCreative()) {
                SEHelper.addCooldown(player, focus.getItem(), spell.spellCooldown());
                return !focus.isEmpty();
            }
            if (this.getSoulsAmount(player, this.spellerSoulUse(wand, player, stack)) && !focus.isEmpty()) {
                int soulUse = this.spellerSoulUse(wand, player, stack);
                SEHelper.decreaseSouls(player, soulUse);
                SEHelper.addCooldown(player, focus.getItem(), spell.spellCooldown());
                SEHelper.sendSEUpdatePacket(player);
                return true;
            }
        }
        return false;
    }

    public int getSpellUseDuration(DarkWand wand, ItemStack stack) {
        return wand.CastDuration(stack);
    }

    public boolean cannotCast(DarkWand wand, LivingEntity caster, ItemStack stack) {
        boolean flag = false;
        if (caster.level() instanceof ServerLevel serverLevel) {
            ISpell spell = wand.getSpell(stack);
            if (spell != null && !spell.conditionsMet(serverLevel, caster)) {
                flag = true;
            }
        }
        return this.isOnCooldown(wand, caster, stack) || flag;
    }

    private boolean isOnCooldown(DarkWand wand, LivingEntity caster, ItemStack stack) {
        if (caster instanceof ReactorCaster speller && speller.getTrueOwner() instanceof Player player) {
            ItemStack focus = IWand.getFocus(stack);
            if (!focus.isEmpty()) {
                return SEHelper.getFocusCoolDown(player).isOnCooldown(focus.getItem());
            }
        }
        return wand.isOnCooldown(caster, stack);
    }

    public boolean getSoulsAmount(Player player, int souls) {
        return SEHelper.getSoulsAmount(player, souls);
    }

    /**
     * 原作 {@code simulateOnUseTick}：逐 tick 推进非方块、非召唤法术的施法。
     */
    public void simulateOnUseTick(DarkWand wand, ISpell spell, Level level, LivingEntity caster, ItemStack stack) {
        Player owner = this.getOwner();
        if (owner == null || !(level instanceof ServerLevel serverLevel)) {
            this.using = false;
            return;
        }
        if (this.currentSpellTarget == null || this.currentSpellTarget.isDeadOrDying()
                || !this.getRitualRange().contains(this.currentSpellTarget.position())
                || this.currentSpellTarget.isRemoved()) {
            LivingEntity nearest = this.findTarget(serverLevel, owner);
            if (nearest != this.currentSpellTarget) {
                this.currentSpellTarget = nearest;
            }
        } else if (!caster.hasLineOfSight(this.currentSpellTarget)) {
            this.currentSpellTarget = null;
        }
        if (this.currentSpellTarget != null && this.currentSpellTarget.isAlive()) {
            AABB targetBox = this.currentSpellTarget.getBoundingBox();
            Vec3 look = targetBox.getCenter().add(0.0D, targetBox.getYsize() / 2.1D, 0.0D);
            if (caster instanceof ReactorCaster speller) {
                speller.getLookControl().setLookAt(look.x, look.y, look.z, 30.0F, 30.0F);
                speller.setTarget(this.currentSpellTarget);
            }
        }
        if (this.cannotCast(wand, caster, stack)) {
            this.using = false;
        }
        if (wand.isNotInstant(spell)) {
            if (!this.isOnCooldown(wand, caster, stack)
                    && (this.getSoulsAmount(owner, this.spellerSoulUse(wand, owner, this.insertItem))
                    || owner.getAbilities().instabuild)) {
                this.using = true;
            }
        } else if (wand.notTouch(spell) && !this.isOnCooldown(wand, caster, stack)
                && this.currentSpellTarget != null && !this.currentSpellTarget.isRemoved()) {
            ISpell cast = GoetyEventFactory.onCastSpell(owner, spell);
            if (cast != null) {
                this.magicResults(wand, cast, stack, level, caster, owner);
            }
        }
        if (!this.using || this.spellUseTimeRemaining == -1) {
            this.spellUseTimeRemaining = this.getSpellUseDuration(wand, stack);
        } else if (this.currentSpellTarget != null && this.currentSpellTarget.isAlive()) {
            this.spellUseTimeRemaining--;
            if (this.currentSpellTarget != null && !this.currentSpellTarget.isRemoved()) {
                if (this.spellUseTimeRemaining == 0) {
                    if ((!(spell instanceof IChargingSpell) || wand.isNotInstant(spell) || wand.notTouch(spell))
                            && !this.cannotCast(wand, caster, stack)) {
                        ISpell cast = GoetyEventFactory.onCastSpell(owner, spell);
                        if (cast != null) {
                            this.magicResults(wand, cast, stack, level, caster, owner);
                        }
                    }
                    this.chargeCool = 0;
                    this.using = false;
                } else if (this.cannotCast(wand, caster, stack)) {
                    int castTime = this.getSpellUseDuration(wand, stack) - this.spellUseTimeRemaining;
                    ISpell stopped = GoetyEventFactory.onStopSpell(owner, stack, spell, castTime, this.spellUseTimeRemaining);
                    if (stopped != null) {
                        stopped.stopSpell(serverLevel, caster, stack, IWand.getFocus(stack), castTime,
                                WandUtil.getStats(caster, stopped));
                        ItemStack focus = IWand.getFocus(stack);
                        if (stopped instanceof IChargingSpell charging && charging.shotsNumber(owner, stack) > 0) {
                            if (wand.ShotsFired(stack) > 0) {
                                float percent = (float) wand.ShotsFired(stack) / (float) charging.shotsNumber(owner, stack);
                                wand.setShots(stack, 0);
                                SEHelper.addCooldown(owner, focus.getItem(), Mth.floor((float) charging.spellCooldown() * percent));
                            }
                        } else if (stopped instanceof IChargingSpell charging) {
                            SEHelper.addCooldown(owner, focus.getItem(), charging.spellCooldown());
                        }
                        this.using = false;
                    }
                } else if (wand.isNotInstant(spell)) {
                    int castTime = this.getSpellUseDuration(wand, stack) - this.spellUseTimeRemaining;
                    SoundEvent sound = wand.CastingSound(stack, caster);
                    if (castTime == 1 && sound != null) {
                        spell.startSpell(serverLevel, caster, stack, WandUtil.getStats(caster, spell));
                        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), sound, SoundSource.PLAYERS,
                                wand.castingVolume(stack), wand.castingPitch(stack));
                    }
                    ISpell casting = GoetyEventFactory.onCastingSpell(caster, stack, spell, castTime);
                    if (casting != null) {
                        casting.useSpell(serverLevel, caster, stack, castTime, WandUtil.getStats(caster, casting));
                    } else {
                        this.using = false;
                    }
                    if (casting instanceof IChargingSpell charging && charging.castUp(caster, stack) > 0) {
                        wand.useParticles(level, caster, stack, casting);
                    } else if (!(wand.getSpell(stack) instanceof IChargingSpell)) {
                        wand.useParticles(level, caster, stack, casting);
                    }
                    if (casting instanceof IChargingSpell charging) {
                        if (castTime >= charging.castUp(caster, stack) || charging.castUp(caster, stack) <= 0) {
                            this.chargeCool++;
                            if (this.chargeCool >= wand.Cooldown(stack)) {
                                this.chargeCool = 0;
                                if (charging.shotsNumber(caster, stack) > 0) {
                                    wand.increaseShots(stack);
                                }
                                this.magicResults(wand, casting, stack, level, caster, owner);
                            }
                        }
                        if (!this.getSoulsAmount(owner, charging.soulCost(owner, stack)) && !owner.getAbilities().instabuild) {
                            this.using = false;
                        }
                    }
                }
            }
        }
    }

    /**
     * 原作 {@code MagicResults}：扣魂、聚晶冷却与法术结果落地。
     */
    public void magicResults(DarkWand wand, ISpell spell, ItemStack stack, Level level, LivingEntity caster, Player owner) {
        if (spell == null || !(caster instanceof ReactorCaster)) {
            wand.failParticles(level, caster);
            level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.FIRE_EXTINGUISH,
                    SoundSource.NEUTRAL, 1.0F, 1.0F);
            return;
        }
        ItemStack focus = IWand.getFocus(stack);
        if (!level.isClientSide) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (owner.isCreative()) {
                spell.SpellResult(serverLevel, caster, stack, WandUtil.getStats(caster, spell));
                boolean spent = !(spell instanceof IChargingSpell charging)
                        || (charging.shotsNumber(owner, stack) > 0
                        && wand.ShotsFired(stack) >= charging.shotsNumber(owner, stack));
                if (spent) {
                    wand.setShots(stack, 0);
                    SEHelper.addCooldown(owner, focus.getItem(), spell.spellCooldown());
                }
            } else if (this.getSoulsAmount(owner, this.spellerSoulUse(wand, owner, stack))) {
                boolean spent = true;
                if (spell instanceof IChargingSpell charging && charging.everCharge()) {
                    this.soulChargeCounter++;
                    if (this.soulChargeCounter != 20) {
                        spent = false;
                    } else {
                        this.soulChargeCounter = 0;
                    }
                }
                if (spent) {
                    int soulUse = this.spellerSoulUse(wand, owner, stack);
                    SEHelper.decreaseSouls(owner, soulUse);
                    SEHelper.sendSEUpdatePacket(owner);
                }
                spell.SpellResult(serverLevel, caster, stack, WandUtil.getStats(caster, spell));
                boolean reset = !(spell instanceof IChargingSpell charging)
                        || (charging.shotsNumber(owner, stack) > 0
                        && wand.ShotsFired(stack) >= charging.shotsNumber(owner, stack));
                if (reset) {
                    wand.setShots(stack, 0);
                    SEHelper.addCooldown(owner, focus.getItem(), spell.spellCooldown());
                }
            } else {
                level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.FIRE_EXTINGUISH,
                        SoundSource.NEUTRAL, 1.0F, 1.0F);
            }
        } else if (owner.isCreative()) {
            if (spell instanceof IBreathingSpell breathing) {
                breathing.showWandBreath(caster);
            }
        } else if (this.getSoulsAmount(owner, this.spellerSoulUse(wand, owner, stack))) {
            if (spell instanceof IBreathingSpell breathing) {
                breathing.showWandBreath(caster);
            }
        } else {
            wand.failParticles(level, caster);
        }
    }

    @Nullable
    private ReactorCaster getSpeller(Level level) {
        if (this.casterId == null || !(level instanceof ServerLevel serverLevel)) {
            return null;
        }
        return serverLevel.getEntity(this.casterId) instanceof ReactorCaster caster && !caster.isRemoved() ? caster : null;
    }

    @Nullable
    private LivingEntity findTarget(ServerLevel level, Player owner) {
        AABB range = this.getRitualRange();
        return level.getEntitiesOfClass(LivingEntity.class, range,
                        entity -> entity.isAlive()
                                && entity != owner
                                && !(entity instanceof Player player && (player.isCreative() || player.isSpectator()))
                                && !MobUtil.areAllies(entity, owner))
                .stream()
                .min((a, b) -> Double.compare(a.distanceToSqr(this.worldPosition.getCenter()), b.distanceToSqr(this.worldPosition.getCenter())))
                .orElse(null);
    }

    private int structureCoreCount() {
        return this.coreCounts[1] + this.coreCounts[2] + this.coreCounts[3] + this.coreCounts[4];
    }

    public int getSimpleCode() {
        return this.coreCounts[1] * 1000 + this.coreCounts[2] * 100
                + this.coreCounts[3] * 10 + this.coreCounts[4];
    }

    /** 每秒消耗的灵魂（普通结构），数值读取 {@code BlockConfig} 对应配置。 */
    public int soulCost_ns() {
        return this.coreCounts[1] * RuneReactorConfig.ANIMATION_CORE_COST.get()
                + this.coreCounts[2] * RuneReactorConfig.HUNGER_CORE_COST.get()
                + this.coreCounts[3] * RuneReactorConfig.MYSTIC_CORE_COST.get()
                + this.coreCounts[4] * RuneReactorConfig.WIND_CORE_COST.get();
    }

    /** 自动施法结构的额外部件消耗，数值读取配置并乘以总倍率。 */
    public int soulCost_as() {
        int cost = this.coreCounts[1] * RuneReactorConfig.ANIMATION_CORE_COST_FOCUS.get()
                + this.coreCounts[2] * RuneReactorConfig.HUNGER_CORE_COST_FOCUS.get()
                + this.coreCounts[3] * RuneReactorConfig.MYSTIC_CORE_COST_FOCUS.get()
                + this.coreCounts[4] * RuneReactorConfig.WIND_CORE_COST_FOCUS.get();
        return (int) (cost * RuneReactorConfig.SPELLING_COST_MULTIPLIER.get());
    }

    public int getRitualDelay() {
        Item item = this.insertItem.getItem();
        if (item instanceof TotemOfSouls souls) {
            return souls.getMaxSouls() > 100
                    ? RuneReactorConfig.SOUL_TOTEM_DELAY.get()
                    : RuneReactorConfig.ROOT_TOTEM_DELAY.get();
        }
        if (item instanceof SoulTransferItem) {
            return RuneReactorConfig.TRANSFER_CORE_DELAY.get();
        }
        return 2;
    }

    public int getRitualTick() {
        return this.tickCount;
    }

    /**
     * 扫描周围 9 格内最多四张有核心的雕刻台，计算核心数量。
     */
    private void checkStructure(ServerLevel level) {
        this.coreCounts[1] = 0;
        this.coreCounts[2] = 0;
        this.coreCounts[3] = 0;
        this.coreCounts[4] = 0;
        int found = 0;
        BlockPos min = this.worldPosition.offset(-STRUCTURE_RANGE, -STRUCTURE_RANGE, -STRUCTURE_RANGE);
        BlockPos max = this.worldPosition.offset(STRUCTURE_RANGE, STRUCTURE_RANGE, STRUCTURE_RANGE);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (found >= 4) {
                break;
            }
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof RunestoneEngravedTableBlock table)) {
                continue;
            }
            int core = state.getValue(RunestoneEngravedTableBlock.CORE);
            if (core <= 0) {
                continue;
            }
            this.runestonePoses[found++] = pos.immutable();
            this.coreCounts[core]++;
        }
        if (found > 0) {
            this.setChanged();
        }
    }

    private boolean canUseStructure(ServerLevel level, BlockState state) {
        if (state.getValue(RuneReactorBlock.IS_STRUCTURE_PLACED)) {
            return true;
        }
        CursedCageBlockEntity cage = this.getSoulCage(level);
        return cage != null && cage.getSouls() > 0;
    }

    @Nullable
    private CursedCageBlockEntity getSoulCage(ServerLevel level) {
        BlockEntity below = level.getBlockEntity(this.worldPosition.below());
        if (below instanceof CursedCageBlockEntity cage && cage.getSouls() > 0) {
            return cage;
        }
        BlockEntity below2 = level.getBlockEntity(this.worldPosition.below(2));
        if (below2 instanceof CursedCageBlockEntity cage && cage.getSouls() > 0) {
            return cage;
        }
        return null;
    }

    public AABB getRitualRange() {
        return new AABB(this.worldPosition).inflate(STRUCTURE_RANGE);
    }

    public float getFacingYaw() {
        return this.getBlockState().getValue(RuneReactorBlock.FACING).toYRot();
    }

    public ItemStack getInsertItem() {
        return this.insertItem;
    }

    public void setInsertItem(ItemStack stack) {
        this.insertItem = stack;
        this.spellUseTimeRemaining = -1;
        this.currentSpellTarget = null;
        this.setChanged();
        // 客户端要靠方块实体数据包拿到插入物，否则 BER 永远读到空栈
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveCustomOnly(provider);
    }

    public boolean isUsing() {
        return this.using;
    }

    public void setOwner(Player player) {
        this.ownerId = player == null ? null : player.getUUID();
        this.setChanged();
    }

    @Nullable
    public Player getOwner(ServerLevel level) {
        return this.ownerId == null ? null : level.getServer().getPlayerList().getPlayer(this.ownerId);
    }

    @Nullable
    public UUID getOwnerId() {
        return this.ownerId;
    }

    /**
     * 结构完整度：周围 {@link #STRUCTURE_RANGE} 格内含核心的雕刻台数量（最多 4）。
     * <p>
     * 与原作 {@code RuneReactorBlock.structuralIntegrity} 语义一致，但直接扫描世界，
     * 不依赖缓存的核心计数，因此反应堆未插入物品时也能正确显示。
     */
    public int getStructureIntegrity() {
        Level level = this.level;
        if (level == null) {
            return this.structureCoreCount();
        }
        int integrity = 0;
        BlockPos min = this.worldPosition.offset(-STRUCTURE_RANGE, -STRUCTURE_RANGE, -STRUCTURE_RANGE);
        BlockPos max = this.worldPosition.offset(STRUCTURE_RANGE, STRUCTURE_RANGE, STRUCTURE_RANGE);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (integrity >= 4) {
                break;
            }
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof RunestoneEngravedTableBlock
                    && state.getValue(RunestoneEngravedTableBlock.CORE) > 0) {
                integrity++;
            }
        }
        return integrity;
    }

    @Nullable
    public Player getOwner() {
        if (this.ownerId == null) {
            return null;
        }
        if (this.level instanceof ServerLevel serverLevel) {
            return serverLevel.getServer().getPlayerList().getPlayer(this.ownerId);
        }
        return this.level == null ? null : this.level.getPlayerByUUID(this.ownerId);
    }

    public void dropCaster() {
        if (this.casterId != null && this.level instanceof ServerLevel serverLevel) {
            if (serverLevel.getEntity(this.casterId) instanceof ReactorCaster caster) {
                caster.discard();
            }
        }
        this.casterId = null;
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        if (!this.insertItem.isEmpty()) {
            tag.put("InsertItem", this.insertItem.save(provider));
        }
        tag.putInt("spellUseTimeRemaining", this.spellUseTimeRemaining);
        ListTag poses = new ListTag();
        for (BlockPos pos : this.runestonePoses) {
            CompoundTag entry = new CompoundTag();
            entry.putInt("X", pos.getX());
            entry.putInt("Y", pos.getY());
            entry.putInt("Z", pos.getZ());
            poses.add(entry);
        }
        tag.put("RunestonesPoses", poses);
        for (int i = 1; i <= 4; i++) {
            tag.putInt("StructureCode" + i, this.coreCounts[i]);
        }
        if (this.ownerId != null) {
            tag.putUUID("Owner", this.ownerId);
        }
        if (this.casterId != null) {
            tag.putUUID("Caster", this.casterId);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        this.insertItem = tag.contains("InsertItem")
                ? ItemStack.parseOptional(provider, tag.getCompound("InsertItem"))
                : ItemStack.EMPTY;
        this.spellUseTimeRemaining = tag.contains("spellUseTimeRemaining")
                ? tag.getInt("spellUseTimeRemaining")
                : -1;
        ListTag poses = tag.getList("RunestonesPoses", Tag.TAG_COMPOUND);
        for (int i = 0; i < poses.size() && i < this.runestonePoses.length; i++) {
            CompoundTag entry = poses.getCompound(i);
            this.runestonePoses[i] = new BlockPos(entry.getInt("X"), entry.getInt("Y"), entry.getInt("Z"));
        }
        for (int i = 1; i <= 4; i++) {
            this.coreCounts[i] = tag.getInt("StructureCode" + i);
        }
        this.ownerId = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        this.casterId = tag.hasUUID("Caster") ? tag.getUUID("Caster") : null;
    }
}
