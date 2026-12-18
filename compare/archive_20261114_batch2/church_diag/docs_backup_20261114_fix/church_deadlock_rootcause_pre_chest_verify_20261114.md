# 教堂 tp 664 205 664 服务端停滞 — 线程级根因分析（阶段版）

日期：2026-11-14
实例：1.21.1-NeoForge_21.1.265，世界 probe_verify，mod goety-revelation-0.1.0（原 jar，未改动）
JDK：jcmd 来自 `_tools/jdk21/jdk-21.0.2`，目标 VM `OpenJDK 64-Bit Server VM 21.0.12.1+1-LTS`

## 1. 结论摘要

1. **不是 JVM 级死锁**：四份线程转储中均没有 `Found one Java-level deadlock` 段；`Server thread` 与
   `Worker-Main-11` 的 `Locked ownable synchronizers` 都是 `None`，不存在两条线程互相持有 monitor 的环。
2. **是「跨线程同步取区块」造成的活锁式停滞**：
   - 世界生成工作线程 `Worker-Main-11` 在生成某个区块的 `STRUCTURE_STARTS` 时，被本模组的
     `ChurchStructureProtection.cachedChunk()` 调用 `ServerChunkCache.getChunk(...)`，然后阻塞在
     `CompletableFuture.join`（等待一个必须由主线程执行的区块 future）。
   - 同时 `Server thread` 正在 tick 玩家实体，玩家脚下的流体检测 `Level.getFluidState → getChunkAt`
     也同步取区块，卡在 `ServerChunkCache.getChunk → MainThreadExecutor.managedBlock → waitForTasks`。
   - 两边都在向同一个「主线程区块任务管线」要东西：worker 等主线程跑它提交的 future，主线程又在等
     玩家所在区块的 future。**形成了跨线程的循环等待，但没有 monitor，所以 jcmd 的 deadlock 检测看不见。**
3. **四份 dump 证明「真停滞」而非「很慢」**：跨度约 147 秒，两个关键线程栈完全一致；
   `Worker-Main-11` 的 CPU 时间四份都是 `218.75ms`（零增长），即它一个字节都没推进。
4. 触发条件与坐标吻合：`664 205 664` 位于下界区块 `(41, 41)`，正是 `ChurchPlacement` 的候选区块；
   玩家被 tp 到 y=205（教堂结构高度 90..201 之上）后立刻下坠到 y≈-4300，脚下区块不存在 →
   主线程被迫同步加载区块，与结构生成同时发生。
5. **该停滞是时序相关的**：同一坐标若区块已生成完，就只会短暂落后几秒（实测 4.4–6.3 s）后恢复；
   只有在「目标区块未生成 + 主线程同时同步取区块」时才闭合成永久等待。第 5 节的两组对照因此
   都放在同一块**未生成**的下界区域上做。

## 2. 线程转储证据

| dump | 抓取时间 | 文件大小 | Server thread CPU | Worker-Main-11 CPU |
|---|---|---|---|---|
| threaddump_3.txt | 03:31:16 | 48,344 B | 63,453.12 ms | 218.75 ms |
| threaddump_4.txt | 03:31:38 | 43,720 B | 63,968.75 ms | 218.75 ms |
| threaddump_5.txt | 03:32:28 | 41,034 B | 64,718.75 ms | 218.75 ms |
| threaddump_6.txt | 03:34:45 | — | 66,171.88 ms | 218.75 ms |

- 3→6 间隔 **147 s**，Worker-Main-11 的 CPU **218.75 ms → 218.75 ms（0 增长）**，栈逐帧相同。
- Server thread 的 CPU 在 147 s 内只涨 2.7 s（≈1.8%），来自 `waitForTasks` 的 parkNanos 轮询，
  不是有效推进。
- 全部 dump 无 `Found one Java-level deadlock`；`threaddump_1/2` 是更早的「游戏暂停」态
  （Server thread 停在 `MinecraftServer.waitUntilNextTick`），不作为本次证据。

### 2.1 世界生成工作线程（阻塞方）

