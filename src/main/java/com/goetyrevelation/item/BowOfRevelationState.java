package com.goetyrevelation.item;

import com.goetyrevelation.config.BowConfig;
import com.goetyrevelation.event.CurioEvents;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 启示录之弓的服务端状态机（对应原作 2.3.6 {@code BowOfRevelationState}）。
 * <p>
 * 阶段：0 普通、1 弹幕预热、2 弹幕、3 冷却。状态只保存在服务端，通过
 * {@code BowStatePayload} 同步给施放者本人用于 HUD。
 */
public final class BowOfRevelationState {

    public static final int NORMAL = 0;
    public static final int WARMUP = 1;
    public static final int BARRAGE = 2;
    public static final int COOLDOWN = 3;

    public static final float FULL_CHARGE = 10.0F;

    private static final Map<UUID, BowOfRevelationState> STATES = new ConcurrentHashMap<>();

    private int phase = NORMAL;
    private int remaining;
    private int phaseDuration;
    private float charge;
    private float rate = 1.0F;
    private boolean drawing;
    private long phaseStartedAt;
    private long lastShotTick = Long.MIN_VALUE;
    private long lastUseTick = Long.MIN_VALUE;
    private long lastTimerTick = Long.MIN_VALUE;
    private ItemStack bow = ItemStack.EMPTY;
    private InteractionHand hand;

    private BowOfRevelationState() {
    }

    public static BowOfRevelationState get(Player player) {
        return STATES.computeIfAbsent(player.getUUID(), ignored -> new BowOfRevelationState());
    }

    public static BowOfRevelationState peek(Player player) {
        return STATES.get(player.getUUID());
    }

    public static void remove(Player player) {
        STATES.remove(player.getUUID());
    }

    public int getPhase() {
        return this.phase;
    }

    public int getRemainingTicks() {
        return this.remaining;
    }

    public int getPhaseDurationTicks() {
        return this.phaseDuration;
    }

    public float getRate() {
        return this.rate;
    }

    public float getCharge() {
        return this.charge;
    }

    public boolean isDrawing() {
        return this.drawing;
    }

    public boolean isMeterPhase() {
        return this.phase == BARRAGE || this.phase == COOLDOWN;
    }

    public void beginUsing(Player player, ItemStack stack, InteractionHand usedHand) {
        if (player.level().isClientSide() || !player.isUsingItem()) {
            return;
        }
        if (this.matches(player, stack)) {
            return;
        }
        this.stopUsing();
        this.bow = stack;
        this.hand = usedHand;
        this.drawing = true;
    }

    public boolean matches(Player player, ItemStack stack) {
        return this.drawing && !this.bow.isEmpty() && ItemStack.isSameItemSameComponents(this.bow, stack)
                && player.isUsingItem() && ItemStack.isSameItemSameComponents(player.getUseItem(), stack)
                && player.getUsedItemHand() == this.hand
                && ItemStack.isSameItemSameComponents(player.getItemInHand(this.hand), stack)
                && player.isAlive() && !player.isSpectator();
    }

    /** 服务端每 tick 推进阶段；返回是否仍处于可显示状态。 */
    public void tick(Player player) {
        if (player.level().isClientSide()) {
            return;
        }
        long now = player.level().getGameTime();
        if (now == this.lastTimerTick) {
            return;
        }
        this.lastTimerTick = now;
        if (this.drawing && !this.matches(player, this.bow)) {
            this.stopUsing();
        }
        if (this.remaining <= 0 || now == this.phaseStartedAt) {
            return;
        }
        this.remaining--;
        if (this.remaining == 0) {
            switch (this.phase) {
                case WARMUP -> this.beginBarrage(now);
                case BARRAGE -> {
                    this.beginCooldown(now);
                    this.charge = 0.0F;
                }
                case COOLDOWN -> this.setPhase(NORMAL, 0, now);
                default -> {
                }
            }
        }
    }

