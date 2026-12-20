Runestone Jade 行修复（2026-12-20）
===================================

一、诊断结论
1. 注册面与原作一致：UID = goety_revelation:runestone_id；
   原作 JadePlugin.registerClient 用 registerBlockComponent(RunestoneCoreProvider,
   RunestoneEngravedTableBlock.class)，移植端同调用、同类、同顺序。
2. 原作数据来源（字节码实证）：RunestoneCoreProvider 虽 implements IServerDataProvider，
   但 JadePlugin.register 只注册了 RuneReactorCoreProvider（对 RuneReactorBlockEntity），
   **从未注册雕刻台的服务端数据**——普通方块无 BlockEntity，Jade 的
   registerBlockDataProvider 挂不上。所以原作 appendTooltip 的 getServerData 分支实机不会走到，
   实际生效的是方块状态分支：hasProperty(CORE) -> getCore(core) ->
   Component.translatable(item.getDescriptionId()).getString()。
3. 因此「读 client blockstate」与原作等价，不是根因；getCore(int)/getCore(Item) 互为逆映射也正确。
4. 唯一实质差异：移植端在 core <= 0 时提前 return（原作空台会输出「当前核心: Air」）。
   属收敛过头，并掩盖了「非空台仍无行」的判别信息。

二、改动
文件：src/jade/java/com/goetyrevelation/compat/jade/RunestoneCoreProvider.java
方法：appendTooltip
改动：删去
        // 未嵌入核心时不显示（原作会显示 "Air"，属于无意义提示）
        if (core <= 0) { return; }
      改为注释说明，保留 hasProperty(CORE) 守卫与取值逻辑。
行数：-4 / +3

三、哈希
改前 7078197fb5518c44e36027bae2f3cb0043a5d9a3148593ab05895d624d62e767
     （备份 RunestoneCoreProvider.java.orig）
改后 d8de0e556e5a15e2e381ae4ba9b3af3b155c5b9029dbe03141e7e94de623857c

四、补丁
/trae/shared/agv2_ecdfbb57785c50e5c24b355938a2996901509d84/jade-runestone-fix/jade-runestone-fix.patch
SHA-256 513887500b66788f58c20e644e3109a1427a039ba6b047e7204deb53baf47025
18 行 / 1 文件；在干净 HEAD 树上 git apply --check 通过。

五、复测判读（三态自证）
① 显示「当前核心: 生机核心」 -> 修复，且状态正常。
② 显示「当前核心: Air」      -> provider 已触发，但状态未写回；查右击装核心是否真的成功、
                                台子是否处于 IS_STRUCTURE_PLACED 保护态。
③ 仍无行                    -> provider 未被调用；查构建时 jade sourceset 是否打包
                                （build.gradle 只在 jadeJar 存在时把 src/jade/java 加入 sourceset）。
交叉验证：台面模型是否切到 runestone_engraved_table_animation_core，可直接反映 state 的 core 值。

六、未验
未构建、未启动游戏；上述修复的实际显示效果需实机确认。
