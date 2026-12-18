param([int]$TargetPid = 0)
$sc = "C:\Users\1\Documents\Goety-Revelation\_tmp_sendcmd.ps1"
function C([string]$t, [int]$w = 700) {
    & powershell -ExecutionPolicy Bypass -File $sc -TargetPid $TargetPid -Text $t -WaitMs $w
}
C "gamemode survival"
C "attribute @p minecraft:generic.max_health base set 200"
C "effect give @p minecraft:resistance 6000 4 true"
C "effect give @p minecraft:absorption 6000 4 true"
C "effect give @p minecraft:regeneration 6000 2 true"
C "kill @e[type=revelationfix:ice_hermit]" 800
C "summon revelationfix:ice_hermit ~ ~ ~ {NoGravity:1b}" 900
C "tp @e[type=revelationfix:ice_hermit,limit=1] @p" 900
Start-Sleep -Seconds 2
C "data get entity @e[type=revelationfix:ice_hermit,limit=1] Pos"
C "data get entity @e[type=revelationfix:ice_hermit,limit=1] ActiveEffects"
C "data merge entity @e[type=revelationfix:ice_hermit,limit=1] {Health:134.0f}"
Start-Sleep -Seconds 3
C "data get entity @e[type=revelationfix:ice_hermit,limit=1] HermitPhase"
Start-Sleep -Seconds 33
C "data get entity @e[type=revelationfix:ice_hermit,limit=1] HermitPhase"
C "data get entity @e[type=revelationfix:ice_hermit,limit=1] Health"
C "attribute @e[type=revelationfix:ice_hermit,limit=1] minecraft:generic.attack_damage get"
C "attribute @e[type=revelationfix:ice_hermit,limit=1] minecraft:generic.armor get"
C "attribute @e[type=revelationfix:ice_hermit,limit=1] minecraft:generic.armor_toughness get"
C "data merge entity @e[type=revelationfix:ice_hermit,limit=1] {Health:150.0f}"
Start-Sleep -Seconds 4
C "data get entity @e[type=revelationfix:ice_hermit,limit=1] Health"
C "data merge entity @e[type=revelationfix:ice_hermit,limit=1] {Health:60.0f}"
Start-Sleep -Seconds 2
C "data get entity @e[type=revelationfix:ice_hermit,limit=1] ActiveEffects"
Write-Output "ORIG_MECH_DONE"
