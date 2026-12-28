#!/usr/bin/env python3
"""A7 二阶段血条溶解：逐帧指标 M1-M5 与判据。

纯标准库实现（无需 numpy/Pillow），可直接在 Windows 的 python.org 3.10+ 上运行。

用法：
  # 1) 计算某一组的指标
  python a7_metrics.py run --dir D:\\A7\\P_flip --role flip
  # 2) 比较翻转组与对照组
  python a7_metrics.py compare --flip D:\\A7\\P_flip\\metrics.json --ctrl D:\\A7\\P_ctrl\\metrics.json
  # 3) 无数据自检（合成 3 组场景，验证脚本与判据链路）
  python a7_metrics.py demo --out D:\\A7\\_demo

输入目录约定（由 a7_capture.ps1 生成）：
  frames/frame_0000.png ... frame_0399.png   已裁剪的血条区 PNG（8bit RGB/RGBA，非隔行）
  capture.csv                                frame,elapsed_ms,saved
输出：
  metrics.csv / metrics.json / summary.txt / keyframes/*.png
"""

from __future__ import annotations

import argparse
import csv
import json
import operator
import os
import random
import shutil
import statistics
import struct
import sys
import zlib

CMYK_EPS = 1e-9


# ---------------------------------------------------------------- PNG 读写
def read_png(path):
    """读取 8bit、非隔行、color type 0/2/6 的 PNG，返回 (w, h, channels, bytearray)。"""
    with open(path, "rb") as f:
        data = f.read()
    if data[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError(f"{path}: 不是 PNG")
    pos = 8
    w = h = depth = ctype = interlace = None
    idat = bytearray()
    while pos < len(data):
        (length,) = struct.unpack(">I", data[pos:pos + 4])
        ctag = data[pos + 4:pos + 8]
        body = data[pos + 8:pos + 8 + length]
        pos += 12 + length
        if ctag == b"IHDR":
            w, h, depth, ctype, comp, filt, interlace = struct.unpack(">IIBBBBB", body)
            if depth != 8 or interlace != 0 or ctype not in (0, 2, 6):
                raise ValueError(
                    f"{path}: 仅支持 8bit 非隔行 color type 0/2/6，实际 depth={depth} "
                    f"ctype={ctype} interlace={interlace}")
        elif ctag == b"IDAT":
            idat += body
        elif ctag == b"IEND":
            break
    ch = {0: 1, 2: 3, 6: 4}[ctype]
    raw = zlib.decompress(bytes(idat))
    stride = w * ch
    out = bytearray(w * h * ch)
    prev = bytearray(stride)
    p = 0
    for y in range(h):
        ftype = raw[p]
        p += 1
        line = bytearray(raw[p:p + stride])
        p += stride
        if ftype == 1:
            for i in range(ch, stride):
                line[i] = (line[i] + line[i - ch]) & 0xFF
        elif ftype == 2:
            for i in range(stride):
                line[i] = (line[i] + prev[i]) & 0xFF
        elif ftype == 3:
            for i in range(stride):
                left = line[i - ch] if i >= ch else 0
                line[i] = (line[i] + ((left + prev[i]) >> 1)) & 0xFF
        elif ftype == 4:
            for i in range(stride):
                a = line[i - ch] if i >= ch else 0
                b = prev[i]
                c = prev[i - ch] if i >= ch else 0
                pa, pb, pc = abs(b - c), abs(a - c), abs(a + b - 2 * c)
                pr = a if (pa <= pb and pa <= pc) else (b if pb <= pc else c)
                line[i] = (line[i] + pr) & 0xFF
        elif ftype != 0:
            raise ValueError(f"{path}: 未知过滤类型 {ftype}")
        out[y * stride:(y + 1) * stride] = line
        prev = line
    return w, h, ch, out


def write_png(path, w, h, ch, buf):
    ctype = {1: 0, 3: 2, 4: 6}[ch]
    stride = w * ch
    raw = bytearray()
    for y in range(h):
        raw.append(0)
        raw += buf[y * stride:(y + 1) * stride]

    def chunk(tag, body):
        return (struct.pack(">I", len(body)) + tag + body
                + struct.pack(">I", zlib.crc32(tag + body) & 0xFFFFFFFF))

    with open(path, "wb") as f:
        f.write(b"\x89PNG\r\n\x1a\n")
        f.write(chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, ctype, 0, 0, 0)))
        f.write(chunk(b"IDAT", zlib.compress(bytes(raw), 6)))
        f.write(chunk(b"IEND", b""))


