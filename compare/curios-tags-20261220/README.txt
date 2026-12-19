Curios 标签修复（2026-12-20）
============================

一、槽位常量核对（第 1 步，结论：无冲突，不需要改代码）

原作 Fix（1.20.1）各饰品类内的槽位常量：
  OdamaneHalo         head      （canEquip 有）
  DimensionalWill     back
  EternalWatch        necklace
  TheNeedle           hands     （canEquip 有）
  GoldFeather         charm
  AmuletOfSlime       charm
  SoulOfObsidian      charm
  IceCharm            charm

移植端现状：除 OdamaneHaloItem（SLOT="head"）与 BlessingScrollItem（SLOT="scroll"）外，
其余 7 件均未声明槽位常量，也没有按槽位限制的 canEquip（AmuletOfSlime/IceCharm 的
canEquip 恒 true）。1.21.1 Curios 的槽位判定由 data/curios/tags/item/*.json 的
curios:tag 校验器负责，因此**只需补标签，不需要改 Java**。

二、7 个标签文件：原作 vs 移植端

原作 Fix data/curios/tags/items/*.json（1.20.1 复数目录）：
  back.json     [dimensional_will]
  body.json     [apollyon_robe]
  charm.json    [gold_feather, amulet_of_slime, soul_of_obsidian, ice_charm]
  hands.json    [the_needle]
  head.json     [halo_of_the_end, apollyon_hat]
  necklace.json [eternal_watch]
  scroll.json   [{id: blessing_scroll, required: false}]
另：主线 jar 的 head.json 还有 [ascension_halo, broken_halo, apollyon_hat]，
两份 replace:false 合并后 head = ascension_halo / broken_halo / apollyon_hat / halo_of_the_end。

移植端改动：
  back.json     新增
  hands.json    新增
  necklace.json 新增
  head.json     追加 halo_of_the_end（保留主线 3 项）
  charm.json    移除 dimensional_will / eternal_watch / the_needle
  body.json     不变
  scroll.json   不变（字符串写法与对象写法等价，不改）

三、备份（改动前）compare/curios-tags-20261220/
  body.json.orig   ae6ae8c9f4dab258a4952aadca72b2456295b765524d6fb2e6e3ff7a9aa9a2c3
  charm.json.orig  9a829362a81a7957e9bc089baf8bb2d58ef79d1f9d318e27e3d0702de5681687
  head.json.orig   a3f8091b10c49201f554bc85ab82bc84412ce3d773bb1b15c614020feae96dee
  scroll.json.orig 5f33133d15eac0093c42be7b4555eaf14425e14d344857f53e4a7b3b146ca52a
（back/hands/necklace 改动前不存在，无备份）

四、改动后哈希
  back.json     a55a49fc4d1804db0e9e22f32a99a4da6847eee0797873a62237644dc2129e18
  body.json     ae6ae8c9f4dab258a4952aadca72b2456295b765524d6fb2e6e3ff7a9aa9a2c3（未变）
  charm.json    43b714cffd1c6ebc25a3bcd62ec0adfd3e2a540aacee7c3664b28e6707dc79d4
  hands.json    398514b352d6a2ba9fed494b52ed8907efd98f90fe7999ce4aaff916daa6a8bc
  head.json     d4c226c0ef6fd68e4958c72530d9799185bb685149d1d5dad3b1b050b5fe9890
  necklace.json 30732b5d200eda9d01d1ca957e59c5dadba025906adada0687f35cd55a78fc08
  scroll.json   5f33133d15eac0093c42be7b4555eaf14425e14d344857f53e4a7b3b146ca52a（未变）

五、补丁
共享盘：/trae/shared/agv2_ecdfbb57785c50e5c24b355938a2996901509d84/curios-tags-fix/curios-tags-fix.patch
SHA-256 1ef67c469086691e2dde633aa0328175d45d5f190b728fa43f8d07c804fba264
63 行 / 5 文件 / +20 -4；在 HEAD 干净树上 git apply --check 通过，apply 后 7 个文件哈希与工作区一致。

六、回滚
用 *.orig 覆盖回 src/main/resources/data/curios/tags/item/，并删除新增的 back/hands/necklace.json。

七、未验
未构建、未启动游戏；「终末之环可入 head 槽 / JEI 第二态 / 时间停滞 / back-hands-necklace 槽可用」
均需实机确认。
