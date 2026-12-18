# W9 客户端待办（需客户端实机）

服务端已确认：

- 数据包装载与 `/reload` 无解析错误。
- 4 个 damage_type 全部生效。
- 36 张无条件 loot table 全部解析执行；2 张 `farmersdelight` 条件表按预期跳过。
- 教堂 `/locate` 修复后可用（`[656, ~, 656]`，1985 ms）。
- 条件加载链路可用（基础 2995 / Tetra 3025 recipes，无错误）。

未验、需客户端/玩家：

## 1. 配方

- 117 条 recipe 的 `/recipe give @s` 逐条成功性。
- 至少 3 条 GUI 合成：
  - 普通工作台配方 1 条；
  - 仪式/锻造/转化配方 1 条；
  - Tetra 或 Patchouli 相关 1 条（按实际可选 mod）。
- 必须 GUI 放料；不能用 `/data modify`/`item replace` 硬塞。
- 记录材料消耗、产物 NBT、截图。

## 2. 进度

- 25 条 advancement 逐条：
  ```mcfunction
  /advancement grant @s only goety_revelation:<id>
  /advancement get @s
  /advancement revoke @s only goety_revelation:<id>
  ```
- 期望 25 条全部成功、可读；记录聊天栏输出。

## 3. 标签

```mcfunction
/give @p goety_revelation:revelation
/clear @p #goety_revelation:invulnerable_item 0
/give @p goety_revelation:gungnir
/clear @p #c:tools/tridents 0
```

- 记录实际计数；不凭记忆判错。
- 结束后清理测试物品。

## 4. weapon_attributes / jukebox / enchantment / curios

- `weapon_attributes` 3 条：实际武器攻速；需要 Better Combat 等消费端，未装则只记“装载通过”。
- `jukebox_song` 4 条：唱片机播放，确认曲目/时长/停止。
- `enchantment` 1 条：附魔台/铁砧行为。
- `curios` 2 条：对应槽位可放/可移除；服务端仅记录 Curios 11 slots / 2 entities。

## 5. 结构外观

- 教堂入口/祭坛/箱子；
- 霜原 6×6 切片接缝、地形融合、光照；
- `find_the_frostyard` 进度触发；
- 与 W4 客户端待办合并执行。

## 证据落盘

`compare/accept_20261218/w9_data_driven/evidence/`

建议命名：

```text
w9_client_<日期>_recipe_gui_1.png
w9_client_<日期>_recipe_gui_2.png
w9_client_<日期>_advancement.txt
w9_client_<日期>_tags.txt
w9_client_<日期>_jukebox.mp4
w9_client_<日期>_curios.png
w9_client_<日期>_client.log
```

客户端补齐后，W9 才能从“服务端部分通过”改为最终结论；GUI/进度/标签未验证不能算通过。
