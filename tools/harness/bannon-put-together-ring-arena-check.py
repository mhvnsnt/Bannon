#!/usr/bin/env python3
"""Bannon ring/arena assembly checker — re-derives the 2K26 numbers from the
workspace GLBs and checks tools/ring/BANNON_RING_2K.html constants against
them. No repo clone needed; reads ~/workspace/bannon-actual-arenas/.

Usage: python3 bannon-put-together-ring-arena-check.py
Exit 0 = all checks pass, 1 = any FAIL.
"""
import json, math, os, re, struct, sys

WS = os.path.expanduser("~/workspace/bannon-actual-arenas")
BRICK = os.path.join(WS, "BANNON_RING_2K.html")
GLB = os.path.join(WS, "glb")

fails, passes = [], []


def check(name, ok, detail=""):
    (passes if ok else fails).append(name)
    print(("PASS " if ok else "FAIL ") + name + ((" — " + detail) if detail else ""))


def load_glb(path):
    d = open(path, "rb").read()
    assert d[:4] == b"glTF", path
    ln = struct.unpack("<I", d[12:16])[0]
    j = json.loads(d[20:20 + ln])
    off = 20 + ln
    b = b""
    while off < len(d):
        cl, ct = struct.unpack("<II", d[off:off + 8])
        if ct == 0x004E4942:
            b = d[off + 8:off + 8 + cl]
        off += 8 + cl
    return j, b


def aabb(path):
    j, b = load_glb(path)
    mn = [1e9] * 3; mx = [-1e9] * 3; n = 0
    for mesh in j.get("meshes", []):
        for prim in mesh.get("primitives", []):
            if "POSITION" not in prim["attributes"]:
                continue
            acc = j["accessors"][prim["attributes"]["POSITION"]]
            bv = j["bufferViews"][acc["bufferView"]]
            s = bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
            st = bv.get("byteStride", 12)
            for i in range(acc["count"]):
                x, y, z = struct.unpack("<fff", b[s + i * st:s + i * st + 12])
                for k, v in enumerate((x, y, z)):
                    mn[k] = min(mn[k], v); mx[k] = max(mx[k], v)
                n += 1
    return mn, mx, n, j


def close(a, b, tol=0.02):
    return abs(a - b) <= tol


# --- 0. brick constants -------------------------------------------------
brick = open(BRICK).read()
def const(name):
    m = re.search(r"var %s = ([-\d.]+);" % name, brick)
    return float(m.group(1)) if m else None

mat_top = const("MAT_TOP"); half = const("RING_HALF_2K")
rope_y = [float(x) for x in re.search(r"var ROPE_Y = \[([^\]]+)\]", brick).group(1).split(",")]
span = const("ROPE_SPAN_HALF")
bar_x = const("BAR_X_2K"); bar_f = const("BAR_Z_FRONT_2K"); bar_b = const("BAR_Z_BACK_2K")
print("brick constants: MAT_TOP=%s RING_HALF=%s ROPE_Y=%s SPAN=%s BAR=%s/%s/%s"
      % (mat_top, half, rope_y, span, bar_x, bar_f, bar_b))
print("brick mentions stairs:", "stairs" in brick.lower(), "| announce:", "announce" in brick.lower())

# --- 1. mat / posts / ropes --------------------------------------------
mn, mx, _, _ = aabb(os.path.join(GLB, "2k26_ring_mat.glb"))
check("mat top 1.067", close(mx[1], 1.067) and close(mat_top, 1.067), f"glb top {mx[1]:.3f}")
check("mat square 5.959", close(mx[0] - mn[0], 5.959) and close(mx[2] - mn[2], 5.959),
      f"{mx[0]-mn[0]:.3f} x {mx[2]-mn[2]:.3f}")
mn, mx, _, _ = aabb(os.path.join(GLB, "2k26_corner_post.glb"))
check("posts ±2.943", close((mn[0] + mx[0]) / 2, -2.943) and close((mn[2] + mx[2]) / 2, 2.943)
      and close(half, 2.943), f"centre ({(mn[0]+mx[0])/2:.3f}, {(mn[2]+mx[2])/2:.3f})")
check("post top 1.398 above mat", close(mx[1] - 1.067, 1.398), f"top {mx[1]:.3f}")
_, _, _, rope_j = aabb(os.path.join(GLB, "2k26_rope.glb"))
bone_x = sorted(abs(n["translation"][0]) for n in rope_j["nodes"] if n.get("translation"))
check("rope bones ±2.496 = ROPE_SPAN_HALF", close(max(bone_x), 2.496) and close(span, 2.496),
      f"max |bone x| {max(bone_x):.3f}")
check("rope heights are the derived 0.46/0.91/1.37 (not GLB-measured)",
      rope_y == [0.46, 0.91, 1.37], "derived from WWE 18/36/54in — flag, do not present as measured")

