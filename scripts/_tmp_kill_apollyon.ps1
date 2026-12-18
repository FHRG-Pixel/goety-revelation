param([int]$TargetPid = 27952, [long]$Hwnd = 87100440)
$ErrorActionPreference = 'Stop'
$log = "C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\logs\latest.log"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class K5 {
  [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
  [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
}
"@
$wh = [IntPtr]$Hwnd
function SendRaw([string]$t, [int]$openWait, [int]$preType, [int]$postSubmit) {
  [K5]::ShowWindow($wh, 9) | Out-Null
  [K5]::SetForegroundWindow($wh) | Out-Null
  Start-Sleep -Milliseconds 30
  [K5]::PostMessage($wh, 0x0100, [IntPtr]0x54, [IntPtr]0x00140001) | Out-Null
  Start-Sleep -Milliseconds 60
  [K5]::PostMessage($wh, 0x0101, [IntPtr]0x54, [IntPtr]0xC0140001) | Out-Null
  Start-Sleep -Milliseconds $openWait
  foreach ($ch in $t.ToCharArray()) {
    [K5]::PostMessage($wh, 0x0102, [IntPtr][int]$ch, [IntPtr]0x00140001) | Out-Null
    Start-Sleep -Milliseconds 1
  }
  Start-Sleep -Milliseconds $preType
  [K5]::PostMessage($wh, 0x0100, [IntPtr]0x0D, [IntPtr]0x001C0001) | Out-Null
  Start-Sleep -Milliseconds 35
  [K5]::PostMessage($wh, 0x0101, [IntPtr]0x0D, [IntPtr]0xC01C0001) | Out-Null
  Start-Sleep -Milliseconds $postSubmit
}
function SendCmd([string]$t) { SendRaw ("/" + $t) 240 90 240 }
function SendCmdFast([string]$t) { SendRaw ("/" + $t) 140 10 60 }
function GetHealth {
  SendCmd "data get entity @e[type=goety:apostle,limit=1] Health"
  Start-Sleep -Milliseconds 200
  $tail = Get-Content -Path $log -Tail 14 -Encoding UTF8 -ErrorAction SilentlyContinue
  for ($i = $tail.Count - 1; $i -ge 0; $i--) {
    if ($tail[$i] -match "([0-9]+(?:\.[0-9]+)?)f\s*$") { return [double]$Matches[1] }
  }
  return [double]-1
}
$dmg = "damage @e[type=goety:apostle,limit=1] 1000 minecraft:magic"
"=== baseline ==="
$hp0 = GetHealth
"health0=$hp0"
"=== hit1 fast ==="
$t1 = Get-Date
SendCmdFast $dmg
"=== hit2 fast ==="
SendCmdFast $dmg
$t2 = Get-Date
"two_hits_window_ms=$([int](($t2 - $t1).TotalMilliseconds))"
$hpA = GetHealth
"health_after_two=$hpA"
Start-Sleep -Milliseconds 1600
"=== hit3 after cooldown ==="
SendCmd $dmg
$hpB = GetHealth
"health_after_third=$hpB"
"=== clear mobs ==="
SendCmd "execute at @e[type=goety:apostle,limit=1] run kill @e[type=!minecraft:player,type=!goety:apostle,distance=..17]"
SendCmd "execute at @s run kill @e[type=!minecraft:player,type=!goety:apostle,distance=..24]"
$hits = 2
$hp = $hpA
$tStart = Get-Date
while ($hp -gt 1.0 -and $hp -ne -1 -and $hits -lt 90) {
  Start-Sleep -Milliseconds 600
  SendCmd $dmg
  $hits++
  if (($hits % 4) -eq 0) {
    $hp = GetHealth
    $el = [int]((Get-Date) - $tStart).TotalSeconds
    "hits=$hits t=${el}s health=$hp"
    if ($hp -le 60 -and $hp -gt 1) {
      SendCmd "execute at @e[type=goety:apostle,limit=1] run kill @e[type=!minecraft:player,type=!goety:apostle,distance=..17]"
    }
  }
}
if ($hp -gt 1.0 -and $hp -ne -1) { $hp = GetHealth; "final_health=$hp" }
"=== death performance watch ==="
& "C:\Users\1\AppData\Local\Temp\shot_game.ps1" -TargetPid $TargetPid -Shot "C:\Users\1\AppData\Local\Temp\death_performance.png" | Out-Null
$tDeath = Get-Date
$gone = $false
while (((Get-Date) - $tDeath).TotalSeconds -lt 50) {
  Start-Sleep -Milliseconds 600
  $hh = GetHealth
  $el = [int]((Get-Date) - $tDeath).TotalSeconds
  "watch t=${el}s health=$hh"
  if ($hh -eq -1) { $gone = $true; break }
}
$tEnd = Get-Date
$dur = [int](($tEnd - $tDeath).TotalSeconds)
"death_watch_seconds=$dur gone=$gone"
"=== drop checks ==="
SendCmd 'execute if entity @e[type=item,distance=..32,nbt={Item:{id:"goety_revelation:doom_medal"}}] run time set 1401'
SendCmd 'execute if entity @e[type=item,distance=..32,nbt={Item:{id:"goety_revelation:revelation"}}] run time set 1402'
SendCmd 'execute if entity @e[type=item,distance=..32,nbt={Item:{id:"goety_revelation:ascension_halo"}}] run time set 1403'
SendCmd 'execute if entity @e[type=item,distance=..32,nbt={Item:{id:"goety_revelation:disc_arch_illager_remix"}}] run time set 1404'
SendCmd 'execute if entity @e[type=item,distance=..32,nbt={Item:{id:"goety_revelation:the_needle"}}] run time set 1405'
SendCmd "execute if entity @e[type=goety:apostle] run time set 1406"
Start-Sleep -Milliseconds 900
$tail = Get-Content -Path $log -Tail 90 -Encoding UTF8
foreach ($code in 1401..1406) {
  $hit = $tail | Select-String -SimpleMatch ([string]$code)
  if ($hit) { "check_$code=YES" } else { "check_$code=NO" }
}
"=== damage feedback ==="
$tail | Select-String -SimpleMatch "damage" | Select-Object -Last 3 | ForEach-Object { $_.Line }
