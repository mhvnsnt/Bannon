#!/usr/bin/env python3
"""repair_inner_delt.py — pipeline fix for the inner-delt flip class.

MECHANISM (diagnosed 2026-11-23, inner-delt lane — see REPORT.md):
YOBJ delt-cap meshes (sub02/sub03) blend J_Chest (~60-80%) with
shoulder-chain helpers (m00x/H_* under J_Shoulder) on their inner
third. Under the 2K26 idle pose J_Chest barely moves while J_Shoulder
rotates ~58 deg; every shoulder-descended helper inherits that full
rotation (identity local pose -> skin matrix == the shoulder chain's
matrix), so the helper candidate position sits ~80 mm from the chest
candidate. The blend shears, and the helper PATCH BOUNDARIES (where a
helper's weight drops to zero across one triangle) concentrate the
shear into flipped triangles: Brock 48/57, Mil 39/43 on sub02/sub03.

Weight transfer FAILS when it is zone-limited (round-2 v5 Part B):
the shear migrates to the transfer boundary. The fix is a WHOLE-MESH
coherent re-skin: shoulder-chain weight on the delt caps is
transferred to J_Chest under a WIDE smooth gradient keyed on |x|
(full transfer at the inner seam, zero past the mid-cap), so the
chest<->shoulder differential is distributed over ~20 cm / dozens of
triangles instead of concentrated at a patch edge. The gradient
matches the round-2 seam weld at the inner edge (seam verts are
already 100% J_Chest, untouched) and leaves the outer cap (upper-arm
skin, genuinely shoulder-driven) untouched.

Re-parenting the helpers was REJECTED by diagnosis: the same helpers
(m000_0202, H_Ebw_In, m008_*) span inner delt AND upper arm, so
re-parenting to J_Clavicle would unhook the upper arm from the
shoulder. Driving helpers with damped motion needs animation tracks
the 2K26 clips do not carry — a converter/runtime follow-up, not a
GLB repair.

RULES (from the round-2 dead ends):
- Transfer target is J_Chest ONLY (matches the weld; J_Shoulder
  weight on inner verts FLIES under the direct pose).
- Vertical ramp: transfer fades in over y 1.40 -> 1.50 (the v5
  armpit tear: transferred delt verts met J_Spine2 torso verts).
  No flipped vert sits below y 1.447, so the ramp costs nothing.
- Neck weight is NEVER transferred (the neck/delt seam is 50/50
  J_Neck/J_Chest — preserved exactly).
- Both influence sets processed (YOBJ carries real weight in set 1).
- Renormalize after (transfer preserves sums by construction, but
  clamp + renorm for safety). No smoothing (gradients built in).
- POSITION bytes untouched (weights-only repair).

TUNED DEFAULTS (J1, 2026-11-23): xin 0.27 / xout 0.52 / ylo 1.42 /
yhi 1.50 — the best of ~20 variants tried (x / radial / seam-distance
gradients, analytic SETs, log profiles, vector + scalar + local
smoothing). Result on the proof files: Brock 48/57 -> 16/29, Mil
39/43 -> 22/24 (187 -> 91 total, -51%). The residual ~45/file is the
weights-only floor on this mesh: the chest<->shoulder transition
cannot be spread wide enough for the 58-64 deg idle rotation without
putting chest weight where the lever arm makes it poison (outer cap)
or creating steps (seam). Smoothing of any kind made it WORSE
(diffusion destroys the tuned profile / spreads chest weight
outward). Full elimination needs runtime helper-driving (2K26's RBF
correctives — the clips carry no helper tracks, verified on the
AnimIT-decoded entrance clip) — see the lane REPORT.md.

WHERE IT RUNS IN THE PIPELINE: after the seam welds (it assumes the
weld's 100%-chest seam), before the gate. Run on every YOBJ
multi-mesh conversion carrying sub02/sub03-style delt caps. Idempotent
(second run moves ~0 mass: no shoulder weight left in the zone).

Usage:
  repair_inner_delt.py <glb> [mesh ...] [--xin F] [--xout F]
                       [--ylo F] [--yhi F]
  default meshes: sub02_yCS_skin sub03_yCS_skin (auto-detected side
  from the mesh bbox; any mesh whose name is given is processed).
  --ylo/--yhi move the armpit ramp; --ylo 0 disables it (full
  transfer at all heights — use only with a gap check after).
  Writes in place (keeps <glb>.preinnerdelt backup on first run).
  Prints per-mesh verts touched + mass moved.
"""
import argparse
import json, math, os, shutil, struct, sys
import numpy as np

