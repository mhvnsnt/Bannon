#!/usr/bin/env python3
"""Batch driver: convert one Tatanka 2K19 .pac variant (Red Cloud) into a
merged textured GLB.

Adapted from wave 3h's batch_pac_wave3h.py (same JBOY/YOBJ pipeline).
Pipeline per variant:
  1. pac_unpack (skipped if pac-out/<variant> already has a manifest)
  2. convert each distinct yobj (yobj_to_gltf)
  3. decode the texture map from each yobj's own param records
     -> map JSON (NO_DIFFUSE starts EMPTY: Tatanka is a native 2K19
     model, not a stripped 2K18 port — the wave-3h Bernard/PA tables
     are NOT copied. If a sub has no binding, the batch stops loudly
     and the rule is derived from bbox/texture evidence, wave-3h style.)
  4. texture all parts (texture_jboy_edge.py, base color only v1)
  5. sequential merges (jboy_merge_part.py) onto 0000
  6. skin repair (repair_skin.py) on the merged GLB — after merge,
     before copy. NOTE: repair_skin.py only processes JOINTS_0; the
     merged GLB is audited separately for JOINTS_1 strays (wave-3i
     pass-3 lesson) and a Tatanka-specific repair is written only if
     the audit + posed render show tears.
  7. copy the merged GLB to converted-textured/

Stops loudly on anything unexpected: unknown yobj ID, a texture stem
with no DDS and no rule, a merge assert. Never silently skips a part.

Usage:
  batch_pac_tatanka.py --variant tatanka_22502|tatanka_22504
"""
import argparse
import hashlib
import json
import os
import shutil
import struct
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
BATCHC = os.path.dirname(HERE)
TOOLS = os.path.join(os.path.expanduser("~"), "workspace",
                     "joemashups-convert-wave3h", "tools", "yobj2glb")
sys.path.insert(0, TOOLS)
from yobj import YOBJ  # noqa: E402

# yobj ID -> role. Anything not listed here stops the batch.
ROLES = {
    "0000": "body",
    "2715": "hair",
}

# Merge plans per variant: ordered part lists (yobj IDs) merged onto 0000.
PLANS = {
    "tatanka_22502": ["2715"],
    "tatanka_22504": ["2715"],
}

PACS = {
    "tatanka_22502": [os.path.join(BATCHC, "extracted/tatanka/ch22502.pac")],
    "tatanka_22504": [os.path.join(BATCHC, "extracted/tatanka/ch22504.pac")],
}

OUT_NAMES = {
    "tatanka_22502": "red_cloud_tatanka_2k19.glb",
    "tatanka_22504": "red_cloud_tatanka_2k19_alt.glb",
}

# Meshes with no diffuse binding: yobj ID -> {mesh idx: map value}.
# Derived from bbox/UV evidence (wave-3h style), NOT copied from the
# Bernard/PA tables:
#  - 0000 sub20 (yDefault, 184v): bbox identical to sub19 tights
#    (X[-0.25,0.25] Y[0.78,1.17] vs sub19 Y[0.78,1.19]); UVs span
#    U[0.13,0.91] V[0.23,0.97] of tights.dds, 0% black — a detail
#    layer over the tights sampling the tights texture. Render
#    eye-check arbitrates.
#  - 2715 sub00 (yDefault, 574v, back of head): the hair scalp cap.
#    Gangrel precedent (JBOY_CONVERSION.md, same 2715 yobj ID): hair
#    sub00 + sub01 both sample hair.dds.
#  - 0000 sub18 (22504 ONLY, yDefault, 23v, upper chest): UVs sample
#    u_acce.dds at 0.0% black / spread 110.8 — identical character to
#    sub17 (u_acce, 620v, same region, spread 112.7); all_color is
#    73.9% black there. Decisive: sub18 -> u_acce.
#  - 0000 sub22 (22504 ONLY, yDefault, 184v): the tights detail layer,
#    shifted from index 20 by the two extra subs (17/18). Identical
#    bbox, vert count AND UV range (U[0.128,0.914] V[0.228,0.974]) to
#    22502 sub20. -> tights.
# UNION SAFETY: decode_map consults NO_DIFFUSE only for subs with NO
# binding. 22502 sub18 (r_wrist) and sub22 (r_kneepad) HAVE bindings,
# so the 18/22 rules never fire there; 22504 sub20 (r_wrist) HAS a
# binding, so the 20 rule never fires there. Verified in both decodes.
NO_DIFFUSE = {
    "0000": {18: "u_acce", 20: "tights", 22: "tights"},
    "2715": {0: "hair"},
}
NO_DIFFUSE_SHADER = {}


