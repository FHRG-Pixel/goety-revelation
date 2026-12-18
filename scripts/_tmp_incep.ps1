param(
    [ValidateSet("probe", "click", "move")] [string]$Mode = "click",
    [ValidateSet("left", "right")] [string]$Button = "left",
    [int]$HoldMs = 4500,
    [int]$Dx = 0,
    [int]$Dy = 0,
    [int]$Steps = 10,
    [string]$TargetPid = 0,
    [string]$ShotDir = "",
    [string]$Tag = "click",
    [string]$Dll = "C:\Users\1\Documents\Goety-Revelation\_tools\interception\extracted\Interception\library\x64\interception.dll"
)

$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing

Add-Type -TypeDefinition @"
using System;
using System.Runtime.InteropServices;

public class Incep
{
    [StructLayout(LayoutKind.Sequential)]
    public struct MouseStroke
    {
        public ushort state;
        public ushort flags;
        public short rolling;
        public int x;
        public int y;
        public uint information;
    }

    [UnmanagedFunctionPointer(CallingConvention.Cdecl)]
    public delegate int Predicate(int device);

    [DllImport(@"$Dll", CallingConvention = CallingConvention.Cdecl)]
    public static extern IntPtr interception_create_context();

    [DllImport(@"$Dll", CallingConvention = CallingConvention.Cdecl)]
    public static extern void interception_destroy_context(IntPtr context);

    [DllImport(@"$Dll", CallingConvention = CallingConvention.Cdecl)]
    public static extern void interception_set_filter(IntPtr context, Predicate predicate, ushort filter);

    [DllImport(@"$Dll", CallingConvention = CallingConvention.Cdecl)]
    public static extern ushort interception_get_filter(IntPtr context, int device);

    [DllImport(@"$Dll", CallingConvention = CallingConvention.Cdecl)]
    public static extern int interception_send(IntPtr context, int device, IntPtr stroke, uint nstroke);

    [DllImport(@"$Dll", CallingConvention = CallingConvention.Cdecl)]
    public static extern int interception_is_mouse(int device);

    public static Predicate MousePredicate = interception_is_mouse;

    public static void SetMouseFilter(IntPtr ctx, ushort filter)
    {
        interception_set_filter(ctx, MousePredicate, filter);
    }

    public static int Send(IntPtr ctx, int device, MouseStroke s)
    {
        int size = Marshal.SizeOf(typeof(MouseStroke));
        IntPtr p = Marshal.AllocHGlobal(size);
        try
        {
            Marshal.StructureToPtr(s, p, false);
            return interception_send(ctx, device, p, 1);
        }
        finally
        {
            Marshal.FreeHGlobal(p);
        }
    }

    [DllImport("user32.dll")]
    public static extern bool SetForegroundWindow(IntPtr hWnd);
    [DllImport("user32.dll")]
    public static extern bool ShowWindow(IntPtr hWnd, int nCmdShow);

    [StructLayout(LayoutKind.Sequential)]
    public struct RECT { public int Left, Top, Right, Bottom; }
    [StructLayout(LayoutKind.Sequential)]
    public struct POINT { public int X, Y; }
    [DllImport("user32.dll")]
    public static extern bool GetClientRect(IntPtr hWnd, out RECT r);
    [DllImport("user32.dll")]
    public static extern bool ClientToScreen(IntPtr hWnd, ref POINT p);
    [DllImport("user32.dll")]
    public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll", EntryPoint = "GetWindowThreadProcessId")]
    public static extern uint GetWindowThreadProcessIdOut(IntPtr hWnd, out uint lpdwProcessId);
    [DllImport("kernel32.dll")]
    public static extern uint GetCurrentThreadId();
    [DllImport("user32.dll")]
    public static extern bool AttachThreadInput(uint idAttach, uint idAttachTo, bool fAttach);
    [DllImport("user32.dll")]
    public static extern bool BringWindowToTop(IntPtr hWnd);
    [DllImport("user32.dll")]
    public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
    [DllImport("user32.dll")]
    public static extern void SwitchToThisWindow(IntPtr hWnd, bool fAltTab);
    [DllImport("user32.dll")]
    public static extern bool SetProcessDPIAware();
    [DllImport("user32.dll")]
    public static extern bool SetWindowPos(IntPtr hWnd, IntPtr hWndInsertAfter, int X, int Y, int cx, int cy, uint uFlags);
}
"@

