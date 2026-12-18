param([int]$TargetPid = 0, [string]$B64 = "", [int]$CharDelayMs = 18, [int]$OpenWaitMs = 700, [int]$SubmitWaitMs = 700)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class TI {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr h);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
    [DllImport("user32.dll")] public static extern uint SendInput(uint n, INPUT[] p, int cb);
    [StructLayout(LayoutKind.Sequential)] public struct INPUT { public uint type; public InputUnion u; }
    [StructLayout(LayoutKind.Explicit)] public struct InputUnion { [FieldOffset(0)] public KEYBDINPUT ki; }
    [StructLayout(LayoutKind.Sequential)] public struct KEYBDINPUT { public ushort wVk; public ushort wScan; public uint dwFlags; public uint time; public IntPtr dwExtraInfo; }
}
"@
function Key($vk, $scan, $flags) {
    $i = New-Object TI+INPUT
    $i.type = 1
    $i.u.ki.wVk = [uint16]$vk
    $i.u.ki.wScan = [uint16]$scan
    $i.u.ki.dwFlags = [uint32]$flags
    $arr = New-Object TI+INPUT[] 1
    $arr[0] = $i
    [TI]::SendInput(1, $arr, 28) | Out-Null
}
function UniChar([char]$ch) {
    Key 0 ([int][char]$ch) 0x0004
    Key 0 ([int][char]$ch) 0x0006
}
$p = Get-Process -Id $TargetPid -ErrorAction SilentlyContinue
if (-not $p) { "no-process"; exit 1 }
$h = $p.MainWindowHandle
[TI]::ShowWindow($h, 9) | Out-Null
[TI]::BringWindowToTop($h) | Out-Null
[TI]::SetForegroundWindow($h) | Out-Null
Start-Sleep -Milliseconds 500
# safety Enter: if a chat box is left open, submit/close it
Key 0x0D 0x1C 0
Start-Sleep -Milliseconds 120
Key 0x0D 0x1C 0x0002
Start-Sleep -Milliseconds 400
$text = [System.Text.Encoding]::UTF8.GetString([System.Convert]::FromBase64String($B64))
# open chat with '/'
Key 0xBF 0x35 0
Start-Sleep -Milliseconds 40
Key 0xBF 0x35 0x0002
Start-Sleep -Milliseconds $OpenWaitMs
foreach ($ch in $text.ToCharArray()) {
    UniChar $ch
    Start-Sleep -Milliseconds $CharDelayMs
}
Start-Sleep -Milliseconds 250
Key 0x0D 0x1C 0
Start-Sleep -Milliseconds 80
Key 0x0D 0x1C 0x0002
Start-Sleep -Milliseconds $SubmitWaitMs
"typed /$text"
