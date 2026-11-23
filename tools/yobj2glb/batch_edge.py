#!/usr/bin/env python3
"""Batch driver: convert one Edge .pac variant (9-pack color / camo)
into merged default + coat GLBs.

Pipeline per variant:
  1. pac_unpack the variant's .pac file(s)
  2. convert each distinct yobj (yobj_to_gltf; yobj 2716 falls back to
     dump_unskinned --skin-to-joint J_Neck — the chain's Biped-rig
     weights are garbage the converter can't pack)
  3. decode the texture map from each yobj's own param records
     (probe logic) + DDS-existence translation (head/all_color ->
     color when the .pac ships the combined atlas) -> map JSON
  4. texture all parts
  5. sequential merges -> <variant>_default.glb (+ _coat.glb when the
     variant has coat+glasses extras)
  6. delete the variant's pac-out dir (disk discipline; the .pac
     sources survive in extracted/ and the GLBs are the artifacts)

Stops loudly on anything unexpected: unknown yobj ID, a texture stem
with no DDS and no rule, a merge assert. Never silently skips a part.

Usage:
  batch_edge.py --variant <name> --pacs <pac...> --family pack9|edge00
      [--coat] [--keep-pacout]
  Variant name: e.g. Edge_9pack_Red, Edge_Camo. Output GLBs land in
  jboy/<variant>-merged/ as edge_<slug>_default.glb / _coat.glb.
"""
import argparse
import json
import os
import shutil
import struct
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
WORK = HERE  # batch_edge.py lives in the workdir root
TOOLS = os.path.join(WORK, "tools", "yobj2glb")
sys.path.insert(0, TOOLS)
from yobj import YOBJ  # noqa: E402

# yobj ID -> role. Anything not listed here stops the batch.
ROLES = {
    "0000": "body",
    "2715": "hair",
    "2716": "chain",
    "4E22": "eyelash",
    "5610": "necklace-wrist",
    "5611": "boots",
    "5613": "coat",
    "5614": "glasses",
    "001A": "glasses",
    "2717": "coat",
}

# Merge plans per family: ordered part lists (yobj IDs). "match" is the
# default attire; "coat" parts layer on top for the entrance attire.
PLANS = {
    "pack9": {"match": ["2715", "2716", "4E22"],
              "coat": ["2717", "001A"]},
    "edge00": {"match": ["2715", "4E22", "5610", "5611"],
               "coat": ["5613", "5614"]},
}

# Meshes with no diffuse binding: yobj ID -> {mesh idx: map value}
NO_DIFFUSE = {
    "001A": {0: {"flat": [0.08, 0.08, 0.08, 1.0]}},  # glasses frames
    "2717": {0: "jacket", 1: "jacket"},  # coat outer + lining (params stripped)
    "5613": {0: "jacket"},  # coat (params stripped)
}

# Same, by (yobj ID, shader) — for parts whose mesh index varies
# between variants (the hair cap is sub0 in Edge '00, sub1 in the
# 9-pack; both are the yDefault-shader sub of 2715).
NO_DIFFUSE_SHADER = {
    ("2715", "yDefault"): "hair",  # hair cap has no color texture
    ("2717", "yDefault"): "jacket",  # coat lining
}

# NOTE: there is deliberately NO head/all_color -> color fallback.
# The 9-pack's 000A color.dds is a combined atlas with a DIFFERENT
# layout from all_color.dds — mapping the body onto it produced a
# green-masked face (Blue, first attempt). The real head/all_color
# live in the .pac's 000C dir; the driver scans ALL texture dirs.


def u32be(d, o):
    return struct.unpack_from(">I", d, o)[0]


