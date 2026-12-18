param([int]$Pid_ = 0, [int]$HoldMs = 800, [switch]$Right)
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class SI {
    [StructLayout(LayoutKind.Sequential)] public struct MOUSEINPUT { public int dx; public int dy; public uint mouseData; public uint dwFlags; public uint time; public IntPtr dwExtraInfo; }
    [StructLayout(LayoutKind.Sequential)] public struct INPUT { public uint type; public MOUSEINPUT mi; }
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int left; public int top; public int right; public int bottom; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int x; public int y; }
    [DllImport("user32.dll", SetLastError=true)] public static extern uint SendInput(uint n, INPUT[] inputs, int size);
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr h, out RECT r);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr h, ref POINT p);
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);

    public static IntPtr FindWindowOf(int pid) {
        IntPtr found = IntPtr.Zero;
        EnumWindows(delegate(IntPtr hwnd, IntPtr l) {
            uint p; GetWindowThreadProcessId(hwnd, out p);
            RECT r; GetClientRect(hwnd, out r);
            if (p == (uint)pid && (r.right - r.left) > 200) { found = hwnd; return false; }
            return true;
        }, IntPtr.Zero);
        return found;
    }
    public delegate bool EnumProc(IntPtr hwnd, IntPtr lParam);
    [DllImport("user32.dll")] public static extern bool EnumWindows(EnumProc cb, IntPtr lParam);

    public static void MoveToCenter(IntPtr h) {
        RECT r; GetClientRect(h, out r);
        POINT p; p.x = (r.right - r.left) / 2; p.y = (r.bottom - r.top) / 2;
        ClientToScreen(h, ref p);
        int sw = GetSystemMetrics(0), sh = GetSystemMetrics(1);
        int ax = (int)(p.x * 65535.0 / (sw - 1)), ay = (int)(p.y * 65535.0 / (sh - 1));
        INPUT[] inp = new INPUT[1];
        inp[0].type = 0; inp[0].mi.dx = ax; inp[0].mi.dy = ay; inp[0].mi.dwFlags = 0x0001 | 0x8000;
        SendInput(1, inp, Marshal.SizeOf(typeof(INPUT)));
    }
    public static void Button(uint downFlag, uint upFlag) {
        INPUT[] inp = new INPUT[1];
        inp[0].type = 0; inp[0].mi.dwFlags = downFlag;
        SendInput(1, inp, Marshal.SizeOf(typeof(INPUT)));
        inp[0].mi.dwFlags = upFlag;
        SendInput(1, inp, Marshal.SizeOf(typeof(INPUT)));
    }
    public static void Down(uint flag) { INPUT[] inp = new INPUT[1]; inp[0].type = 0; inp[0].mi.dwFlags = flag; SendInput(1, inp, Marshal.SizeOf(typeof(INPUT))); }
    public static void Up(uint flag) { INPUT[] inp = new INPUT[1]; inp[0].type = 0; inp[0].mi.dwFlags = flag; SendInput(1, inp, Marshal.SizeOf(typeof(INPUT))); }
    [DllImport("user32.dll")] public static extern int GetSystemMetrics(int i);
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
    public static bool IsForeground(IntPtr h) { return GetForegroundWindow() == h; }
}
"@
$h = [SI]::FindWindowOf($Pid_)
if ($h -eq [IntPtr]::Zero) { "no-window"; exit 1 }
for ($i = 0; $i -lt 8 -and -not [SI]::IsForeground($h); $i++) {
    [SI]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 250
    if (-not [SI]::IsForeground($h)) {
        [SI]::keybd_event(0x12, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 40
        [SI]::keybd_event(0x09, 0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 60
        [SI]::keybd_event(0x09, 0, 2, [UIntPtr]::Zero); Start-Sleep -Milliseconds 40
        [SI]::keybd_event(0x12, 0, 2, [UIntPtr]::Zero); Start-Sleep -Milliseconds 700
    }
}
if (-not [SI]::IsForeground($h)) { "focus failed"; exit 1 }
Start-Sleep -Milliseconds 300
[SI]::MoveToCenter($h); Start-Sleep -Milliseconds 300
if ($Right) { [SI]::Down(0x0008); Start-Sleep -Milliseconds $HoldMs; [SI]::Up(0x0010) }
else { [SI]::Down(0x0002); Start-Sleep -Milliseconds $HoldMs; [SI]::Up(0x0004) }
Start-Sleep -Milliseconds 300
"sendinput click done hwnd=$h"
