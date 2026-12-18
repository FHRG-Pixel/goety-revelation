Add-Type -AssemblyName System.IO.Compression
Add-Type -TypeDefinition @'
using System;
using System.Collections.Generic;
using System.Text;
public class McNbt3 {
    byte[] d; int p;
    public McNbt3(byte[] data) { d = data; p = 0; }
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
            case 9: { int et = U8(); int n = I32(); var list = new List<object>(); for (int i = 0; i < n; i++) list.Add(ReadTag(et)); return list; }
            case 10: { var dict = new Dictionary<string, object>(); while (true) { int t = U8(); if (t == 0) break; string name = S(); dict[name] = ReadTag(t); } return dict; }
            case 11: { int n = I32(); p += 4 * n; return null; }
            case 12: { int n = I32(); p += 8 * n; return null; }
            default: return null;
        }
    }
    public Dictionary<string, object> Root() { int t = U8(); if (t != 10) return null; S(); return (Dictionary<string, object>)ReadTag(10); }
    public static List<string> Dump(byte[] data) {
        var res = new List<string>();
        var root = new McNbt3(data).Root();
        var blocks = root["blocks"] as List<object>;
        var pal = root.ContainsKey("palette") ? root["palette"] as List<object> : null;
        foreach (var o in blocks) {
            var b = o as Dictionary<string, object>;
            if (b == null) continue;
            string stateName = null;
            if (b.ContainsKey("state") && pal != null) {
                int idx = (int)b["state"];
                if (idx >= 0 && idx < pal.Count) {
                    var pe = pal[idx] as Dictionary<string, object>;
                    if (pe != null && pe.ContainsKey("Name")) stateName = pe["Name"] as string;
                }
            }
            var c = b.ContainsKey("nbt") ? b["nbt"] as Dictionary<string, object> : null;
            string id = (c != null && c.ContainsKey("id")) ? c["id"] as string : null;
            string eff = id != null ? id : stateName;
            if (eff == null) continue;
            if (eff.IndexOf("barrel") < 0 && eff.IndexOf("chest") < 0) continue;
            var pos = b["pos"] as List<object>;
            string line = "state=" + (stateName == null ? "?" : stateName) + " nbtid=" + (id == null ? "<none>" : id) + " pos=" + (pos == null ? "?" : string.Join(",", pos));
            if (c == null) { res.Add(line + " NO-NBT"); continue; }
            if (c.ContainsKey("LootTable")) line += " LootTable=" + c["LootTable"];
            if (c.ContainsKey("Items")) {
                line += " Items=[";
                foreach (var io in (List<object>)c["Items"]) {
                    var ic = io as Dictionary<string, object>;
                    string iid = ic.ContainsKey("id") ? ic["id"] as string : "?";
                    object cnt = ic.ContainsKey("count") ? ic["count"] : (ic.ContainsKey("Count") ? ic["Count"] : null);
                    line += iid + "x" + cnt + ";";
                }
                line += "]";
            }
            res.Add(line);
        }
        return res;
    }
}
'@
function Read-NbtText($path) {
    $fs = [System.IO.File]::OpenRead($path)
    $gz = New-Object System.IO.Compression.GZipStream($fs, [System.IO.Compression.CompressionMode]::Decompress)
    $ms = New-Object System.IO.MemoryStream
    $gz.CopyTo($ms); $gz.Dispose(); $fs.Dispose()
    return $ms.ToArray()
}
$f = 'C:\Users\1\Documents\Goety-Revelation\goety-revelation\src\main\resources\data\goety_revelation\structure\frostyard\slice_2_2.nbt'
[McNbt3]::Dump((Read-NbtText $f)) | ForEach-Object { Write-Output $_ }