def gray(w, h, ch, buf):
    """亮度代理 = G 通道（C 级切片，保证 400 帧在数十秒内算完；仅用于帧间差与 HF）。"""
    if ch == 1:
        return bytes(buf)
    return bytes(buf[1::ch])


def mean_abs_diff(a, b):
    return sum(map(abs, map(operator.sub, a, b))) / len(a)


def build_hf_grid(w, h, step=2, xf=(0.15, 0.85), yf=(0.25, 0.75)):
    """HF 只在血条内部取样（避开边缘）：边缘对整体换色敏感，内部对噪点敏感。"""
    x0, x1 = int(w * xf[0]), int(w * xf[1])
    y0, y1 = int(h * yf[0]), int(h * yf[1])
    idx = []
    for y in range(max(1, y0), min(h - 1, y1), step):
        for x in range(max(1, x0), min(w - 1, x1), step):
            i = y * w + x
            idx.append((i, i - 1, i + 1, i - w, i + w))
    return idx


def laplacian_mean(g, grid):
    s = 0
    for c, l, r, u, d in grid:
        v = 4 * g[c] - g[l] - g[r] - g[u] - g[d]
        s += v if v >= 0 else -v
    return s / max(len(grid), 1)


def changed_frac(a, b, ch, thresh=32, step=3):
    """G 通道差 > thresh 的像素占比（每 3 像素取 1，用于 M4 面积代理）。"""
    ga = (a if ch == 1 else a[1::ch])[::step]
    gb = (b if ch == 1 else b[1::ch])[::step]
    c = sum(1 for d in map(operator.sub, ga, gb) if d > thresh or d < -thresh)
    return c / max(len(ga), 1)


# ---------------------------------------------------------------- 指标
def median(xs):
    return statistics.median(xs) if xs else 0.0


def mad(xs):
    if not xs:
        return 0.0
    m = median(xs)
    return median([abs(x - m) for x in xs])


def pct(xs, p):
    if not xs:
        return 0.0
    s = sorted(xs)
    k = max(0, min(len(s) - 1, int(round((len(s) - 1) * p))))
    return s[k]


def load_series(directory, interval_ms=100):
    frames_dir = os.path.join(directory, "frames")
    names = sorted(n for n in os.listdir(frames_dir) if n.lower().endswith(".png"))
    if not names:
        raise SystemExit(f"{frames_dir} 下没有 PNG")
    times = {}
    csv_path = os.path.join(directory, "capture.csv")
    if os.path.exists(csv_path):
        with open(csv_path, newline="") as f:
            for row in csv.DictReader(f):
                try:
                    times[int(row["frame"])] = int(row["elapsed_ms"])
                except (KeyError, ValueError):
                    pass
    series = []
    for idx, name in enumerate(names):
        w, h, ch, buf = read_png(os.path.join(frames_dir, name))
        series.append({
            "idx": idx, "name": name, "w": w, "h": h, "ch": ch, "raw": buf,
            "gray": gray(w, h, ch, buf),
            "t": times.get(idx, idx * interval_ms),
        })
    return series


