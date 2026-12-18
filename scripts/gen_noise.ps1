# 生成一张可无缝平铺的灰度噪声贴图（工单 S0 附属项，供 C6/C7 使用）。
#
# 用法（在仓库根目录或任意位置执行均可）：
#   powershell -ExecutionPolicy Bypass -File tools/gen_noise.ps1
#   powershell -ExecutionPolicy Bypass -File tools/gen_noise.ps1 -Size 256 -Seed 20261107
#
# 算法：在周期格点上取哈希值做平滑值噪声，每个八度的格点周期都能整除贴图边长，
# 因此左右/上下边界天然接缝。四个八度按 1 + 1/2 + 1/4 + 1/8 叠加后归一化。
# 输出：assets/goety_revelation/textures/ui/noise.png（32 位 ARGB，A=255）

param(
    [string]$Output = (Join-Path $PSScriptRoot "..\src\main\resources\assets\goety_revelation\textures\ui\noise.png"),
    [int]$Size = 256,
    [int]$Seed = 20261107,
    [int]$Octaves = 4
)

$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing

if ($Size -le 0 -or ($Size -band ($Size - 1)) -ne 0) {
    throw "Size 必须是 2 的幂（当前 $Size），否则周期格点无法整除贴图边长。"
}

# 32 位整数哈希，返回 [0,1)。全程使用有符号 int64 并显式掩码，避免无符号位移溢出。
function Get-Hash([int]$x, [int]$y, [int]$seed) {
    $mask = [int64]4294967295
    $h = [int64]$x * 374761393 + [int64]$y * 668265263 + [int64]$seed * 1442695041
    $h = $h -band $mask
    $h = $h -bxor ($h -shr 13)
    $h = ($h * [int64]1274126177) -band $mask
    $h = $h -bxor ($h -shr 16)
    return [double]($h -band $mask) / 4294967295.0
}

# 周期为 $period 的平滑值噪声采样，输入 x/y ∈ [0, $period)。
function Get-ValueNoise([double]$x, [double]$y, [int]$period, [int]$seed) {
    $xi = [int][Math]::Floor($x)
    $yi = [int][Math]::Floor($y)
    $xf = $x - $xi
    $yf = $y - $yi
    $u = $xf * $xf * (3.0 - 2.0 * $xf)
    $v = $yf * $yf * (3.0 - 2.0 * $yf)

    $x0 = (($xi % $period) + $period) % $period
    $y0 = (($yi % $period) + $period) % $period
    $x1 = ($x0 + 1) % $period
    $y1 = ($y0 + 1) % $period

    $top = (Get-Hash $x0 $y0 $seed) * (1.0 - $u) + (Get-Hash $x1 $y0 $seed) * $u
    $bottom = (Get-Hash $x0 $y1 $seed) * (1.0 - $u) + (Get-Hash $x1 $y1 $seed) * $u
    return $top * (1.0 - $v) + $bottom * $v
}

$width = $Size
$height = $Size
$bitmap = New-Object System.Drawing.Bitmap($width, $height, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$rect = New-Object System.Drawing.Rectangle(0, 0, $width, $height)
$data = $bitmap.LockBits($rect, [System.Drawing.Imaging.ImageLockMode]::WriteOnly,
    [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$stride = $data.Stride
$pixels = New-Object byte[] ($stride * $height)

# 预计算每个像素在 4 个八度中的噪声值，避免重复取整。
for ($py = 0; $py -lt $height; $py++) {
    for ($px = 0; $px -lt $width; $px++) {
        $sum = 0.0
        $norm = 0.0
        $amplitude = 1.0
        $period = 4
        for ($octave = 0; $octave -lt $Octaves; $octave++) {
            if ($period -gt $Size) {
                break
            }
            $nx = ($px + 0.5) / $Size * $period
            $ny = ($py + 0.5) / $Size * $period
            $sum += (Get-ValueNoise $nx $ny $period ($Seed + $octave * 101)) * $amplitude
            $norm += $amplitude
            $amplitude *= 0.5
            $period *= 2
        }
        $value = [int][Math]::Round(255.0 * $sum / $norm)
        if ($value -lt 0) { $value = 0 }
        if ($value -gt 255) { $value = 255 }
        $index = $py * $stride + $px * 4
        # BGRA，灰度图三通道相同，alpha 固定 255
        $pixels[$index] = $value
        $pixels[$index + 1] = $value
        $pixels[$index + 2] = $value
        $pixels[$index + 3] = 255
    }
}

[System.Runtime.InteropServices.Marshal]::Copy($pixels, 0, $data.Scan0, $pixels.Length)
$bitmap.UnlockBits($data)

$directory = Split-Path -Parent $Output
if (-not (Test-Path $directory)) {
    New-Item -ItemType Directory -Path $directory -Force | Out-Null
}
$bitmap.Save($Output, [System.Drawing.Imaging.ImageFormat]::Png)
$bitmap.Dispose()

Write-Output "Wrote $Output ($width x $height, $Octaves octaves, seed $Seed)"
