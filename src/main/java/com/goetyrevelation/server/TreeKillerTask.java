package com.goetyrevelation.server;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * 怪异斧的连锁伐木任务，对应原作 {@code TreeKillerServerTask}。
 * <p>
 * 原作把任务交给 EndingLibrary 的 {@code ServerTaskManager} 每 tick 推进；1.21.1 移植版
 * 改为静态任务列表 + {@code ServerTickEvent.Post} 驱动，节奏与判定保持一致：
 * <ul>
 *   <li>从起始原木出发，按 17 邻域（水平 8 向 + 上一层 9 格）做 BFS，只向上扩展；</li>
 *   <li>共 {@value #MAX_PHASE} 个阶段，每 tick 推进一个阶段，仅偶数阶段执行，相当于每 2 tick 处理一批；</li>
 *   <li>每破坏一格消耗 1 点耐久，剩余耐久不足 2 点时停止（与原作 {@code mineLog} 一致）；</li>
 *   <li>移植版另加 {@value #MAX_BLOCKS} 格硬上限作为性能保护（原作仅用 64 限制特效事件，
 *       破坏本身由 32 阶段约束）。</li>
 * </ul>
 * 掉落走 {@link Block#playerDestroy}（与原作相同），因此精准采集/时运等附魔语义与原版挖掘一致。
 */
public final class TreeKillerTask {

    /** 原作 {@code LOGS_FOUND_DELTA}：水平 8 向 + 上一层 9 格，不含自身。 */
    private static final Vec3i[] LOG_DELTAS = new Vec3i[]{
            new Vec3i(1, 0, 1), new Vec3i(1, 0, 0), new Vec3i(1, 0, -1),
            new Vec3i(0, 0, 1), new Vec3i(0, 0, -1),
            new Vec3i(-1, 0, 1), new Vec3i(-1, 0, 0), new Vec3i(-1, 0, -1),
            new Vec3i(1, 1, 1), new Vec3i(1, 1, 0), new Vec3i(1, 1, -1),
            new Vec3i(0, 1, 1), new Vec3i(0, 1, 0), new Vec3i(0, 1, -1),
            new Vec3i(-1, 1, 1), new Vec3i(-1, 1, 0), new Vec3i(-1, 1, -1)
    };

    private static final int MAX_PHASE = 32;
    private static final int MAX_BLOCKS = 64;
    private static final List<TreeKillerTask> TASKS = new ArrayList<>();

    private final ServerPlayer player;
    private final BlockPos origin;
    private final Deque<BlockPos> pending = new ArrayDeque<>();
    private ItemStack axe = ItemStack.EMPTY;
    private int phase;
    private int broken;
    private boolean done;

    private TreeKillerTask(ServerPlayer player, BlockPos origin) {
        this.player = player;
        this.origin = origin;
    }

    public static void start(ServerPlayer player, BlockPos origin) {
        TASKS.add(new TreeKillerTask(player, origin));
    }

    public static void tickAll(MinecraftServer server) {
        if (TASKS.isEmpty()) {
            return;
        }
        Iterator<TreeKillerTask> iterator = TASKS.iterator();
        while (iterator.hasNext()) {
            TreeKillerTask task = iterator.next();
            task.tick();
            if (task.done) {
                iterator.remove();
            }
        }
    }

    public static void clear() {
        TASKS.clear();
    }

    private void tick() {
        if (this.phase < MAX_PHASE) {
            this.phase++;
        }
        if (this.axe.isEmpty()) {
            this.axe = this.player.getMainHandItem();
        }
        if (!(this.player.level() instanceof ServerLevel level) || !this.player.isAlive() || this.origin == null) {
            this.done = true;
            return;
        }
        if (this.phase % 2 == 0) {
            if (this.phase == 2) {
                this.pending.addAll(findLogs(level, this.origin));
            }
            if (!this.pending.isEmpty() && !this.axe.isEmpty()) {
                List<BlockPos> grown = new ArrayList<>();
                BlockPos pos;
                while ((pos = this.pending.poll()) != null) {
                    if (this.broken >= MAX_BLOCKS) {
                        break;
                    }
                    if (!mineLog(level, level.getBlockState(pos), pos)) {
                        continue;
                    }
                    this.broken++;
                    grown.add(pos);
                }
                for (BlockPos next : grown) {
                    this.pending.addAll(findLogs(level, next));
                }
            }
        }
        if (this.phase >= MAX_PHASE || this.broken >= MAX_BLOCKS) {
            this.done = true;
        }
    }

    private static List<BlockPos> findLogs(Level level, BlockPos origin) {
        List<BlockPos> logs = new ArrayList<>(LOG_DELTAS.length);
        for (Vec3i delta : LOG_DELTAS) {
            BlockPos pos = origin.offset(delta);
            if (level.getBlockState(pos).is(BlockTags.LOGS)) {
                logs.add(pos);
            }
        }
        return logs;
    }

    private boolean mineLog(ServerLevel level, BlockState state, BlockPos pos) {
        if (state.isAir() || this.axe.isEmpty()) {
            return false;
        }
        ItemStack tool = this.axe;
        BlockEntity blockEntity = level.getBlockEntity(pos);
        Block block = state.getBlock();
        ItemStack toolCopy = tool.copy();
        boolean canHarvest = state.canHarvestBlock(level, pos, this.player);
        if (state.getDestroySpeed(level, pos) != 0.0F) {
            if (tool.getMaxDamage() - tool.getDamageValue() < 2) {
                return false;
            }
            tool.hurtAndBreak(1, this.player, EquipmentSlot.MAINHAND);
        }
        this.player.awardStat(Stats.BLOCK_MINED.get(block));
        // 与原作一致地逐格触发破坏事件（1.21.1 的 BreakEvent 不再携带经验值；
        // 连锁只处理原木，原木本身无经验掉落，故无需额外补 popExperience）
        CommonHooks.fireBlockBreak(level, this.player.gameMode.getGameModeForPlayer(), this.player, pos, state);
        boolean removed = level.removeBlock(pos, false);
        if (removed && canHarvest) {
            block.playerDestroy(level, this.player, pos, state, blockEntity, toolCopy);
        }
        return removed;
    }
}