    /** 拉弓时累计蓄力，返回是否允许本 tick 发射。 */
    public boolean advanceUse(Player player, ItemStack stack) {
        long now = player.level().getGameTime();
        if (!this.validateUsing(player, stack) || this.lastUseTick == now) {
            return false;
        }
        this.lastUseTick = now;
        boolean hasSet = hasApollyonSet(player);
        if (BowConfig.AUTO_FIRE_ENABLED.get() && BowConfig.BARRAGE_ENABLED.get()
                && this.phase == NORMAL && hasSet && this.rate >= setSpeedLimit()) {
            int warmup = BowConfig.BARRAGE_WARMUP_TICKS.get();
            if (warmup <= 0) {
                this.beginBarrage(now);
            } else {
                this.setPhase(WARMUP, warmup, now);
            }
        }
        if (this.phase != BARRAGE) {
            float next = this.charge + this.rate;
            this.charge = BowConfig.AUTO_FIRE_ENABLED.get() ? next : Math.min(FULL_CHARGE, next);
        }
        return true;
    }

    private boolean validateUsing(Player player, ItemStack stack) {
        if (!this.matches(player, stack)) {
            if (!this.bow.isEmpty() && ItemStack.isSameItemSameComponents(this.bow, stack)) {
                this.stopUsing();
            }
            return false;
        }
        boolean hasSet = hasApollyonSet(player);
        boolean keepSkill = hasSet && BowConfig.AUTO_FIRE_ENABLED.get() && BowConfig.BARRAGE_ENABLED.get();
        if (!keepSkill && (this.phase == WARMUP || this.phase == BARRAGE)) {
            this.endSkill(player.level().getGameTime());
            this.resetCharge();
        }
        float limit = hasSet ? setSpeedLimit() : normalSpeedLimit();
        this.rate = BowConfig.AUTO_FIRE_ENABLED.get() ? Math.min(this.rate, limit) : 1.0F;
        return true;
    }

    public boolean isBarrageShotDue(long now) {
        return (now - this.phaseStartedAt) % BowConfig.BARRAGE_SHOT_INTERVAL_TICKS.get() == 0L;
    }

    public boolean claimShot(long now) {
        if (this.lastShotTick == now) {
            return false;
        }
        this.lastShotTick = now;
        return true;
    }

    public void consumeCharge() {
        this.charge = Math.max(0.0F, this.charge - FULL_CHARGE);
    }

    public void arrowsSpawned(Player player, int count) {
        if (!BowConfig.AUTO_FIRE_ENABLED.get() || count <= 0 || !this.matches(player, this.bow)) {
            return;
        }
        float limit = hasApollyonSet(player) ? setSpeedLimit() : normalSpeedLimit();
        float next = this.rate;
        for (int i = 0; i < count; i++) {
            next = Math.min(limit, next * BowConfig.SPEED_MULTIPLIER_PER_ARROW.get().floatValue());
        }
        this.rate = next;
    }

    public void stopUsing() {
        this.stopUsing(0L);
    }

    public void stopUsing(long now) {
        this.endSkill(now);
        this.resetCharge();
        this.bow = ItemStack.EMPTY;
        this.hand = null;
        this.drawing = false;
    }

    private void endSkill(long now) {
        if (this.phase == BARRAGE) {
            this.beginCooldown(now);
        } else if (this.phase == WARMUP) {
            this.setPhase(NORMAL, 0, now);
        }
    }

    private void beginBarrage(long now) {
        this.setPhase(BARRAGE, BowConfig.BARRAGE_DURATION_TICKS.get(), now);
        this.charge = 0.0F;
    }

    private void beginCooldown(long now) {
        int ticks = BowConfig.BARRAGE_COOLDOWN_TICKS.get();
        this.setPhase(ticks > 0 ? COOLDOWN : NORMAL, ticks, now);
    }

    private void resetCharge() {
        this.rate = 1.0F;
        this.charge = 0.0F;
    }

    private void setPhase(int value, int ticks, long now) {
        this.phase = value;
        this.remaining = ticks;
        this.phaseDuration = ticks;
        this.phaseStartedAt = now;
    }

    public static boolean hasApollyonSet(Player player) {
        return CurioEvents.isWearingApollyonSet(player);
    }

    private static float normalSpeedLimit() {
        return BowConfig.NORMAL_SPEED_LIMIT.get().floatValue();
    }

    private static float setSpeedLimit() {
        return BowConfig.APOLLYON_SET_SPEED_LIMIT.get().floatValue();
    }
}
