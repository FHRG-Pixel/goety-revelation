param([int]$TargetPid = 30852)
$sc = "C:\Users\1\Documents\Goety-Revelation\_tmp_sendcmd.ps1"
function C([string]$t, [int]$w = 700) {
    & powershell -ExecutionPolicy Bypass -File $sc -TargetPid $TargetPid -Text $t -WaitMs $w
}
C "kill @e[type=goety_revelation:ice_hermit]" 800
C "summon goety_revelation:ice_hermit ~1 ~ ~1 {NoGravity:1b}" 900
Start-Sleep -Seconds 2
C "data get entity @e[type=goety_revelation:ice_hermit,limit=1] Pos"
C "data merge entity @e[type=goety_revelation:ice_hermit,limit=1] {Health:134.0f}"
Start-Sleep -Seconds 3
C "data get entity @e[type=goety_revelation:ice_hermit,limit=1] HermitPhase"
Start-Sleep -Seconds 33
C "data get entity @e[type=goety_revelation:ice_hermit,limit=1] HermitPhase"
C "data get entity @e[type=goety_revelation:ice_hermit,limit=1] Health"
C "attribute @e[type=goety_revelation:ice_hermit,limit=1] minecraft:generic.attack_damage get"
C "attribute @e[type=goety_revelation:ice_hermit,limit=1] minecraft:generic.armor get"
C "attribute @e[type=goety_revelation:ice_hermit,limit=1] minecraft:generic.armor_toughness get"
C "data merge entity @e[type=goety_revelation:ice_hermit,limit=1] {Health:150.0f}"
Start-Sleep -Seconds 4
C "data get entity @e[type=goety_revelation:ice_hermit,limit=1] Health"
C "data merge entity @e[type=goety_revelation:ice_hermit,limit=1] {Health:60.0f}"
Start-Sleep -Seconds 2
C "data get entity @e[type=goety_revelation:ice_hermit,limit=1] active_effects"
Write-Output "PORT_MECH2_DONE"
