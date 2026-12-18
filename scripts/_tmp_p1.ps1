param(
    [string]$Action = "focus",
    [string]$Text = "",
    [int]$Ms = 4200,
    [string]$Path = "C:\Users\1\Documents\Goety-Revelation\_p1_shot.png",
    [int]$Pid_ = 0,
    [switch]$FromFile
)

Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;
public class Win32P1 {
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr hWnd, int nCmdShow);
    [DllImport("user32.dll")] public static extern void SwitchToThisWindow(IntPtr hWnd, bool fAltTab);
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr hWnd, uint Msg, IntPtr wParam, IntPtr lParam);
    [DllImport("user32.dll")] public static extern bool SetCursorPos(int X, int Y);
    [DllImport("user32.dll")] public static extern void mouse_event(uint dwFlags, uint dx, uint dy, uint dwData, UIntPtr dwExtraInfo);
    [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr hWnd, out RECT lpRect);
    [DllImport("user32.dll")] public static extern bool GetClientRect(IntPtr hWnd, out RECT lpRect);
    [DllImport("user32.dll")] public static extern bool ClientToScreen(IntPtr hWnd, ref POINT lpPoint);
    [DllImport("user32.dll")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);
    [DllImport("user32.dll")] public static extern uint SendInput(uint nInputs, INPUT[] pInputs, int cbSize);
    [StructLayout(LayoutKind.Sequential)] public struct RECT { public int Left, Top, Right, Bottom; }
    [StructLayout(LayoutKind.Sequential)] public struct POINT { public int X, Y; }
    [StructLayout(LayoutKind.Sequential)] public struct INPUT { public uint type; public U u; }
    [StructLayout(LayoutKind.Explicit)] public struct U { [FieldOffset(0)] public KEYBDINPUT ki; }
    [StructLayout(LayoutKind.Sequential)] public struct KEYBDINPUT { public ushort wVk; public ushort wScan; public uint dwFlags; public uint time; public IntPtr dwExtraInfo; }
}
"@

function Get-GameWindow {
    param([int]$ProcessId)
    if ($ProcessId -gt 0) {
        return (Get-Process -Id $ProcessId -ErrorAction SilentlyContinue).MainWindowHandle
    }
    return (Get-Process javaw -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle -like "*Minecraft*" } | Select-Object -First 1).MainWindowHandle
}

function Get-ClientBox {
    param([IntPtr]$Handle)
    $cr = New-Object Win32P1+RECT
    [Win32P1]::GetClientRect($Handle, [ref]$cr) | Out-Null
    $pt = New-Object Win32P1+POINT
    $pt.X = 0; $pt.Y = 0
    [Win32P1]::ClientToScreen($Handle, [ref]$pt) | Out-Null
    return @{ Left = $pt.X; Top = $pt.Y; Width = $cr.Right - $cr.Left; Height = $cr.Bottom - $cr.Top }
}

function Send-UnicodeText {
    param([string]$s)
    foreach ($ch in $s.ToCharArray()) {
        $inputs = New-Object Win32P1+INPUT[] 2
        $inputs[0].type = 1
        $inputs[0].u.ki.wScan = [uint16][char]$ch
        $inputs[0].u.ki.dwFlags = 4
        $inputs[1].type = 1
        $inputs[1].u.ki.wScan = [uint16][char]$ch
        $inputs[1].u.ki.dwFlags = 6
        [Win32P1]::SendInput(2, $inputs, [Runtime.InteropServices.Marshal]::SizeOf([type][Win32P1+INPUT])) | Out-Null
        Start-Sleep -Milliseconds 12
    }
}

