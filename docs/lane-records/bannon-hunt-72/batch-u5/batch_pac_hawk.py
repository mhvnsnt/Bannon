#!/usr/bin/env python3
"""Batch driver: convert Maze/matt2282p Road Warrior Hawk 2K19 .pacs
(ch78102 ring + ch78104 entrance) into merged textured GLBs for
IRON TUSK. Adapted from wave3h's batch_pac_wave3h.py (same JBOY/YOBJ
pipeline). Pipeline per variant:
  1. pac_unpack (already done for both; skipped if manifest exists)
  2. convert each distinct yobj (yobj_to_gltf)
  3. decode the texture map from each yobj's own param records
  4. texture all parts (texture_jboy_edge.py, base color only v1)
  5. sequential merges (jboy_merge_part.py) onto 0000
  6. skin repair (repair_skin.py) on the merged GLB
  7. copy to converted-textured/ + index entries

Yobj roles (probed 2026-11-22):
  ring:     0000 body (28 subs), 2715 hair, 4E22 eyelash, 5606 tights
  entrance: 0000 body (18 subs), 2715 hair, 2717 u_acce (2 subs —
            THE SPIKED SHOULDER PADS), 5606 tights, 5610 l_wrist,
            5611 r_wrist (mirrored, binds l_wrist.dds)

Usage: batch_pac_hawk.py [--variant ring|entrance|all]
"""
import argparse
import hashlib
import json
import os
import shutil
import struct
import subprocess
import sys

WORK = os.path.dirname(os.path.abspath(__file__))
TOOLS = os.path.join(WORK, "tools", "yobj2glb")
sys.path.insert(0, TOOLS)
from yobj import YOBJ  # noqa: E402

ROLES = {
    "0000": "body",
    "2715": "hair",
    "2717": "u_acce",
    "4E22": "eyelash",
    "5606": "gear",
    "5610": "l_wrist",
    "5611": "r_wrist",
}

PLANS = {
    "ring": ["2715", "5606", "4E22"],
    "entrance": ["2715", "2717", "5606", "5610", "5611"],
}

PACS = {
    "ring": ["downloads/ch78102_hawk_ring.pac"],
    "entrance": ["downloads/ch78104_hawk_entrance.pac"],
}

OUT_NAMES = {
    "ring": "iron_tusk_hawk_nwa.glb",
    "entrance": "iron_tusk_hawk_nwa_entrance.glb",
}

# Meshes with no diffuse binding: yobj ID -> {mesh idx: map value}.
# Filled in only if decode_map proves a sub has no binding (Hawk's
# params are intact, so this should stay empty).
NO_DIFFUSE = {}
NO_DIFFUSE_SHADER = {}

# Explicit per-variant texture overrides — the mod author's gear params
# point at the WRONG maps (proven by the binding dump 2026-11-22):
#  - ring 0000 sub17 (yCS_hair, mohawk-base strip on top of the head)
#    binds "combinations", which is NOT in the .pac; hair.dds is the
#    only hair map shipped, so it samples that. (Entrance 0000 sub17
#    is a different mesh — yCS_gear binding shoes — so this override
#    is ring-only.)
#  - all gear yobjs bind their *_mr (metalness/roughness) maps as the
#    "diffuse" — using them as base color would render the pads/tights
#    dark grey. Override to the matching color map.
#  - 5610/5611 (wrists) have NO diffuse and bind [l_wrist_mr,
#    l_wrist_pm]; the only wrist color map shipped is l_wrist.dds
#    (5611 is the mirrored right wrist).
OVERRIDES = {
    ("ring", "0000", 17): "hair",
    ("entrance", "2717", 0): "u_acce",
    ("entrance", "2717", 1): "u_acce",
    ("ring", "5606", 0): "tights",
    ("entrance", "5606", 0): "tights",
    ("entrance", "5610", 0): "l_wrist",
    ("entrance", "5611", 0): "l_wrist",
}


def u32be(d, o):
    return struct.unpack_from(">I", d, o)[0]


def decode_map(yobj_path, dds_stems, variant):
    """Return {mesh_idx: stem | None | {flat}} for one yobj."""
    data = open(yobj_path, "rb").read()
    y = YOBJ(data)
    yid = os.path.splitext(os.path.basename(yobj_path))[0].upper()
    mapping = {}
    for si, sub in enumerate(y.subobjects):
        if (variant, yid, si) in OVERRIDES:
            stem = OVERRIDES[(variant, yid, si)]
            if stem not in dds_stems:
                raise ValueError(
                    f"{yid} sub{si}: override {stem}.dds missing")
            mapping[str(si)] = stem
            continue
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