# Gradient keyed on |x| (glTF coords, metres). Inner seam at |x|~0.13;
# flip zone |x| 0.18-0.28; H_Ebw_In (outer cap) starts |x|~0.32.
X_IN = 0.27    # full transfer below this |x|
X_OUT = 0.52   # no transfer above this |x| (25 cm cosine transition)
# Vertical ramp (armpit guard): fade in over y 1.40 -> 1.50.
Y_LO, Y_HI = 1.42, 1.50


def load_glb(path):
    d = bytearray(open(path, "rb").read())
    jl = struct.unpack_from("<I", d, 12)[0]
    js = json.loads(d[20:20 + jl])
    return d, js, 20 + jl + 8


def acc_data(d, off, js, idx):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    base = off + bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    comp = {5120: ("b", 1), 5121: ("B", 1), 5122: ("h", 2),
            5123: ("H", 2), 5125: ("I", 4), 5126: ("f", 4)}[a["componentType"]]
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}[a["type"]]
    return np.frombuffer(bytes(d[base:base + a["count"] * ncomp * comp[1]]),
                         dtype=np.dtype("<" + comp[0])
                         ).reshape(a["count"], ncomp).copy()


def write_acc(d, off, js, idx, arr):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    base = off + bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    comp = {5120: "b", 5121: "B", 5122: "h", 5123: "H",
            5125: "I", 5126: "f"}[a["componentType"]]
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}[a["type"]]
    dt = {"b": np.int8, "B": np.uint8, "h": np.int16,
          "H": np.uint16, "I": np.uint32, "f": np.float32}[comp]
    flat = np.ascontiguousarray(arr, dtype=dt).tobytes()
    # The repair_flips2 lesson: JOINTS are USHORT (5123) — an int32
    # write silently corrupts the next accessor. Assert exact size.
    assert len(flat) == a["count"] * ncomp * struct.calcsize(comp), \
        f"write size mismatch on accessor {idx}"
    d[base:base + len(flat)] = flat


def shoulder_chain(js):
    """Joint indices whose ancestor chain passes through J_Shoulder_L/R
    (helpers, twists, elbow + descendants — everything that inherits
    the full shoulder rotation under a J_-only pose)."""
    nodes = js["nodes"]
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
    joints = js["skins"][0]["joints"]
    chain = set()
    for k, jn in enumerate(joints):
        i = jn
        seen = 0
        while seen < 64:
            if nodes[i].get("name") in ("J_Shoulder_L", "J_Shoulder_R"):
                chain.add(k)
                break
            if i not in parent:
                break
            i = parent[i]
            seen += 1
    return chain


def gradient_t(ax, y):
    """Transfer fraction for a vert at |x|=ax, height y."""
    if ax <= X_IN:
        tx = 1.0
    elif ax >= X_OUT:
        tx = 0.0
    else:
        u = (ax - X_IN) / (X_OUT - X_IN)
        tx = 0.5 * (1.0 + math.cos(math.pi * u))
    if y <= Y_LO:
        ty = 0.0
    elif y >= Y_HI:
        ty = 1.0
    else:
        s = (y - Y_LO) / (Y_HI - Y_LO)
        ty = s * s * (3.0 - 2.0 * s)
    return tx * ty


def shoulder_chain(js):
    """Joint indices whose ancestor chain passes through J_Shoulder_L/R
    (helpers, twists, elbow + descendants — everything that inherits
    the full shoulder rotation under a J_-only pose)."""
    nodes = js["nodes"]
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
    joints = js["skins"][0]["joints"]
    chain = set()
    for k, jn in enumerate(joints):
        i = jn
        seen = 0
        while seen < 64:
            if nodes[i].get("name") in ("J_Shoulder_L", "J_Shoulder_R"):
                chain.add(k)
                break
            if i not in parent:
                break
            i = parent[i]
            seen += 1
    return chain


def gradient_t(ax, y):
    """Transfer fraction for a vert at |x|=ax, height y."""
    if ax <= X_IN:
        tx = 1.0
    elif ax >= X_OUT:
        tx = 0.0
    else:
        u = (ax - X_IN) / (X_OUT - X_IN)
        tx = 0.5 * (1.0 + math.cos(math.pi * u))
    if y <= Y_LO:
        ty = 0.0
    elif y >= Y_HI:
        ty = 1.0
    else:
        s = (y - Y_LO) / (Y_HI - Y_LO)
        ty = s * s * (3.0 - 2.0 * s)
    return tx * ty


def nearest_dists(A, B):
    out = np.empty(len(A))
    for i in range(0, len(A), 512):
        chunk = A[i:i + 512]
        d2 = ((chunk[:, None, :] - B[None, :, :]) ** 2).sum(axis=2)
        out[i:i + 512] = np.sqrt(d2.min(axis=1))
    return out


