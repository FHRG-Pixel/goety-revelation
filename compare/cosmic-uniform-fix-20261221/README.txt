cosmic.json uniform 类型修复（方案 B，2026-12-21）
====================================================

根因（静态已定）
  shaders/core/cosmic.json 里 12 条 uniform 写成了 "type": "vec4"，而 1.21.1 原版
  只接受 int / float / matrix4x4（客户端 jar 全量扫描：float 63、matrix4x4 64、int 36、vec4 0）。
  非 float 类型在 com.mojang.blaze3d.shaders.Uniform 构造时只分配 intValues、floatValues 置 null，
  于是 NetherStarShaders.bindCosmicSamplers 第 181 行 uv.set(float[4]) 抛
  NullPointerException: "this.floatValues" is null（崩溃报告 20 / 21 同一处）。

备份
  compare/cosmic-uniform-fix-20261221/cosmic.json.orig
    SHA-256 feac43155d89c99646f035de588e1289bea2fcb8f705839b4fe7b1dc30a76485  (54 行)

改后
  src/main/resources/assets/goety_revelation/shaders/core/cosmic.json
    SHA-256 4ed7dc1d9ea47493c57375ac36c484619431b36670927feb66b5951187a0b3d1  (54 行)

改动明细（只改这一个文件，Java / cosmic.fsh / cosmic.vsh 未动）
  1. "type": "vec4" -> "type": "float"，共 12 处，count 保持 4：
     ColorModulator、FogColor、cosmicuvs、cosmicuvs1 … cosmicuvs9
  2. cosmicuvs … cosmicuvs9（10 条）的 values： [ 0.0] -> [ 0.0, 0.0, 0.0, 0.0 ]
  3. ColorModulator 的默认值保持 [ 1.0, 1.0, 1.0, 1.0 ]（对齐原版 position_tex_color.json）
  4. FogColor 默认值保持 [ 0.0, 0.0, 0.0, 0.0 ]

自检（已执行）
  - 全文件不再出现 "vec4"                                  ✓
  - 23 条 uniform 的 count 与 values 长度逐条一致            ✓
    类型集合仅 {int, float, matrix4x4}                      ✓
  - samplers 11 条与 cosmic.fsh 的 11 条 uniform sampler2D 逐条同名同序 ✓
    Sampler0、CosmicSampler0 … CosmicSampler9
  - JSON 可解析（python json.loads）

补丁
  共享盘：/trae/shared/agv2_ecdfbb57785c50e5c24b355938a2996901509d84/cosmic-uniform-fix/cosmic-uniform-fix.patch
  SHA-256 3825bb11cc857d4c47622baff185b4d211047a6921d4a766f230abae9ceee3d0
  43 行，仅含 cosmic.json 一个文件
  校验：在 /tmp 用 git archive HEAD 建干净树 -> git apply --check 通过 -> apply 后文件哈希
        4ed7dc1d…0b3d1，与本工作区一致

回滚
  git apply -R /trae/shared/agv2_ecdfbb57785c50e5c24b355938a2996901509d84/cosmic-uniform-fix/cosmic-uniform-fix.patch
  或：cp compare/cosmic-uniform-fix-20261221/cosmic.json.orig src/main/resources/assets/goety_revelation/shaders/core/cosmic.json

未验（本轮不做）
  - 未构建、未启动游戏；星点是否真正出现、颜色/密度是否与原作一致，需构建后实机截图。
  - 已知待验（先不动）：NetherStarShaders.bindCosmicSamplers 里
    shader.setSampler(name, texture.getId()) 传的是纹理 id，是否等价于纹理单元号；
    若修好后星点缺失或采样错乱，下一个怀疑点就是这里。
