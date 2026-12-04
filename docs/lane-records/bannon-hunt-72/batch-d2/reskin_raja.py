#!/usr/bin/env python3
"""Raja Ascendant blue Krishna re-skin.

Takes the fullcolor Nakamura KoC2 GLB and re-paints ONLY the skin pixels
blue (Krishna body paint), preserving luminance/shading so the model keeps
its sculpted detail. Boots (orange), tights (white), hair, eyes, brows and
beard are untouched.

Skin targets (verified by eye + classifier):
  body skin (pure skin, shift all pixels): 10146, 10147, 10148, 10149,
    10794, 10795, 11270, 11271
  face 05315_0 + detail 05315_2: selective shift with a STRICT skin
    classifier (r>100, r-g>15, r-b>25) so hair/beard/eyes survive.
NOT touched: 13178/13179/13180 (orange boots), 11978/11979/11980/12799/
12800 (white tights), 05315_1 (hair).

Blue mapping (luminance-preserving): L = 0.299R+0.587G+0.114B;
new = (0.45L, 0.75L, 1.35L) clamped — a medium Krishna blue whose
shading tracks the original skin shading.

GLB rebuild: new BIN chunk, non-image bufferViews copied verbatim,
image bytes replaced, all byteOffsets recomputed, 4-byte aligned.
Usage: python3 reskin_raja.py <in.glb> <out.glb>
"""
import io, json, struct, sys
import numpy as np
from PIL import Image

BODY_SKIN = {"10146_0", "10147_0", "10148_0", "10149_0",
             "10794_0", "10795_0", "11270_0", "11271_0"}
FACE_SELECTIVE = {"05315_0", "05315_2"}

def blue_shift(arr, mask):
    """arr: HxWx3 uint8 RGB. mask: HxW bool of pixels to shift."""
    f = arr.astype(np.float32)
    L = 0.299 * f[:, :, 0] + 0.587 * f[:, :, 1] + 0.114 * f[:, :, 2]
    out = f.copy()
    out[:, :, 0] = np.where(mask, L * 0.45, f[:, :, 0])
    out[:, :, 1] = np.where(mask, L * 0.75, f[:, :, 1])
    out[:, :, 2] = np.where(mask, np.minimum(255.0, L * 1.35), f[:, :, 2])
    return np.clip(out, 0, 255).astype(np.uint8)

def strict_skin(arr):
    r = arr[:, :, 0].astype(int)
    g = arr[:, :, 1].astype(int)
    b = arr[:, :, 2].astype(int)
    return (r > 100) & ((r - g) > 15) & ((r - b) > 25)

def reskin_png(raw, name):
    im = Image.open(io.BytesIO(raw)).convert("RGB")
    arr = np.asarray(im)
    if name in BODY_SKIN:
        mask = np.ones(arr.shape[:2], dtype=bool)
    else:
        mask = strict_skin(arr)
    new = blue_shift(arr, mask)
    buf = io.BytesIO()
    Image.fromarray(new).save(buf, format="PNG")
    print(f"  {name}: {im.size} shifted {mask.mean():.1%} of pixels")
    return buf.getvalue()

def main():
    src, dst = sys.argv[1], sys.argv[2]
    data = open(src, "rb").read()
    magic, ver, length = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67
    jlen, _ = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blen, _ = struct.unpack("<II", data[off:off + 8])
    binary = data[off + 8:off + 8 + blen]

    # which bufferViews are images, and their new bytes
    img_bv = {}  # bufferView index -> new bytes
    for img in js.get("images", []):
        name = img.get("name", "")
        if name in BODY_SKIN or name in FACE_SELECTIVE:
            bv = js["bufferViews"][img["bufferView"]]
            o = bv.get("byteOffset", 0)
            raw = binary[o:o + bv["byteLength"]]
            img_bv[img["bufferView"]] = reskin_png(raw, name)
    print(f"reskinning {len(img_bv)} images")

    # rebuild BIN: walk bufferViews in index order, copy or replace
    new_bin = bytearray()
    for i, bv in enumerate(js["bufferViews"]):
        o = bv.get("byteOffset", 0)
        n = bv["byteLength"]
        chunk = img_bv.get(i, binary[o:o + n])
        # 4-byte align
        while len(new_bin) % 4:
            new_bin.append(0)
        bv["byteOffset"] = len(new_bin)
        bv["byteLength"] = len(chunk)
        new_bin.extend(chunk)
    while len(new_bin) % 4:
        new_bin.append(0)

    jbytes = json.dumps(js, separators=(",", ":")).encode("utf-8")
    while len(jbytes) % 4:
        jbytes += b" "
    total = 12 + 8 + len(jbytes) + 8 + len(new_bin)
    out = struct.pack("<III", 0x46546C67, 2, total)
    out += struct.pack("<II", len(jbytes), 0x4E4F534A) + jbytes
    out += struct.pack("<II", len(new_bin), 0x004E4942) + bytes(new_bin)
    open(dst, "wb").write(out)
    print(f"wrote {dst}: {len(out)} bytes (was {len(data)})")

if __name__ == "__main__":
    main()