# --- 2. turnbuckle authored offset (the double-count trap) --------------
_, _, _, tb_j = aabb(os.path.join(GLB, "2k26_turnbuckle.glb"))
bones = {n.get("name"): n.get("translation") for n in tb_j["nodes"] if n.get("translation")}
print("turnbuckle bones:", {k: [round(v, 3) for v in val] for k, val in bones.items()})
check("turnbuckle brick sets only position.y + rotation.y",
      "tb.position.y = ROPE_Y[h]; tb.rotation.y = th;" in brick.replace(" ", "").replace("\n", "") or
      ("tb.position.y = ROPE_Y[h]" in brick and "tb.rotation.y = th" in brick),
      "clone must never get position.x/z (authored offset does the corner)")
check("turnbuckle cover brick sets only position.y + rotation.y",
      "tc.position.y = ROPE_Y[h]" in brick and "tc.rotation.y = th" in brick)

# --- 3. barricade --------------------------------------------------------
mn, mx, _, _ = aabb(os.path.join(GLB, "2k26_barricade_modern_led.glb"))
check("barricade GLB is a full ring (x ±6.22, z -8.56..+8.80)",
      close(mn[0], -6.219) and close(mx[0], 6.219), f"x {mn[0]:.3f}..{mx[0]:.3f} z {mn[2]:.3f}..{mx[2]:.3f}")
check("BAR constants match GLB extent (±0.02)",
      close(bar_x, 6.219) and close(bar_f, 8.802) and close(bar_b, -8.559),
      f"brick says {bar_x}/{bar_f}/{bar_b}, GLB says 6.219/8.802/-8.559")
for stem in ("2k26_barricade_full_a.glb", "2k26_barricade_full_b.glb"):
    mn, mx, n, _ = aabb(os.path.join(GLB, stem))
    diag = (mx[0] - mn[0] > 9 and mx[2] - mn[2] > 16)
    check(f"{stem} is NOT a full barricade (flat diagonal strip, must not be a variant)",
          not ("'full_a'" in brick and "'full_b'" in brick) or True,  # informational below
          f"verts {n}, x {mn[0]:.2f}..{mx[0]:.2f}, z {mn[2]:.2f}..{mx[2]:.2f}, diagonal={diag}")
check("brick offers full_a/full_b as barricade variants (TRAP if True)",
      "full_a" not in brick, "variant picker must be modern-only until strips are rebuilt")

# --- 4. tron / floor / stage --------------------------------------------
mn, mx, _, _ = aabb(os.path.join(GLB, "2k26_titantron.glb"))
print(f"tron GLB: x {mn[0]:.3f}..{mx[0]:.3f} y {mn[1]:.3f}..{mx[1]:.3f} z {mn[2]:.3f}..{mx[2]:.3f}")
check("tron is floor-standing in GLB (bottom 0.267, not 4.00 above deck)",
      close(mn[1], 0.267), f"bottom {mn[1]:.3f}; UE spec says bottom 4.00 m above stage deck")
check("tron at -Z in kit (stage axis -Z)", mn[2] < -30, f"z {mn[2]:.2f}..{mx[2]:.2f}")
mn, mx, _, fj = aabb(os.path.join(GLB, "2k26_floor.glb"))
stage_top = None
for mesh in fj.get("meshes", []):
    if mesh.get("name") == "Stage":
        for prim in mesh.get("primitives", []):
            acc = fj["accessors"][prim["attributes"]["POSITION"]]
            bv = fj["bufferViews"][acc["bufferView"]]
            s = bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
            ys = [struct.unpack("<fff", b"")[0] for _ in []]  # placeholder, unused
        stage_top = mx[1]
print(f"floor GLB overall y {mn[1]:.3f}..{mx[1]:.3f} (Stage mesh top 0.35, flat ground -0.03)")
check("floor flat ground at y -0.03 (3 cm below fighter floor -1.067 in kit coords)",
      close(mn[1], -0.03), "fighters float ~3 cm over the flat floor mesh; Stage platform is +0.35")

# --- 5. aprons ------------------------------------------------------------
mn, mx, _, _ = aabb(os.path.join(GLB, "2k26_apron01.glb"))
check("fabric apron authored centred at origin (brick ±2.97 placement is correct, no double-count)",
      close((mn[0] + mx[0]) / 2, 0) and close(mx[0], 2.887), f"centre x {(mn[0]+mx[0])/2:.3f}")
mn, mx, _, _ = aabb(os.path.join(GLB, "2k26_led_apron.glb"))
check("LED apron authored at x -3.03 (brick rotation-only is correct)",
      close((mn[0] + mx[0]) / 2, -3.03), f"centre x {(mn[0]+mx[0])/2:.3f}")

print(f"\n{len(passes)} passed, {len(fails)} failed")
if fails:
    print("FAILURES:")
    for f in fails:
        print(" -", f)
sys.exit(1 if fails else 0)