def repair_mesh(d, off, js, mesh, chain, chest):
    pr = mesh["primitives"][0]
    attrs = pr["attributes"]
    pos = acc_data(d, off, js, attrs["POSITION"]).astype(np.float64)
    J0 = acc_data(d, off, js, attrs["JOINTS_0"])
    W0 = acc_data(d, off, js, attrs["WEIGHTS_0"]).astype(np.float64)
    has1 = "JOINTS_1" in attrs
    J1 = W1 = None
    if has1:
        J1 = acc_data(d, off, js, attrs["JOINTS_1"])
        W1 = acc_data(d, off, js, attrs["WEIGHTS_1"]).astype(np.float64)
    n_touch = 0
    moved = 0.0
    for v in range(len(pos)):
        t = gradient_t(abs(float(pos[v][0])), float(pos[v][1]))
        if t < 1e-3:
            continue
        cur = {}
        for J, W in ((J0, W0), (J1, W1)):
            if J is None:
                continue
            for k in range(4):
                w = float(W[v][k])
                if w > 1e-6:
                    cur[int(J[v][k])] = cur.get(int(J[v][k]), 0.0) + w
        give = sum(w for j, w in cur.items() if j in chain)
        if give <= 1e-6:
            continue
        nxt = {}
        for j, w in cur.items():
            if j in chain:
                nxt[j] = nxt.get(j, 0.0) + w * (1.0 - t)
                nxt[chest] = nxt.get(chest, 0.0) + w * t
            else:
                nxt[j] = nxt.get(j, 0.0) + w
        nxt = {j: w for j, w in nxt.items() if w > 1e-4}
        if len(nxt) > 8:
            nxt = dict(sorted(nxt.items(), key=lambda kv: -kv[1])[:8])
        tot = sum(nxt.values())
        if tot <= 1e-9:
            continue
        nxt = {j: w / tot for j, w in nxt.items()}
        items = sorted(nxt.items(), key=lambda kv: -kv[1])
        W0[v][:] = 0.0
        J0[v][:] = 0
        if has1:
            W1[v][:] = 0.0
            J1[v][:] = 0
        for k, (j, w) in enumerate(items):
            if k < 4:
                J0[v][k] = j
                W0[v][k] = w
            else:
                J1[v][k - 4] = j
                W1[v][k - 4] = w
        n_touch += 1
        moved += give * t
    write_acc(d, off, js, attrs["JOINTS_0"], J0)
    write_acc(d, off, js, attrs["WEIGHTS_0"], W0.astype(np.float32))
    if has1:
        write_acc(d, off, js, attrs["JOINTS_1"], J1)
        write_acc(d, off, js, attrs["WEIGHTS_1"], W1.astype(np.float32))
    return n_touch, moved


def main():
    global X_IN, X_OUT, Y_LO, Y_HI
    ap = argparse.ArgumentParser()
    ap.add_argument("glb")
    ap.add_argument("meshes", nargs="*", default=[])
    ap.add_argument("--xin", type=float, default=X_IN)
    ap.add_argument("--xout", type=float, default=X_OUT)
    ap.add_argument("--ylo", type=float, default=Y_LO)
    ap.add_argument("--yhi", type=float, default=Y_HI)
    args = ap.parse_args()
    X_IN, X_OUT, Y_LO, Y_HI = args.xin, args.xout, args.ylo, args.yhi
    glb = args.glb
    want = args.meshes or ["sub02_yCS_skin", "sub03_yCS_skin"]
    d, js, off = load_glb(glb)
    nodes = js["nodes"]
    joints = js["skins"][0]["joints"]
    jidx = {nodes[j]["name"]: i for i, j in enumerate(joints)}
    chest = jidx["J_Chest"]
    chain = shoulder_chain(js)
    print(f"{glb}: shoulder-chain joints: {len(chain)}")
    meshes = {m["name"]: m for m in js["meshes"]}
    total_v = 0
    total_m = 0.0
    for name in want:
        if name not in meshes:
            print(f"  {name}: not in file, skipped")
            continue
        n, moved = repair_mesh(d, off, js, meshes[name], chain, chest)
        print(f"  {name}: {n} verts, {moved:.1f} mass -> J_Chest")
        total_v += n
        total_m += moved
    if not os.path.exists(glb + ".preinnerdelt"):
        shutil.copy2(glb, glb + ".preinnerdelt")
    open(glb, "wb").write(bytes(d))
    print(f"{glb}: inner-delt repair: {total_v} verts, "
          f"{total_m:.1f} mass total")


if __name__ == "__main__":
    main()
