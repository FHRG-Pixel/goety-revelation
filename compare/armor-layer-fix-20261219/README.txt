护甲层贴图对齐 —— 备份与分析记录（2026-12-19）
=================================================

一、本轮实际改动（仅 2 个文件，纯贴图替换，无代码/UV 改动）
  src/main/resources/assets/goety_revelation/textures/models/armor/spectre_darkmage_armor_layer_1.png
  src/main/resources/assets/goety_revelation/textures/models/armor/spectre_darkmage_armor_layer_2.png

二、未改动（分析结论：不可见差异）
  apocalyptium_armor_layer_1/2.png —— 见第四节，双方都不采样这两张，保持原样。

三、备份文件与哈希
  spectre_darkmage_armor_layer_1.port-64x32.png      改前移植端 c1fe6b4d6a85519d… / 499 B
  spectre_darkmage_armor_layer_2.port-64x32.png      改前移植端 70346ab590f7ff52… / 302 B
  apocalyptium_armor_layer_1.port-64x32.png          移植端 d2cf9f5e0ad85a7c… / 498 B
  apocalyptium_armor_layer_2.port-64x32.png          移植端 d027fe8f444edd3c… / 302 B
  spectre_darkmage_armor_layer_1.original-64x32.png  原作 85952565b72fc132… / 704 B
  spectre_darkmage_armor_layer_2.original-64x32.png  原作 4b993bce51418d39… / 488 B
  new_apocalyptium_armor_layer_1.original-64x64.png  原作 cbc12dd9e56f3b4d… / 2233 B / 64x64
  new_apocalyptium_armor_layer_2.original-64x64.png  原作 c74c5483096773e4… / 971 B / 64x64
  完整哈希见 SHA256SUMS.txt。

四、关键分析

1) 原作如何渲染这两套护甲
  - 天启（Apocalyptium）：物品 ApocalyptiumArmor#getArmorTexture 返回
    textures/models/armor/apocalyptium_custom.png（128x64，转化态走 transform/ 子目录），
    配合自定义模型（Fix: ApocalyptiumArmorModel/Geometry/CapeRenderer，移植端同名类，
    LayerDefinition.create(mesh, 128, 64)）。
    因此原版 ArmorMaterial.Layer 的 new_apocalyptium_armor_layer_1/2.png 在双方都不被采样。
    移植端 apocalyptium_custom.png 与原作逐字节相同（3e8dce8e…），即天启护甲画面本就一致。
  - 幽魂暗法师（Spectre Darkmage）：DarkmageArmorItem#getArmorTexture 对 SPECTRE_DARKMAGE
    返回 null，走原版 ArmorMaterial.Layer → spectre_darkmage_armor_layer_1/2.png 是真正可见的贴图。
  - 结论：只有幽魂暗法师是"纯贴图差异"，天启是"层贴图死资源"。

2) 64x64 的语义（回答"两套 64x32 叠在一张"的疑问）
  new_apocalyptium_armor_layer_1.png 下半张确有像素（top32=815 / bot32=309 不透明），
  但 1.20.1 与 1.21.1 的 HumanoidModel UV 空间都固定为 64x32，只覆盖 y=0..31；
  且天启套装根本不走原版 Layer。所以下半张属于画布余量，不是被 UV 使用的第二套层。
  即使把 64x64 整张替换进去，原版路径也只会采到上半张 —— 但因为该路径本就不执行，画面不会变。

3) 移植端差异性质
  - 幽魂暗法师层：形状与配色都不同（移植端是淡紫重绘，原作是冷灰+品红点缀），
    差异像素 17.2% / 9.0%，且移植端 bbox 从 y=8 起（原作 y=16），头盔区整体上移 8 像素。
  - 天启层：移植端 64x32 淡紫重绘，与原作 64x64 上半张差 40.9% / 13.7%，但该贴图无人采样。

五、回滚
  把对应 *.port-64x32.png 覆盖回 src/main/resources/assets/goety_revelation/textures/models/armor/
  的原文件名即可（天启两张本轮未改，无需回滚）。
