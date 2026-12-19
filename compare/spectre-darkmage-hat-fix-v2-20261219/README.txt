幽魂暗法师头盔 v2 修复记录（2026-12-19）
==========================================

一、两个根因
  1) 崩溃：SpectreDarkmageArmorClient 对非 HEAD 返回 null。NeoForge 21.1.268 的
     IClientItemExtensions.getGenericArmorModel 会把 getHumanoidArmorModel 的返回值
     无条件交给 ClientHooks.copyModelProperties -> HumanoidModel.copyPropertiesTo，
     null 直接 NPE（"Cannot assign field attackTime because p_102625_ is null"）。
  2) 帽子几何：原作 LayerDefinition.create(mesh, 100, 100)，UV 空间是 100×100，
     不是 64×64。字节码尾部为 bipush 0x64(100) / bipush 0x64(100)。
     v1 误按 64×64 声明，全部 texOffs 被缩到 64%，帽檐 bottom 的 texOffs(0,64)
     的 v 正好 = 1.0 落到 64 高贴图外 -> 整块透明，只剩 top/core/top_top/hat4 的小块，
     表现为"小紫色帽顶 + 灰色杆子"。

二、v1 误判原因（已修正）
  第一版反汇编器的 opcode 长度表把 0xb2..0xb8（getstatic/invoke*）当成 2 字节，
  实际 3 字节，导致后续偏移逐条漂移，把 create() 的两个 0x64(100) 读成了 0x40(64)。
  修正长度表后重新反汇编，代码在 285 字节处 areturn 对齐，确认 100×100。

三、本次改动（仅 2 个文件）
  SpectreDarkmageArmorClient.java
    - 非 HEAD 槽：return null  ->  return original
    - HEAD：bakeLayer 返回 null 时回退 original
  SpectreDarkmageHatModel.java
    - LayerDefinition.create(mesh, 64, 64)  ->  create(mesh, 100, 100)
    - 同步注释（UV 空间 100×100，贴图文件 64×64 按 64% 采样）
  未改动：胸/腿/靴的 64×32 贴图、天启任何文件、其余 5 个文件。

四、100×100 空间在 64×64 贴图上的实际落点
  bottom   texOffs(0,64)  -> 行 ~41.0（贴图 40..56 的宽横带 = 帽檐）
  top      texOffs(3,22)  -> 列 ~1.9 / 行 ~14.1
  core     texOffs(0,51)  -> 行 ~32.6
  top_top  texOffs(0,37)  -> 行 ~23.7
  hat4     texOffs(22,37) -> 列 ~14.1 / 行 ~23.7

五、备份（v1，即改动前）
  SpectreDarkmageHatModel.java.v1    623923099af646a9d79e174bb4443f89062107c93896c41600e0043b25672a37
  SpectreDarkmageArmorClient.java.v1  a20ec4096cae13d5f13fd3ca426b3914b8a0bf7003b7adec0f11185d900f362c

六、回滚
  用 *.v1 覆盖回 src/main/java/com/goetyrevelation/client/model/armor/ 下的同名文件。
