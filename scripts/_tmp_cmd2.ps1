param([int]$TargetPid = 0, [string]$B64 = "", [string]$LogPath = "", [int]$CharDelayMs = 8, [int]$SubmitWaitMs = 1600, [int]$ChatOpenWaitMs = 1300, [int]$MaxRetry = 3)
$ErrorActionPreference = 'Stop'
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class M2 {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
    [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint a, uint b, bool f);
    [DllImport("kernel32.dll")] public static extern uint GetCurrentThreadId();
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
    [DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr h);
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
}
"@
$p = Get-Process -Id $TargetPid -ErrorAction SilentlyContinue
if (-not $p) { Write-Output "no-process"; exit 1 }
$h = $p.MainWindowHandle
[M2]::ShowWindow($h, 9) | Out-Null
$fg = [M2]::GetForegroundWindow(); $dummy = 0
$fgT = [M2]::GetWindowThreadProcessId($fg, [ref]$dummy); $me = [M2]::GetCurrentThreadId()
[M2]::AttachThreadInput($me, $fgT, $true) | Out-Null
[M2]::BringWindowToTop($h) | Out-Null
[M2]::SetForegroundWindow($h) | Out-Null
[M2]::AttachThreadInput($me, $fgT, $false) | Out-Null
Start-Sleep -Milliseconds 800

function SendLine([string]$t) {
    $lp = [IntPtr]0x00140001
    [M2]::PostMessage($h, 0x0100, [IntPtr]0xBF, $lp) | Out-Null
    Start-Sleep -Milliseconds 120
    [M2]::PostMessage($h, 0x0101, [IntPtr]0xBF, $lp) | Out-Null
    Start-Sleep -Milliseconds $ChatOpenWaitMs
    foreach ($ch in $t.ToCharArray()) {
        [M2]::PostMessage($h, 0x0102, [IntPtr][int]$ch, $lp) | Out-Null
        Start-Sleep -Milliseconds $CharDelayMs
    }
    [M2]::PostMessage($h, 0x0100, [IntPtr]0x0D, [IntPtr]0x001C0001) | Out-Null
    Start-Sleep -Milliseconds 60
    [M2]::PostMessage($h, 0x0101, [IntPtr]0x0D, [IntPtr]0xC01C0001) | Out-Null
    Start-Sleep -Milliseconds $SubmitWaitMs
}

function WasSentAsChat([string]$t) {
    if ([string]::IsNullOrEmpty($LogPath)) { return $false }
    $probe = $t.Substring(0, [Math]::Min(40, $t.Length))
    $tail = Get-Content -Path $LogPath -Tail 4 -ErrorAction SilentlyContinue
    return [bool]($tail | Select-String -SimpleMatch ("<Dev> " + $probe))
}

$text = [System.Text.Encoding]::UTF8.GetString([System.Convert]::FromBase64String($B64))
$lines = $text -split "`n"
$ok = 0; $total = 0
foreach ($line in $lines) {
    $t = $line.TrimEnd("`r")
    if ($t -eq "") { continue }
    $total++
    $done = $false
    for ($i = 0; $i -lt $MaxRetry -and (-not $done); $i++) {
        SendLine $t
        if (-not (WasSentAsChat $t)) { $done = $true }
        else { Start-Sleep -Milliseconds 700 }
    }
    if ($done) { $ok++ } else { Write-Output ("FAILED: " + $t) }
}
Write-Output ("sent $ok / $total")
