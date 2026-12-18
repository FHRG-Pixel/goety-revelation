# Deterministically generate the two procedural textures used by the end-ritual
# "movie" post effect (work item G2). Neither lichen.png nor fade.png exists in
# the original mod, so they are generated here and the exact command is recorded
# in the repository for reproducibility.
#
# Usage (from the repository root or anywhere):
#   powershell -ExecutionPolicy Bypass -File tools/gen_movie_textures.ps1
#   powershell -ExecutionPolicy Bypass -File tools/gen_movie_textures.ps1 -Size 256 -Seed 20261107
#
# Output:
#   src/main/resources/assets/goety_revelation/textures/ui/lichen.png
#   src/main/resources/assets/goety_revelation/textures/ui/fade.png
#
# Algorithm: periodic value noise (same hash as tools/gen_noise.ps1), so both
# textures tile seamlessly. lichen.png uses independent fBm per RGB channel;
# fade.png is a single low-frequency grayscale fBm.
#
# The noise loops run in a small C# helper (compiled by Add-Type at startup) so
# the script finishes in a second instead of several minutes of PowerShell.

param(
    [string]$OutputDir = (Join-Path $PSScriptRoot "..\src\main\resources\assets\goety_revelation\textures\ui"),
    [int]$Size = 256,
    [int]$Seed = 20261107
)

$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing

if ($Size -le 0 -or ($Size -band ($Size - 1)) -ne 0) {
    throw "Size must be a power of two (got $Size) so the periodic grid divides the texture size."
}

$source = @'
using System;
using System.Drawing;
using System.Drawing.Imaging;

public static class MovieTextureGenerator
{
    // Same 32-bit integer hash as tools/gen_noise.ps1, returning [0,1).
    static double Hash(int x, int y, int seed)
    {
        unchecked
        {
            uint h = (uint)(x * 374761393 + y * 668265263 + seed * 1442695041);
            h ^= h >> 13;
            h *= 1274126177u;
            h ^= h >> 16;
            return (double)h / 4294967295.0;
        }
    }

    // Smooth value noise with period "period"; tiles seamlessly.
    static double ValueNoise(double x, double y, int period, int seed)
    {
        int xi = (int)Math.Floor(x);
        int yi = (int)Math.Floor(y);
        double xf = x - xi;
        double yf = y - yi;
        double u = xf * xf * (3.0 - 2.0 * xf);
        double v = yf * yf * (3.0 - 2.0 * yf);

        int x0 = ((xi % period) + period) % period;
        int y0 = ((yi % period) + period) % period;
        int x1 = (x0 + 1) % period;
        int y1 = (y0 + 1) % period;

        double top = Hash(x0, y0, seed) * (1.0 - u) + Hash(x1, y0, seed) * u;
        double bottom = Hash(x0, y1, seed) * (1.0 - u) + Hash(x1, y1, seed) * u;
        return top * (1.0 - v) + bottom * v;
    }

    // Fractal sum over octaves whose periods all divide "size".
    static double Fbm(double u, double v, int size, int basePeriod, int octaves, int seed)
    {
        double sum = 0.0;
        double norm = 0.0;
        double amplitude = 1.0;
        int period = basePeriod;
        for (int octave = 0; octave < octaves; octave++)
        {
            if (period > size) break;
            sum += ValueNoise(u * period, v * period, period, seed + octave * 101) * amplitude;
            norm += amplitude;
            amplitude *= 0.5;
            period *= 2;
        }
        return sum / norm;
    }

    static double Stretch(double value, double low, double high)
    {
        double n = (value - low) / (high - low);
        if (n < 0.0) n = 0.0;
        if (n > 1.0) n = 1.0;
        return n * n * (3.0 - 2.0 * n);
    }

    static byte ToByte(double value)
    {
        int i = (int)Math.Round(255.0 * value);
        if (i < 0) i = 0;
        if (i > 255) i = 255;
        return (byte)i;
    }

    public static void Generate(string outputDir, int size, int seed)
    {
        System.IO.Directory.CreateDirectory(outputDir);

        using (var lichen = new Bitmap(size, size, PixelFormat.Format32bppArgb))
        {
            for (int py = 0; py < size; py++)
            {
                for (int px = 0; px < size; px++)
                {
                    double u = (px + 0.5) / size;
                    double v = (py + 0.5) / size;
                    double r = Stretch(Fbm(u, v, size, 8, 5, seed + 11), 0.22, 0.78);
                    double g = Stretch(Fbm(u, v, size, 8, 5, seed + 7919), 0.22, 0.78);
                    double b = Stretch(Fbm(u, v, size, 8, 5, seed + 15887), 0.22, 0.78);
                    lichen.SetPixel(px, py, Color.FromArgb(255, ToByte(r), ToByte(g), ToByte(b)));
                }
            }
            lichen.Save(System.IO.Path.Combine(outputDir, "lichen.png"), ImageFormat.Png);
        }

        using (var fade = new Bitmap(size, size, PixelFormat.Format32bppArgb))
        {
            for (int py = 0; py < size; py++)
            {
                for (int px = 0; px < size; px++)
                {
                    double u = (px + 0.5) / size;
                    double v = (py + 0.5) / size;
                    byte value = ToByte(Stretch(Fbm(u, v, size, 2, 4, seed + 333), 0.28, 0.72));
                    fade.SetPixel(px, py, Color.FromArgb(255, value, value, value));
                }
            }
            fade.Save(System.IO.Path.Combine(outputDir, "fade.png"), ImageFormat.Png);
        }
    }
}
'@

Add-Type -TypeDefinition $source -ReferencedAssemblies System.Drawing
[MovieTextureGenerator]::Generate($OutputDir, $Size, $Seed)

Write-Output "Wrote $(Join-Path $OutputDir 'lichen.png')"
Write-Output "Wrote $(Join-Path $OutputDir 'fade.png')"
Write-Output "Done ($Size x $Size, seed $Seed)."
