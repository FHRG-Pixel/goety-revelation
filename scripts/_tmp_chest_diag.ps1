$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression
Add-Type -TypeDefinition @'
using System;
using System.Collections.Generic;
using System.Text;
public class McNbt2 {
    byte[] d; int p;
    public McNbt2(byte[] data) { d = data; p = 0; }
    int U8() { return d[p++]; }
    int I16() { int v = (d[p] << 8) | d[p + 1]; p += 2; return (short)v; }
    int I32() { int v = (d[p] << 24) | (d[p + 1] << 16) | (d[p + 2] << 8) | d[p + 3]; p += 4; return v; }
    string S() { int n = (d[p] << 8) | d[p + 1]; p += 2; string s = Encoding.UTF8.GetString(d, p, n); p += n; return s; }
    public object ReadTag(int type) {
        switch (type) {
            case 1: return (int)(sbyte)d[p++];
            case 2: return I16();
            case 3: return I32();
            case 4: { long v = 0; for (int i = 0; i < 8; i++) v = (v << 8) | (uint)d[p++]; return v; }
            case 5: { uint bits = ((uint)d[p] << 24) | ((uint)d[p + 1] << 16) | ((uint)d[p + 2] << 8) | d[p + 3]; p += 4; return BitConverter.ToSingle(BitConverter.GetBytes(bits), 0); }
            case 6: { ulong bits = 0; for (int i = 0; i < 8; i++) bits = (bits << 8) | d[p++]; return BitConverter.ToDouble(BitConverter.GetBytes(bits), 0); }
            case 7: { int n = I32(); p += n; return null; }
            case 8: return S();
            case 9: { int et = U8(); int n = I32(); var list = new List<object>(); for (int i = 0; i < n; i++) list.Add(ReadTag(et)); return list; }
            case 10: { var dict = new Dictionary<string, object>(); while (true) { int t = U8(); if (t == 0) break; string name = S(); dict[name] = ReadTag(t); } return dict; }
            case 11: { int n = I32(); p += 4 * n; return null; }
            case 12: { int n = I32(); p += 8 * n; return null; }
            default: return null;
        }
    }
    public Dictionary<string, object> Root() { int t = U8(); if (t != 10) return null; S(); return (Dictionary<string, object>)ReadTag(10); }
    public static string Describe(byte[] data) {
        try {
            var root = new McNbt2(data).Root();
            if (root == null) return "root-null";
            var keys = new List<string>();
            foreach (var kv in root) keys.Add(kv.Key + ":" + (kv.Value == null ? "null" : kv.Value.GetType().Name));
            return string.Join(", ", keys);
        } catch (Exception e) { return "ERR " + e.Message; }
    }
}
'@
function Decompress-Chunk($bytes) {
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
$path = 'C:\Users\1\Desktop\.minecraft\versions\1.21.1-NeoForge_21.1.265\saves\frostyard_probe2\region\r.-27.-30.mca'
$b = [System.IO.File]::ReadAllBytes($path)
Write-Output ("file bytes=" + $b.Length)
$ok = 0; $bad = 0; $printed = 0; $chestChunks = 0
for ($i = 0; $i -lt 1024; $i++) {
    $o = (($b[$i * 4] -shl 16) -bor ($b[$i * 4 + 1] -shl 8) -bor $b[$i * 4 + 2]) * 4096
    if ($o -eq 0 -or $o + 5 -ge $b.Length) { continue }
    $len = ($b[$o] -shl 24) -bor ($b[$o + 1] -shl 16) -bor ($b[$o + 2] -shl 8) -bor $b[$o + 3]
    if ($len -le 1 -or $o + 4 + $len -gt $b.Length) { $bad++; continue }
    $comp = $b[$o + 4]
    $raw = New-Object byte[] ($len - 1)
    [Array]::Copy($b, $o + 5, $raw, 0, $len - 1)
    $chunk = Decompress-Chunk $raw
    if ($null -eq $chunk) { $bad++; continue }
    $ok++
    $txt = [System.Text.Encoding]::GetEncoding(28591).GetString($chunk)
    if ($txt.IndexOf('goety:chest') -ge 0) { $chestChunks++ }
    if ($printed -lt 3) {
        Write-Output ("chunk " + $i + " len=" + $chunk.Length + " comp=" + $comp + " keys=" + [McNbt2]::Describe($chunk))
        $printed++
    }
}
Write-Output ("ok=" + $ok + " bad=" + $bad + " chestChunks=" + $chestChunks)
