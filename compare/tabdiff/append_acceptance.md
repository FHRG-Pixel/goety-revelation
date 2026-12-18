
## 创造模式标签页验收（2026-11-16）

**范围**：只改创造页归属（`ModCreativeTabs`、`GoetyRevelation` 各一处），未改数据/配方/渲染/存档。

**改了什么**
- 启示录页补 23 项原缺条目（按原作锚点插入）、补 5 个 `EquipmentAppearance` 转化态栈；`revelation` 去重为 1 条；摘除 `halo_of_the_end`、`mystery_fragment`、`random_display`、`puzzle_display`（原作 `@Self` 刻意不进页）。
- `apostle_servant_spawn_egg` 从启示录页移到 Goety `SERVANT_TAB`，做法是 NeoForge `BuildCreativeModeTabContentsEvent`（等价原作 `ModCreativeTabMixin`）。
- 保留：`apocalypse_crystal`、`gungnir_transformed`、`blessing_scroll`、`apollyon_staff`。
- 页内 accept 数：60 → 87 → **82**（含 5 条 `accept(ItemStack)` 转化态）。

**有意不搬的 14 条 goety 条目**：黑书、女巫酿 + 12 把 Goety 法杖。理由：非启示录内容、1.21 Goety 已有自己的页、重复收录会出现两份同名入口；原作塞进启示录页只是 1.20.1 的展示排序权宜。

**构建**
- jar 16,262,577 字节；SHA1 `E5DFC64EBBFECCDE25E37640C201943116D06E09`；SHA-256 `548A2F93F14F7DBFB3F706126768DF25253C7DEB1E98047AA36A0BDEF5A43E1D`
- 已覆盖 `1.21.1-NeoForge_21.1.265/mods/goety-revelation-0.1.0.jar`。

**实机证据**（`1.21.1-NeoForge_21.1.265/screenshots/`）
- `2026-11-16_01.21.07.png` / `01.21.37.png` / `01.21.56.png`：启示录页首屏 / 下滚 / 到底。
- `2026-11-16_01.32.38.png`：标签条 1/3 页。
- `2026-11-16_01.34.46.png`：悬停「蜘蛛头盔」tooltip（+2 护甲、+2 韧性、+10% 击退抗性），证明新补条目已入页。

**未闭环项**
- Goety 仆从页截图未取得：该客户端在本会话下对合成鼠标按键无响应（仅悬停/滚轮/键盘有效，标签翻页箭头除外）。使徒蛋归属以字节码为证：全 jar 仅一处 `SERVANT_TAB` 注入，启示录页 accept 序列已无该条目。
- 清单②里保留的 4 个「移植多出」物品（`apocalypse_crystal`、`gungnir_transformed`、`blessing_scroll`、`apollyon_staff`）仍按用户口径保留，未做原作者语义对齐。
- 验证用世界 `tabcheck`（创造）为本次新建；既有存档未动。
