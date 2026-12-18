# W6 客户端待办（需客户端实机/玩家）

专用服务器已确认：

- 演出期间 0 掉落；
- 结束掉落 9 个 item entity；
- 停服/读档后演出继续并收尾；
- 重进后 9 件仍在、无重复；
- 首杀标记 `ApollyonIsDropped:1` 持久化；
- 下界演出 28 秒；
- **Health 未保持 1.0（2/3→9→14），需修复/重测**。

## 1. `kill_apollyon` 进度（必须玩家）

1. 独立存档，玩家在正常生存/创造测试环境中召唤 1 只 Apollyon。
2. 由玩家完成最终补刀，必须带玩家归属：
   ```mcfunction
   /damage @e[type=goety:apostle,limit=1] 1000 minecraft:player_attack by @p
   ```
   或正常武器攻击。
3. 演出结束后检查：
   ```mcfunction
   /advancement get @s only goety_revelation:kill_apollyon
   ```
4. 记录聊天栏输出、进度界面截图。
5. 禁止用 `/kill` 冒充；禁用无归属 `/damage` 的 world 作为进度证据。

## 2. Health 异常复测

- 服务端已观察到演出期间 Health 2/3 → 9 → 14，不是工单要求的 1.0。
- 客户端/玩家复测时在演出 0s、5s、15s、结束前各读一次 Health，确认是否同样回血。
- 若仍回血，保留完整时间线；这是当前 W6 的主要阻塞项。

## 3. 演出视觉

- 召唤演出/复活阶段/barrier 阶段；
- Boss 模型、动画、粒子、音效、镜头；
- 玩家靠近 barrier 的禁疗/伤害表现；
- 结束掉落拾取与 HUD 提示。

## 4. `/kill` 分支

- 另立存档，只测 `/kill` 是否跳过演出/掉落；
- 不要用该存档的 `/kill` 结果替代玩家归属的 `kill_apollyon` 证据。

## 证据落盘

`compare/accept_20261218/w6_apollyon/evidence/`

建议命名：

```text
w6_client_<日期>_kill_apollyon_advancement.png
w6_client_<日期>_health_timeline.txt
w6_client_<日期>_performance.mp4
w6_client_<日期>_barrier.png
w6_client_<日期>_client.log
```