function Shot([string]$name) {
    if ($ShotDir -eq "" -or $TargetPid -le 0) { return }
    if (-not (Test-Path $ShotDir)) { New-Item -ItemType Directory -Path $ShotDir -Force | Out-Null }
    $gp = Get-Process -Id $TargetPid -ErrorAction SilentlyContinue
    if (-not $gp) { return }
    $hw = $gp.MainWindowHandle
    $r = New-Object Incep+RECT
    [Incep]::GetClientRect($hw, [ref]$r) | Out-Null
    $pt = New-Object Incep+POINT
    $pt.X = 0; $pt.Y = 0
    [Incep]::ClientToScreen($hw, [ref]$pt) | Out-Null
    $w = $r.Right - $r.Left; $h = $r.Bottom - $r.Top
    $bmp = New-Object System.Drawing.Bitmap($w, $h)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($pt.X, $pt.Y, 0, 0, $bmp.Size)
    $full = Join-Path $ShotDir $name
    $bmp.Save($full, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    Write-Output ("SHOT=" + $full)
}

function Focus-Target([int]$procId) {
    if ($procId -le 0) { return $true }
    $p = Get-Process -Id $procId -ErrorAction SilentlyContinue
    if (-not $p -or $p.MainWindowHandle -eq 0) { Write-Output "FOCUS=none"; return $false }
    $h = $p.MainWindowHandle
    $script:GameHwnd = $h
    [Incep]::SetProcessDPIAware() | Out-Null
    [Incep]::ShowWindow($h, 9) | Out-Null
    [Incep]::SetWindowPos($h, [IntPtr]::Zero, 0, 0, 0, 0, 0x0001 -bor 0x0002 -bor 0x0040) | Out-Null
    Start-Sleep -Milliseconds 150
    [Incep]::keybd_event([byte]0x12, [byte]0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 60
    $r1 = [Incep]::SetForegroundWindow($h)
    [Incep]::SwitchToThisWindow($h, $true)
    [Incep]::keybd_event([byte]0x12, [byte]0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 250
    $fg = [Incep]::GetForegroundWindow()
    if ($fg -ne $h) {
        $fgPid = 0
        [Incep]::GetWindowThreadProcessIdOut($fg, [ref]$fgPid) | Out-Null
        $fgT = [Incep]::GetWindowThreadProcessId($fg, [IntPtr]::Zero)
        $myT = [Incep]::GetCurrentThreadId()
        [Incep]::AttachThreadInput($myT, $fgT, $true) | Out-Null
        [Incep]::BringWindowToTop($h) | Out-Null
        [Incep]::SetForegroundWindow($h) | Out-Null
        Start-Sleep -Milliseconds 200
        [Incep]::AttachThreadInput($myT, $fgT, $false) | Out-Null
    }
    Start-Sleep -Milliseconds 250
    $fg2 = [Incep]::GetForegroundWindow()
    $ok = ($fg2 -eq $h)
    Write-Output ("FOCUS=" + $ok + " hwnd=0x" + $h.ToString("X") + " fg=0x" + $fg2.ToString("X") + " title='" + $p.MainWindowTitle + "'")
    return $ok
}

$focused = Focus-Target $TargetPid
if ($TargetPid -gt 0 -and -not $focused) {
    Write-Output "RESULT=FAIL"
    Write-Output "NOTE=game-not-foreground-abort"
    [Environment]::Exit(3)
}

$device = 11   # INTERCEPTION_MOUSE(0)
$ctx = [Incep]::interception_create_context()
if ($ctx -eq [IntPtr]::Zero) {
    Write-Output "CTX=NULL"
    Write-Output "RESULT=FAIL"
    Write-Output "NOTE=create_context 返回空，可能缺少权限或驱动未就绪"
    exit 2
}
Write-Output ("CTX=0x" + $ctx.ToString("X"))

try {
    # 放行模式：过滤器置 0，不截获任何物理鼠标事件
    [Incep]::SetMouseFilter($ctx, 0)
    $f = [Incep]::interception_get_filter($ctx, $device)
    Write-Output ("FILTER=" + $f)

    if ($Mode -eq "probe") {
        Write-Output "RESULT=PASS"
        Write-Output "NOTE=probe only"
    }
    elseif ($Mode -eq "move") {
        $sent = 0
        $sx = 0; $sy = 0
        for ($i = 0; $i -lt $Steps; $i++) {
            $sx = [int][Math]::Round($Dx / $Steps)
            $sy = [int][Math]::Round($Dy / $Steps)
            $s = New-Object Incep+MouseStroke
            $s.state = 0; $s.flags = 0; $s.rolling = 0; $s.x = $sx; $s.y = $sy; $s.information = 0
            $r = [Incep]::Send($ctx, $device, $s)
            if ($r -eq 1) { $sent++ }
            Start-Sleep -Milliseconds 25
        }
        Write-Output ("MOVE_SENT=" + $sent + "/" + $Steps + " dx=" + $Dx + " dy=" + $Dy)
        Write-Output $(if ($sent -eq $Steps) { "RESULT=PASS" } else { "RESULT=FAIL" })
    }
    else {
        $downState = if ($Button -eq "right") { 0x0004 } else { 0x0001 }
        $upState = if ($Button -eq "right") { 0x0008 } else { 0x0002 }
        $down = New-Object Incep+MouseStroke
        $down.state = $downState; $down.flags = 0; $down.rolling = 0; $down.x = 0; $down.y = 0; $down.information = 0
        $up = New-Object Incep+MouseStroke
        $up.state = $upState; $up.flags = 0; $up.rolling = 0; $up.x = 0; $up.y = 0; $up.information = 0

        $fgOk = $true
        if ($TargetPid -gt 0) {
            $h2 = (Get-Process -Id $TargetPid -ErrorAction SilentlyContinue).MainWindowHandle
            $fgOk = ([Incep]::GetForegroundWindow() -eq $h2)
        }
        Write-Output ("FG_BEFORE_DOWN=" + $fgOk)
        Shot ($Tag + "_pre.png")

        if (-not $fgOk) {
            Write-Output "RESULT=FAIL"
            Write-Output "NOTE=foreground-lost-before-down"
        }
        else {
            $rd = 0
            $ru = 0
            $t0 = Get-Date
            try {
                # 预热点击：若窗口只是 foreground 未激活，首次点击会被用于激活
                [void][Incep]::Send($ctx, $device, $down)
                Start-Sleep -Milliseconds 80
                [void][Incep]::Send($ctx, $device, $up)
                Write-Output "PRIME_SENT=1"
                Start-Sleep -Milliseconds 350
                $rd = [Incep]::Send($ctx, $device, $down)
                Write-Output ("SEND_DOWN=" + $rd)
                Start-Sleep -Milliseconds 1200
                Shot ($Tag + "_mid1.png")
                Start-Sleep -Milliseconds 1400
                Shot ($Tag + "_mid2.png")
                $remain = $HoldMs - 2600
                if ($remain -gt 0) { Start-Sleep -Milliseconds $remain }
            }
            finally {
                $ru = [Incep]::Send($ctx, $device, $up)
                Write-Output ("SEND_UP=" + $ru)
            }
            $ms = [int]((Get-Date) - $t0).TotalMilliseconds
            Write-Output ("HOLD_MS=" + $ms)
            Start-Sleep -Milliseconds 500
            Shot ($Tag + "_after.png")
            Write-Output $(if ($rd -eq 1 -and $ru -eq 1) { "RESULT=PASS" } else { "RESULT=FAIL" })
        }
    }
}
finally {
    [Incep]::interception_destroy_context($ctx)
    Write-Output "CTX_DESTROYED=1"
}
[Environment]::Exit(0)