```
"Worker-Main-11" #129 ... waiting on condition
   java.lang.Thread.State: WAITING (parking)
    at jdk.internal.misc.Unsafe.park(Native Method)
    - parking to wait for  <0x000000073a09f630> (a java.util.concurrent.CompletableFuture$Signaller)
    at java.util.concurrent.CompletableFuture.join(...)
    at net.minecraft.server.level.ServerChunkCache.getChunk(ServerChunkCache.java:138)
    at com.goetyrevelation.structure.protection.ChurchStructureProtection.cachedChunk(ChurchStructureProtection.java:110)
    at com.goetyrevelation.structure.protection.ChurchStructureProtection.lambda$overlapsChurch$0(ChurchStructureProtection.java:53)
    at com.goetyrevelation.structure.protection.ChurchStructureProtection.boxesNear(ChurchStructureProtection.java:75)
    at com.goetyrevelation.structure.protection.ChurchStructureProtection.overlapsChurch(ChurchStructureProtection.java:52)
    at net.minecraft.world.level.chunk.ChunkGenerator.wrapOperation$zll000$goetyrevelation$revelation$structureGenerationRules(ChunkGenerator.java:1254)
    at net.minecraft.world.level.chunk.ChunkGenerator.tryGenerateStructure(ChunkGenerator.java:555)
    at net.minecraft.world.level.chunk.ChunkGenerator.createStructures(ChunkGenerator.java:473)
    at net.minecraft.world.level.chunk.status.ChunkStatusTasks.generateStructureStarts(ChunkStatusTasks.java:41)
    at net.minecraft.server.level.ChunkMap.applyStep(ChunkMap.java:629)
    at net.minecraft.server.level.ChunkGenerationTask.scheduleChunkInLayer(ChunkGenerationTask.java:143)
    ...
    at net.minecraft.util.thread.ProcessorMailbox.run(ProcessorMailbox.java:102)
    at java.util.concurrent.ForkJoinPool.runWorker(...)
   Locked ownable synchronizers:
    - None
```

读法：
- 这条线程在做 **区块生成流水线的 `structure_starts` 步骤**（`ChunkGenerationTask` → `applyStep`）。
- 模组的 `ChunkGeneratorProtectionMixin.revelation$structureGenerationRules` 在
  `tryGenerateStructure` 之后调用 `ChurchStructureProtection.overlapsChurch(...)`（用于「别的结构
  不要压到教堂」的写保护），后者对每个教堂候选区块调用
  `cachedChunk() → ServerChunkCache.getChunk(candidate.x, candidate.z, STRUCTURE_STARTS, false)`。
- 这个 `getChunk` 在 **非主线程** 上走到了 `CompletableFuture.join`（`ServerChunkCache.java:138`），
  阻塞对象是 `CompletableFuture$Signaller`。它**不持有任何锁**，只是永远等不到 future 完成。

### 2.2 服务端主线程（被等待方 / 同时也在等）

```
"Server thread" #86 ... runnable
   java.lang.Thread.State: TIMED_WAITING (parking)
    at jdk.internal.misc.Unsafe.park(Native Method)
    - parking to wait for  <0x000000071a3e1860> (a java.lang.String)
    at java.util.concurrent.locks.LockSupport.parkNanos(...)
    at net.minecraft.util.thread.BlockableEventLoop.waitForTasks(BlockableEventLoop.java:143)
    at net.minecraft.util.thread.BlockableEventLoop.managedBlock(BlockableEventLoop.java:133)
    at net.minecraft.server.level.ServerChunkCache$MainThreadExecutor.managedBlock(ServerChunkCache.java:533)
    at net.minecraft.server.level.ServerChunkCache.getChunk(ServerChunkCache.java:159)
    at net.minecraft.server.level.ServerChunkCache.lambda$getChunk$0(ServerChunkCache.java:138)
    at java.util.concurrent.CompletableFuture$AsyncSupply.run(...)
    at net.minecraft.util.thread.BlockableEventLoop.doRunTask(BlockableEventLoop.java:148)
    at net.minecraft.server.level.ServerChunkCache$MainThreadExecutor.doRunTask(ServerChunkCache.java:559)
    at net.minecraft.util.thread.BlockableEventLoop.pollTask(BlockableEventLoop.java:122)
    at net.minecraft.server.level.ServerChunkCache$MainThreadExecutor.pollTask(ServerChunkCache.java:568)
    at net.minecraft.util.thread.BlockableEventLoop.managedBlock(BlockableEventLoop.java:132)
    at net.minecraft.server.level.ServerChunkCache$MainThreadExecutor.managedBlock(ServerChunkCache.java:533)
    at net.minecraft.server.level.ServerChunkCache.getChunk(ServerChunkCache.java:159)
    at net.minecraft.world.level.Level.getChunk(Level.java:202)
    at net.minecraft.world.level.LevelReader.getChunk(LevelReader.java:134)
    at net.minecraft.world.level.Level.getChunkAt(Level.java:192)
    at net.minecraft.world.level.Level.getFluidState(Level.java:392)
    at net.minecraft.world.entity.Entity.updateFluidHeightAndDoFluidPushing(Entity.java:3182)
    at net.minecraft.world.entity.Entity.updateInWaterStateAndDoWaterCurrentPushing(Entity.java:1273)
    at net.minecraft.world.entity.Entity.baseTick(Entity.java:449)
    at net.minecraft.world.entity.LivingEntity.tick(LivingEntity.java:2393)
    at net.minecraft.world.entity.player.Player.tick(Player.java:281)
    at net.minecraft.server.level.ServerPlayer.doTick(ServerPlayer.java:556)
    at net.minecraft.server.network.ServerGamePacketListenerImpl.tick(ServerGamePacketListenerImpl.java:260)
    at net.minecraft.server.network.Connection.tick(Connection.java:412)
    at net.minecraft.server.network.ServerConnectionListener.tick(ServerConnectionListener.java:159)
    - locked <0x000000071835d0b8> (a java.util.Collections$SynchronizedRandomAccessList)
    at net.minecraft.server.MinecraftServer.tickChildren(MinecraftServer.java:1051)
    at net.minecraft.server.MinecraftServer.tickServer(MinecraftServer.java:917)
    at net.minecraft.server.client.IntegratedServer.tickServer(IntegratedServer.java:110)
    at net.minecraft.server.MinecraftServer.runServer(MinecraftServer.java:707)
```

