param([int]$Pid_, [string]$Steps = "", [string]$OutDir = "C:\Users\1\Documents\Goety-Revelation\_compare\ingame_20261110")
$Steps = $Steps.Replace('QQ', '"')
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class Win32Seq {
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr hWnd, uint Msg, IntPtr wParam, IntPtr lParam);
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr hWnd, int n);
    [DllImport("user32.dll")] public static extern void SwitchToThisWindow(IntPtr hWnd, bool fAltTab);
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr hWnd, out RECT lpRect);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr hWnd, ref POINT lpPoint);
    [DllImport("user32.dll")] public static extern bool SetCursorPos(int X, int Y);
    [DllImport("user32.dll")] public static extern bool GetCursorPos(out POINT lpPoint);
    [DllImport("user32.dll")] public static extern void mouse_event(uint dwFlags, int dx, int dy, uint dwData, UIntPtr dwExtraInfo);
    [DllImport("user32.dll")] public static extern short VkKeyScan(char ch);
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, IntPtr pid);
    [DllImport("user32.dll", EntryPoint="GetWindowThreadProcessId")] public static extern uint GetWindowThreadProcessIdOut(IntPtr hWnd, out uint lpdwProcessId);
    [DllImport("kernel32.dll")] public static extern uint GetCurrentThreadId();
    [DllImport("user32.dll")] public static extern bool AttachThreadInput(uint idAttach, uint idAttachTo, bool fAttach);
    [DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern short GetKeyState(int vk);
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int Left, Top, Right, Bottom; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
    [StructLayout(LayoutKind.Sequential)] public struct MOUSEINPUT { public int dx; public int dy; public uint mouseData; public uint dwFlags; public uint time; public IntPtr dwExtraInfo; }
    [StructLayout(LayoutKind.Explicit)] public struct INPUTUNION { [FieldOffset(0)] public MOUSEINPUT mi; }
    [StructLayout(LayoutKind.Sequential)] public struct INPUT { public uint type; public INPUTUNION u; }
    [DllImport("user32.dll", SetLastError=true)] public static extern uint SendInput(uint nInputs, INPUT[] pInputs, int cbSize);
    public static uint ClickLeftSendInput() {
        INPUT[] a = new INPUT[2];
        a[0].type = 0; a[0].u.mi.dwFlags = 0x0002;
        a[1].type = 0; a[1].u.mi.dwFlags = 0x0004;
        return SendInput(2, a, Marshal.SizeOf(typeof(INPUT)));
    }
    public static uint ClickRightSendInput() {
        INPUT[] a = new INPUT[2];
        a[0].type = 0; a[0].u.mi.dwFlags = 0x0008;
        a[1].type = 0; a[1].u.mi.dwFlags = 0x0010;
        return SendInput(2, a, Marshal.SizeOf(typeof(INPUT)));
    }
    public static uint MouseDownSendInput() {
        INPUT[] a = new INPUT[1];
        a[0].type = 0; a[0].u.mi.dwFlags = 0x0002;
        return SendInput(1, a, Marshal.SizeOf(typeof(INPUT)));
    }
    public static uint MouseUpSendInput() {
        INPUT[] a = new INPUT[1];
        a[0].type = 0; a[0].u.mi.dwFlags = 0x0004;
        return SendInput(1, a, Marshal.SizeOf(typeof(INPUT)));
    }
    [DllImport("user32.dll")] public static extern int GetSystemMetrics(int n);
    public static void MoveAbsSendInput(int sx, int sy) {
        int w = GetSystemMetrics(0); int hgt = GetSystemMetrics(1);
        INPUT[] a = new INPUT[1];
        a[0].type = 0;
        a[0].u.mi.dx = (int)Math.Round(sx * 65535.0 / (w - 1));
        a[0].u.mi.dy = (int)Math.Round(sy * 65535.0 / (hgt - 1));
        a[0].u.mi.dwFlags = 0x0001 | 0x8000;
        SendInput(1, a, Marshal.SizeOf(typeof(INPUT)));
    }
}
"@
[Win32Seq]::SetProcessDPIAware() | Out-Null
$p = Get-Process -Id $Pid_ -ErrorAction SilentlyContinue
if (-not $p) { Write-Output "no-process"; exit 1 }
$h = $p.MainWindowHandle
if ($h -eq [IntPtr]::Zero) { Write-Output "no-window"; exit 1 }
$script:FocusLog = Join-Path $OutDir "_focus_log.txt"
if (-not (Test-Path $OutDir)) { New-Item -ItemType Directory -Path $OutDir -Force | Out-Null }
function LogLine([string]$msg) {
    $line = ("[{0}] {1}" -f (Get-Date -Format "HH:mm:ss.fff"), $msg)
    Add-Content -Path $script:FocusLog -Value $line -Encoding UTF8
    Write-Output ("LOG " + $msg)
}
function FgInfo() {
    $fg = [Win32Seq]::GetForegroundWindow()
    $fp = 0
    [Win32Seq]::GetWindowThreadProcessIdOut($fg, [ref]$fp) | Out-Null
    $ttl = "<none>"
    try { $ttl = (Get-Process -Id ([int]$fp) -ErrorAction Stop).MainWindowTitle } catch { }
    return [pscustomobject]@{ H = $fg.ToInt64(); Pid = [int]$fp; Title = $ttl }
}
function DoFocus([string]$tag = "auto") {
    $b = FgInfo
    [Win32Seq]::ShowWindow($h, 9) | Out-Null
    Start-Sleep -Milliseconds 120
    [Win32Seq]::keybd_event([byte]0x12, [byte]0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 60
    $r1 = [Win32Seq]::SetForegroundWindow($h)
    [Win32Seq]::SwitchToThisWindow($h, $true)
    [Win32Seq]::keybd_event([byte]0x12, [byte]0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 250
    $a1 = FgInfo
    $r2 = "skipped"
    if ($a1.H -ne $h.ToInt64()) {
        $fgT = [Win32Seq]::GetWindowThreadProcessId([IntPtr]$a1.H, [IntPtr]::Zero)
        $myT = [Win32Seq]::GetCurrentThreadId()
        [Win32Seq]::AttachThreadInput($myT, $fgT, $true) | Out-Null
        [Win32Seq]::BringWindowToTop($h) | Out-Null
        $r2 = [Win32Seq]::SetForegroundWindow($h)
        Start-Sleep -Milliseconds 200
        [Win32Seq]::AttachThreadInput($myT, $fgT, $false) | Out-Null
    }
    Start-Sleep -Milliseconds 200
    $a2 = FgInfo
    $ok = ($a2.H -eq $h.ToInt64())
    LogLine ("focus[{0}] before(hwnd=0x{1:X} pid={2} title='{3}') setfg={4}/{5} after(hwnd=0x{6:X} pid={7} title='{8}') mcFocused={9}" -f $tag, $b.H, $b.Pid, $b.Title, $r1, $r2, $a2.H, $a2.Pid, $a2.Title, $ok)
    return $ok
}
DoFocus "startup"

function PKSc([int]$vk, [int]$sc) {
    $lpDown = [IntPtr](($sc -shl 16) -bor 1)
    $lpUp = [IntPtr](0xC0000000 -bor ($sc -shl 16) -bor 1)
    [Win32Seq]::PostMessage($h, 0x0100, [IntPtr]$vk, $lpDown) | Out-Null
    Start-Sleep -Milliseconds 50
    [Win32Seq]::PostMessage($h, 0x0101, [IntPtr]$vk, $lpUp) | Out-Null
    Start-Sleep -Milliseconds 80
}
function PK([int]$vk) {
    [Win32Seq]::PostMessage($h, 0x0100, [IntPtr]$vk, [IntPtr]1) | Out-Null
    Start-Sleep -Milliseconds 40
    [Win32Seq]::PostMessage($h, 0x0101, [IntPtr]$vk, [IntPtr]0xC0000001) | Out-Null
    Start-Sleep -Milliseconds 50
}
function PCH([char]$c) {
    [Win32Seq]::PostMessage($h, 0x0102, [IntPtr][int]$c, [IntPtr]1) | Out-Null
    Start-Sleep -Milliseconds 12
}
function DoCmd([string]$text) {
    PK 0x54
    Start-Sleep -Milliseconds 350
    foreach ($ch in $text.ToCharArray()) { PCH $ch }
    Start-Sleep -Milliseconds 180
    PK 0x0D
    Start-Sleep -Milliseconds 650
}
function DoKey([int]$vk) { PK $vk; Start-Sleep -Milliseconds 550 }
function KeyTap([byte]$vk) {
    [Win32Seq]::keybd_event($vk, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 30
    [Win32Seq]::keybd_event($vk, 0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 35
}
function DoTypeChars([string]$text) {
    if (([Win32Seq]::GetKeyState(0x14) -band 1) -ne 0) { KeyTap 0x14; Start-Sleep -Milliseconds 200; Write-Output "capslock-toggled-off" }
    foreach ($ch in $text.ToCharArray()) {
        $v = [Win32Seq]::VkKeyScan($ch)
        if ($v -eq -1) { continue }
        $vk = [byte]($v -band 0xFF)
        $shift = ((($v -shr 8) -band 1) -eq 1)
        if ($shift) { [Win32Seq]::keybd_event([byte]0x10, [byte]0, 0, [UIntPtr]::Zero); Start-Sleep -Milliseconds 25 }
        KeyTap $vk
        if ($shift) { [Win32Seq]::keybd_event([byte]0x10, [byte]0, 2, [UIntPtr]::Zero); Start-Sleep -Milliseconds 25 }
    }
    Start-Sleep -Milliseconds 200
}
function DoTypeCmd([string]$text) {
    DoFocus | Out-Null
    KeyTap 0x54
    Start-Sleep -Milliseconds 500
    [Win32Seq]::keybd_event([byte]0x11, [byte]0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 40
    KeyTap 0x41
    [Win32Seq]::keybd_event([byte]0x11, [byte]0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 80
    KeyTap 0x2E
    Start-Sleep -Milliseconds 200
    DoTypeChars $text
    Start-Sleep -Milliseconds 100
    KeyTap 0x0D
    Start-Sleep -Milliseconds 900
}
function DoKeyHold([int]$vk, [int]$ms) {
    [Win32Seq]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 120
    [Win32Seq]::PostMessage($h, 0x0100, [IntPtr]$vk, [IntPtr]1) | Out-Null
    Start-Sleep -Milliseconds $ms
    [Win32Seq]::PostMessage($h, 0x0101, [IntPtr]$vk, [IntPtr]0xC0000001) | Out-Null
    Start-Sleep -Milliseconds 250
}
function DoDown() {
    [Win32Seq]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 150
    [Win32Seq]::PostMessage($h, 0x0204, [IntPtr]0x0002, [IntPtr]0x00010001) | Out-Null
    Start-Sleep -Milliseconds 150
}
function DoUp() {
    [Win32Seq]::PostMessage($h, 0x0205, [IntPtr]0x0000, [IntPtr]0x00010001) | Out-Null
    Start-Sleep -Milliseconds 300
}
function DoLeftClick([int]$x, [int]$y) {
    [Win32Seq]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 150
    $lp = [IntPtr](($y -shl 16) -bor ($x -band 0xFFFF))
    [Win32Seq]::PostMessage($h, 0x0200, [IntPtr]0, $lp) | Out-Null
    Start-Sleep -Milliseconds 100
    [Win32Seq]::PostMessage($h, 0x0201, [IntPtr]1, $lp) | Out-Null
    Start-Sleep -Milliseconds 120
    [Win32Seq]::PostMessage($h, 0x0202, [IntPtr]0, $lp) | Out-Null
    Start-Sleep -Milliseconds 400
}
function DoHold([int]$ms) {
    [Win32Seq]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 150
    [Win32Seq]::PostMessage($h, 0x0204, [IntPtr]0x0002, [IntPtr]0x00010001) | Out-Null
    Start-Sleep -Milliseconds $ms
    [Win32Seq]::PostMessage($h, 0x0205, [IntPtr]0x0000, [IntPtr]0x00010001) | Out-Null
    Start-Sleep -Milliseconds 300
}
function DoLeftDown() {
    [Win32Seq]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 150
    [Win32Seq]::PostMessage($h, 0x0201, [IntPtr]1, [IntPtr]((240 -shl 16) -bor 427)) | Out-Null
    Start-Sleep -Milliseconds 150
}
function DoLeftUp() {
    [Win32Seq]::PostMessage($h, 0x0202, [IntPtr]0, [IntPtr]((240 -shl 16) -bor 427)) | Out-Null
    Start-Sleep -Milliseconds 300
}
function DoShiftDown() {
    [Win32Seq]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 150
    [Win32Seq]::keybd_event([byte]0x10, [byte]0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 200
}
function DoShiftUp() {
    [Win32Seq]::keybd_event([byte]0x10, [byte]0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 200
}
function DoShiftClick() {
    [Win32Seq]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 250
    [Win32Seq]::keybd_event([byte]0x10, [byte]0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 200
    $cr = New-Object Win32Seq+RECT
    [Win32Seq]::GetClientRect($h, [ref]$cr) | Out-Null
    $pt = New-Object Win32Seq+POINT
    $pt.X = [int](($cr.Right - $cr.Left) / 2); $pt.Y = [int](($cr.Bottom - $cr.Top) / 2)
    [Win32Seq]::ClientToScreen($h, [ref]$pt) | Out-Null
    [Win32Seq]::SetCursorPos($pt.X, $pt.Y) | Out-Null
    Start-Sleep -Milliseconds 200
    [Win32Seq]::mouse_event(0x0002, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 80
    [Win32Seq]::mouse_event(0x0004, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 250
    [Win32Seq]::keybd_event([byte]0x10, [byte]0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 250
}
function DoShiftThrow([int]$ms) {
    [Win32Seq]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 250
    [Win32Seq]::keybd_event([byte]0x10, [byte]0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 200
    [Win32Seq]::PostMessage($h, 0x0204, [IntPtr]0x0002, [IntPtr]0x00010001) | Out-Null
    Start-Sleep -Milliseconds $ms
    [Win32Seq]::PostMessage($h, 0x0205, [IntPtr]0, [IntPtr]0x00010001) | Out-Null
    Start-Sleep -Milliseconds 250
    [Win32Seq]::keybd_event([byte]0x10, [byte]0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 250
}
function DoMoveTo([int]$x, [int]$y) {
    [Win32Seq]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 150
    $pt = New-Object Win32Seq+POINT
    $pt.X = $x; $pt.Y = $y
    [Win32Seq]::ClientToScreen($h, [ref]$pt) | Out-Null
    [Win32Seq]::SetCursorPos($pt.X, $pt.Y) | Out-Null
    Start-Sleep -Milliseconds 450
}
function DoClickAt([int]$x, [int]$y, [bool]$shift) {
    DoMoveTo $x $y
    if ($shift) {
        [Win32Seq]::keybd_event([byte]0x10, [byte]0, 0, [UIntPtr]::Zero)
        Start-Sleep -Milliseconds 180
    }
    [Win32Seq]::mouse_event(0x0002, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 80
    [Win32Seq]::mouse_event(0x0004, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 300
    if ($shift) {
        [Win32Seq]::keybd_event([byte]0x10, [byte]0, 2, [UIntPtr]::Zero)
        Start-Sleep -Milliseconds 200
    }
}
function DoRightClickAt([int]$x, [int]$y) {
    DoMoveTo $x $y
    [Win32Seq]::mouse_event(0x0008, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 80
    [Win32Seq]::mouse_event(0x0010, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 450
}
function DoRightClickMsg([int]$x, [int]$y) {
    [Win32Seq]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 150
    $lp = [IntPtr](($y -shl 16) -bor ($x -band 0xFFFF))
    [Win32Seq]::PostMessage($h, 0x0200, [IntPtr]0, $lp) | Out-Null
    Start-Sleep -Milliseconds 120
    [Win32Seq]::PostMessage($h, 0x0204, [IntPtr]2, $lp) | Out-Null
    Start-Sleep -Milliseconds 100
    [Win32Seq]::PostMessage($h, 0x0205, [IntPtr]0, $lp) | Out-Null
    Start-Sleep -Milliseconds 550
}
function DoRightHold([int]$ms) {
    [Win32Seq]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 150
    $lp = [IntPtr]((240 -shl 16) -bor 427)
    [Win32Seq]::PostMessage($h, 0x0200, [IntPtr]0, $lp) | Out-Null
    Start-Sleep -Milliseconds 120
    [Win32Seq]::PostMessage($h, 0x0204, [IntPtr]2, $lp) | Out-Null
    Start-Sleep -Milliseconds $ms
    [Win32Seq]::PostMessage($h, 0x0205, [IntPtr]0, $lp) | Out-Null
    Start-Sleep -Milliseconds 700
}
function DoMoveRelTo([int]$tx, [int]$ty) {
    [Win32Seq]::SetForegroundWindow($h) | Out-Null
    Start-Sleep -Milliseconds 150
    $pt = New-Object Win32Seq+POINT
    $pt.X = $tx; $pt.Y = $ty
    [Win32Seq]::ClientToScreen($h, [ref]$pt) | Out-Null
    $cur = New-Object Win32Seq+POINT
    [Win32Seq]::GetCursorPos([ref]$cur) | Out-Null
    $dx = $pt.X - $cur.X; $dy = $pt.Y - $cur.Y
    $steps = 25
    for ($i = 1; $i -le $steps; $i++) {
        [Win32Seq]::mouse_event(0x0001, [int][Math]::Round($dx / $steps), [int][Math]::Round($dy / $steps), 0, [UIntPtr]::Zero)
        Start-Sleep -Milliseconds 18
    }
    Start-Sleep -Milliseconds 300
}
function DoShot([string]$name) {
    [Win32Seq]::SetProcessDPIAware() | Out-Null
    $cr = New-Object Win32Seq+RECT
    [Win32Seq]::GetClientRect($h, [ref]$cr) | Out-Null
    $pt = New-Object Win32Seq+POINT
    $pt.X = 0; $pt.Y = 0
    [Win32Seq]::ClientToScreen($h, [ref]$pt) | Out-Null
    $w = $cr.Right - $cr.Left; $ht = $cr.Bottom - $cr.Top
    $bmp = New-Object System.Drawing.Bitmap($w, $ht)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($pt.X, $pt.Y, 0, 0, $bmp.Size)
    $full = Join-Path $OutDir $name
    $bmp.Save($full, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    Write-Output "shot: $full"
    Start-Sleep -Milliseconds 350
}

function DoSendInputMove([int]$x, [int]$y) {
    $pt = New-Object Win32Seq+POINT
    $pt.X = $x; $pt.Y = $y
    [Win32Seq]::ClientToScreen($h, [ref]$pt) | Out-Null
    [Win32Seq]::MoveAbsSendInput($pt.X, $pt.Y)
    Start-Sleep -Milliseconds 400
}
function DoLeftClickNoFocus([int]$x, [int]$y) {
    $lp = [IntPtr](($y -shl 16) -bor ($x -band 0xFFFF))
    [Win32Seq]::PostMessage($h, 0x0200, [IntPtr]0, $lp) | Out-Null
    Start-Sleep -Milliseconds 120
    [Win32Seq]::PostMessage($h, 0x0201, [IntPtr]1, $lp) | Out-Null
    Start-Sleep -Milliseconds 120
    [Win32Seq]::PostMessage($h, 0x0202, [IntPtr]0, $lp) | Out-Null
    Start-Sleep -Milliseconds 400
}
function DoBlur() {
    $cands = Get-Process | Where-Object { $_.MainWindowHandle -ne 0 -and $_.Id -ne $Pid_ -and $_.MainWindowHandle -ne $h } | Sort-Object Id
    if (-not $cands) { LogLine "blur: no-candidate"; return }
    $w = $cands[0]
    $ok = [Win32Seq]::SetForegroundWindow($w.MainWindowHandle)
    Start-Sleep -Milliseconds 400
    $f = FgInfo
    LogLine ("blur -> targetPid={0} targetTitle='{1}' setfg={2} now(hwnd=0x{3:X} pid={4} title='{5}') mcFocused={6}" -f $w.Id, $w.MainWindowTitle, $ok, $f.H, $f.Pid, $f.Title, ($f.H -eq $h.ToInt64()))
}
function DoSendInputRightClick([int]$x, [int]$y) {
    $pt = New-Object Win32Seq+POINT
    $pt.X = $x; $pt.Y = $y
    [Win32Seq]::ClientToScreen($h, [ref]$pt) | Out-Null
    [Win32Seq]::SetCursorPos($pt.X, $pt.Y) | Out-Null
    Start-Sleep -Milliseconds 300
    $n = [Win32Seq]::ClickRightSendInput()
    $err = [System.Runtime.InteropServices.Marshal]::GetLastWin32Error()
    LogLine ("sendinput right {0},{1} sent={2} err={3}" -f $x, $y, $n, $err)
    Start-Sleep -Milliseconds 450
}
function DoSendInputClick([int]$x, [int]$y) {
    $pt = New-Object Win32Seq+POINT
    $pt.X = $x; $pt.Y = $y
    [Win32Seq]::ClientToScreen($h, [ref]$pt) | Out-Null
    [Win32Seq]::SetCursorPos($pt.X, $pt.Y) | Out-Null
    Start-Sleep -Milliseconds 300
    $n = [Win32Seq]::ClickLeftSendInput()
    $err = [System.Runtime.InteropServices.Marshal]::GetLastWin32Error()
    LogLine ("sendinput click {0},{1} sent={2} err={3}" -f $x, $y, $n, $err)
    Start-Sleep -Milliseconds 450
}

foreach ($raw in $Steps.Split("|")) {
    $s = $raw.Trim()
    if ($s -eq "") { continue }
    $i = $s.IndexOf(":")
    $op = if ($i -gt 0) { $s.Substring(0, $i) } else { $s }
    $arg = if ($i -gt 0) { $s.Substring($i + 1) } else { "" }
    switch ($op) {
        "cmd" { DoCmd $arg; Write-Output "cmd: $arg" }
        "tcmd" { DoTypeCmd $arg; Write-Output "tcmd: $arg" }
        "type" { DoTypeChars $arg; Write-Output "type: $arg" }
        "pchars" { foreach ($ch in $arg.ToCharArray()) { PCH $ch }; Start-Sleep -Milliseconds 250; Write-Output "pchars: $arg" }
        "pcmd" {
            DoFocus | Out-Null
            PKSc 0x54 0x14
            Start-Sleep -Milliseconds 700
            [Win32Seq]::keybd_event([byte]0x11, [byte]0, 0, [UIntPtr]::Zero)
            Start-Sleep -Milliseconds 40
            KeyTap 0x41
            [Win32Seq]::keybd_event([byte]0x11, [byte]0, 2, [UIntPtr]::Zero)
            Start-Sleep -Milliseconds 80
            KeyTap 0x2E
            Start-Sleep -Milliseconds 200
            foreach ($ch in $arg.ToCharArray()) { PCH $ch }
            Start-Sleep -Milliseconds 250
            PKSc 0x0D 0x1C
            Start-Sleep -Milliseconds 1200
            Write-Output "pcmd: $arg"
        }
        "enter" { KeyTap 0x0D; Start-Sleep -Milliseconds 800; Write-Output "enter" }
        "pkey" { KeyTap ([Convert]::ToByte($arg, 16)); Start-Sleep -Milliseconds 500; Write-Output "pkey: $arg" }
        "pksc" {
            $kv = $arg.Split(":")
            $vk = [Convert]::ToInt32($kv[0],16); $sc = [Convert]::ToInt32($kv[1],16)
            [Win32Seq]::PostMessage($h, 0x0100, [IntPtr]$vk, [IntPtr](1 -bor ($sc -shl 16))) | Out-Null
            Start-Sleep -Milliseconds 60
            [Win32Seq]::PostMessage($h, 0x0101, [IntPtr]$vk, [IntPtr](0xC0000001 -bor ($sc -shl 16))) | Out-Null
            Start-Sleep -Milliseconds 500
            Write-Output "pksc: $arg"
        }
        "key" { DoKey ([Convert]::ToInt32($arg, 16)); Write-Output "key: $arg" }
        "khold" {
            $kv = $arg.Split(":")
            DoKeyHold ([Convert]::ToInt32($kv[0], 10)) ([int]$kv[1])
            Write-Output "khold: $arg"
        }
        "kholdr" {
            $kv = $arg.Split(":")
            $vk = [byte][Convert]::ToInt32($kv[0], 10)
            [Win32Seq]::SetForegroundWindow($h) | Out-Null
            Start-Sleep -Milliseconds 120
            [Win32Seq]::keybd_event($vk, 0, 0, [UIntPtr]::Zero)
            Start-Sleep -Milliseconds ([int]$kv[1])
            [Win32Seq]::keybd_event($vk, 0, 2, [UIntPtr]::Zero)
            Start-Sleep -Milliseconds 200
            Write-Output "kholdr: $arg"
        }
        "chord" {
            $kv = $arg.Split(":")
            $vkA = [byte][Convert]::ToInt32($kv[0], 10)
            $vkB = [byte][Convert]::ToInt32($kv[1], 10)
            [Win32Seq]::SetForegroundWindow($h) | Out-Null
            Start-Sleep -Milliseconds 120
            [Win32Seq]::keybd_event($vkA, 0, 0, [UIntPtr]::Zero)
            Start-Sleep -Milliseconds 200
            [Win32Seq]::keybd_event($vkB, 0, 0, [UIntPtr]::Zero)
            Start-Sleep -Milliseconds 60
            [Win32Seq]::keybd_event($vkB, 0, 2, [UIntPtr]::Zero)
            Start-Sleep -Milliseconds 200
            [Win32Seq]::keybd_event($vkA, 0, 2, [UIntPtr]::Zero)
            Start-Sleep -Milliseconds 400
            Write-Output "chord: $arg"
        }
        "kdown" {
            $vk = [byte][Convert]::ToInt32($arg, 16)
            [Win32Seq]::SetForegroundWindow($h) | Out-Null
            Start-Sleep -Milliseconds 100
            [Win32Seq]::PostMessage($h, 0x0100, [IntPtr]$vk, [IntPtr]1) | Out-Null
            Start-Sleep -Milliseconds 300
            Write-Output "kdown: $arg"
        }
        "kup" {
            $vk = [byte][Convert]::ToInt32($arg, 16)
            [Win32Seq]::PostMessage($h, 0x0101, [IntPtr]$vk, [IntPtr]0xC0000001) | Out-Null
            Start-Sleep -Milliseconds 300
            Write-Output "kup: $arg"
        }
        "mholdr" {
            [Win32Seq]::SetForegroundWindow($h) | Out-Null
            Start-Sleep -Milliseconds 120
            [Win32Seq]::mouse_event(0x0002, 0, 0, 0, [UIntPtr]::Zero)
            Start-Sleep -Milliseconds ([int]$arg)
            [Win32Seq]::mouse_event(0x0004, 0, 0, 0, [UIntPtr]::Zero)
            Start-Sleep -Milliseconds 250
            Write-Output "mholdr: $arg"
        }
        "mholdsi" {
            [Win32Seq]::SetForegroundWindow($h) | Out-Null
            Start-Sleep -Milliseconds 120
            [void][Win32Seq]::MouseDownSendInput()
            Start-Sleep -Milliseconds ([int]$arg)
            [void][Win32Seq]::MouseUpSendInput()
            Start-Sleep -Milliseconds 250
            Write-Output "mholdsi: $arg"
        }
        "lclick" {
            $kv = $arg.Split(":")
            $pre = FgInfo
            DoLeftClick ([int]$kv[0]) ([int]$kv[1])
            LogLine ("lclick {0} preFg='{1}' preMcFocused={2}" -f $arg, $pre.Title, ($pre.H -eq $h.ToInt64()))
        }
        "hold" { DoHold ([int]$arg); Write-Output "hold: $arg" }
        "rdown" { DoDown; Write-Output "rdown" }
        "rup" { DoUp; Write-Output "rup" }
        "ldown" { DoLeftDown; Write-Output "ldown" }
        "lup" { DoLeftUp; Write-Output "lup" }
        "mv" {
            $kv = $arg.Split(":")
            DoMoveTo ([int]$kv[0]) ([int]$kv[1]); Write-Output "mv: $arg"
        }
        "wheel" {
            DoFocus | Out-Null
            $d = [int]$arg * 120
            $u = [BitConverter]::ToUInt32([BitConverter]::GetBytes([int]$d), 0)
            [Win32Seq]::mouse_event(0x0800, 0, 0, $u, [UIntPtr]::Zero)
            Start-Sleep -Milliseconds 350
            Write-Output "wheel: $arg"
        }
        "mvr" {
            $kv = $arg.Split(":")
            DoMoveRelTo ([int]$kv[0]) ([int]$kv[1]); Write-Output "mvr: $arg"
        }
        "mdelta" {
            $kv = $arg.Split(":")
            [Win32Seq]::SetForegroundWindow($h) | Out-Null
            Start-Sleep -Milliseconds 150
            $dx = [int]$kv[0]; $dy = [int]$kv[1]
            $st = 20
            for ($k = 1; $k -le $st; $k++) {
                [Win32Seq]::mouse_event(0x0001, [int][Math]::Round($dx / $st), [int][Math]::Round($dy / $st), 0, [UIntPtr]::Zero)
                Start-Sleep -Milliseconds 15
            }
            Start-Sleep -Milliseconds 300
            Write-Output "mdelta: $arg"
        }
        "cl" {
            $kv = $arg.Split(":")
            $pre = FgInfo
            DoClickAt ([int]$kv[0]) ([int]$kv[1]) $false
            LogLine ("cl {0} preFg='{1}' preMcFocused={2}" -f $arg, $pre.Title, ($pre.H -eq $h.ToInt64()))
        }
        "rcl" {
            $kv = $arg.Split(":")
            $pre = FgInfo
            DoRightClickAt ([int]$kv[0]) ([int]$kv[1])
            LogLine ("rcl {0} preFg='{1}' preMcFocused={2}" -f $arg, $pre.Title, ($pre.H -eq $h.ToInt64()))
        }
        "rmsg" {
            $kv = $arg.Split(":")
            $pre = FgInfo
            DoRightClickMsg ([int]$kv[0]) ([int]$kv[1])
            LogLine ("rmsg {0} preFg='{1}' preMcFocused={2}" -f $arg, $pre.Title, ($pre.H -eq $h.ToInt64()))
        }
        "rhold" {
            DoRightHold ([int]$arg); Write-Output "rhold: $arg"
        }
        "rsi" {
            $pt = New-Object Win32Seq+POINT
            $pt.X = 427; $pt.Y = 240
            [Win32Seq]::ClientToScreen($h, [ref]$pt) | Out-Null
            [Win32Seq]::SetCursorPos($pt.X, $pt.Y) | Out-Null
            Start-Sleep -Milliseconds 300
            $n1 = [Win32Seq]::ClickRightSendInput()
            Start-Sleep -Milliseconds 500
            Write-Output "rsi sent=$n1"
        }
        "rsi2" {
            $pt = New-Object Win32Seq+POINT
            $pt.X = 427; $pt.Y = 240
            [Win32Seq]::ClientToScreen($h, [ref]$pt) | Out-Null
            [Win32Seq]::SetCursorPos($pt.X, $pt.Y) | Out-Null
            Start-Sleep -Milliseconds 300
            [Win32Seq]::keybd_event([byte]0x5D, [byte]0, 0, [UIntPtr]::Zero)
            Start-Sleep -Milliseconds 80
            [Win32Seq]::keybd_event([byte]0x5D, [byte]0, 2, [UIntPtr]::Zero)
            Start-Sleep -Milliseconds 500
            Write-Output "rsi2 apps-key"
        }
        "sc" {
            $kv = $arg.Split(":")
            DoClickAt ([int]$kv[0]) ([int]$kv[1]) $true; Write-Output "sc: $arg"
        }
        "shot" { DoShot $arg }
        "sdown" { DoShiftDown; Write-Output "sdown" }
        "sup" { DoShiftUp; Write-Output "sup" }
        "sclick" { DoShiftClick; Write-Output "sclick" }
        "sthrow" { DoShiftThrow ([int]$arg); Write-Output "sthrow: $arg" }
        "sleep" { Start-Sleep -Milliseconds ([int]$arg) }
        "focus" { $r = DoFocus $arg; Write-Output ("focusop: " + $r) }
        "blur" { DoBlur }
        "lclicknf" {
            $kv = $arg.Split(":")
            $pre = FgInfo
            DoLeftClickNoFocus ([int]$kv[0]) ([int]$kv[1])
            LogLine ("lclicknf {0} preFg='{1}' preMcFocused={2}" -f $arg, $pre.Title, ($pre.H -eq $h.ToInt64()))
        }
        "sinput" {
            $kv = $arg.Split(":")
            $pre = FgInfo
            DoSendInputClick ([int]$kv[0]) ([int]$kv[1])
            LogLine ("sinput {0} preFg='{1}' preMcFocused={2}" -f $arg, $pre.Title, ($pre.H -eq $h.ToInt64()))
        }
        "sinputr" {
            $kv = $arg.Split(":")
            $pre = FgInfo
            DoSendInputRightClick ([int]$kv[0]) ([int]$kv[1])
            LogLine ("sinputr {0} preFg='{1}' preMcFocused={2}" -f $arg, $pre.Title, ($pre.H -eq $h.ToInt64()))
        }
        "smove" {
            $kv = $arg.Split(":")
            DoSendInputMove ([int]$kv[0]) ([int]$kv[1])
            LogLine ("smove " + $arg)
        }
        "mark" { LogLine ("mark: " + $arg) }
        default { Write-Output "skip: $s" }
    }
}
Write-Output "done"
