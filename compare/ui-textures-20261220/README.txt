UI 三图替换（noise / fade / lichen）2026-12-20
================================================

一、备份（替换前的移植端程序生成版，256×256）
- noise.png.orig   43,197 B  sha256 716d0beae237777cb88f326f1d2723adc802e21f1942fa37a132f1464e3bf524
- fade.png.orig    45,630 B  sha256 cb895f234c1559af6871c991a97ebb30f7d0c756de634ac1b84d20a38a86625b
- lichen.png.orig 220,256 B  sha256 71dd58b4b44d5bae8a498133743308fb6964b25588f32413ddb76cfcf2bef7e5
- SHA256SUMS.txt：上述三行的校验清单

二、替换后的文件（原作 2.3.6 主 jar 同路径字节，路径/文件名未变）
- noise.png   640x640  102,324 B  sha256 6f812553b343f536158965db8f747cbf432afb6e0a002098aaa80f2cf4ab6112
- fade.png    877x523  528,547 B  sha256 50d33fa28a2bb75a21c9455d1068a9fb1c64956840facd64e6bfb86944d6691d
- lichen.png 1024x576 1,039,918 B sha256 0fb92aa4e5a162b9edcf083305d96c18059c60043e11971e77a5bff3646f7556
- 三张均与原作逐字节一致（SHA-256 相同）。

三、原因：基准误判
- scripts/gen_noise.ps1 与 scripts/gen_movie_textures.ps1 的注释都写着「原作没有 fade/lichen/noise」，
  但主 jar 里三张都在 assets/goety_revelation/textures/ui/ 同路径下。
- 因此移植端当初另生成了一套 256×256 图案（与缩放无关：盒式归一化后差>8 分别 89.5% / 95.8% / 100%）。
- 本次按原作字节还原，脚本保留仅作历史记录，不应再运行覆盖。

四、采样方复核（不会因尺寸变化错位）
- core/dissolve_2d.fsh：Sampler1 用 texCoord0 推导的 risingUV（归一化 UV），无贴图尺寸参与计算。
- program/movie.fsh：vec2 uv = texCoord（全屏 0..1），fade/lichen 均按归一化 UV 采样。
- Java 侧无按贴图宽高计算的代码；noise 仍由 DissolveBar/DissolveText 绑定到纹理单元 1。
- 结论：尺寸变化只改变噪声颗粒密度/细节层次，不会造成取样区域错位。

五、补丁
- /trae/shared/agv2_ecdfbb57785c50e5c24b355938a2996901509d84/ui-textures-fix/ui-textures-fix.patch
- sha256 98b448324852d6271d09ded92e1eb1a1d2f8c58f43e9b1b06558bffc742a1993，38,040 行，3 个二进制 PNG
- 在 git archive HEAD 的干净树上 git apply --check 通过；apply 后三图哈希与本工作区一致

六、体积 / 未验
- 三图合计 309,083 B → 1,670,789 B，+1,361,706 B（+1.30 MiB）。构建后 jar 体积跳变属正常。
- 未构建、未启动游戏；颗粒观感与 cosmic（本轮不动）留待下一轮同一次启动验证。

七、回滚
cp compare/ui-textures-20261220/noise.png.orig  src/main/resources/assets/goety_revelation/textures/ui/noise.png
cp compare/ui-textures-20261220/fade.png.orig   src/main/resources/assets/goety_revelation/textures/ui/fade.png
cp compare/ui-textures-20261220/lichen.png.orig src/main/resources/assets/goety_revelation/textures/ui/lichen.png
