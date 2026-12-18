param([int]$TargetPid = 27952, [long]$Hwnd = 87100440)
$ErrorActionPreference = 'Stop'
$log = "C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\logs\latest.log"
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class K6 {
  [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
  [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
}
"@
$wh = [IntPtr]$Hwnd
function SendCmd([string]$t) {
  [K6]::ShowWindow($wh, 9) | Out-Null
  [K6]::SetForegroundWindow($wh) | Out-Null
  Start-Sleep -Milliseconds 30
  [K6]::PostMessage($wh, 0x0100, [IntPtr]0x54, [IntPtr]0x00140001) | Out-Null
  Start-Sleep -Milliseconds 60
  [K6]::PostMessage($wh, 0x0101, [IntPtr]0x54, [IntPtr]0xC0140001) | Out-Null
  Start-Sleep -Milliseconds 240
  foreach ($ch in ("/" + $t).ToCharArray()) {
    [K6]::PostMessage($wh, 0x0102, [IntPtr][int]$ch, [IntPtr]0x00140001) | Out-Null
    Start-Sleep -Milliseconds 1
  }
  Start-Sleep -Milliseconds 90
  [K6]::PostMessage($wh, 0x0100, [IntPtr]0x0D, [IntPtr]0x001C0001) | Out-Null
  Start-Sleep -Milliseconds 35
  [K6]::PostMessage($wh, 0x0101, [IntPtr]0x0D, [IntPtr]0xC01C0001) | Out-Null
  Start-Sleep -Milliseconds 240
}
function GetHealth {
  SendCmd "data get entity @e[type=goety:apostle,limit=1] Health"
  Start-Sleep -Milliseconds 200
  $tail = Get-Content -Path $log -Tail 14 -Encoding UTF8 -ErrorAction SilentlyContinue
  for ($i = $tail.Count - 1; $i -ge 0; $i--) {
    if ($tail[$i] -match "([0-9]+(?:\.[0-9]+)?)f\s*$") { return [double]$Matches[1] }
  }
  return [double]-1
}
$hp = GetHealth
"start_health=$hp"
$calls = 0
$tStart = Get-Date
while ($hp -gt 1.0 -and $hp -ne -1 -and $calls -lt 70) {
  SendCmd "function apollyon_test:kill_step"
  $calls++
  Start-Sleep -Milliseconds 1100
  if (($calls % 3) -eq 0) {
    $hp = GetHealth
    $el = [int]((Get-Date) - $tStart).TotalSeconds
    "calls=$calls t=${el}s health=$hp"
    if ($hp -le 80 -and $hp -gt 1) {
      SendCmd "execute at @e[type=goety:apostle,limit=1] run kill @e[type=!minecraft:player,type=!goety:apostle,distance=..17]"
    }
  }
}
if ($hp -gt 1.0 -and $hp -ne -1) { $hp = GetHealth; "final_health=$hp" }
"=== performance watch ==="
& "C:\Users\1\AppData\Local\Temp\shot_game.ps1" -TargetPid $TargetPid -Shot "C:\Users\1\AppData\Local\Temp\death_performance.png" | Out-Null
$tDeath = Get-Date
$gone = $false
while (((Get-Date) - $tDeath).TotalSeconds -lt 50) {
  Start-Sleep -Milliseconds 500
  $hh = GetHealth
  $el = [int]((Get-Date) - $tDeath).TotalSeconds
  "watch t=${el}s health=$hh"
  if ($hh -eq -1) { $gone = $true; break }
}
"death_watch_seconds=$([int]((Get-Date) - $tDeath).TotalSeconds) gone=$gone"
"=== drop checks ==="
SendCmd 'execute if entity @e[type=item,nbt={Item:{id:"goety_revelation:doom_medal"}}] run time set 1401'
SendCmd 'execute if entity @e[type=item,nbt={Item:{id:"goety_revelation:revelation"}}] run time set 1402'
SendCmd 'execute if entity @e[type=item,nbt={Item:{id:"goety_revelation:ascension_halo"}}] run time set 1403'
SendCmd 'execute if entity @e[type=item,nbt={Item:{id:"goety_revelation:disc_arch_illager_remix"}}] run time set 1404'
SendCmd 'execute if entity @e[type=item,nbt={Item:{id:"goety_revelation:the_needle"}}] run time set 1405'
SendCmd "execute if entity @e[type=goety:apostle] run time set 1406"
Start-Sleep -Milliseconds 900
$tail = Get-Content -Path $log -Tail 100 -Encoding UTF8
foreach ($code in 1401..1406) {
  $hit = $tail | Select-String -SimpleMatch ([string]$code)
  if ($hit) { "check_$code=YES" } else { "check_$code=NO" }
}
