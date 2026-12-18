# 启动后仍未加载的 common Mixin（Tetra 运行时）

运行：`run_fixed_tetra`，已到 `Done (11.866s)`，Tetra 与 mutil 已在 Mod List 中。
common 配置共 59 条，实际应用 54 条（55 次 application，`ChunkWriteProtectionMixin` 分别注入 `LevelChunk` 与 `ProtoChunk`），剩余 5 条：

| # | Mixin | 目标类 | 未加载原因 | 可行的合法触发方式 | 本轮处理 |
|---|---|---|---|---|---|
| 1 | `SculkSensorVibrationUserMixin` | `net.minecraft.world.level.block.entity.SculkSensorBlockEntity$VibrationUser` | 目标是非静态内部类，只有创建幽匿感测体 BlockEntity 时才加载；专用服务器启动只准备出生区区块，出生区没有幽匿感测体 | 正常探索深暗之域 / 远古城市，加载含幽匿感测体的区块；进入 8 格内让 BlockEntity 实例化。**不要用 `/setblock` 强造** | 未触发，留待自然探索或 W4 结构走查 |
| 2 | `CalibratedSculkSensorVibrationUserMixin` | `net.minecraft.world.level.block.entity.CalibratedSculkSensorBlockEntity$VibrationUser` | 同上，校频幽匿感测体只生成在远古城市红石室等结构，启动时不存在 | 正常探索远古城市并靠近校频感测体；或加载已生成该方块的区块 | 未触发 |
| 3 | `SculkShriekerVibrationUserMixin` | `net.minecraft.world.level.block.entity.SculkShriekerBlockEntity$VibrationUser` | 同上，幽匿尖啸体 BlockEntity 未在启动/出生区创建 | 正常探索深暗之域 / 远古城市，靠近幽匿尖啸体；或由自然生成/结构加载触发 | 未触发 |
| 4 | `SEHelperMixin` | `com.Polarice3.Goety.utils.SEHelper` | 该类只在灵魂能量读写路径上被调用；专用服务器启动、无玩家、无施法/击杀时不加载 | 正常游玩中击杀生物获得灵魂、施放消耗灵魂的法术、使用灵魂能量相关物品；玩家登录后打开/同步灵魂 UI 也可能加载 | 未用命令强触发；可在 W2/W6 正常施法与击杀用例中覆盖 |
| 5 | `BrewEffectsMixin` | `com.Polarice3.Goety.common.effects.brew.BrewEffects` | 该类在酿造台/坩埚查询酿造效果与容量时加载；启动阶段不触碰 | 正常使用 Goety 坩埚/酿造台，放入 `goety:unholy_blood` 或任意酿造材料，触发 `BrewEffects.getModifier`；客户端打开 Patchouli 酿造页也会查询 | 未用命令强触发；可在酿造/9.2 相关用例中覆盖 |

## 基线运行（未装 Tetra）

同一固定 jar、未装 Tetra 时，common 应用 50 条，剩余 9 条 = 上表 5 条 + 以下 Tetra 4 条：

```text
tetra.TetraHammerBaseBlockMixin
tetra.TetraHammerBaseBlockEntityMixin
tetra.TetraModularItemMixin
tetra.TetraItemStackMixin
```

这 4 条不是注入失败，而是 `GoetyRevelationMixinPlugin.shouldApplyMixin()` 在 Tetra 未安装时按设计跳过。补上 Tetra + mutil 后重跑，4 条全部出现：

```text
tetra.TetraItemStackMixin -> net.minecraft.world.item.ItemStack
tetra.TetraModularItemMixin -> se.mickelus.tetra.items.modular.ModularItem
tetra.TetraHammerBaseBlockMixin -> se.mickelus.tetra.blocks.forged.hammer.HammerBaseBlock
tetra.TetraHammerBaseBlockEntityMixin -> se.mickelus.tetra.blocks.forged.hammer.HammerBaseBlockEntity
```

因此“装 Tetra 4/4 应用、未装 Tetra 4 条跳过”这一可选矩阵结论成立；不需要硬造 Tetra 条件。

## 判定口径

- “未加载”不等于“注入失败”。这 5 条在本次启动中没有出现 `InvalidInjectionException`、`MixinApplyError`、`NoSuchMethodError` 或目标类缺失报错；它们只是目标类尚未被类加载器加载。
- 后续若在正常玩法中触发上述路径，Mixin 会在目标类首次加载时应用；若那时出现注入错误，再按失败处理并记录完整日志。
- 本轮没有使用 `/summon`、`/give`、`/setblock`、`/damage` 或改存档的方式强行触发。
