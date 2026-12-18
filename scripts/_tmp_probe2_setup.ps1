param([int]$Pid_)
$steps = @'
pcmd:/item replace entity @p armor.head with minecraft:netherite_helmet[enchantments={levels:{protection:4}}]
pcmd:/item replace entity @p armor.legs with minecraft:netherite_leggings[enchantments={levels:{protection:4}}]
pcmd:/item replace entity @p armor.feet with minecraft:netherite_boots[enchantments={levels:{protection:4}}]
pcmd:/summon minecraft:zombie 990 200 1060 {Tags:["probe_ctrl"],NoAI:1b,NoGravity:1b,Silent:1b,PersistenceRequired:1b,attributes:[{id:"minecraft:generic.max_health",base:1000}]}
pcmd:/data merge entity @e[tag=probe_ctrl,limit=1] {Health:1000.0f}
pcmd:/summon minecraft:zombie 1000 200 1060 {Tags:["probe_cancel"],NoAI:1b,NoGravity:1b,Silent:1b,PersistenceRequired:1b,attributes:[{id:"minecraft:generic.max_health",base:1000}]}
pcmd:/data merge entity @e[tag=probe_cancel,limit=1] {Health:1000.0f}
pcmd:/summon minecraft:blaze 1010 200 1060 {Tags:["probe_blaze"],NoAI:1b,NoGravity:1b,Silent:1b,PersistenceRequired:1b,attributes:[{id:"minecraft:generic.max_health",base:1000}]}
pcmd:/data merge entity @e[tag=probe_blaze,limit=1] {Health:1000.0f}
pcmd:/summon minecraft:zombie 1000 200 1070 {Tags:["probe_res"],NoAI:1b,NoGravity:1b,Silent:1b,PersistenceRequired:1b,attributes:[{id:"minecraft:generic.max_health",base:1000}]}
pcmd:/data merge entity @e[tag=probe_res,limit=1] {Health:1000.0f}
pcmd:/effect give @e[tag=probe_res,limit=1] minecraft:resistance 99999 0
pcmd:/summon goety:apostle 1000 200 1000 {isApollyon:1b,NoAI:1b,NoGravity:1b,PersistenceRequired:1b,Tags:["probe_apollyon"]}
sleep:1200
shot:probe2_setup2.png
'@
$steps = ($steps -split "`r?`n" | Where-Object { $_.Trim() -ne "" }) -join "|"
& "C:\Users\1\Documents\Goety-Revelation\_tmp_seq.ps1" -Pid_ $Pid_ -OutDir "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261111\shots" -Steps $steps
