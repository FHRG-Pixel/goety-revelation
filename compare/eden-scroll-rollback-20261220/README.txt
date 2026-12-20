eden_scroll 图标回滚（2026-12-20，方案 B）
================================================

一、本目录内容
- eden_scroll.png.orig-126B
  回滚前工作区里的「原作空图」，即 2026-12-20 方案 A 用原作字节替换后得到的文件。
  16×16 / 126 B / SHA-256 5016a323018f09e292165ad5392d82dcbad5e79c2b6b93aff3322dffff80b309
  256 个像素 RGBA 全为 0（非透明像素 0，最大 alpha 0），整张全透明。
- SHA256SUMS.txt：上述文件的校验值。

二、回滚目标（移植端自绘）
- 路径：src/main/resources/assets/goety_revelation/textures/item/research/eden_scroll.png
- 16×16 / 220 B / SHA-256 a2e82457f572daa91561a20abddf17dd2f4c042814c2497fc54be4e8723ebd65
- 来源：compare/item-icons-20261220/eden_scroll.png.orig（替换前的移植端旧图，本项目自绘，原作两个 jar 中无同哈希文件）

三、为什么回滚（静态核查结论）
1. 原作 models/item/eden_scroll.json 只有 layer0，指向 textures/item/research/eden_scroll；
   Fix jar 不覆盖该模型与贴图，全 jar 无第二张 eden 物品贴图 —— 基准没找错。
2. 原作这张 16×16 解码后 256 px 全透明（RGBA 全 0），即「空底图」。
3. 原作可见效果来自 EndingLibrary：EdenResearchScrollItem implements IDragonLightRendererItem，
   enableDragonLightRenderer 恒 true，起止色 #907F8492 → #00B6B6B6（灰银渐隐）；
   该接口也被贴图可见的 SpiderDarkmageArmor / SpectreDarkmageArmor 实现，属叠加光晕，不是贴图来源。
4. 对照：GodForgingResearchScrollItem 不实现龙光接口，其贴图 347 B / 138 个不透明像素，可见。
5. 结论：原作是「空底图 + 龙光」；移植端无 EndingLibrary，用自绘卷轴作可见载体，属有意补绘。
   照抄空图会让该物品在背包 / JEI / 创造栏里没有任何可辨画稿（已实机观测到）。

四、补丁
- /trae/shared/agv2_ecdfbb57785c50e5c24b355938a2996901509d84/eden-scroll-rollback/eden-scroll-rollback.patch
- SHA-256 2af5e04f42b0680f35466e19c3835bcce0720861013962bf4620b81203161668，12 行，1 个二进制 PNG
- 在含 126 B 空图的树（HEAD 快照）上 git apply --check 通过；apply 后文件回到 220 B / a2e82457…3ebd65

五、回滚方法（手工）
cp compare/item-icons-20261220/eden_scroll.png.orig \
   src/main/resources/assets/goety_revelation/textures/item/research/eden_scroll.png

六、未验 / 待办
- 未构建、未启动游戏；背包 / JEI / 创造栏 / 手持观感待实机截图。
- 独立待办（非本轮修复项，见审计报告 7.2 #17）：ClientSetup#registerItemDecorations 已为 EDEN_SCROLL
  注册 EdenScrollGlowDecorator，静态上 GUI 应有洋红脉动光环；实机在空底图状态下未见光环，
  现象与静态预期矛盾。另：装饰器配色为洋红 #FF4FD8 系，原作龙光为灰银 #907F8492 → #00B6B6B6。