def compute(series, interval_ms=100, tail_ms=8000, hf_pre_ms=5000, hf_post_ms=1500):
    n = len(series)
    if n < 20:
        raise SystemExit(f"帧数 {n} 太少（至少 20）")
    w, h = series[0]["w"], series[0]["h"]
    grid = build_hf_grid(w, h, 2)
    d, hf, cf = [], [], []
    for i in range(1, n):
        d.append(mean_abs_diff(series[i - 1]["gray"], series[i]["gray"]))
        cf.append(changed_frac(series[i - 1]["raw"], series[i]["raw"], series[i]["ch"]))
    for s in series:
        hf.append(laplacian_mean(s["gray"], grid))

    med = median(d)
    scale = max(1.4826 * mad(d), 0.05)
    m1 = (max(d) - med) / scale
    m2 = pct(d, 0.99) / (pct(d, 0.50) + CMYK_EPS)

    # 翻转起点 = 首次越过“基线 + 6×MAD”，而不是最大跳变帧（最大跳变常落在溶解最后一帧）
    base_n = max(10, int(len(d) * 0.2))
    b_med, b_mad = median(d[:base_n]), mad(d[:base_n])
    thr = b_med + 6 * max(b_mad, 0.05)
    onset = next((i for i, v in enumerate(d) if v > thr), None)
    if onset is None:
        onset = max(range(len(d)), key=lambda i: d[i])
    flip = onset + 1
    pre_lo = max(0, flip - int(hf_pre_ms / interval_ms))
    pre_hi = max(1, flip - max(1, int(500 / interval_ms)))
    post_hi = min(n, flip + int(hf_post_ms / interval_ms))
    hf_base = median(hf[pre_lo:pre_hi]) if pre_hi > pre_lo else median(hf[:flip])
    hf_peak = max(hf[flip:post_hi]) if post_hi > flip else hf[flip]
    m3 = hf_peak / (hf_base + CMYK_EPS)

    cf_base = pct(cf[max(0, flip - int(5000 / interval_ms)):pre_hi], 0.95)
    m4 = cf[min(flip - 1, len(cf) - 1)] / (cf_base + CMYK_EPS) if cf else 0.0

    last = series[-1]["gray"]
    floor_n = max(5, int(tail_ms / interval_ms))
    floor = median(d[-floor_n:]) if len(d) >= floor_n else median(d)
    to_final = [mean_abs_diff(s["gray"], last) for s in series[flip:]]
    m5 = None
    for k in range(0, max(0, len(to_final) - 3)):
        if all(x < 1.2 * floor for x in to_final[k:k + 3]):
            m5 = k
            break

    return {
        "frames": n, "interval_ms": interval_ms, "size": [w, h],
        "m1_jump_z": round(m1, 3), "m1_max_d": round(max(d), 4),
        "m1_median_d": round(med, 4), "m1_mad_d": round(mad(d), 4),
        "m2_tail_ratio": round(m2, 3),
        "flip_frame": flip, "flip_t_ms": series[flip]["t"],
        "m3_hf_spike": round(m3, 3), "hf_base": round(hf_base, 4), "hf_peak": round(hf_peak, 4),
        "m4_changed_frac": round(cf[min(flip - 1, len(cf) - 1)], 4), "m4_base_p95": round(cf_base, 4),
        "m4_ratio": round(m4, 3),
        "floor": round(floor, 4), "m5_settle_frames": m5,
        "m5_settle_ms": None if m5 is None else m5 * interval_ms,
        "d": [round(x, 4) for x in d], "hf": [round(x, 4) for x in hf],
        "cf": [round(x, 4) for x in cf],
    }


def verdict(role, m):
    """返回 [(判据, 结果, 说明)]。role: flip / ctrl / orig-flip"""
    out = []
    m5 = m["m5_settle_frames"]
    if role != "ctrl":
        out.append(("M5 稳定帧 ∈ [10,14]", "PASS" if m5 is not None and 10 <= m5 <= 14 else "FAIL",
                    f"M5={m5}"))
        out.append(("M3 高频尖峰 ≥ 1.5（噪点溶解）",
                    "PASS" if m["m3_hf_spike"] >= 1.5 else "FAIL", f"M3={m['m3_hf_spike']}"))
        if m["m3_hf_spike"] < 1.2:
            out.append(("形态归类", "纯色渐变", "M3<1.2 且 M4 高 → 不支持噪点溶解"))
        elif m["m3_hf_spike"] < 1.5:
            out.append(("形态归类", "待定", "1.2≤M3<1.5，样本不足，需复采"))
        if m["m4_ratio"] >= 10:
            out.append(("形态：变色面积比 ≥ 10（噪点特征）", "PASS",
                        f"M4比={m['m4_ratio']} → 支持噪点溶解"))
        elif m["m4_ratio"] < 2:
            out.append(("形态：变色面积比 ≥ 10（噪点特征）", "FAIL",
                        f"M4比={m['m4_ratio']} → 纯色渐变/无噪点，不支持噪点溶解"))
        else:
            out.append(("形态：变色面积比", "待定", f"M4比={m['m4_ratio']}，2–10 之间"))
    else:
        out.append(("对照 M3 ≈ 1（无翻转）", "PASS" if m["m3_hf_spike"] < 1.3 else "FAIL",
                    f"M3={m['m3_hf_spike']}"))
        out.append(("对照 M5 无意义", "N/A", "对照组不判 M5"))
    return out