function Send-Vk {
    param([byte]$vk)
    [Win32P1]::keybd_event($vk, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 40
    [Win32P1]::keybd_event($vk, 0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 60
}

if ($FromFile -and (Test-Path $Text)) {
    $Text = (Get-Content -Raw -Path $Text).Trim()
}
$hWnd = Get-GameWindow -ProcessId $Pid_
if ($hWnd -eq [IntPtr]::Zero) { Write-Output "no-window"; exit 1 }
[Win32P1]::SetProcessDPIAware() | Out-Null
$act = $false
try { $act = (New-Object -ComObject WScript.Shell).AppActivate($Pid_) } catch { }
# 发送 ALT 解锁 Windows 前台锁定，再强制置前
[Win32P1]::keybd_event(0x12, 0, 0, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 60
[Win32P1]::keybd_event(0x12, 0, 2, [UIntPtr]::Zero)
[Win32P1]::ShowWindow($hWnd, 9) | Out-Null
[Win32P1]::SwitchToThisWindow($hWnd, $true)
$sfw = [Win32P1]::SetForegroundWindow($hWnd)
$fg = [Win32P1]::GetForegroundWindow()
Write-Output "AppActivate=$act SetForegroundWindow=$sfw hWnd=$hWnd foreground=$fg match=$($fg -eq $hWnd)"
Start-Sleep -Milliseconds 600

if ($Action -eq "close") {
    [Win32P1]::PostMessage($hWnd, 0x0010, [IntPtr]::Zero, [IntPtr]::Zero) | Out-Null
    Write-Output "sent WM_CLOSE"
}
elseif ($Action -eq "command") {
    Send-Vk 0x54          # T 打开聊天
    Start-Sleep -Milliseconds 350
    Send-UnicodeText $Text
    Start-Sleep -Milliseconds 200
    Send-Vk 0x0D          # Enter
    Start-Sleep -Milliseconds 400
    Write-Output "sent: $Text"
}
elseif ($Action -eq "drag") {
    $parts = $Text.Split(",")
    $x1 = [int]$parts[0]; $y1 = [int]$parts[1]
    $x2 = [int]$parts[2]; $y2 = [int]$parts[3]
    function MakeLParam([int]$x, [int]$y) { return [IntPtr](($y -shl 16) -bor ($x -band 0xFFFF)) }
    [Win32P1]::PostMessage($hWnd, 0x0200, [IntPtr]0, (MakeLParam $x1 $y1)) | Out-Null
    Start-Sleep -Milliseconds 80
    [Win32P1]::PostMessage($hWnd, 0x0201, [IntPtr]1, (MakeLParam $x1 $y1)) | Out-Null
    Start-Sleep -Milliseconds 120
    for ($i = 1; $i -le 8; $i++) {
        $mx = [int]($x1 + ($x2 - $x1) * $i / 8)
        $my = [int]($y1 + ($y2 - $y1) * $i / 8)
        [Win32P1]::PostMessage($hWnd, 0x0200, [IntPtr]1, (MakeLParam $mx $my)) | Out-Null
        Start-Sleep -Milliseconds 40
    }
    [Win32P1]::PostMessage($hWnd, 0x0202, [IntPtr]0, (MakeLParam $x2 $y2)) | Out-Null
    Write-Output "dragged $x1,$y1 -> $x2,$y2"
}
elseif ($Action -eq "click2") {
    $box = Get-ClientBox -Handle $hWnd
    $parts = $Text.Split(",")
    $cx = [int]$parts[0]
    $cy = [int]$parts[1]
    $lp = [IntPtr](($cy -shl 16) -bor ($cx -band 0xFFFF))
    [Win32P1]::PostMessage($hWnd, 0x0200, [IntPtr]0, $lp) | Out-Null
    Start-Sleep -Milliseconds 80
    [Win32P1]::PostMessage($hWnd, 0x0201, [IntPtr]1, $lp) | Out-Null
    Start-Sleep -Milliseconds 120
    [Win32P1]::PostMessage($hWnd, 0x0202, [IntPtr]0, $lp) | Out-Null
    Write-Output "posted WM_LBUTTON at $cx,$cy"
}
elseif ($Action -eq "wheel2") {
    $box = Get-ClientBox -Handle $hWnd
    $parts = $Text.Split(",")
    $sx = $box.Left + [int]$parts[0]
    $sy = $box.Top + [int]$parts[1]
    $delta = [int]([int]$parts[2] * 120)
    $wp = [IntPtr](($delta -shl 16) -band 0xFFFF0000)
    $lp = [IntPtr](($sy -shl 16) -bor ($sx -band 0xFFFF))
    $clp = [IntPtr]((([int]$parts[1]) -shl 16) -bor ([int]$parts[0] -band 0xFFFF))
    [Win32P1]::PostMessage($hWnd, 0x0200, [IntPtr]0, $clp) | Out-Null
    Start-Sleep -Milliseconds 60
    [Win32P1]::PostMessage($hWnd, 0x020A, $wp, $lp) | Out-Null
    Write-Output "posted WM_MOUSEWHEEL delta=$delta at screen $sx,$sy"
}
elseif ($Action -eq "wheel") {
    $rect = New-Object Win32P1+RECT
    [Win32P1]::GetWindowRect($hWnd, [ref]$rect) | Out-Null
    $sx = [int](($rect.Right - $rect.Left) / 2) + $rect.Left
    $sy = [int](($rect.Bottom - $rect.Top) / 2) + $rect.Top
    $delta = [int]([int]$Text * 120)
    $wp = [IntPtr](($delta -shl 16) -band 0xFFFF0000)
    $lp = [IntPtr](($sy -shl 16) -bor ($sx -band 0xFFFF))
    [Win32P1]::PostMessage($hWnd, 0x020A, $wp, $lp) | Out-Null
    Write-Output "posted WM_MOUSEWHEEL delta=$delta at $sx,$sy"
}
elseif ($Action -eq "rclick2") {
    $box = Get-ClientBox -Handle $hWnd
    $cx = [int]($box.Width / 2)
    $cy = [int]($box.Height / 2)
    $lp = [IntPtr](($cy -shl 16) -bor ($cx -band 0xFFFF))
    [Win32P1]::PostMessage($hWnd, 0x0204, [IntPtr]1, $lp) | Out-Null
    Start-Sleep -Milliseconds 120
    [Win32P1]::PostMessage($hWnd, 0x0205, [IntPtr]0, $lp) | Out-Null
    Write-Output "posted WM_RBUTTON at $cx,$cy"
}
elseif ($Action -eq "click1") {
    $box = Get-ClientBox -Handle $hWnd
    [Win32P1]::SetCursorPos($box.Left + [int]($box.Width / 2), $box.Top + [int]($box.Height / 2)) | Out-Null
    Start-Sleep -Milliseconds 150
    [Win32P1]::mouse_event(0x0008, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds $Ms
    [Win32P1]::mouse_event(0x0010, 0, 0, 0, [UIntPtr]::Zero)
    Write-Output "single right-click at center (hold $Ms ms)"
}
elseif ($Action -eq "rclick") {
    $box = Get-ClientBox -Handle $hWnd
    [Win32P1]::SetCursorPos($box.Left + [int]($box.Width / 2), $box.Top + [int]($box.Height / 2)) | Out-Null
    Start-Sleep -Milliseconds 120
    [Win32P1]::mouse_event(0x0008, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 90
    [Win32P1]::mouse_event(0x0010, 0, 0, 0, [UIntPtr]::Zero)
    Write-Output "right-clicked at center"
}
elseif ($Action -eq "hold-right") {
    [Win32P1]::mouse_event(0x0008, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds $Ms
    [Win32P1]::mouse_event(0x0010, 0, 0, 0, [UIntPtr]::Zero)
    Write-Output "held-right: $Ms ms"
}
elseif ($Action -eq "hold-right-shots") {
    $rect = New-Object Win32P1+RECT
    [Win32P1]::GetWindowRect($hWnd, [ref]$rect) | Out-Null
    $w = $rect.Right - $rect.Left
    $h = $rect.Bottom - $rect.Top
    function Save-Shot([string]$p) {
        $bmp = New-Object System.Drawing.Bitmap($w, $h)
        $g = [System.Drawing.Graphics]::FromImage($bmp)
        $g.CopyFromScreen($rect.Left, $rect.Top, 0, 0, $bmp.Size)
        $bmp.Save($p, [System.Drawing.Imaging.ImageFormat]::Png)
        $g.Dispose(); $bmp.Dispose()
    }
    [Win32P1]::mouse_event(0x0008, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 1000
    Save-Shot "C:\Users\1\Documents\Goety-Revelation\_p1_hold_1s.png"
    Start-Sleep -Milliseconds 3500
    Save-Shot "C:\Users\1\Documents\Goety-Revelation\_p1_hold_4_5s.png"
    [Win32P1]::mouse_event(0x0010, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 1200
    Save-Shot "C:\Users\1\Documents\Goety-Revelation\_p1_after_release.png"
    Write-Output "hold-right-shots saved"
}
elseif ($Action -eq "hold-right-shot") {
    [Win32P1]::mouse_event(0x0008, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 3800
    $rect = New-Object Win32P1+RECT
    [Win32P1]::GetWindowRect($hWnd, [ref]$rect) | Out-Null
    $w = $rect.Right - $rect.Left
    $h = $rect.Bottom - $rect.Top
    $bmp = New-Object System.Drawing.Bitmap($w, $h)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($rect.Left, $rect.Top, 0, 0, $bmp.Size)
    $bmp.Save($Path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    $remain = $Ms - 3800
    if ($remain -gt 0) { Start-Sleep -Milliseconds $remain }
    [Win32P1]::mouse_event(0x0010, 0, 0, 0, [UIntPtr]::Zero)
    Write-Output "held-right-shot: $Ms ms, shot at 3800ms -> $Path"
}
elseif ($Action -eq "click" -or $Action -eq "shift-click") {
    $box = Get-ClientBox -Handle $hWnd
    $parts = $Text.Split(",")
    $x = $box.Left + [int]$parts[0]
    $y = $box.Top + [int]$parts[1]
    [Win32P1]::SetCursorPos($x, $y) | Out-Null
    Start-Sleep -Milliseconds 150
    if ($Action -eq "shift-click") {
        [Win32P1]::keybd_event(0x10, 0, 0, [UIntPtr]::Zero)
        Start-Sleep -Milliseconds 80
    }
    [Win32P1]::mouse_event(0x0002, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 80
    [Win32P1]::mouse_event(0x0004, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 120
    if ($Action -eq "shift-click") {
        [Win32P1]::keybd_event(0x10, 0, 2, [UIntPtr]::Zero)
    }
    Write-Output "$Action at $($parts[0]),$($parts[1])"
}
elseif ($Action -eq "paste-command") {
    Set-Clipboard -Value $Text
    Start-Sleep -Milliseconds 150
    Send-Vk 0x54
    Start-Sleep -Milliseconds 400
    [Win32P1]::keybd_event(0x11, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 80
    Send-Vk 0x56
    Start-Sleep -Milliseconds 80
    [Win32P1]::keybd_event(0x11, 0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 700
    Send-Vk 0x0D
    Start-Sleep -Milliseconds 350
    Send-Vk 0x0D
    Start-Sleep -Milliseconds 400
    Write-Output "pasted: $Text"
}
elseif ($Action -eq "paste-text") {
    Set-Clipboard -Value $Text
    Start-Sleep -Milliseconds 150
    Send-Vk 0x54
    Start-Sleep -Milliseconds 400
    [Win32P1]::keybd_event(0x11, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 80
    Send-Vk 0x56
    Start-Sleep -Milliseconds 80
    [Win32P1]::keybd_event(0x11, 0, 2, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds 300
    Write-Output "pasted-text(no enter): $Text"
}
elseif ($Action -eq "v-shots") {
    $box = Get-ClientBox -Handle $hWnd
    $w = $box.Width
    $h = $box.Height
    $dir = "C:\Users\1\Documents\Goety-Revelation\goety-revelation\docs\p2-timestop"
    if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Path $dir -Force | Out-Null }
    function Save-ShotV([string]$p) {
        $bmp = New-Object System.Drawing.Bitmap($w, $h)
        $g = [System.Drawing.Graphics]::FromImage($bmp)
        $g.CopyFromScreen($box.Left, $box.Top, 0, 0, $bmp.Size)
        $bmp.Save($p, [System.Drawing.Imaging.ImageFormat]::Png)
        $g.Dispose(); $bmp.Dispose()
    }
    Send-Vk 0x56
    Save-ShotV "$dir\v-f0.png"
    Start-Sleep -Milliseconds 300
    Save-ShotV "$dir\v-f03.png"
    Start-Sleep -Milliseconds 400
    Save-ShotV "$dir\v-f07.png"
    Start-Sleep -Milliseconds 800
    Save-ShotV "$dir\v-f15.png"
    Write-Output "v-shots saved to $dir"
}
elseif ($Action -eq "wait") {
    $end = (Get-Date).AddMilliseconds($Ms)
    while ((Get-Date) -lt $end) {
        [Win32P1]::SetForegroundWindow($hWnd) | Out-Null
        Start-Sleep -Milliseconds 400
    }
    Write-Output "waited $Ms ms (focus pinned)"
}
elseif ($Action -eq "lhold2") {
    if ([string]::IsNullOrWhiteSpace($Text)) { $cx = 640; $cy = 360 } else { $p2 = $Text.Split(","); $cx = [int]$p2[0]; $cy = [int]$p2[1] }
    $lp = [IntPtr](($cy -shl 16) -bor ($cx -band 0xFFFF))
    [Win32P1]::PostMessage($hWnd, 0x0200, [IntPtr]0, $lp) | Out-Null
    Start-Sleep -Milliseconds 50
    [Win32P1]::PostMessage($hWnd, 0x0201, [IntPtr]1, $lp) | Out-Null
    Start-Sleep -Milliseconds $Ms
    [Win32P1]::PostMessage($hWnd, 0x0202, [IntPtr]0, $lp) | Out-Null
    Write-Output "posted WM_LBUTTONDOWN hold $Ms ms at $cx,$cy"
}
elseif ($Action -eq "hold-left") {
    $rect = New-Object Win32P1+RECT
    [Win32P1]::GetWindowRect($hWnd, [ref]$rect) | Out-Null
    $cx = $rect.Left + [int](($rect.Right - $rect.Left) / 2)
    $cy = $rect.Top + [int](($rect.Bottom - $rect.Top) / 2)
    [Win32P1]::SetCursorPos($cx, $cy) | Out-Null
    Start-Sleep -Milliseconds 120
    [Win32P1]::mouse_event(0x0002, 0, 0, 0, [UIntPtr]::Zero)
    Start-Sleep -Milliseconds $Ms
    [Win32P1]::mouse_event(0x0004, 0, 0, 0, [UIntPtr]::Zero)
    Write-Output "held-left: $Ms ms"
}
elseif ($Action -eq "shot") {
    $box = Get-ClientBox -Handle $hWnd
    $w = $box.Width
    $h = $box.Height
    $bmp = New-Object System.Drawing.Bitmap($w, $h)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.CopyFromScreen($box.Left, $box.Top, 0, 0, $bmp.Size)
    $bmp.Save($Path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    Write-Output "saved: $Path ($w x $h)"
}
elseif ($Action -eq "key") {
    if ($Text -eq "e") { Send-Vk 0x45 }
    elseif ($Text -eq "f5") { Send-Vk 0x74 }
    elseif ($Text -eq "esc") { Send-Vk 0x1B }
    elseif ($Text -eq "t") { Send-Vk 0x54 }
    elseif ($Text -eq "v") { Send-Vk 0x56 }
    elseif ($Text -eq "slash") { Send-Vk 0xBF }
    elseif ($Text -eq "enter") { Send-Vk 0x0D }
    elseif ($Text -eq "tab") { Send-Vk 0x09 }
    elseif ($Text -eq "1") { Send-Vk 0x31 }
    elseif ($Text -eq "2") { Send-Vk 0x32 }
    elseif ($Text -eq "3") { Send-Vk 0x33 }
    elseif ($Text -eq "4") { Send-Vk 0x34 }
    elseif ($Text -eq "5") { Send-Vk 0x35 }
    elseif ($Text -eq "6") { Send-Vk 0x36 }
    elseif ($Text -eq "7") { Send-Vk 0x37 }
    elseif ($Text -eq "8") { Send-Vk 0x38 }
    elseif ($Text -eq "9") { Send-Vk 0x39 }
    else { Write-Output "unknown-key: $Text" }
    Write-Output "key: $Text"
}
elseif ($Action -eq "focus") {
    Write-Output "focused"
}
