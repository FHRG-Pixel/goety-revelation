Add-Type @"
using System;
using System.Runtime.InteropServices;
public class WinDlg {
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
    [DllImport("user32.dll")] public static extern bool EnumWindows(EnumWindowsProc lpEnumFunc, IntPtr lParam);
    [DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern int GetWindowText(IntPtr hWnd, System.Text.StringBuilder lpString, int nMaxCount);
    [DllImport("user32.dll")] public static extern bool IsWindowVisible(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern IntPtr SendMessage(IntPtr hWnd, uint Msg, IntPtr wParam, IntPtr lParam);
    public delegate bool EnumWindowsProc(IntPtr hWnd, IntPtr lParam);
}
"@
$found = @()
$cb = {
    param($h, $l)
    if ([WinDlg]::IsWindowVisible($h)) {
        $sb = New-Object System.Text.StringBuilder 512
        [void][WinDlg]::GetWindowText($h, $sb, 512)
        $t = $sb.ToString()
        if ($t.Length -gt 0) {
            $script:found += [pscustomobject]@{ H = $h; T = $t }
        }
    }
    return $true
}
[void][WinDlg]::EnumWindows($cb, [IntPtr]::Zero)
$found | ForEach-Object { "{0} :: {1}" -f $_.H, $_.T }
