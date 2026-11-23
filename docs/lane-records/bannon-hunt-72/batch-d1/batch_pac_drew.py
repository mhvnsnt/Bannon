#!/usr/bin/env python3
"""Batch D1: convert Drew McIntyre Kilt '20 2K19 (ch27802.pac) into the
merged textured CELTIC_FURY GLB via the JBOY/YOBJ pipeline (PR #216
precedent, wave-3h batch driver pattern). Adapted from batch_pac_d1.py
(Jinder '21 -> LION_OF_PUNJAB).

Why Drew: the "Joe Hendry 2K26" source (1500_Joe_Hendry) turned out to be
Xia Brookside — a winged woman, not Hendry. Drew Kilt '20 was the hunt's
named alternate (REPORT.md line 47). ch27804 is the kilt attire (body
0000 + hair 2715 + beard 2716 + l-arm accessory 5610 + KILT 5611);
ch27802 is the same character without the kilt (5610 there is also just
the arm accessory — the kilt mesh lives only in ch27804's 5611).
5612 (bottoms) is an alternate lower, skipped.

Pipeline:
  1. pac_unpack (already done — pac-out/jinder21)
  2. convert each distinct yobj (yobj_to_gltf)
  3. decode the texture map from each yobj's own param records -> map JSON
  4. texture all parts (texture_jboy_edge.py, base color only v1)
  5. sequential merges (jboy_merge_part.py) -> lion_of_punjab_default.glb
  6. skin repair (repair_skin.py, wave 3h) + pass-3 repair
     (repair_yobj_skin.py, wave 3i — processes JOINTS_0 AND JOINTS_1)
  7. copy the merged GLB to converted-textured/

Usage: python3 batch_pac_d1.py
"""
import hashlib
import json
import os
import shutil
import struct
import subprocess
import sys

WORK = os.path.expanduser("~/workspace/bannon-hunt-72/batch-d1")
TOOLS = os.path.join(WORK, "tools", "yobj2glb")
sys.path.insert(0, TOOLS)
from yobj import YOBJ  # noqa: E402

VARIANT = "drew19"
ROLES = {"0000": "body", "2715": "hair", "2716": "beard", "5610": "gear", "5611": "kilt"}
PLAN = ["5610", "5611", "2715", "2716"]
OUT_NAME = "celtic_fury_default.glb"
SKIP = {"5612"}  # bottoms — alternate lower attire, not the kilt look

# Meshes with no diffuse binding: yobj ID -> {mesh idx: map value}
NO_DIFFUSE = {
    # 2715 sub1 (hair cap, yDefault): no texture binding at all — flat
    # dark brown, hidden under the hair (wave-3h flat-fill precedent).
    "2715": {1: {"flat": [0.12, 0.09, 0.06, 1.0]}},
}
NO_DIFFUSE_SHADER = {}


def u32be(d, o):
    return struct.unpack_from(">I", d, o)[0]


def decode_map(yobj_path, dds_stems):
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
                f"{yid} sub{si}: no diffuse, {len(binds)} bindings: {binds}")
        if stem is None:
            rules = NO_DIFFUSE.get(yid, {})
            if si in rules:
                mapping[str(si)] = rules[si]
                continue
            rule = NO_DIFFUSE_SHADER.get((yid, sub["shader"]))
            if rule is None:
                raise ValueError(
                    f"{yid} sub{si} ({sub['shader']}): no diffuse binding "
                    f"and no NO_DIFFUSE rule")
            mapping[str(si)] = rule
            continue
        if stem == "cmm_mouth":
            mapping[str(si)] = None
            continue
        if stem not in dds_stems:
            # Bound texture file is missing from the unpack (Jinder's 4E22
            # binds 'eyelash' but no eyelash.dds ships): a NO_DIFFUSE rule
            # for this sub still applies (flat colour), same as no binding.
            rules = NO_DIFFUSE.get(yid, {})
            if si in rules:
                mapping[str(si)] = rules[si]
                continue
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
    # Scope to ch27804 (the kilt attire) — ch27802 is the same
    # character without the kilt; walking both would collide on 0000.
    pac_out = os.path.join(WORK, "pac-out", VARIANT, "ch27804")
    raw_dir = os.path.join(WORK, "jboy", VARIANT)
    tex_dir = os.path.join(WORK, "jboy", VARIANT + "-textured")
    mrg_dir = os.path.join(WORK, "jboy", VARIANT + "-merged")
    os.makedirs(raw_dir, exist_ok=True)
    os.makedirs(tex_dir, exist_ok=True)
    os.makedirs(mrg_dir, exist_ok=True)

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
                if yid in SKIP:
                    print(f"  {yid}: skipped (SKIP set)")
                    continue
                if yid not in ROLES:
                    raise ValueError(f"UNKNOWN yobj id {yid} ({p})")
                yobjs[yid] = p
        if has_dds:
            dds_dirs.append(root)
    print(f"  distinct yobjs: {sorted(yobjs)}")
    print(f"  DDS dirs: {dds_dirs}")
    # ch27804's 2715 (hair) has all-zero param records (stripped dummy —
    # the mod zeroes the hair params in slot 4). Use ch27802's 2715
    # instead: same character, same hair, full params binding 'hair'.
    yobjs["2715"] = os.path.join(
        WORK, "pac-out", VARIANT, "ch27802", "EMD ", "00027802",
        "2715.yobj")
    print("  2715: sourced from ch27802 (ch27804's copy is zeroed)")

    for yid in sorted(yobjs):
        out = os.path.join(raw_dir, yid + ".glb")
        print(f"  convert {yid}")
        run([sys.executable, os.path.join(TOOLS, "yobj_to_gltf.py"),
             yobjs[yid], out])

    maps = {}
    for yid in sorted(yobjs):
        maps[yid + ".glb"] = decode_map(yobjs[yid], dds_stems)
        print(f"  map {yid}: {maps[yid + '.glb']}")
    map_path = os.path.join(WORK, "jboy", VARIANT + "_map.json")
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
    for yid in PLAN:
        if yid not in have:
            raise ValueError(f"plan needs {yid} but the variant has none")
        step += 1
        nxt = os.path.join(mrg_dir, f"step{step}_{ROLES[yid]}.glb")
        run([sys.executable, os.path.join(TOOLS, "jboy_merge_part.py"),
             cur, os.path.join(tex_dir, yid + ".glb"), nxt,
             "--label", ROLES[yid]])
        cur = nxt
    default_out = os.path.join(mrg_dir, OUT_NAME)
    os.rename(cur, default_out)
    print(f"  -> {default_out} ({os.path.getsize(default_out):,} B)")

    repaired_out = os.path.join(mrg_dir, OUT_NAME.replace(".glb", "_repaired.glb"))
    run([sys.executable, os.path.join(TOOLS, "repair_skin.py"),
         default_out, repaired_out])
    os.replace(repaired_out, default_out)
    # Pass-3 repair (wave 3i): processes JOINTS_0 AND JOINTS_1.
    run([sys.executable, os.path.join(TOOLS, "repair_yobj_skin.py"),
         default_out])
    bak = default_out + ".bak"
    if os.path.exists(bak):
        os.remove(bak)
    tex_final = os.path.join(WORK, "converted-textured", OUT_NAME)
    os.makedirs(os.path.join(WORK, "converted-textured"), exist_ok=True)
    shutil.copy2(default_out, tex_final)
    print(f"  copied -> {tex_final}")
    print(f"[{VARIANT}] DONE")


if __name__ == "__main__":
    main()