def decode_map(yobj_path, dds_stems):
    """Return {mesh_idx: stem | None | {flat}} for one yobj.
    dds_stems: set of texture stems available across ALL texture dirs
    (000A + 000C + any other dir the .pac ships)."""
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
        # Texture bindings that could serve as the diffuse. swtbm_*
        # (sweat/body-mask) and empty names are never a diffuse — the
        # hair cap's only binding is swtbm_head, and it takes hair.
        binds = [(i, y.textures[v] if v < len(y.textures) else None)
                 for i, (k, v, nm) in enumerate(recs) if k == 0x000F0018]
        binds = [(i, t) for i, t in binds
                 if t and not t.startswith("swtbm_")]
        stem = None
        if diffuse is not None:
            stem = diffuse
        elif len(binds) == 1:
            stem = binds[0][1]  # only texture: eye_ov, glasses, ...
        elif len(binds) > 1:
            raise ValueError(
                f"{yid} sub{si}: no diffuse, {len(binds)} bindings: "
                f"{binds}")
        if stem is None:
            rule = NO_DIFFUSE.get(yid, {}).get(si)
            if rule is None:
                rule = NO_DIFFUSE_SHADER.get((yid, sub["shader"]))
            if rule is None:
                raise ValueError(
                    f"{yid} sub{si} ({sub['shader']}): no diffuse "
                    f"binding and no NO_DIFFUSE rule")
            mapping[str(si)] = rule
            continue
        if stem == "cmm_mouth":
            mapping[str(si)] = None  # shared game texture: flat mouth
            continue
        if stem not in dds_stems:
            # NO silent atlas fallback: the 9-pack's 000A color.dds is
            # a COMBINED atlas with a different layout — mapping the
            # body onto it produced a green-masked face (Blue, first
            # attempt). head/all_color live in 000C; if they are
            # missing everywhere, fail loudly.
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
    ap.add_argument("--variant", required=True,
                    help="e.g. Edge_9pack_Red")
    ap.add_argument("--pacs", required=True, nargs="+")
    ap.add_argument("--family", required=True, choices=list(PLANS))
    ap.add_argument("--slug", required=True,
                    help="output slug, e.g. 9pack_red")
    ap.add_argument("--keep-pacout", action="store_true")
    args = ap.parse_args()

    plan = PLANS[args.family]
    pac_out = os.path.join(WORK, "pac-out", args.variant)
    raw_dir = os.path.join(WORK, "jboy", args.variant)
    tex_dir = os.path.join(WORK, "jboy", args.variant + "-textured")
    mrg_dir = os.path.join(WORK, "jboy", args.variant + "-merged")
    os.makedirs(raw_dir, exist_ok=True)
    os.makedirs(tex_dir, exist_ok=True)
    os.makedirs(mrg_dir, exist_ok=True)

    # 1. unpack
    print(f"[{args.variant}] unpacking {len(args.pacs)} .pac(s)")
    run([sys.executable, os.path.join(TOOLS, "pac_unpack.py"),
         *args.pacs, "--out", pac_out])

    # inventory: distinct yobjs (dedupe by sha256 — the two .pacs share
    # most files) + ALL texture dirs (a .pac may split textures across
    # 000A + 000C — the 9-pack's body diffuse lives in 000C).
    yobjs = {}  # id -> path (first occurrence)
    dds_dirs = []  # every dir holding .dds files, in walk order
    dds_stems = set()
    import hashlib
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
        if yid == "2716":
            print(f"  convert {yid} (chain fallback: dump_unskinned)")
            run([sys.executable, os.path.join(WORK, "dump_unskinned.py"),
                 yobjs[yid], out, "--skin-to-joint", "J_Neck"])
        else:
            print(f"  convert {yid}")
            run([sys.executable, os.path.join(TOOLS, "yobj_to_gltf.py"),
                 yobjs[yid], out])

    # 3. decode maps + texture
    maps = {}
    for yid in sorted(yobjs):
        maps[yid + ".glb"] = decode_map(yobjs[yid], dds_stems)
        print(f"  map {yid}: {maps[yid + '.glb']}")
    map_path = os.path.join(WORK, "jboy", args.variant + "_map.json")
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
    for yid in plan["match"]:
        if yid not in have:
            raise ValueError(f"plan needs {yid} ({ROLES[yid]}) but the "
                             f"variant has no such yobj")
        step += 1
        nxt = os.path.join(mrg_dir, f"step{step}_{ROLES[yid]}.glb")
        run([sys.executable, os.path.join(TOOLS, "jboy_merge_part.py"),
             cur, os.path.join(tex_dir, yid + ".glb"), nxt,
             "--label", ROLES[yid]])
        cur = nxt
    default_out = os.path.join(mrg_dir, f"edge_{args.slug}_default.glb")
    os.rename(cur, default_out)
    print(f"  -> {default_out} ({os.path.getsize(default_out):,} B)")
    coat_parts = [y for y in plan["coat"] if y in have]
    if coat_parts:
        if len(coat_parts) != len(plan["coat"]):
            print(f"  WARNING: partial coat set {coat_parts} — "
                  f"expected {plan['coat']}, still merging")
        base = default_out
        for yid in coat_parts:
            step += 1
            nxt = os.path.join(mrg_dir, f"step{step}_{ROLES[yid]}.glb")
            run([sys.executable, os.path.join(TOOLS, "jboy_merge_part.py"),
                 base, os.path.join(tex_dir, yid + ".glb"), nxt,
                 "--label", ROLES[yid]])
            base = nxt
        coat_out = os.path.join(mrg_dir, f"edge_{args.slug}_coat.glb")
        os.rename(base, coat_out)
        print(f"  -> {coat_out} ({os.path.getsize(coat_out):,} B)")
    else:
        print("  no coat parts in this variant — default only")

    # 5. disk discipline
    if not args.keep_pacout:
        shutil.rmtree(pac_out)
        print(f"  cleaned {pac_out}")
    print(f"[{args.variant}] DONE")


if __name__ == "__main__":
    main()
