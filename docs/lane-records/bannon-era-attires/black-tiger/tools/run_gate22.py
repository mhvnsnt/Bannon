#!/usr/bin/env python3
"""Run the repo gate checks (tools/mcd2glb/verify_gate.py) on black_tiger.glb.

Direct driver (the script's own main() is index-driven for its home lane).
Checks: A0 indices, A1 structure, A2 UV orientation, A3 texture assignment,
A4 parts complete, A5/A6 normals+winding, A7 skinning, A8 skin complete.
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import verify_gate as vg  # noqa: E402

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
GLB = os.path.join(WORK, "converted", "black_tiger_2k22.glb")
EDDIE = os.path.join(
    WORK, "donors", "pwm6343",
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
    os.path.join(WORK, "donors", "dimma_extracted", "ch11802", "EMD ",
                 "00011802", "000A", "mask.dds"),
]
SOURCE_FILES = [
    os.path.join(WORK, "repo-2k22", "BaseModel", "baseModel.mdl"),
    os.path.join(WORK, "repo-2k22", "118_Alt_Attire_2005", "118_Attire.mdl"),
]


def main():
    js, binary = vg.load_glb(GLB)
    log = []
    vg.check_indices(js, binary, log)
    vg.check_structure(js, binary, log)
    vg.check_uv_orientation(js, binary, log)
    vg.check_texture_assignment(js, binary, "black_tiger", "default", log,
                                TEX_FILES)
    vg.check_parts_complete(js, SOURCE_FILES, log)
    vg.check_normals_winding(js, binary, log)
    vg.check_skinning(js, binary, log)
    vg.check_skin_complete(js, log)
    n_pass = sum(1 for _, ok, _ in log if ok)
    for name, ok, detail in log:
        print(f"  {'ok ' if ok else 'BAD'} {name}: {detail}")
    print(f"GATE: {n_pass}/{len(log)} checks passed")
    json.dump([{"check": n, "ok": o, "detail": d} for n, o, d in log],
              open(os.path.join(WORK, "gate_report22.json"), "w"), indent=1)
    return 0 if n_pass == len(log) else 1


if __name__ == "__main__":
    sys.exit(main())
