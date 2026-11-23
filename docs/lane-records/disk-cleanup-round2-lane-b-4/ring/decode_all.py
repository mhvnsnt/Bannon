"""Decode every pulled arena .dds (headerless BC data) to PNG previews.

Format/dims inferred from file size against the full-mip-chain table, with
a small trailing-padding tolerance (some files carry +8/+16/+32 extra bytes
past the computed chain — mip 0 is unaffected).
_nrm files are BC5 (proven: BC3 decode gives brown garbage, BC5 gives a
coherent quilted normal map on ring_mat_nrm). _color/_emissive are BC1,
except a few BC3 (emissive LED bulbs, 256x256).
"""
import os, sys, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bc_decode import decode_bc1, decode_bc3, decode_bc5
from PIL import Image
import numpy as np

ROOT = os.path.expanduser("~/workspace/bannon-2k-arena-program/ring/textures")
OUT = os.path.expanduser("~/workspace/bannon-2k-arena-program/ring/preview")
os.makedirs(OUT, exist_ok=True)


def mip_total(w, h, bpb):
    t = 0
    while True:
        t += max(1, w // 4) * max(1, h // 4) * bpb
        if w == 1 and h == 1:
            break
        w = max(1, w // 2); h = max(1, h // 2)
    return t


TABLE = {}
for fmt, bpb in [("BC1", 8), ("BC3", 16), ("BC5", 16)]:
    for s in [32, 64, 128, 256, 512, 1024, 2048, 4096]:
        TABLE.setdefault(mip_total(s, s, bpb), []).append((fmt, s, s))
    for (w, h) in [(2048, 1024), (1024, 512), (512, 256), (1024, 2048),
                   (512, 1024), (256, 128), (2048, 512), (4096, 2048),
                   (64, 32), (128, 64), (256, 512), (1024, 2048)]:
        TABLE.setdefault(mip_total(w, h, bpb), []).append((fmt, w, h))


def infer(path):
    sz = os.path.getsize(path)
    name = os.path.basename(path)
    # exact, then allow up to 64 trailing bytes
    for delta in range(0, 65):
        if sz - delta in TABLE:
            cands = TABLE[sz - delta]
            # disambiguate: _nrm -> BC5; else prefer BC1, then BC3
            if "_nrm" in name:
                bc5 = [c for c in cands if c[0] == "BC5"]
                if bc5:
                    return bc5[0], delta
            bc1 = [c for c in cands if c[0] == "BC1"]
            if bc1:
                return bc1[0], delta
            return cands[0], delta
    return None, None


def main():
    report = {}
    for root, _, fs in os.walk(ROOT):
        for f in sorted(fs):
            if not f.endswith(".dds"):
                continue
            p = os.path.join(root, f)
            rel = os.path.relpath(p, ROOT)
            inf, delta = infer(p)
            if inf is None:
                print("NOINFER", os.path.getsize(p), rel)
                report[rel] = {"error": "no inference", "size": os.path.getsize(p)}
                continue
            fmt, w, h = inf
            bpb = 8 if fmt == "BC1" else 16
            raw = open(p, "rb").read()
            lvl0 = raw[:(w // 4) * (h // 4) * bpb]
            fn = {"BC1": decode_bc1, "BC3": decode_bc3, "BC5": decode_bc5}[fmt]
            rgba = fn(lvl0, w, h)
            out = os.path.join(OUT, rel.replace(".dds", ".png"))
            os.makedirs(os.path.dirname(out), exist_ok=True)
            im = Image.fromarray(rgba)
            im.thumbnail((512, 512))
            im.convert("RGB").save(out)
            has_alpha = bool((rgba[..., 3] < 250).any())
            report[rel] = {"format": fmt, "w": w, "h": h, "trailing": delta,
                           "alpha": has_alpha,
                           "mean_rgb": [round(float(x), 1) for x in rgba[..., :3].reshape(-1, 3).mean(axis=0)]}
            print(f"{fmt} {w}x{h} {'ALPHA' if has_alpha else ''} {rel}")
    json.dump(report, open(os.path.join(OUT, "texture-report.json"), "w"), indent=1)
    print("report ->", os.path.join(OUT, "texture-report.json"))


if __name__ == "__main__":
    main()
