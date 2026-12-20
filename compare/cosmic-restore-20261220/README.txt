cosmic 着色器按原作补全 —— 备份与回滚说明（2026-12-20）
=========================================================

本目录是「cosmic 按原作补全」改动前的 5 个文件快照。
改动方式与理由见 docs/cosmic-原作补全-实现方案.md。

一、备份内容（SHA256SUMS.txt 里为改动前哈希）
---------------------------------------------
cosmic.json.orig               shaders/core/cosmic.json  （仅 Sampler0 的程序化版配置）
cosmic.vsh.orig                shaders/core/cosmic.vsh   （fog_distance(Position, FogShape)）
cosmic.fsh.orig                shaders/core/cosmic.fsh   （程序化圆点星）
NetherStarShaders.java.orig    单 shader、单组 uniform
NetherStarBar.java.orig        单 RenderType，time/20、opacity 6.0

二、本次改动（新文件哈希见仓库内文件）
-------------------------------------
替换  shaders/core/cosmic.fsh     原作 2.3.6 逐字节（7810 B）
替换  shaders/core/cosmic.vsh     原作 + 1.21.1 适配（vertexDistance = 0.0，去 lightmap）
替换  shaders/core/cosmic.json    原作 − Sampler2（共 11 个 sampler）
新增  shaders/core/cosmic_procedural.{json,vsh,fsh}   原程序化实现改名，作为兜底
修改  NetherStarShaders.java      双注册 + 10 组 cosmicuvs + sprite 缓存 + 一次性 warn
修改  NetherStarBar.java          双 RenderType，按星辰可用性选 shader，time 用毫秒、opacity 10.0

三、回滚（在仓库根目录执行）
---------------------------
cp compare/cosmic-restore-20261220/cosmic.json.orig src/main/resources/assets/goety_revelation/shaders/core/cosmic.json
cp compare/cosmic-restore-20261220/cosmic.vsh.orig  src/main/resources/assets/goety_revelation/shaders/core/cosmic.vsh
cp compare/cosmic-restore-20261220/cosmic.fsh.orig  src/main/resources/assets/goety_revelation/shaders/core/cosmic.fsh
cp compare/cosmic-restore-20261220/NetherStarShaders.java.orig src/main/java/com/goetyrevelation/client/shader/NetherStarShaders.java
cp compare/cosmic-restore-20261220/NetherStarBar.java.orig     src/main/java/com/goetyrevelation/client/render/ui/NetherStarBar.java
rm -f src/main/resources/assets/goety_revelation/shaders/core/cosmic_procedural.json \
      src/main/resources/assets/goety_revelation/shaders/core/cosmic_procedural.vsh \
      src/main/resources/assets/goety_revelation/shaders/core/cosmic_procedural.fsh

四、校验
--------
cd compare/cosmic-restore-20261220 && sha256sum -c SHA256SUMS.txt

五、未验项
---------
未构建、未启动游戏。需实机确认：
1) 血条填充层出现手绘星辰（不再是均匀圆点），星点流动速度是否与原作一致（time 已从「毫秒/20」改为毫秒）；
2) 日志无 cosmic / cosmic_procedural 着色器编译错误；
3) 临时改名 textures/item/stars/cosmic_3.png 后应回退程序化星点、只打 1 条 warn、无崩溃。