def convert(variant):
    plan = PLANS[variant]
    pac_out = os.path.join(WORK, "pac-out", "hawk_" + variant)
    raw_dir = os.path.join(WORK, "jboy", "hawk_" + variant)
    tex_dir = os.path.join(WORK, "jboy", "hawk_" + variant + "-textured")
    mrg_dir = os.path.join(WORK, "jboy", "hawk_" + variant + "-merged")
    os.makedirs(raw_dir, exist_ok=True)
    os.makedirs(tex_dir, exist_ok=True)
    os.makedirs(mrg_dir, exist_ok=True)

    if os.path.exists(os.path.join(pac_out, "FILES-SHA256.txt")):
        print(f"[{variant}] unpack already done, skipping")
    else:
        print(f"[{variant}] unpacking {len(PACS[variant])} .pac(s)")
        run([sys.executable, os.path.join(TOOLS, "pac_unpack.py"),
             *[os.path.join(WORK, p) for p in PACS[variant]],
             "--out", pac_out])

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

    for yid in sorted(yobjs):
        out = os.path.join(raw_dir, yid + ".glb")
        print(f"  convert {yid}")
        run([sys.executable, os.path.join(TOOLS, "yobj_to_gltf.py"),
             yobjs[yid], out])

    maps = {}
    for yid in sorted(yobjs):
        maps[yid + ".glb"] = decode_map(yobjs[yid], dds_stems, variant)
        print(f"  map {yid}: {maps[yid + '.glb']}")
    map_path = os.path.join(WORK, "jboy", "hawk_" + variant + "_map.json")
    with open(map_path, "w") as f:
        json.dump(maps, f, indent=0, sort_keys=True)
    tex_cmd = [sys.executable, os.path.join(TOOLS, "texture_jboy_edge.py")]
    for d in dds_dirs:
        tex_cmd += ["--dds-dir", d]
    tex_cmd += ["--glb-dir", raw_dir, "--out-dir", tex_dir,
                "--map", map_path]
    run(tex_cmd)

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
    repaired_out = os.path.join(mrg_dir, out_name.replace(".glb",
                                                          "_repaired.glb"))
    run([sys.executable, os.path.join(TOOLS, "repair_skin.py"),
         default_out, repaired_out])
    os.replace(repaired_out, default_out)
    tex_final = os.path.join(WORK, "converted-textured", out_name)
    os.makedirs(os.path.join(WORK, "converted-textured"), exist_ok=True)
    shutil.copy2(default_out, tex_final)
    print(f"  copied -> {tex_final}")
    print(f"[{variant}] DONE")
    return tex_final


def update_index(paths):
    idx_path = os.path.join(WORK, "converted", "index.json")
    idx = json.load(open(idx_path))
    char = idx["characters"].setdefault(
        "iron_tusk", {"bakedfiles": [], "attires": {}})
    for variant, path in paths.items():
        raw = open(path, "rb").read()
        jlen = struct.unpack_from("<I", raw, 12)[0]
        js = json.loads(raw[20:20 + jlen])
        accs = js.get("accessors", [])
        verts = tris = 0
        for m in js.get("meshes", []):
            for p in m.get("primitives", []):
                pa = p["attributes"].get("POSITION")
                if pa is not None:
                    verts += accs[pa]["count"]
                if "indices" in p:
                    tris += accs[p["indices"]]["count"] // 3
        key = "hawk_nwa" if variant == "ring" else "hawk_nwa_entrance"
        char["attires"][key] = {
            "glb": f"assets/models/2k26/iron_tusk/{OUT_NAMES[variant]}",
            "meshes": len(js.get("meshes", [])),
            "verts": verts, "tris": tris,
            "bytes": os.path.getsize(path),
            "sources": ["maze-matt2282p-2k19-mediafire"],
            "files": PACS[variant],
            "source_files": PACS[variant],
        }
    json.dump(idx, open(idx_path, "w"), indent=1)
    print("index updated")


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--variant", default="all",
                    choices=["ring", "entrance", "all"])
    args = ap.parse_args()
    variants = ["ring", "entrance"] if args.variant == "all" \
        else [args.variant]
    paths = {}
    for v in variants:
        paths[v] = convert(v)
    update_index(paths)


if __name__ == "__main__":
    main()