def run_one(directory, role, outdir=None, interval_ms=100, keyframes=True):
    series = load_series(directory, interval_ms)
    m = compute(series, interval_ms)
    outdir = outdir or directory
    os.makedirs(outdir, exist_ok=True)
    with open(os.path.join(outdir, "metrics.json"), "w", encoding="utf-8") as f:
        json.dump(m, f, ensure_ascii=False, indent=2)
    with open(os.path.join(outdir, "metrics.csv"), "w", newline="") as f:
        wtr = csv.writer(f)
        wtr.writerow(["frame", "elapsed_ms", "d", "hf", "cf"])
        for i in range(m["frames"]):
            wtr.writerow([i, series[i]["t"],
                          m["d"][i - 1] if i else "", m["hf"][i], m["cf"][i - 1] if i else ""])
    v = verdict(role, m)
    lines = [f"目录: {directory}", f"角色: {role}", f"帧数: {m['frames']}  间隔: {m['interval_ms']}ms",
             f"尺寸: {m['size'][0]}x{m['size'][1]}",
             f"M1 jump_z = {m['m1_jump_z']}（max_d={m['m1_max_d']}, median={m['m1_median_d']}, MAD={m['m1_mad_d']}）",
             f"M2 tail_ratio(P99/P50) = {m['m2_tail_ratio']}",
             f"翻转帧 = {m['flip_frame']}（t={m['flip_t_ms']} ms）",
             f"M3 hf_spike = {m['m3_hf_spike']}（base={m['hf_base']}, peak={m['hf_peak']}）",
             f"M4 changed_frac = {m['m4_changed_frac']}（base_p95={m['m4_base_p95']}, 比={m['m4_ratio']}）",
             f"M5 稳定帧 = {m['m5_settle_frames']}（{m['m5_settle_ms']} ms）",
             "", "判据:"]
    for name, res, note in v:
        lines.append(f"  [{res}] {name}  ({note})")
    ok = all(r != "FAIL" for _, r, _ in v)
    lines.append("")
    lines.append("总体: " + ("PASS" if ok else "FAIL"))
    text = "\n".join(lines)
    with open(os.path.join(outdir, "summary.txt"), "w", encoding="utf-8") as f:
        f.write(text + "\n")
    print(text)
    if keyframes:
        kdir = os.path.join(outdir, "keyframes")
        os.makedirs(kdir, exist_ok=True)
        f = m["flip_frame"]
        picks = {"flip-1": f - 1, "flip": f, "flip+3": f + 3, "flip+6": f + 6,
                 "flip+12": f + 12, "last": m["frames"] - 1}
        for tag, idx in picks.items():
            if 0 <= idx < m["frames"]:
                shutil.copyfile(os.path.join(directory, "frames", series[idx]["name"]),
                                os.path.join(kdir, f"{tag}_f{idx:04d}.png"))
    return m, ok


# ---------------------------------------------------------------- 自检/演示
_BASE_CACHE = {}


def _base(w, h, bar_rgb):
    key = (w, h, bar_rgb)
    if key not in _BASE_CACHE:
        buf = bytearray(bytes((32, 34, 38)) * (w * h))
        for y in range(24, 56):
            for x in range(60, w - 60):
                o = (y * w + x) * 3
                buf[o:o + 3] = bytes(bar_rgb)
        _BASE_CACHE[key] = bytes(buf)
    return _BASE_CACHE[key]


def _draw_bar(w, h, bar_rgb, star_phase, rng):
    buf = bytearray(_base(w, h, bar_rgb))
    x0, x1, y0, y1 = 60, w - 60, 24, 56
    for k in range(8):
        cx = x0 + 20 + int((k * 61 + star_phase * 7) % (x1 - x0 - 40))
        cy = (y0 + y1) // 2 + (k % 3) - 1
        for dy in (-1, 0, 1):
            for dx in (-1, 0, 1):
                o = ((cy + dy) * w + (cx + dx)) * 3
                buf[o:o + 3] = bytes((240, 240, 200))
    return buf


