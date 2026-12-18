$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression
Add-Type -TypeDefinition @'
using System;
using System.Collections.Generic;
using System.Text;

public class McNbt {
    byte[] d; int p;
    public McNbt(byte[] data) { d = data; p = 0; }
    int U8() { return d[p++]; }
    int I16() { int v = (d[p] << 8) | d[p + 1]; p += 2; return (short)v; }
    int I32() { int v = (d[p] << 24) | (d[p + 1] << 16) | (d[p + 2] << 8) | d[p + 3]; p += 4; return v; }
    long I64() { long v = 0; for (int i = 0; i < 8; i++) v = (v << 8) | (uint)d[p++]; return v; }
    string S() { int n = (d[p] << 8) | d[p + 1]; p += 2; string s = Encoding.UTF8.GetString(d, p, n); p += n; return s; }
    public object ReadTag(int type) {
        switch (type) {
            case 1: return (int)(sbyte)d[p++];
            case 2: return I16();
            case 3: return I32();
            case 4: return I64();
            case 5: { uint bits = ((uint)d[p] << 24) | ((uint)d[p + 1] << 16) | ((uint)d[p + 2] << 8) | d[p + 3]; p += 4; return BitConverter.ToSingle(BitConverter.GetBytes(bits), 0); }
            case 6: { ulong bits = 0; for (int i = 0; i < 8; i++) bits = (bits << 8) | d[p++]; return BitConverter.ToDouble(BitConverter.GetBytes(bits), 0); }
            case 7: { int n = I32(); p += n; return null; }
            case 8: return S();
            case 9: {
                int et = U8(); int n = I32();
                var list = new List<object>();
                for (int i = 0; i < n; i++) list.Add(ReadTag(et));
                return list;
            }
            case 10: {
                var dict = new Dictionary<string, object>();
                while (true) {
                    int t = U8();
                    if (t == 0) break;
                    string name = S();
                    dict[name] = ReadTag(t);
                }
                return dict;
            }
            case 11: { int n = I32(); p += 4 * n; return null; }
            case 12: { int n = I32(); p += 8 * n; return null; }
            default: return null;
        }
    }
    public Dictionary<string, object> Root() {
        int t = U8();
        if (t != 10) return null;
        S();
        return (Dictionary<string, object>)ReadTag(10);
    }
    public static List<string> FindChests(byte[] data) {
        var res = new List<string>();
        try {
            var root = new McNbt(data).Root();
            if (root == null) return res;
            object be;
            if (!root.TryGetValue("block_entities", out be)) root.TryGetValue("TileEntities", out be);
            var list = be as List<object>;
            if (list == null) return res;
            foreach (var o in list) {
                var c = o as Dictionary<string, object>;
                if (c == null) continue;
                string id = c.ContainsKey("id") ? c["id"] as string : null;
                string lt = c.ContainsKey("LootTable") ? c["LootTable"] as string : null;
                object xv, yv, zv;
                c.TryGetValue("x", out xv); c.TryGetValue("y", out yv); c.TryGetValue("z", out zv);
                int items = 0;
                if (c.ContainsKey("Items")) { var it = c["Items"] as List<object>; if (it != null) items = it.Count; }
                if (id != null && (id == "goety:chest" || id == "minecraft:barrel" || id == "goety:trapped_chest" || id == "minecraft:chest")) {
                    res.Add(string.Format("BE id={0} pos=({1},{2},{3}) LootTable={4} Items={5}", id, xv, yv, zv, lt == null ? "<none>" : lt, items));
                }
            }
        } catch (Exception e) { res.Add("ERR " + e.Message); }
        return res;
    }
}
'@
function Decompress-Chunk($bytes, $compression) {
    if ($compression -eq 3) { return $bytes }
    if ($null -eq $bytes -or $bytes.Length -lt 3) { return $null }
    try {
        if ($bytes[0] -eq 0x1F -and $bytes[1] -eq 0x8B) {
            $ms = New-Object System.IO.MemoryStream(,$bytes)
            $gz = New-Object System.IO.Compression.GZipStream($ms, [System.IO.Compression.CompressionMode]::Decompress)
            $out = New-Object System.IO.MemoryStream
            $gz.CopyTo($out); $gz.Dispose(); return $out.ToArray()
        }
        $skip = 0
        if ($bytes[0] -eq 0x78) { $skip = 2 }
        $ms = New-Object System.IO.MemoryStream(,$bytes)
        $ms.Position = $skip
        $ds = New-Object System.IO.Compression.DeflateStream($ms, [System.IO.Compression.CompressionMode]::Decompress)
        $out = New-Object System.IO.MemoryStream
        $ds.CopyTo($out); $ds.Dispose(); return $out.ToArray()
    } catch { return $null }
}
$dir = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\saves\frostyard_probe2\region'
$files = @('r.-27.-30.mca','r.-27.-29.mca','r.-27.-31.mca','r.-28.-30.mca','r.-28.-29.mca','r.-28.-31.mca','r.-26.-30.mca','r.-26.-29.mca','r.-26.-31.mca')
$total = 0
foreach ($fn in $files) {
    $path = Join-Path $dir $fn
    if (-not (Test-Path $path)) { continue }
    $fsr = New-Object System.IO.FileStream($path, [System.IO.FileMode]::Open, [System.IO.FileAccess]::Read, [System.IO.FileShare]::ReadWrite)
    $msr = New-Object System.IO.MemoryStream
    $fsr.CopyTo($msr); $fsr.Dispose(); $b = $msr.ToArray(); $msr.Dispose()
    if ($b.Length -lt 8192) { continue }
    $hits = 0
    for ($i = 0; $i -lt 1024; $i++) {
        $o = ((([int]$b[$i * 4]) -shl 16) -bor (([int]$b[$i * 4 + 1]) -shl 8) -bor [int]$b[$i * 4 + 2]) * 4096
        if ($o -eq 0 -or $o + 5 -ge $b.Length) { continue }
        $len = (([int]$b[$o]) -shl 24) -bor (([int]$b[$o + 1]) -shl 16) -bor (([int]$b[$o + 2]) -shl 8) -bor [int]$b[$o + 3]
        if ($len -le 1 -or $o + 4 + $len -gt $b.Length) { continue }
        $comp = $b[$o + 4]
        $raw = New-Object byte[] ($len - 1)
        [Array]::Copy($b, $o + 5, $raw, 0, $len - 1)
        $chunk = Decompress-Chunk $raw $comp
        if ($null -eq $chunk) { continue }
        $found = [McNbt]::FindChests($chunk)
        foreach ($f in $found) {
            if ($f -like 'ERR*') { continue }
            Write-Output ("$fn chunk($i)  $f")
            $hits++; $total++
        }
    }
    if ($hits -gt 0) { Write-Output ("-- " + $fn + " hits=" + $hits) }
}
Write-Output ("TOTAL=" + $total)
