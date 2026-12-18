# W4 客户端待办（需客户端实机）

服务端已确认：

- 教堂可在候选区块自然生成（45 个 `church_*` 容器）。
- 教堂 `/place` 可装配，祭坛/箱子/围栏 3 点命中。
- 霜原可定位、可生成（24 个 `frostyard` 容器）。
- `church_supplies/materials/bonus` 与 `frostyard` 战利品表均可解析。

未验：

- 教堂入口外观与可达性。
- 霜原 6×6 切片接缝、地形融合、光照。
- `find_the_frostyard` 进度触发。
- 客户端结构边界/渲染表现。

## 前置

- 客户端 1.21.1 + NeoForge 21.1.265
- 修复后 jar（SHA-256 `32779cb919fe61c8b7418e1300a01fa46973898e5c6c167987f05dbb00eb363f`）+ Goety 3.2.3 + Curios 9.5.1
- 独立测试存档，进入前备份；不要复用 W4 服务端世界
- 创造模式仅用于传送/观察；不要用 `/give` 或 `/setblock` 改变生存状态

## 教堂

1. 进入下界，使用服务端已找到的候选坐标或创造模式飞行寻找教堂；记录实际坐标。
2. 从入口进入，确认：
   - 入口没有被 netherrack 完全封死；
   - 进入后能到达祭坛与至少一个箱子；
   - 结构没有明显缺块/切片接缝。
3. 打开箱子，确认容器 GUI 可开、战利品非空；记录战利品表/物品。
4. 截图：入口、祭坛、箱子 GUI、结构全景。

## 霜原

1. 前往 `[-4576, ~, -7504]` 附近（或服务端 locate 坐标）。
2. 观察 6×6 切片边界：
   - 冰面/墙体是否连续；
   - 是否有整块缺失、错位、地形穿插；
   - 光照/雾是否异常。
3. 进入结构，确认 `find_the_frostyard` 进度是否授予：
   ```mcfunction
   /advancement get @s only goety_revelation:find_the_frostyard
   ```
4. 打开至少一个 `goety_revelation:chests/frostyard` 容器，确认 GUI 可用、战利品非空。
5. 截图/短视频：切片接缝、入口、容器、进度提示。

## 证据落盘

`compare/accept_20261218/w4_worldgen/evidence/`

建议命名：

```text
w4_client_<日期>_church_entrance.png
w4_client_<日期>_church_altar.png
w4_client_<日期>_church_chest.png
w4_client_<日期>_frostyard_seam.png
w4_client_<日期>_frostyard_advancement.png
w4_client_<日期>_client.log
```

客户端补齐后，W4 才能从“服务端部分通过、教堂 locate 失败”改为最终结论；教堂 `/locate` 修复仍需先在服务端复测。
