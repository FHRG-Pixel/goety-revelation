冰霜隐士血条贴图对齐 —— 改动前备份（2026-12-19）
=================================================

原文件（被替换/被修改）备份：
  ice_boss_bar.port-210x96.png        <- src/main/resources/assets/goety_revelation/textures/ui/boss_bar/ice_hermit/ice_boss_bar.png
  IceHermitHud.java.orig              <- src/main/java/com/goetyrevelation/client/render/ui/IceHermitHud.java
  bossbar_hit.fsh.orig                <- src/main/resources/assets/goety_revelation/shaders/core/bossbar_hit.fsh

对照用原作资源（从 GoetyRevelation-2.3.6.jar 提取，未改动）：
  ice_boss_bar.original-256x256.png   assets/goety_revelation/textures/ui/boss_bar/ice_hermit/ice_boss_bar.png
                                      6835 B / 256x256 / SHA-256 47f22fe7f6954047a662c1044101861600b3f6d970a31cb565a23851b6e96585

哈希清单见 SHA256SUMS.txt。

原作贴图实测不透明区域（逐行扫描 alpha>8 得到，非估算）：
  y=  0..46  x=0..208   外框 + 烘焙标题 "Ice Hermit"
  y= 49..57  x=15..204  血条填充段（9 行）
  y= 62..70  x=15..204  空槽段（9 行）
  y= 74..88  x=15..29   冰晶图标（15x15）

说明：RevelationFix 4.9 的 IceHermitHud.class 字节码里的 blit 参数为
  (x+21, y+23, u=21, v=98, 190, 9)  空槽
  (x+21, y+23, u=21, v=73, filled, 16)  填充
  (x, y, u=0, v=0, 210, 71)  外框
  setIncrement(80)
这些 UV 落在上述贴图的透明区域（v=98/73 与 210x71 外框均无像素），与该 jar 自带的 256x256 贴图不一致；
同 jar 内的 bossbar_hit.fsh 使用的是 (15,49)/(15,62)/190x9，与贴图实测区域一致。
因此本次按"贴图实测区域 + 同 jar 着色器常量"对齐，未照抄类字节码里那组 UV。

回滚方法：把上述三个备份文件覆盖回原路径即可。
