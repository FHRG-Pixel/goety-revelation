幽魂暗法师头盔 v3 订正记录（2026-12-20）
==========================================

一、v2 的错误结论已撤回
  v2 声称 LayerDefinition.create(mesh, 100, 100)，**错误**。
  真实字节码：createHatLayer 共 286 字节，末尾 16 字节为
    00 71 b6 00 53 3a 08 2b 10 40 10 40 b8 00 87 b0
  即 aload_1 / bipush 64(0x40) / bipush 64(0x40) / invokestatic create / areturn。
  => LayerDefinition.create(mesh, 64, 64)。
  （v2 把操作码 0x10 后面的十进制立即数 64 误当成十六进制字面量 0x64=100。）

二、真正的错：4 处 texOffs 的 v 全部读偏
  以 286 字节对齐重解后（每条 ldc/bipush 均解析为实际常量）：

  部件      texOffs    box(x,y,z,w,h,d)                    deform      pose
  bottom    (0,40)     -7, -8.55, -7, 14,1,14              (1,0,1)     offset(0,0,0)
  top       (3,16)     -2.5368,-11.3879,-2.5669, 5,4,5      0           offsetAndRotation(0,0,0,-0.0524,0,0.0262)
  core      (0,33)     -0.9368,-12.8879,-3.4669, 2,4,2      0           offset(0,0,0)
  top_top   (0,25)     -2.5168,-14.879,-3.0064, 4,4,4       0           offsetAndRotation(0,0,0,-0.1047,0,0.0524)
  hat4      (16,25)    -2.4662,-16.1457,-4.3375, 1,2,1      0.25        offsetAndRotation(0,0,0,-0.2094,0,0.1047)

  v1/v2 的旧值：(0,64) (3,22) (0,51) (0,37) (22,37) —— 全部偏移错误。

三、小帽 / 无帽檐 / 悬空的成因
  - 帽檐 bottom 旧 texOffs(0,64) 在 64 高贴图上 v = 1.0，落在贴图外 -> 整块透明；
    修正为 (0,40) 后正好对上贴图 40~56 行的宽横带（56×15 的 box UV 展开）。
  - 旧 top(3,22)/core(0,51)/top_top(0,37) 采到错行，只剩 5 宽的 top 与细条 core；
    5/8 ≈ 0.6 头宽，即"约头宽一半"的小帽。
  - 帽檐消失后，可见轮廓只剩帽顶，看起来悬在头顶；prepare 的 offset 再把 top/bottom
    整体上移 1~3 像素，于是出现"缝"。

四、原作渲染入口（回答"是否 override renderToBuffer"）
  - 原作**没有** override renderToBuffer；
  - 覆写的是 bodyParts() = ImmutableList.of(this.hat)（hat2 子树），
    headParts() = ImmutableList.of()（空）；
  - 移植端按本工程既有写法覆写 renderToBuffer 只画 hat2，可见结果等价，
    差异仅在幼年实体的 0.5 缩放（未处理）。

五、v3 改动
  SpectreDarkmageHatModel.java
    - createHatLayer 的 5 处 texOffs 订正为 (0,40)/(3,16)/(0,33)/(0,25)/(16,25)
    - LayerDefinition.create 由 100,100 改回 64,64
    - 移除 v1/v2 里自行添加的空 setupAnim（原作只有泛型桥接方法，没有该覆写）
    - 注释改为正确的 UV 空间与部件表
  ClientSetup.java
    - 幽魂暗法师只给 SPECTRE_DARKMAGE_HELMET 注册 IClientItemExtensions，
      胸/腿/靴不再注册（它们的 64×32 贴图由 ArmorMaterial.Layer 解析，不需要扩展），
      非 HEAD 槽从此不会被调用。

六、注册面审计（全仓）
  ApocalyptiumArmorClient.INSTANCE    -> 4 件天启护甲，所有槽返回已 prepare 的模型
  SpiderArmorClient.SPIDER            -> 4 件蜘蛛护甲，返回模型
  SpiderArmorClient.DARKMAGE          -> 4 件蜘蛛暗法师，返回模型
  SpectreDarkmageArmorClient.INSTANCE -> 仅 SPECTRE_DARKMAGE_HELMET（v3 起）
  3 个匿名 IClientItemExtensions       -> BowOfRevelation / Gungnir / KeeperSword，
                                         非护甲，不实现 getHumanoidArmorModel
  结论：v3 之后全仓不存在会返回 null 的 getHumanoidArmorModel 路径；
        SpectreDarkmageArmorClient 仍保留 slot != HEAD -> return original 作为二重防御。

七、备份（v2，即改动前）
  ClientSetup.java.v2                 1adcd62b433e9675825db4c8af96c5e65130da696b0d418c1399516060aa4d12
  SpectreDarkmageHatModel.java.v2     3211842abc35f412707b05942d4713e68061a6feb6b9d0e2e40ec9585ac8d154
  SpectreDarkmageArmorClient.java.v2  0b6c247109f52d66a90ff2dc811a775ee84178b813702e3f9e19e1953554ef06

八、回滚
  用 *.v2 覆盖回 src/main/java/com/goetyrevelation/(client|client/model/armor)/ 下的同名文件。
