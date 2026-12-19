幽魂暗法师头盔模型移植 —— 备份与对照记录（2026-12-19）
==========================================================

一、改动文件
  新增 src/main/java/com/goetyrevelation/client/model/armor/SpectreDarkmageHatModel.java
  新增 src/main/java/com/goetyrevelation/client/model/armor/SpectreDarkmageArmorClient.java
  新增 src/main/java/com/goetyrevelation/mixin/ModelPartAccessor.java
  新增 src/main/resources/assets/goety_revelation/textures/models/armor/spectre_darkmage_hat.png
  修改 src/main/java/com/goetyrevelation/item/DarkmageArmorItem.java   （HEAD 槽分支）
  修改 src/main/java/com/goetyrevelation/client/ClientSetup.java       （2 个图层注册 + 4 件物品注册 + clearModel）
  修改 src/main/resources/goetyrevelation.mixins.json                  （client 数组 17 → 18，新增 ModelPartAccessor）

二、备份（改前）
  ClientSetup.java.orig             c17a7a8d01b2b044198df02cf9740b60ab5f9c82841db0c4aa3ff8cd190d15db
  DarkmageArmorItem.java.orig       dda0dc2f0508f53b9e909572d8ca146ec344450b4ba68789ca848824c3c2bc7a
  goetyrevelation.mixins.json.orig  52187a74aa88630db29214da134b6c122606be4253c3fbf2a5c801a490e71128
  新增文件为纯新增，无改前版本可备份。

三、新增贴图（原作原封复制）
  spectre_darkmage_hat.png  64×64 / 940 B / 7924ac9e8a9e62e6a76fa1e0bbf9eff3ad026a8b883233f8ad358aee06931839
  来源：GoetyRevelation-2.3.6.jar assets/goety_revelation/textures/models/armor/spectre_darkmage_hat.png

四、部件 / UV 对照（全部取自 Fix 4.9 SpectreDarkmageHatModel#createHatLayer 字节码）
  父节点 hat2(0,0,0)
    bottom  texOffs(0,64)   box(-7, -8.55, -7, 14,1,14)      膨胀(1,0,1)   pose offset(0,0,0)
    top     texOffs(3,22)   box(-2.5368,-11.3879,-2.5669, 5,4,5) 膨胀0     pose offsetAndRotation(0,0,0, -0.0524,0,0.0262)
      core      texOffs(0,51)  box(-0.9368,-12.8879,-3.4669, 2,4,2)  膨胀0   pose offset(0,0,0)
      top_top   texOffs(0,37)  box(-2.5168,-14.879,-3.0064, 4,4,4)   膨胀0   pose offsetAndRotation(0,0,0, -0.1047,0,0.0524)
        hat4      texOffs(22,37) box(-2.4662,-16.1457,-4.3375, 1,2,1) 膨胀0.25 pose offsetAndRotation(0,0,0, -0.2094,0,0.1047)
  LayerDefinition.create(mesh, 64, 64)

五、prepare 逻辑（字节码还原）
  hat2.copyFrom(original.getHead())
  offset = -(cube.maxX - cube.minX - 8.0F)   // 遍历头部 cubes
  若 original 为 VillagerArmorModel → offset = -2.0F
  若 entity 为 Player → offset -= 1.0F
  top / bottom 的 initialPose 以 offset 替换 Y 分量后 loadPose

六、已知与原作的实现差异
  1) 原作用 bodyParts()->[hat] / headParts()->[] 只渲染帽子子树；移植端改覆写 renderToBuffer 直接画 hat2 子树。
     视觉等价，但跳过了 HumanoidModel 对幼年实体的 0.5 缩放处理。
  2) 原作 instanceof com.Polarice3.Goety.client.render.model.VillagerArmorModel；
     移植端改为类名 endsWith("VillagerArmorModel") 等价判断，避免硬链接 Goety 客户端包。
  3) 原作用 endinglib AccessorModelPart 读 cubes；移植端新增 ModelPartAccessor mixin。

七、回滚
  覆盖回 *.orig 三个文件，删除第四节所列 4 个新增文件即可。
