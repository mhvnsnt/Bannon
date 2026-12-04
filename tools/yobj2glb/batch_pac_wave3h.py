#!/usr/bin/env python3
"""Batch driver: convert one Matt Bloom .pac variant (Giant Bernard,
Prince Albert 2K18 port, Prince Albert T&A) into a merged textured GLB.

Adapted from wave 3f's batch_edge.py (same JBOY/YOBJ pipeline, PR #216
precedent). Pipeline per variant:
  1. pac_unpack the variant's .pac file(s) (skipped if pac-out/<variant>
     already has a manifest — the unpacks are done)
  2. convert each distinct yobj (yobj_to_gltf)
  3. decode the texture map from each yobj's own param records
     (probe logic) -> map JSON
  4. texture all parts (texture_jboy_edge.py, base color only v1)
  5. sequential merges (jboy_merge_part.py) -> locomotive_<slug>.glb
  6. skin repair (repair_skin.py) on the merged GLB -- 2K18-port skin
     blocks carry wrong joint references (PA's eyes -> toes, fingertips
     -> root) that only show in a pose; idempotent, no-op on clean files
  7. copy the merged GLB to converted-textured/ (it is already textured)

Stops loudly on anything unexpected: unknown yobj ID, a texture stem
with no DDS and no rule, a merge assert. Never silently skips a part.

Usage:
  batch_pac_wave3h.py --variant bernard|prince_albert_2k18|prince_albert_tna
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
WORK = HERE
TOOLS = os.path.join(WORK, "tools", "yobj2glb")
sys.path.insert(0, TOOLS)
from yobj import YOBJ  # noqa: E402

# yobj ID -> role. Anything not listed here stops the batch.
ROLES = {
    "0000": "body",
    "001B": "gear",
    "4E22": "eyelash",
    "5607": "gear",
    "5608": "gear2",
}

# Merge plans per variant: ordered part lists (yobj IDs) merged onto 0000.
PLANS = {
    "bernard": ["001B", "4E22"],
    "prince_albert_2k18": ["5607", "4E22"],
    "prince_albert_tna": ["5607", "5608", "4E22"],
}

PACS = {
    "bernard": ["extracted/giant_bernard/WWE 2K19 - Giant Bernard - "
                "@Bannock/ch36602.pac"],
    "prince_albert_2k18": ["extracted/prince_albert/ch92602.pac"],
    "prince_albert_tna": ["extracted/prince_albert/ch92604.pac"],
}

SLUGS = {
    "bernard": "giant_bernard",
    "prince_albert_2k18": "prince_albert_2k18",
    "prince_albert_tna": "prince_albert_tna",
}

# Meshes with no diffuse binding: yobj ID -> {mesh idx: map value}
# Bernard 001B has NO texture bindings at all (params stripped — float
# params only); mapped by bind-pose location (bbox probe, see REPORT):
# sub0 right knee, sub1 left knee, sub2 boots (toe), sub3 lower-leg
# tights, sub4 right wrist, sub5 left wrist, sub6 outer-shin boot
# stripe. Verified by look-check on the render, not by the names.
NO_DIFFUSE = {
    "001B": {0: "r_kneepad", 1: "l_kneepad", 2: "shoes", 3: "bottoms",
             4: "r_wrist", 5: "l_wrist", 6: "shoes"},
    # Prince Albert 0000 (both .pacs): ALL param records stripped (2K18
    # port). Mapped by Bernard analogy (identical sub layout for 0-16;
    # Bernard's decoded map is authoritative there) + bbox + texture
    # evidence: the goatee IS painted on head.dds (verified by eye),
    # so the hair/gear face meshes (17/18) sample 'head'. 19/20 are the
    # elbow pads, 21/22 the boots (toe + sole). Safe for Bernard: its
    # 0000 has bindings, so these rules are never consulted there.
    "0000": {0: "head", 1: "all_color", 2: "all_color", 3: "all_color",
             4: "all_color", 5: "all_color", 6: "all_color",
             7: "all_color", 8: "all_color", 9: "all_color",
             10: "eye", 11: "eye", 12: "eye_ov", 13: "all_color",
             14: None, 15: None, 16: "head", 17: "head", 18: "head",
             19: "r_elbowpad", 20: "l_elbowpad", 21: "shoes",
             22: "shoes"},
    # PA has no eyelash.dds (Bernard does; its binding wins there).
    "4E22": {0: {"flat": [0.08, 0.08, 0.08, 1.0]}},
    # 5608 sub0: glasses frames/arms (sub1 binds 'glasses').
    "5608": {0: "glasses"},
}
# Same, by (yobj ID, shader).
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
                # NOTE: the rule value may itself be None (flat mouth)
                # — membership, not truthiness, decides.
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

    pac_out = os.path.join(WORK, "pac-out", variant)
    raw_dir = os.path.join(WORK, "jboy", variant)
    tex_dir = os.path.join(WORK, "jboy", variant + "-textured")
    mrg_dir = os.path.join(WORK, "jboy", variant + "-merged")
    os.makedirs(raw_dir, exist_ok=True)
    os.makedirs(tex_dir, exist_ok=True)
    os.makedirs(mrg_dir, exist_ok=True)

    # 1. unpack (skip if already done)
    if os.path.exists(os.path.join(pac_out, "FILES-SHA256.txt")):
        print(f"[{variant}] unpack already done, skipping")
    else:
        print(f"[{variant}] unpacking {len(PACS[variant])} .pac(s)")
        run([sys.executable, os.path.join(TOOLS, "pac_unpack.py"),
             *[os.path.join(WORK, p) for p in PACS[variant]],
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
    map_path = os.path.join(WORK, "jboy", variant + "_map.json")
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
    out_name = f"locomotive_{SLUGS[variant]}.glb"
    default_out = os.path.join(mrg_dir, out_name)
    os.rename(cur, default_out)
    print(f"  -> {default_out} ({os.path.getsize(default_out):,} B)")
    # 5. skin repair (wave 3h: 2K18-port skin blocks carry wrong joint
    # references invisible in bind pose -- PA's eyes weighted to the
    # TOE bones, fingertip verts 81-95% to the root 'vector' -- which
    # only show in a pose as floating eyeballs + meter-long spikes.
    # repair_skin.py fixes them; idempotent, no-op on clean files
    # (Bernard: 0 eye / 0 root changes, only its 128 tongue-weighted
    # hand verts redistributed). MUST run after the merge (the merged
    # skeleton is what the repair reads) and before the copy.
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


if __name__ == "__main__":
    main()
