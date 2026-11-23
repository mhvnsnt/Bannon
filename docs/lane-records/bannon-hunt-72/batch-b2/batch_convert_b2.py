#!/usr/bin/env python3
"""Batch-convert the batch-b2 stand-in mods (4 celebs) to Bannon GLBs.

Pattern copied from wave-3h's batch_convert_wave3h.py (explicit job list,
no discovery). Uses the FIXED converter from PR #264 (branch
muse/2k-skinning-fix, tools264/): Euler ZYX + pal>512 guard + top-4
weight fix + wave-3h BONE-variant detection.

Stand-ins (Mars's indie stand-in rule, 2026-11-21 ~20:10 — nobody stays
procedural; everybody gets somebody from mods or games):
  KRUSHA_P (Pusha T)  <- Chris Bey 2K26 (thirteen)
  PRINCE (Lil Keed)   <- Carmelo Hayes MITB 2K24 (dwebb199)
  CLUB_GOD (BeatKing) <- Keith Lee AEW 2K24 (Breezus)
  SLIME (Young Thug)  <- Trick Williams RR26 2K26 (Jebuscrisps)

Output: converted/<slug>_<attire>.glb + converted/index.json (same schema
as the wave-2/3c/3g/3h index — texture_glbs.py + verify_gate.py read it).
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("~/workspace/bannon-hunt-72/batch-b2")
EXT = os.path.join(WORK, "extracted")
DL = os.path.join(WORK, "downloads")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.join(WORK, "tools264", "mcd2glb.py")

# (slug, attire_key, label, base_rel, attire_rel, source_tag, base_dir)
JOBS = [
    ("chris_bey", "default", "Chris Bey (KRUSHA_P stand-in)",
     "chris_bey/CHRIS BEY by thirteen/2K26/BaseModel/baseModel.mcd",
     "chris_bey/CHRIS BEY by thirteen/2K26/719_Alt_Attire/719_Attire.mcd",
     "thirteen-pwm-free-2k26", EXT),
    ("carmelo_hayes", "mitb", "Carmelo Hayes MITB (PRINCE stand-in)",
     "carmelo/947_Carmelo_Hayes/BaseModel/baseModel.mdl",
     "carmelo/947_Carmelo_Hayes/947_Default_Attire/947_Attire.mdl",
     "dwebb199-pwm-free-2k24", EXT),
    ("keith_lee", "default", "Keith Lee AEW (CLUB_GOD stand-in)",
     "keith_lee/placeholder_127_a0/BaseModel/BaseModel.mdl",
     "keith_lee/placeholder_127_a0/127_alt_attire/127_Attire.mdl",
     "breezus-pwm-free-2k24", EXT),
    ("trick_williams", "rr26", "Trick Williams RR26 (SLIME stand-in)",
     "trick_rr26/Trick Williams RR26 by Jebuscrisps/1046_Trick_Williams/BaseModel/baseModel.mcd",
     "trick_rr26/Trick Williams RR26 by Jebuscrisps/1046_Trick_Williams/1046_Default_Attire/1046_Attire.mcd",
     "jebuscrisps-pwm-free-2k26", EXT),
]


def main():
    os.makedirs(OUT, exist_ok=True)
    index = {"_doc": "Batch-b2 celeb stand-ins — GLB conversion manifest. "
                     "Same schema as the wave-2/3c/3g/3h index. Source: Pro "
                     "Wrestling Mods (free public files), converted with the "
                     "FIXED converter from PR #264 (Euler ZYX + pal>512 "
                     "guard + top-4 weights + BONE-variant detection).",
             "characters": {}, "failures": [], "_totals": {}}
    total_glbs = total_bytes = 0
    for slug, key, label, base_rel, att_rel, source, base_dir in JOBS:
        base = os.path.join(base_dir, base_rel)
        att = os.path.join(base_dir, att_rel)
        if not os.path.exists(base):
            index["failures"].append(f"{slug}/{key}: missing base {base_rel}")
            print(f"FAIL {slug}/{key}: missing base", flush=True)
            continue
        if not os.path.exists(att):
            index["failures"].append(f"{slug}/{key}: missing attire {att_rel}")
            print(f"FAIL {slug}/{key}: missing attire", flush=True)
            continue
        outname = f"{slug}_{key}.glb"
        outpath = os.path.join(OUT, outname)
        print(f"CONVERT {outname} ...", flush=True)
        r = subprocess.run(
            [sys.executable, MCD2GLB, outpath, label, base, att],
            capture_output=True, text=True)
        if r.returncode != 0 or not os.path.exists(outpath):
            index["failures"].append(
                f"{slug}/{key}: converter failed: {r.stderr[-500:]}")
            print(f"FAIL {outname}: {r.stderr[-500:]}", flush=True)
            print("STDOUT:", r.stdout[-500:], flush=True)
            continue
        size = os.path.getsize(outpath)
        total_glbs += 1
        total_bytes += size
        print(f"OK {outname}: {size} bytes", flush=True)
        print("  " + (r.stdout.strip().splitlines() or [""])[-1][:200], flush=True)
        index["characters"].setdefault(slug, {})[key] = {
            "glb": outname, "bytes": size, "source": source,
            "base": base_rel, "attire": att_rel}
    index["_totals"] = {"glbs": total_glbs, "bytes": total_bytes}
    json.dump(index, open(os.path.join(OUT, "index.json"), "w"), indent=1)
    print(f"DONE: {total_glbs} GLBs, {total_bytes} bytes, "
          f"{len(index['failures'])} failures", flush=True)


if __name__ == "__main__":
    main()