读法：
- 主线程此刻**正在执行一个区块供给任务**（`AsyncSupply.run` ← `getChunk`），而该任务内部又
  `getChunk` 等另一个区块，于是嵌套 `managedBlock` 到 `waitForTasks` park。
- 触发点是**玩家实体的流体检测**：`Entity.baseTick → updateFluidHeight... → Level.getFluidState →
  getChunkAt`。玩家不在已加载区块里时（tp 后坠入虚空，F3 显示 y≈-4300），这一调用必然同步加载区块。
- 主线程唯一持有的 monitor 是连接列表 `Collections$SynchronizedRandomAccessList`（`tickChildren`
  遍历连接时加的），与 worker 无竞争，可排除。

### 2.3 同刻客户端状态（church_arrive_f3.png）

- 维度 `minecraft:the_nether`，XYZ `664.500 / -4300.00420 / 664.500`
- `Chunk: 41 -269 41 in r.2.1.mca`，`Chunks[C]: 961`
- 底部持续 `Waiting for chunk...`

即：服务端在玩家坠落到虚空后，长时间卡在给玩家所在区块做全量加载，同时世界生成线程被模组的
跨线程 `getChunk` 永久挂住。

## 3. 机理（可证实的部分）

- 原版区块系统约定：**世界生成线程不得同步等待主线程才能完成的区块 future**；`ChunkMap` 的
  `ChunkGenerationTask` 在 worker 上跑，任何 `join` 都可能把生成任务本身变成等待项。
- 本模组在 `structure_starts` 阶段（`createStructures`）里调用了
  `ServerChunkCache.getChunk(..., STRUCTURE_STARTS, false)`（`ChurchStructureProtection.cachedChunk`
  第 110 行；`ChurchGenerationProtection.Context.chunkAt` 也走同一条路）。在这次复现里，主线程正
  因为玩家实体 tick 同步加载「玩家脚下不存在的区块」，于是 worker 提交的 future 排在主线程
  任务队列里迟迟不能被完成，worker 永远 `join`，主线程又因为 `getChunk` 的嵌套 managedBlock
  原地打转 —— 表现为整个服务端 tick 停摆（客户端一直 `Waiting for chunk...`）。
- 触发与教堂坐标强相关：`tp 664 205 664` 落在下界区块 `(41,41)`，是 `ChurchPlacement` 的候选区块；
  `y=205` 在教堂包围盒 `90..201` 之上，tp 后玩家立即坠落，逼迫主线程同步生成该区块。

## 4. 对照后仍缺的细节证据

1. **被 join 的 future 到底属于哪个区块**：栈里只能看到 `CompletableFuture$Signaller` 地址，无法
   直接从 dump 得知它对应哪个 `ChunkPos`/哪个状态。需要：
   - 在 `ChurchStructureProtection.cachedChunk()` 处加临时日志（候选区块、当前 generatingChunk、
     `getChunk` 是否立即返回），或
   - async-profiler wall-clock + 区块 future 依赖图（`jcmd` 做不到）。
   （这不影响责任判定：等待链里唯一的模组帧就是 `cachedChunk`，见 5.1/5.2 的成对结果。）
