param([int]$Pid_ = 30652)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class ImeCtl {
    [DllImport("imm32.dll")] public static extern IntPtr ImmGetContext(IntPtr hWnd);
    [DllImport("imm32.dll")] public static extern bool ImmSetOpenStatus(IntPtr hIMC, bool fOpen);
    [DllImport("imm32.dll")] public static extern bool ImmReleaseContext(IntPtr hWnd, IntPtr hIMC);
    [DllImport("imm32.dll")] public static extern bool ImmGetOpenStatus(IntPtr hIMC);
    [DllImport("user32.dll")] public static extern IntPtr GetKeyboardLayout(uint idThread);
    [DllImport("user32.dll")] public static extern IntPtr LoadKeyboardLayout(string pwszKLID, uint Flags);
    [DllImport("user32.dll")] public static extern IntPtr PostMessage(IntPtr hWnd, uint Msg, IntPtr wParam, IntPtr lParam);
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, IntPtr pid);
}
"@
$p = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
if (-not $p) { Write-Output "no-process"; exit 1 }
$h = $p.MainWindowHandle
$himc = [ImeCtl]::ImmGetContext($h)
$openBefore = $false
if ($himc -ne [IntPtr]::Zero) {
    $openBefore = [ImeCtl]::ImmGetOpenStatus($himc)
    [ImeCtl]::ImmSetOpenStatus($himc, $false) | Out-Null
    [ImeCtl]::ImmReleaseContext($h, $himc) | Out-Null
}
$tid = [ImeCtl]::GetWindowThreadProcessId($h, [IntPtr]::Zero)
$layoutBefore = [ImeCtl]::GetKeyboardLayout($tid)
$en = [ImeCtl]::LoadKeyboardLayout("00000409", 1)
[ImeCtl]::PostMessage($h, 0x0050, [IntPtr]::Zero, $en) | Out-Null
Start-Sleep -Milliseconds 300
$layoutAfter = [ImeCtl]::GetKeyboardLayout($tid)
Write-Output ("hwnd=0x{0:X} himc={1} immOpenBefore={2} layoutBefore=0x{3:X} enLayout=0x{4:X} layoutAfter=0x{5:X}" -f $h.ToInt64(), $himc, $openBefore, $layoutBefore.ToInt64(), $en.ToInt64(), $layoutAfter.ToInt64())
