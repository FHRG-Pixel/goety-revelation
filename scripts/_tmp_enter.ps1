param([int]$Pid_ = 30652, [int]$Scan = 0x1C, [int]$Times = 1)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class ScanKey {
    [StructLayout(LayoutKind.Sequential)] public struct KEYBDINPUT {
        public ushort wVk; public ushort wScan; public uint dwFlags; public uint time; public IntPtr dwExtraInfo;
    }
    [StructLayout(LayoutKind.Explicit)] public struct INPUTUNION { [FieldOffset(0)] public KEYBDINPUT ki; }
    [StructLayout(LayoutKind.Sequential)] public struct INPUT { public uint type; public INPUTUNION u; }
    [DllImport("user32.dll", SetLastError=true)] public static extern uint SendInput(uint nInputs, INPUT[] pInputs, int cbSize);
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, IntPtr pid);
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
}
"@
$p = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
if (-not $p) { Write-Output "no-process"; exit 1 }
$h = $p.MainWindowHandle
[ScanKey]::SetForegroundWindow($h) | Out-Null
Start-Sleep -Milliseconds 250
for ($i = 0; $i -lt $Times; $i++) {
    $a = [Array]::CreateInstance([ScanKey+INPUT], 2)
    $a[0].type = 1; $a[0].u.ki.wVk = 0; $a[0].u.ki.wScan = [UInt16]$Scan; $a[0].u.ki.dwFlags = 0x0008
    $a[1].type = 1; $a[1].u.ki.wVk = 0; $a[1].u.ki.wScan = [UInt16]$Scan; $a[1].u.ki.dwFlags = 0x0008 -bor 0x0002
    $n = [ScanKey]::SendInput(2, $a, [System.Runtime.InteropServices.Marshal]::SizeOf([type]([ScanKey+INPUT])))
    Write-Output ("sendinput scan=0x{0:X} sent={1}" -f $Scan, $n)
    Start-Sleep -Milliseconds 250
}