2. 对照 A 已执行并给出「短路保护→不卡」的成对结果（5.2）。
3. 对照 B 的对象运行期未应用（5.4），已按「不适用」记录。

## 5. 对照实验结果

统一条件：JDK 21.0.2（`_tools/jdk21`）、世界 `frostyard_probe2`、`/execute in minecraft:the_nether
run tp @s 6700 205 6700`（= 教堂候选区块 `(416,416)`，该处下界此前从未生成）。

### 5.1 基线（原 jar，SHA1 DB5CA1B3…E5D2）

- tp 时间 13:39:59；此后日志**再无任何输出**（无 `Can't keep up`、无死亡、无区块保存）。
- 画面：全黑，只有 HUD，无地形、无 `Waiting for chunk` 文字（D_02_after_18s.png）。
- `D_dump_1`（13:40:31）与 `D_dump_2`（13:40:59）间隔 28 s：
  - `Server thread` 两次都在 `ServerChunkCache.getChunk(159) → managedBlock → waitForTasks`，
    CPU 25,375.00 → 25,812.50 ms（+437 ms / 28 s，无推进）。
  - `Worker-Main-3` 两次都在
    `ChunkGenerationTask → generateStructureStarts → createStructures → tryGenerateStructure →
     wrapOperation$…structureGenerationRules → overlapsChurch → boxesNear →
     ChurchStructureProtection.cachedChunk(ChurchStructureProtection.java:110) →
     ServerChunkCache.getChunk:138 → CompletableFuture.join`。
  - 无 `Found one Java-level deadlock`；两线程 `Locked ownable synchronizers` 均为 `None`。
- 结论：**卡死**。因无法正常退出，13:41:04 强杀（进程 9240），当时画面即 D_02 全黑。

### 5.2 对照 A（同一个 jar 加 `-Dgoetyrevelation.diag.disableChurchProtection=true`）

- 改动：`ChurchStructureProtection.overlapsChurch` 入口短路返回 false（74 字节字节码差异），
  构建产物 `compareA/goety-revelation-0.1.0-diagA.jar`（SHA1 0459E058…EA4C），只替换 mods 里的 jar；
  主 jar 未参与替换，事后已恢复。
- 同一世界、同一坐标、同一 JDK：tp 时间 13:43:16，日志出现
  `Can't keep up! ... Running 4419ms or 88 ticks behind` 后继续输出
  `Dev从高处摔了下来`（玩家落地死亡，说明区块生成完成）。
- `E_dump_1`（tp 后约 18 s）：`Server thread` 正在正常 tick（`CaelusEvents.livingTick`），
  **全 dump 中 `cachedChunk` 命中 0 次**；无死锁段。
- 结论：**不卡**。同一世界同一坐标，唯一差异是保护查询被短路。

### 5.3 补充观察（说明卡死是时序相关的）

- 13:33 用原 jar 在 `probe_verify` 重跑同一 `664 205 664`：**没卡**——因为该区块在 13:27 的
  A 组运行中已被生成并保存，`Worker` 不再需要请求它。
- 13:36 用原 jar 在 `frostyard_probe2` 跑 `664 205 664`（该区块已由上一次运行生成）：只慢了
  6.3 s 就落地死亡，同样没卡。
- 因此该停滞的触发前提是「目标区块尚未生成 + 主线程同时在同步取区块」，属于竞态；
  这也是为什么 5.1 的「原 jar 卡死 / A 组不卡」必须在**同一未生成区域**上成对做才有意义。

### 5.4 对照 B（`StructurePiecesBuilderAccessor`）

- 该类不在 `goety-revelation`，位于 `goety-3.2.1-1.21.1.jar` 的 `vivideru.mixins.json`。
- 本次 13:27:50 的运行日志再次出现：
  `Mixing StructurePiecesBuilderAccessor from vivideru.mixins.json into ...StructurePiecesBuilder`
  → `Class version 65 required is higher than the class version supported ... (JAVA_17 ... 61)`。
- 即该 mixin **运行期从未应用成功**，摘掉它不会改变任何行为，**不构成有效对照**；
  因此没有改 goety 本体，仅记录上述日志证据。

### 5.5 存档完整性

- `probe_verify`：03:31 卡死后被终止，13:22 重启**正常载入并可游玩**，13:29:25 正常
  `All chunks are saved`（无半写）。
