param([int]$TargetPid = 30852)
$sc = "C:\Users\1\Documents\Goety-Revelation\_tmp_sendcmd.ps1"
function C([string]$t, [int]$w = 900) {
    & powershell -ExecutionPolicy Bypass -File $sc -TargetPid $TargetPid -Text $t -WaitMs $w
}
C "gamemode survival"
C "attribute @p minecraft:generic.max_health base set 200"
C "effect give @p minecraft:resistance 6000 4 true"
C "effect give @p minecraft:absorption 6000 4 true"
C "effect give @p minecraft:regeneration 6000 2 true"
C "kill @e[type=goety_revelation:ice_hermit]" 1500
C "summon goety_revelation:ice_hermit ~ ~ ~5"
Start-Sleep -Seconds 3
C "data get entity @e[type=goety_revelation:ice_hermit,limit=1] active_effects"
C "data merge entity @e[type=goety_revelation:ice_hermit,limit=1] {Health:134.0f}"
Start-Sleep -Seconds 38
C "attribute @e[type=goety_revelation:ice_hermit,limit=1] minecraft:generic.attack_damage get"
C "attribute @e[type=goety_revelation:ice_hermit,limit=1] minecraft:generic.armor get"
C "attribute @e[type=goety_revelation:ice_hermit,limit=1] minecraft:generic.armor_toughness get"
C "data get entity @e[type=goety_revelation:ice_hermit,limit=1] Health"
C "data merge entity @e[type=goety_revelation:ice_hermit,limit=1] {Health:150.0f}"
Start-Sleep -Seconds 4
C "data get entity @e[type=goety_revelation:ice_hermit,limit=1] Health"
C "data merge entity @e[type=goety_revelation:ice_hermit,limit=1] {Health:60.0f}"
Start-Sleep -Seconds 2
C "data get entity @e[type=goety_revelation:ice_hermit,limit=1] active_effects"
Write-Output "PORT_MECH_DONE"
