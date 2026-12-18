param([int]$Pid_)
$steps = @'
pcmd:/gamemode creative
pcmd:/execute in minecraft:the_nether run tp @p 1000 200 1007
pcmd:/attribute @p minecraft:generic.max_health base set 20
pcmd:/data merge entity @p {Health:20.0f}
pcmd:/kill @e[tag=probe_in]
pcmd:/kill @e[type=goety:apostle,distance=..64]
pcmd:/summon minecraft:zombie 1000 200 1060 {Tags:["probe_ctrl","probe_in"],NoAI:1b,NoGravity:1b,Silent:1b,PersistenceRequired:1b,attributes:[{id:"minecraft:generic.max_health",base:1000}]}
pcmd:/data merge entity @e[tag=probe_ctrl,limit=1] {Health:1000.0f}
pcmd:/summon minecraft:zombie 1000 200 1060 {Tags:["probe_cancel","probe_in"],NoAI:1b,NoGravity:1b,Silent:1b,PersistenceRequired:1b,attributes:[{id:"minecraft:generic.max_health",base:1000}]}
pcmd:/data merge entity @e[tag=probe_cancel,limit=1] {Health:1000.0f}
pcmd:/summon minecraft:zombie 1000 200 1060 {Tags:["probe_ench","probe_in"],NoAI:1b,NoGravity:1b,Silent:1b,PersistenceRequired:1b,attributes:[{id:"minecraft:generic.max_health",base:1000}]}
pcmd:/data merge entity @e[tag=probe_ench,limit=1] {Health:1000.0f}
pcmd:/item replace entity @e[tag=probe_ench,limit=1] armor.head with minecraft:netherite_helmet[enchantments={levels:{protection:4}}]
pcmd:/item replace entity @e[tag=probe_ench,limit=1] armor.chest with minecraft:netherite_chestplate[enchantments={levels:{protection:4}}]
pcmd:/item replace entity @e[tag=probe_ench,limit=1] armor.legs with minecraft:netherite_leggings[enchantments={levels:{protection:4}}]
pcmd:/item replace entity @e[tag=probe_ench,limit=1] armor.feet with minecraft:netherite_boots[enchantments={levels:{protection:4}}]
pcmd:/summon minecraft:zombie 1000 200 1060 {Tags:["probe_res","probe_in"],NoAI:1b,NoGravity:1b,Silent:1b,PersistenceRequired:1b,attributes:[{id:"minecraft:generic.max_health",base:1000}]}
pcmd:/data merge entity @e[tag=probe_res,limit=1] {Health:1000.0f}
pcmd:/effect give @e[tag=probe_res,limit=1] minecraft:resistance 99999 0
pcmd:/summon minecraft:blaze 1000 200 1060 {Tags:["probe_blaze","probe_in"],NoAI:1b,NoGravity:1b,Silent:1b,PersistenceRequired:1b,attributes:[{id:"minecraft:generic.max_health",base:1000}]}
pcmd:/data merge entity @e[tag=probe_blaze,limit=1] {Health:1000.0f}
pcmd:/summon goety:apostle 1000 200 1000 {isApollyon:1b,NoAI:1b,NoGravity:1b,PersistenceRequired:1b,Tags:["probe_apollyon"]}
sleep:1500
pcmd:/data merge entity @e[tag=probe_apollyon,limit=1] {Health:0.0f}
sleep:4200
pcmd:/tp @e[tag=probe_in] 1000 200 1001
sleep:7000
shot:probe2_mobs1.png
sleep:3000
shot:probe2_mobs2.png
'@
$steps = ($steps -split "`r?`n" | Where-Object { $_.Trim() -ne "" }) -join "|"
& "C:\Users\1\Documents\Goety-Revelation\_tmp_seq.ps1" -Pid_ $Pid_ -OutDir "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261111\shots" -Steps $steps