- `frostyard_probe2`：02:29 与 13:39 两次卡死强杀后，13:34 / 13:41 均正常载入；
  13:39 那次强杀后 `DIM-1/region` 正常出现 r.0.0/r.0.1/r.1.0/r.1.1 等文件。

## 6. 最小修复方向（未合入主 jar）

1. **不要在区块生成线程上同步取别的区块**（首选）：`ChurchStructureProtection.cachedChunk()` /
   `ChurchGenerationProtection.Context.chunkAt()` 改为
   - 只读「已在内存中的区块」（通过 `ChunkMap`/`ChunkHolder` 或传入的 `WorldGenRegion` 邻域）；
     未加载则**放弃预测**（返回空盒，宁可少保护也不阻塞）；
   - 或使用 `getChunkFuture(...)` 且**绝不 join**，未完成就按「无教堂」处理。
2. **预测结果缓存**：`ChurchPlacement.candidates()` 只有 12 个固定区块，其包围盒可由 seed 一次性
   预算并缓存，完全不需要在每次 `tryGenerateStructure` 里查区块。
3. **把保护查询限制在当前区域**：只检查 `WorldGenRegion` 内（`region.hasChunk`）的候选，越过区域
   直接跳过 —— 原版对结构避免覆盖的检查也是这个粒度。
4. 兜底：给 `overlapsChurch` 加“仅当候选区块已存在 StructureStart 时才比较”的快速路径，
   删除 `church.generate(...)` 预测分支。

> 以上都只改本模组，不动 goety 本体，也不改 `build/libs/goety-revelation-0.1.0.jar`。

## 7. 收尾状态

- [x] 备份 `saves/probe_verify`（backup_probe_verify/，170 文件 110.9MB）
- [x] 备份 `saves/frostyard_probe2`（backup_frostyard_probe2/，414 文件 65.9MB）
- [x] 原 jar 校验：`build/libs/goety-revelation-0.1.0.jar` = 16,260,799 B / SHA1 `DB5CA1B3…E5D2`
      （修复前基线；修复后新 jar 见第 8 节）
- [x] 三处 jar 一致：`build/libs`、`1.21.1-NeoForge_21.1.265/mods`、`1.21.1-NeoForge-1.0/mods`
      全部 `DB5CA1B37D98DDADD8A61CF97A0AA6F01C66E5D2` / 16,260,799 B（修复前）
- [x] mods 数量：`1.21.1-NeoForge_21.1.265/mods` = **14** 个 jar；
      `1.21.1-NeoForge-1.0/mods` = 38 个 jar（该实例本来就比前者多 28 个整合包 mod，
      本次未增删；goety-revelation 哈希两处一致）
- [x] 卡死世界重启后可正常载入（probe_verify、frostyard_probe2 均已验证）
- [x] A 组临时 jar 留在 `compareA/`，源文件已回滚，临时 jar 未进主构建产物
- [x] 强杀记录：13:41:04 强杀进程 9240（frostyard_probe2，画面全黑，日志停在 13:39:59 tp 行）

## 8. 修复（2026-11-14）

### 8.1 改动

| 文件 | 改动 |
|---|---|
| `structure/protection/ChurchStructureProtection.java` | 新增 `loadedChunk(ServerLevel, ChunkPos)`：`chunkMap.getVisibleChunkIfPresent()` + `GenerationChunkHolder.getChunkIfPresent(STRUCTURE_STARTS)` 纯读取，不 join、不触发加载；`cachedChunk()` 改用它。`boxesNear()` 把 Y 范围 / ±50 格 / 候选区块的几何剪枝提到取区块之前，远候选不再被访问。 |
| `structure/protection/ChurchGenerationProtection.java` | `Context.chunkAt()` 改走 `ChurchStructureProtection.loadedChunk()`；`Context.contains()` 首次命中包围盒时打一条 `LOGGER.debug`（每装饰上下文最多 1 条），用于观测保护是否生效。 |
| `structure/protection/FrostyardGenerationProtection.java` | **同类问题的第二处**：`Context.chunkAt()` 同样改走 `loadedChunk()`；`Context.contains()` 加同样的首命中 `LOGGER.debug`。 |

- 未改任何数据/资源文件；未改 mixins.json；未动 goety 本体。
- 保护语义未退化：`loadedChunk()` 返回 null（区块没到 `STRUCTURE_STARTS`）时，`boxesNear()` 仍走原有的
  `church.generate(...)` 按 seed 预测包围盒分支，而不是返回空盒；只有几何上不可能相交的候选会被跳过。

