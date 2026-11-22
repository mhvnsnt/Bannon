#!/usr/bin/env python3
"""Batch A resume driver (child 2): texture + merge + repair the 3
2K19 .pac mods (Kawada, Gedo, Billy Gunn) into merged textured GLBs.

Resume: unpack + yobj->GLB already done by the predecessor (daemon
restart killed it before texturing). This script verifies the raw
GLBs exist, decodes each yobj's texture map from its own param
records (copy of the wave3h decode_map logic), textures, merges
parts sequentially onto 0000, runs repair_skin, and copies the
finished GLBs to converted-textured/.

Stops loudly on anything unexpected: unknown yobj ID, a texture
stem with no DDS and no rule, a merge assert. Never silently skips
a part.

NO_DIFFUSE rules — evidence per rule (bbox probes from logs/probe.log,
UV probes, texture evidence). See REPORT.md for the full table.
  * _mr/_n strip: a lone *_mr bind means the diffuse binding was
    stripped but the sibling MR map survived; the base stem is the
    diffuse (bbox confirms the part, base .dds exists). Applied in
    decode_map, logged per sub.
  * +X = character's LEFT (anchor: kawada 2719 sub0 binds l_wrist
    at x +0.64..+0.74, sub1 binds r_wrist at x -0.74..-0.64).

Usage:
  batch_pac_batcha.py --mod kawada|gedo|billy_gunn [--skip-convert-check]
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
TOOLS = "/home/hatch/workspace/joemashups-convert-wave3h/tools/yobj2glb"
sys.path.insert(0, TOOLS)
from yobj import YOBJ  # noqa: E402

ROLES = {
    "0000": "body",
    "001A": "gear",
    "001B": "gear",
    "2715": "hair",
    "2716": "gear",
    "2719": "gear",
    "4E22": "eyelash",
}

PLANS = {
    # merge order onto 0000 (gear first, hair, eyelash last)
    "kawada": ["001A", "001B", "2716", "2719", "2715"],
    "gedo": ["001A", "001B"],
    "billy_gunn": ["2715", "4E22"],
}

OUT_NAMES = {
    "kawada": "machine_tiger_kawada.glb",
    "gedo": "agent_canuck_gedo.glb",
    "billy_gunn": "billy_gunn.glb",
}

# Per-mod NO_DIFFUSE rules: (mod, yobj ID) -> {mesh idx: map value}.
# Every rule below has bbox + texture evidence (see REPORT.md).
NO_DIFFUSE = {
    # Billy Gunn 0000: 9 gear subs have NO texture bindings at all
    # (params stripped — float params only, incl. g_mDiffusePrm with
    # no following texture record). Mapped by bbox + UV + analogy to
    # kawada/gedo 0000 (identical sub layout 0-16) + DDS evidence.
    ("billy_gunn", "0000"): {
        # sub6 hips gear: same bbox + IDENTICAL UV bbox
        # (U 0.002-0.310, V 0.255-0.496) as kawada/gedo sub6, which
        # bind all_color.
        6: "all_color",
        # sub12 eye overlay: bbox = eye region; kawada/gedo sub12
        # are yCS_eyeOv bound to eye_ov; eye_ov.dds exists.
        12: "eye_ov",
        # sub17/18 wrists: +X = LEFT (kawada 2719 anchor).
        17: "l_wrist", 18: "r_wrist",
        # sub19 trunks: bbox hips; UV bbox IDENTICAL to mesh6
        # (U 0.001-0.311, V 0.254-0.497) — same all_color region.
        19: "all_color",
        # sub20/21 kneepads: bbox knees; +X = LEFT.
        20: "l_kneepad", 21: "r_kneepad",
        # sub22 boots (bbox feet y 0.011-0.43), sub23 soles
        # (y -0.007-0.046), sub24 boot backs (y 0.12-0.427, z
        # -0.032..0.01, inside the boot y-range; UVs a full-width
        # subset V 0.352-0.825 of the shoes atlas).
        22: "shoes", 23: "shoes", 24: "shoes",
    },
    # Billy 2715 sub1 (yDefault scalp cap under the hair): no binds,
    # ALL UVs (0,0) — samples one texel of hair.dds; all four
    # corners of hair.dds are brown (avg 121,103,84), so the cap
    # reads as hair. Bbox = head region.
    ("billy_gunn", "2715"): {1: "hair"},
}


def u32be(d, o):
    return struct.unpack_from(">I", d, o)[0]


def decode_map(yobj_path, dds_stems, mod):
    """Return {mesh_idx: stem | None | {flat}} for one yobj."""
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
            rules = NO_DIFFUSE.get((mod, yid), {})
            if si in rules:
                mapping[str(si)] = rules[si]
                print(f"    sub{si} ({sub['shader']}): NO_DIFFUSE rule "
                      f"-> {rules[si]!r}")
                continue
            raise ValueError(
                f"{yid} sub{si} ({sub['shader']}): no diffuse "
                f"binding and no NO_DIFFUSE rule")
        if stem == "cmm_mouth":
            mapping[str(si)] = None
            continue
        # Lone *_mr / *_n / *_mf bind: the diffuse binding was
        # stripped but the sibling map survived — the base stem is
        # the diffuse (bbox confirms the part; base .dds must exist).
        for suf in ("_mr", "_n", "_mf"):
            if stem.endswith(suf) and stem[:-len(suf)] in dds_stems:
                print(f"    sub{si} ({sub['shader']}): lone {stem} "
                      f"bind -> base stem {stem[:-len(suf)]!r}")
                stem = stem[:-len(suf)]
                break
        if stem not in dds_stems:
            raise ValueError(
                f"{yid} sub{si}: texture {stem}.dds missing from all "
                f"texture dirs")
        mapping[str(si)] = stem
    return mapping


def run(cmd, **kw):
    print("  $ " + " ".join(cmd))
    r = subprocess.run(cmd, capture_output=True, text=True, **kw)
    print(r.stdout[-3000:] if r.stdout else "")
    if r.returncode != 0:
        print(r.stderr[-2000:])
        raise RuntimeError(f"command failed ({r.returncode}): {cmd[0]}")
    return r


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--mod", required=True, choices=list(PLANS))
    args = ap.parse_args()
    mod = args.mod
    plan = PLANS[mod]

    pac_out = os.path.join(WORK, "pac-out", mod)
    raw_dir = os.path.join(WORK, "jboy", mod)
    tex_dir = os.path.join(WORK, "jboy", mod + "-textured")
    mrg_dir = os.path.join(WORK, "jboy", mod + "-merged")
    os.makedirs(tex_dir, exist_ok=True)
    os.makedirs(mrg_dir, exist_ok=True)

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
    print(f"[{mod}] distinct yobjs: {sorted(yobjs)} "
          f"(roles: {[ROLES[i] for i in sorted(yobjs)]})")
    print(f"  DDS dirs: {dds_dirs}")
    if not dds_dirs:
        raise ValueError("no texture dir found in unpack")

    # verify raw GLBs exist (predecessor's conversions); convert any
    # missing one rather than failing the whole batch
    for yid in sorted(yobjs):
        out = os.path.join(raw_dir, yid + ".glb")
        if os.path.exists(out) and os.path.getsize(out) > 0:
            print(f"  raw GLB {yid} exists ({os.path.getsize(out):,} B)")
        else:
            print(f"  convert {yid} (missing)")
            run([sys.executable, os.path.join(TOOLS, "yobj_to_gltf.py"),
                 yobjs[yid], out])

    # decode maps + texture
    maps = {}
    for yid in sorted(yobjs):
        print(f"  map {yid}:")
        maps[yid + ".glb"] = decode_map(yobjs[yid], dds_stems, mod)
        print(f"    -> {maps[yid + '.glb']}")
    map_path = os.path.join(WORK, "jboy", mod + "_map.json")
    with open(map_path, "w") as f:
        json.dump(maps, f, indent=0, sort_keys=True)
    tex_cmd = [sys.executable, os.path.join(TOOLS, "texture_jboy_edge.py")]
    for d in sorted(dds_dirs):
        tex_cmd += ["--dds-dir", d]
    tex_cmd += ["--glb-dir", raw_dir, "--out-dir", tex_dir,
                "--map", map_path]
    run(tex_cmd)

    # merge
    have = set(yobjs)
    cur = os.path.join(tex_dir, "0000.glb")
    step = 0
    for yid in plan:
        if yid not in have:
            raise ValueError(f"plan needs {yid} ({ROLES[yid]}) but the "
                             f"mod has no such yobj")
        step += 1
        nxt = os.path.join(mrg_dir, f"step{step}_{ROLES[yid]}_{yid}.glb")
        run([sys.executable, os.path.join(TOOLS, "jboy_merge_part.py"),
             cur, os.path.join(tex_dir, yid + ".glb"), nxt,
             "--label", f"{ROLES[yid]}_{yid}"])
        cur = nxt
    out_name = OUT_NAMES[mod]
    default_out = os.path.join(mrg_dir, out_name)
    os.rename(cur, default_out)
    print(f"  -> {default_out} ({os.path.getsize(default_out):,} B)")
    # skin repair (MUST run after the merge; idempotent)
    repaired_out = os.path.join(mrg_dir, out_name.replace(
        ".glb", "_repaired.glb"))
    run([sys.executable, os.path.join(TOOLS, "repair_skin.py"),
         default_out, repaired_out])
    os.replace(repaired_out, default_out)
    tex_final = os.path.join(WORK, "converted-textured", out_name)
    os.makedirs(os.path.join(WORK, "converted-textured"), exist_ok=True)
    shutil.copy2(default_out, tex_final)
    print(f"  copied -> {tex_final}")
    print(f"[{mod}] DONE")


if __name__ == "__main__":
    main()