def demo(outdir):
    os.makedirs(outdir, exist_ok=True)
    rng = random.Random(20261224)
    w, h, n, flip_at = 600, 120, 400, 200
    scenarios = {
        "demo_flip_noise": "noise",
        "demo_flip_crossfade": "crossfade",
        "demo_ctrl": "ctrl",
    }
    for name, mode in scenarios.items():
        d = os.path.join(outdir, name)
        fdir = os.path.join(d, "frames")
        os.makedirs(fdir, exist_ok=True)
        with open(os.path.join(d, "capture.csv"), "w", newline="") as f:
            wtr = csv.writer(f)
            wtr.writerow(["frame", "elapsed_ms", "saved"])
            for i in range(n):
                wtr.writerow([i, i * 100, 1])
        for i in range(n):
            color = (150, 24, 24)
            buf = _draw_bar(w, h, color, i, rng)
            if mode != "ctrl" and i >= flip_at:
                k = i - flip_at
                if mode == "noise" and k < 12:
                    alpha = (12 - k) / 12
                    for y in range(20, 60):
                        for x in range(60, w - 60):
                            o = (y * w + x) * 3
                            if rng.random() < alpha:
                                v = rng.randrange(256)
                                buf[o:o + 3] = bytes((v, v // 2, v // 3))
                            elif rng.random() < alpha * 0.35:
                                buf[o:o + 3] = bytes((32, 34, 38))
                elif mode == "noise":
                    buf = _draw_bar(w, h, (24, 120, 60), i, rng)
                if mode == "crossfade" and k < 12:
                    a = k / 12
                    c = (int(150 * (1 - a) + 24 * a), int(24 * (1 - a) + 120 * a), int(24 * (1 - a) + 60 * a))
                    buf = _draw_bar(w, h, c, i, rng)
                elif mode == "crossfade":
                    buf = _draw_bar(w, h, (24, 120, 60), i, rng)
            write_png(os.path.join(fdir, f"frame_{i:04d}.png"), w, h, 3, buf)
    for name, role in (("demo_flip_noise", "flip"), ("demo_flip_crossfade", "flip"), ("demo_ctrl", "ctrl")):
        print(f"\n===== {name} =====")
        run_one(os.path.join(outdir, name), role, keyframes=False)


def main():
    ap = argparse.ArgumentParser(description="A7 溶解判别指标")
    sub = ap.add_subparsers(dest="cmd", required=True)

    p = sub.add_parser("run")
    p.add_argument("--dir", required=True)
    p.add_argument("--role", choices=["flip", "ctrl"], default="flip")
    p.add_argument("--interval-ms", type=int, default=100)
    p.add_argument("--out", default=None)
    p.add_argument("--no-keyframes", action="store_true")

    p = sub.add_parser("compare")
    p.add_argument("--flip", required=True)
    p.add_argument("--ctrl", required=True)
    p.add_argument("--min-ratio", type=float, default=5.0)

    p = sub.add_parser("demo")
    p.add_argument("--out", default="_demo")

    a = ap.parse_args()
    if a.cmd == "run":
        _, ok = run_one(a.dir, a.role, a.out, a.interval_ms, not a.no_keyframes)
        sys.exit(0 if ok else 1)
    if a.cmd == "demo":
        demo(a.out)
        return
    with open(a.flip, encoding="utf-8") as f:
        mf = json.load(f)
    with open(a.ctrl, encoding="utf-8") as f:
        mc = json.load(f)
    if mc["m1_jump_z"] < 0.1:
        ratio = float("inf")
        print(f"翻转组 M1={mf['m1_jump_z']}  对照组 M1={mc['m1_jump_z']}（<0.1，按分母为 0 处理）  比值=inf")
    else:
        ratio = mf["m1_jump_z"] / mc["m1_jump_z"]
        print(f"翻转组 M1={mf['m1_jump_z']}  对照组 M1={mc['m1_jump_z']}  比值={ratio:.2f}")
    ok = ratio >= a.min_ratio
    print(f"判据 M1 比 ≥ {a.min_ratio}: {'PASS' if ok else 'FAIL'}")
    sys.exit(0 if ok else 1)


if __name__ == "__main__":
    main()