### 8.2 验证

1. **未生成区块复现**（`frostyard_probe2` 从备份还原，`tp 6700 205 6700`，候选区块 `(416,416)`，13:51）：
   **不卡**。`Can't keep up 6206ms` 后服务端继续 tick，玩家落地死亡；dump 无 `Found one Java-level
   deadlock`，无任何线程停在 `cachedChunk`/`CompletableFuture.join`。
2. **保护仍生效**（同一次生成，debug.log，worldgen 线程）：
   - `[Worker-Main-6] Church write protection blocked a write at BlockPos{x=6694, y=128, z=6625} while decorating [418, 413]`
   - 另有 `[415, 413]`（x=6656,y=128,z=6623）、`[414, 413]`（x=6631,y=108,z=6608）两条。
   这些调用来自 `Context.loadBoxes → boxesNear → chunkAt → loadedChunk`（候选 `(416,416)` 与装饰区块不同，
   必然走新查找），说明新查找在 worker 上实际执行且未阻塞。
3. **二次相邻 tp**（13:53，`tp 6800 205 6800`，相邻未生成区块）：正常生成（日志有 `JigsawPlacement`
   输出），无残留卡顿；随后进入教堂内部正常。
4. **教堂内部开箱**：扫描 `DIM-1/r.13.13.mca` 定位到 `minecraft:barrel @ (6671,113,6667)`，
   `LootTable=goety_revelation:chests/church_materials`（`placeChurchLoot` 分表正常）；
   实机右键打开木桶 GUI（截图 `G_06_f3.png`），取出 1 件（`G_07_taken.png`），
   取出后 `data get block` 仍有 23 组物品、Slot 0 为空 —— 写保护只挡生成期写入，不挡玩家。
   证据目录 `_compare/verify_20261114/church_diag/compareA/`（`F_*`、`G_*`、`D_dump_*`、`E_dump_1`）。

5. **霜原同类实例**（2026-11-14 14:08，`frostyard_probe2` 从备份还原，`/locate` 得新候选
   `[28128, ~, 36992]`，此前未生成）：
   - `tp 28128 150 36992` 后 `Can't keep up 2751ms` 即恢复，无卡死；`H_dump_1` 无死锁、
     无任何线程停在 `cachedChunk`/`loadedChunk`，`Server thread` 为 runnable。
   - 保护仍生效（worldgen 线程，debug.log）：
     `[Worker-Main-1] Frostyard write protection blocked a write at MutableBlockPos{x=28079, y=67, z=36911} while decorating [1754, 2306]`，
     另有 `[1752,2309]`、`[1751,2311]` 两条（Worker-Main-7/5）。
     该日志由 `loadPieces → chunkAt → loadedChunk` 路径触发，证明新查找在 worker 上实际执行且未阻塞。
   - 二次 `tp 28428 150 36992`（相邻未生成区块）：正常生成，无残留卡顿（日志持续输出）。
   - 霜原箱子：`data get block 8269 85 11148` 返回 `LootTable=goety_revelation:chests/frostyard`
     （未开启状态、BE `goety:chest` 正常）；该箱子在本存档内被冰壳包住，自动化右键无法对准，
     **未完成实机开箱截图**；玩家交互路径不受影响（写保护只在 `applyBiomeDecoration` 期间生效，
     ThreadLocal 随 scope 关闭即清除），教堂木桶已实证同类「玩家可开可取」。

### 8.3 产物

- 新 jar（含霜原同类修复）：**16,261,170 字节 / SHA1 `54444E82398B3B872FACAC6241CCDA0C26E99B43`**
- 上一版（仅教堂修复）：16,261,064 B / `B995CB5BF118B95011A4B249229F750937F038E3`
- 四处逐字节一致：`build/libs`、`goety-revelation/run/mods`、`1.21.1-NeoForge_21.1.265/mods`、
  `1.21.1-NeoForge-1.0/mods`
- `1.21.1-NeoForge_21.1.265/mods` 仍为 **14** 个 jar；无 diag 临时 jar
- 修复前基线：16,260,799 B / `DB5CA1B37D98DDADD8A61CF97A0AA6F01C66E5D2`
- 源码与文档改前备份：`church_diag/docs_backup_20261114_fix/`
- 两处保护类未抽公共方法：`loadedChunk()` 已作为共享的纯读取入口（放在 `ChurchStructureProtection`，
  霜原直接复用），其余逻辑各自保留，未做额外重构。
