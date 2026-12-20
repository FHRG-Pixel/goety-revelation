6 张物品图标 · 方案 A 执行记录（2026-12-20）
==========================================

方案 A：保持移植端现有路径，只替换文件内容，未改任何 models/item/*.json。

一、5 张替换（原作字节 → 移植端路径）

| 移植端路径（goety_revelation:textures/…） | 原作来源（主 jar assets/goety_revelation/textures/…） | 字节 | 尺寸 |
|---|---|---|---|
| item/eternal_watch.png | item/curio/eternal_watch.png | 526 | 16x16 |
| item/broken_ender_keeper.png | item/combat/broken_ender_keeper.png | 477 | 16x16 |
| item/eerie_axe.png | item/tool/eerie_axe.png | 509 | 16x16 |
| item/the_needle.png | item/curio/needle.png（原作文件名 needle.png） | 449 | 16x16 |
| item/research/eden_scroll.png | item/research/eden_scroll.png | 126 | 16x16 |

二、SHA-256（旧 → 新）

eternal_watch.png
  旧 289c0b73b22f011b414f568b086ff0de6eb8b61a41973ab8a6628549c4d6286d
  新 de65e3dd7d977ccf1a62026f43a84d3ed9f401b1b4196196e6ff65df4875c372
broken_ender_keeper.png
  旧 2ca61368cfdc0354fd09f5b7c845b68ec3de4a64c5b42d22bb84c9b1feb2f40c
  新 984dd95ec1cbfd820082105ca9c7d5782b48521047b7958238ab4f642bb22355
eerie_axe.png
  旧 08f59fb8d3b8cef59c9f5345feb4b7d5380dc981994237db42b29c8951df1ebc
  新 ffe5dc20022d5ba712e317eb2e9afe118d7a5279c49c7fab6e4523cb0ce6568c
the_needle.png
  旧 e24341ed142af42fd56b5a6c71b920d9c4d1a8f3ecdd57adc8a2dff745620e7c
  新 1e6ef57703f2ad2bde5328c20e82f582ad47ce6f396c0b903b91db7bfb619c1f
eden_scroll.png
  旧 a2e82457f572daa91561a20abddf17dd2f4c042814c2497fc54be4e8723ebd65
  新 5016a323018f09e292165ad5392d82dcbad5e79c2b6b93aff3322dffff80b309

三、未改动
item/research/god_forging_scroll.png —— 与原作同路径文件逐字节相同
（ccb3372e482a3034…），本次不动。

四、尺寸确认
原作这 5 张全部为 16x16，替换后尺寸与原移植端一致，无尺寸变化。
（原作另有 curio/god_forging_scroll.png 453B，属未被模型引用的死资源，未采用。）

五、补丁
/trae/shared/agv2_ecdfbb57785c50e5c24b355938a2996901509d84/item-icons-fix/item-icons-fix.patch
SHA-256 f9239deb251516094213e67575ae676be7b36808bce3e141d7c0ea1db05f0371
96 行 / 5 个二进制 PNG（git diff --binary）
在干净 HEAD 树上 git apply --check 通过；apply 后 5 个文件哈希与本工作区一致。

六、备份与回滚
备份：本目录 *.orig（SHA256SUMS.txt 记录旧哈希）
回滚：cp *.orig 回 src/main/resources/assets/goety_revelation/textures/item/ 对应路径。

七、未验
未构建、未启动游戏；背包 / JEI / 创造栏 / 手持视图的实际观感未看。
