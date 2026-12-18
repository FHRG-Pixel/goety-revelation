# W2 客户端待办（需客户端实机）

服务端已确认的组件 ID：

```text
goetyrevelation:gr_spectre
goetyrevelation:gr_spider
```

## 前置

- 客户端实例：Minecraft 1.21.1 + NeoForge 21.1.265
- 安装修复后 jar `goety-revelation-0.1.0.jar`（SHA-256 `32779cb919fe61c8b7418e1300a01fa46973898e5c6c167987f05dbb00eb363f`）
- 安装 Goety 3.2.3、Curios 9.5.1
- 使用独立测试存档，进入前备份；本用例只做 tooltip 与枚举数量，不召唤 Boss

## 步骤

1. 进入创造模式测试存档，执行：

   ```mcfunction
   /give @p goety_revelation:spectre_whip
   /give @p goety_revelation:venomous_spider_whip
   ```

2. 分别悬停查看两把鞭的名称颜色，截图（含物品栏与 tooltip）。
3. 用取色工具读取名称文字颜色，记录 RGB/HEX。
4. 检查是否出现原版 `EPIC` 紫色（约 `#A335EE`）而不是自定义色。
5. 记录客户端 `Rarity.values().length`：
   - 若有现成调试入口，直接记录；
   - 若没有，不要为此改模组代码；可从客户端日志/崩溃报告/调试模组读取，或明确记录“未获取”。
6. 退出存档，保留截图与客户端日志。

## 预期

| 物品 | 预期名称颜色 | 允许偏差 |
|---|---|---|
| `goety_revelation:spectre_whip` | `#8EC5FC`（RGB 143,197,252） | 渲染抗锯齿少量偏差 |
| `goety_revelation:venomous_spider_whip` | `#6F4853`（RGB 111,72,83） | 渲染抗锯齿少量偏差 |

## 判定

- 两把鞭名称均为自定义色、且不是 `EPIC` 紫色：客户端颜色项通过。
- 任一显示为原版稀有度颜色、或颜色明显不符：失败，保留截图与客户端日志，回退基线 jar 复测。
- 客户端枚举数量只记录，不因与服务端数量不同直接判失败；若数量差异导致组件 ID 丢失或 tooltip 异常，再按失败处理。

## 证据落盘

`compare/accept_20261218/w2_rarity/evidence/`

建议命名：

```text
w2_client_<日期>_spectre_tooltip.png
w2_client_<日期>_spider_tooltip.png
w2_client_<日期>_rarity_count.txt
w2_client_<日期>_client.log
```

本轮服务端证据已在同目录；客户端截图补齐后，W2 才能从“服务端通过”改为“整体通过”。