def u32be(d, o):
    return struct.unpack_from(">I", d, o)[0]


def decode_map(yobj_path, dds_stems):
    """Return {mesh_idx: stem | None | {flat}} for one yobj.
    dds_stems: set of texture stems available across ALL texture dirs."""
    data = open(yobj_path, "rb").read()
    y = YOBJ(data)
    yid = os.path.splitext(os.path.basename(yobj_path))[0].upper()
    mapping = {}
    for si, sub in enumerate(y.subobjects):
        pc, po = sub["param_count"], sub["param_off"]
        nrec = pc - 2
        recs = []
        for i in range(max(nrec, 0)):
            ptr = u32be(data, po + 8 + i * 4)
            kind = u32be(data, ptr)
            val = u32be(data, ptr + 4)
            nm = data[ptr + 8:ptr + 24].split(b"\0")[0].decode(
                "ascii", "replace")
            recs.append((kind, val, nm))
        diffuse = None
        for i, (k, v, nm) in enumerate(recs):
            if nm == "g_mDiffusePrm" and i + 1 < len(recs):
                k2, v2, _ = recs[i + 1]
                if k2 == 0x000F0018 and v2 < len(y.textures):
                    diffuse = y.textures[v2]
        binds = [(i, y.textures[v] if v < len(y.textures) else None)
                 for i, (k, v, nm) in enumerate(recs) if k == 0x000F0018]
        binds = [(i, t) for i, t in binds
                 if t and not t.startswith("swtbm_")]
        stem = None
        if diffuse is not None:
            stem = diffuse
        elif len(binds) == 1:
            stem = binds[0][1]
        elif len(binds) > 1:
            raise ValueError(
                f"{yid} sub{si}: no diffuse, {len(binds)} bindings: "
                f"{binds}")
        if stem is None:
            rules = NO_DIFFUSE.get(yid, {})
            if si in rules:
                mapping[str(si)] = rules[si]
                continue
            rule = NO_DIFFUSE_SHADER.get((yid, sub["shader"]))
            if rule is None:
                raise ValueError(
                    f"{yid} sub{si} ({sub['shader']}): no diffuse "
                    f"binding and no NO_DIFFUSE rule")
            mapping[str(si)] = rule
            continue
        if stem == "cmm_mouth":
            mapping[str(si)] = None
            continue
        if stem not in dds_stems:
            raise ValueError(
                f"{yid} sub{si}: texture {stem}.dds missing from all "
                f"texture dirs")
        mapping[str(si)] = stem
    return mapping


