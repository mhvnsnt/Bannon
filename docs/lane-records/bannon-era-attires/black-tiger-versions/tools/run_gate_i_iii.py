#!/usr/bin/env python3
"""Run the repo gate checks (tools/mcd2glb/verify_gate.py) on the
Black Tiger I + III GLBs. Adapted from the prior lane's run_gate22.py.

Usage: python3 run_gate_i_iii.py [i|iii|both]
Writes gate_report_<tag>.json next to this script's workdir.
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import verify_gate as vg  # noqa: E402

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PRIOR = "/home/hatch/workspace/bannon-era-attires/black-tiger"
EDDIE = os.path.join(
    PRIOR, "donors", "pwm6343",
    "118_Eddie_Guerrero_2018_Zeyrox", "_mods", "Characters",
    "118_Eddie_Guerrero_2018")

TEX_FILES = [
    os.path.join(EDDIE, "BaseModel", "Textures", "body_color.dds"),
    os.path.join(EDDIE, "BaseModel", "Textures", "head_color.dds"),
    os.path.join(EDDIE, "BaseModel", "Textures", "eye_color.dds"),
    os.path.join(EDDIE, "118_Alt_Attire_2005", "Textures", "tights_color.dds"),
    os.path.join(EDDIE, "118_Alt_Attire_2005", "Textures", "shoes_color.dds"),
    os.path.join(EDDIE, "118_Alt_Attire_2005", "Textures", "l_a_acce_color.dds"),
    os.path.join(EDDIE, "118_Alt_Attire_2005", "Textures", "r_a_acce_color.dds"),
    os.path.join(PRIOR, "donors", "dimma_extracted", "ch11802", "EMD ",
                 "00011802", "000A", "mask.dds"),
]
SOURCE_FILES = [
    os.path.join(PRIOR, "repo-2k22", "BaseModel", "baseModel.mdl"),
    os.path.join(PRIOR, "repo-2k22", "118_Alt_Attire_2005", "118_Attire.mdl"),
]


def run(tag):
    glb = os.path.join(WORK, "converted", f"black_tiger_{tag}.glb")
    print(f"== gate: {glb} ==")
    js, binary = vg.load_glb(glb)
    log = []
    vg.check_indices(js, binary, log)
    vg.check_structure(js, binary, log)
    vg.check_uv_orientation(js, binary, log)
    vg.check_texture_assignment(js, binary, f"black_tiger_{tag}", "default",
                                log, TEX_FILES)
    vg.check_parts_complete(js, SOURCE_FILES, log)
    vg.check_normals_winding(js, binary, log)
    vg.check_skinning(js, binary, log)
    vg.check_skin_complete(js, log)
    n_pass = sum(1 for _, ok, _ in log if ok)
    for name, ok, detail in log:
        print(f"  {'ok ' if ok else 'BAD'} {name}: {detail}")
    print(f"GATE {tag}: {n_pass}/{len(log)} checks passed")
    json.dump([{"check": n, "ok": o, "detail": d} for n, o, d in log],
              open(os.path.join(WORK, f"gate_report_{tag}.json"), "w"), indent=1)
    return n_pass, len(log)


if __name__ == "__main__":
    which = sys.argv[1] if len(sys.argv) > 1 else "both"
    rc = 0
    if which in ("i", "both"):
        p, n = run("i")
        rc |= 0 if p == n else 1
    if which in ("iii", "both"):
        p, n = run("iii")
        rc |= 0 if p == n else 1
    sys.exit(rc)