def run(cmd, **kw):
    print("  $ " + " ".join(cmd))
    r = subprocess.run(cmd, capture_output=True, text=True, **kw)
    if r.returncode != 0:
        print(r.stdout[-2000:])
        print(r.stderr[-2000:])
        raise RuntimeError(f"command failed ({r.returncode}): {cmd[0]}")
    return r


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--variant", required=True, choices=list(PLANS))
    args = ap.parse_args()
    variant = args.variant
    plan = PLANS[variant]

    pac_out = os.path.join(HERE, "pac-out", variant)
    raw_dir = os.path.join(HERE, "jboy", variant)
    tex_dir = os.path.join(HERE, "jboy", variant + "-textured")
    mrg_dir = os.path.join(HERE, "jboy", variant + "-merged")
    os.makedirs(raw_dir, exist_ok=True)
    os.makedirs(tex_dir, exist_ok=True)
    os.makedirs(mrg_dir, exist_ok=True)

    # 1. unpack (skip if already done)
    if os.path.exists(os.path.join(pac_out, "FILES-SHA256.txt")):
        print(f"[{variant}] unpack already done, skipping")
    else:
        print(f"[{variant}] unpacking {len(PACS[variant])} .pac(s)")
        run([sys.executable, os.path.join(TOOLS, "pac_unpack.py"),
             *[p for p in PACS[variant]],
             "--out", pac_out])

    # inventory: distinct yobjs (dedupe by sha256) + ALL texture dirs
    yobjs = {}
    dds_dirs = []
    dds_stems = set()
    seen_hash = {}
    for root, _dirs, files in os.walk(pac_out):
        has_dds = False
        for fn in sorted(files):
            p = os.path.join(root, fn)
            if fn.lower().endswith(".dds"):
                has_dds = True
                dds_stems.add(os.path.splitext(fn)[0])
            if fn.lower().endswith(".yobj"):
                yid = os.path.splitext(fn)[0].upper()
                h = hashlib.sha256(open(p, "rb").read()).hexdigest()
                if h in seen_hash:
                    print(f"  {yid}: dup of {seen_hash[h]}, skip")
                    continue
                seen_hash[h] = yid
                if yid in yobjs:
                    raise ValueError(f"yobj {yid} differs between .pacs!")
                if yid not in ROLES:
                    raise ValueError(f"UNKNOWN yobj id {yid} ({p}) — "
                                     f"add a role before proceeding")
                yobjs[yid] = p
        if has_dds:
            dds_dirs.append(root)
    print(f"  distinct yobjs: {sorted(yobjs)} (roles: "
          f"{[ROLES[i] for i in sorted(yobjs)]})")
    print(f"  DDS dirs: {dds_dirs}")
    if not dds_dirs:
        raise ValueError("no texture dir found in unpack")

    # 2. convert
    for yid in sorted(yobjs):
        out = os.path.join(raw_dir, yid + ".glb")
        print(f"  convert {yid}")
        run([sys.executable, os.path.join(TOOLS, "yobj_to_gltf.py"),
             yobjs[yid], out])

    # 3. decode maps + texture
    maps = {}
    for yid in sorted(yobjs):
        maps[yid + ".glb"] = decode_map(yobjs[yid], dds_stems)
        print(f"  map {yid}: {maps[yid + '.glb']}")
    map_path = os.path.join(HERE, "jboy", variant + "_map.json")
    with open(map_path, "w") as f:
        json.dump(maps, f, indent=0, sort_keys=True)
    tex_cmd = [sys.executable, os.path.join(TOOLS, "texture_jboy_edge.py")]
    for d in dds_dirs:
        tex_cmd += ["--dds-dir", d]
    tex_cmd += ["--glb-dir", raw_dir, "--out-dir", tex_dir,
                "--map", map_path]
    run(tex_cmd)

    # 4. merge
    have = set(yobjs)
    cur = os.path.join(tex_dir, "0000.glb")
    step = 0
    for yid in plan:
        if yid not in have:
            raise ValueError(f"plan needs {yid} ({ROLES[yid]}) but the "
                             f"variant has no such yobj")
        step += 1
        nxt = os.path.join(mrg_dir, f"step{step}_{ROLES[yid]}.glb")
        run([sys.executable, os.path.join(TOOLS, "jboy_merge_part.py"),
             cur, os.path.join(tex_dir, yid + ".glb"), nxt,
             "--label", ROLES[yid]])
        cur = nxt
    out_name = OUT_NAMES[variant]
    default_out = os.path.join(mrg_dir, out_name)
    os.rename(cur, default_out)
    print(f"  -> {default_out} ({os.path.getsize(default_out):,} B)")
    # 5. skin repair (wave 3h) — after merge, before copy.
    repaired_out = os.path.join(mrg_dir, out_name.replace(".glb",
                                                          "_repaired.glb"))
    run([sys.executable, os.path.join(TOOLS, "repair_skin.py"),
         default_out, repaired_out])
    os.replace(repaired_out, default_out)
    tex_final = os.path.join(HERE, "converted-textured", out_name)
    os.makedirs(os.path.join(HERE, "converted-textured"), exist_ok=True)
    shutil.copy2(default_out, tex_final)
    print(f"  copied -> {tex_final}")
    print(f"[{variant}] DONE")


if __name__ == "__main__":
    main()
