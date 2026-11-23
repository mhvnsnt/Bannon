#!/usr/bin/env python3
"""Verification gate driver for the wave-3i 2K19 JBOY attires.

Drives tools/yobj2glb/verify_gate_jboy.py's checks with this wave's
MODELS / DDS dirs / INTENTIONAL_FLAT instead of Ospreay's. The check
functions are imported, not copied — the gate logic stays single-source.

Per-model DDS dirs (yobj-dds/): symlinks of the pac's 000A texlib,
because A3 looks up every embedded texture by stem in ONE dir.

Intentionally flat: sub14 + sub15 (cmm_mouth — a shared game texture,
not in the .pac) on all six attires. Intentionally REMOVED: sub01_yDefault
on brodie_40104 (unskinned flat shell that poked through the robe;
hide-test 2026-11-22 proved the robe is complete without it).

Usage: python3 yobj_gate.py [--render]
  --render also runs B1 (render sanity) — needs renders/ first.
Exit 0 = all pass. Exit 1 = at least one failure.
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)  # my merged verify_gate.py (A0-A7)
sys.path.insert(0, os.path.join(HERE, "tools", "yobj2glb"))

import verify_gate_jboy as gj  # noqa: E402

PAC = os.path.join(HERE, "pac-out")


def yobj(pac, ch, pid, stem):
    return os.path.join(PAC, pac, ch, "EMD ", pid, stem)


MODELS = {
    "brodie_lee_40102": {
        "glb": os.path.join(HERE, "yobj-merged", "brodie_lee_40102.glb"),
        "sources": [yobj("brodie_joe_40102", "ch40102", "00040102", s)
                    for s in ("0000.yobj", "2715.yobj", "4E22.yobj",
                              "5610.yobj", "5611.yobj", "5612.yobj")],
        "render": os.path.join(HERE, "renders", "brodie_lee_40102_front.png"),
        "body_tex": "all_color",
        "head_tex": "head",
        "dds": os.path.join(HERE, "yobj-dds", "brodie_joe_40102"),
    },
    "brodie_lee_40104": {
        "glb": os.path.join(HERE, "yobj-merged", "brodie_lee_40104.glb"),
        "sources": [yobj("brodie_joe_40104", "ch40104", "00040104", s)
                    for s in ("0000.yobj", "4E22.yobj",
                              "5610.yobj", "5611.yobj", "5612.yobj",
                              "5613.yobj")],
        "render": os.path.join(HERE, "renders", "brodie_lee_40104_front.png"),
        "body_tex": "all_color",
        "head_tex": "head",
        "dds": os.path.join(HERE, "yobj-dds", "brodie_joe_40104"),
    },
    "skip_sheffield_90902": {
        "glb": os.path.join(HERE, "yobj-merged", "skip_sheffield_90902.glb"),
        "sources": [yobj("skip_breezus_90902", "ch90902", "00090902", s)
                    for s in ("0000.yobj", "001B.yobj", "2716.yobj")],
        "render": os.path.join(HERE, "renders", "skip_sheffield_90902_front.png"),
        "body_tex": "all_color",
        "head_tex": "head",
        "dds": os.path.join(HERE, "yobj-dds", "skip_breezus_90902"),
    },
    "skip_sheffield_90904": {
        "glb": os.path.join(HERE, "yobj-merged", "skip_sheffield_90904.glb"),
        "sources": [yobj("skip_breezus_90904", "ch90904", "00090904", s)
                    for s in ("0000.yobj", "001B.yobj", "2716.yobj",
                              "2718.yobj")],
        "render": os.path.join(HERE, "renders", "skip_sheffield_90904_front.png"),
        "body_tex": "all_color",
        "head_tex": "head",
        "dds": os.path.join(HERE, "yobj-dds", "skip_breezus_90904"),
    },
    "brodie_grix_40102": {
        "glb": os.path.join(HERE, "yobj-merged", "brodie_grix_40102.glb"),
        "sources": [yobj("brodie_grix_40102", "ch40102", "00040102",
                         "0000.yobj")],
        "render": os.path.join(HERE, "renders", "brodie_grix_40102_front.png"),
        "body_tex": "all_color",
        "head_tex": "head",
        "dds": os.path.join(HERE, "yobj-dds", "brodie_grix_40102"),
    },
    "brodie_grix_40104": {
        "glb": os.path.join(HERE, "yobj-merged", "brodie_grix_40104.glb"),
        "sources": [yobj("brodie_grix_40104", "ch40104", "00040104",
                         "0000.yobj")],
        "render": os.path.join(HERE, "renders", "brodie_grix_40104_front.png"),
        "body_tex": "all_color",
        "head_tex": "head",
        "dds": os.path.join(HERE, "yobj-dds", "brodie_grix_40104"),
    },
}

FLAT_MOUTH = {"sub14_yCS_skin": "cmm_mouth not in .pac",
              "sub15_yCS_skin": "cmm_mouth not in .pac"}
INTENTIONAL_FLAT = {name: dict(FLAT_MOUTH) for name in MODELS}
# sub01_yDefault on 40104 was INTENTIONAL_FLAT (flat dark gray, no
# diffuse binding) until 2026-11-22, when a hide-test render proved the
# unskinned shell pokes through the robe as grey patches — it is now
# DROPPED from the GLB (drop_mesh.py) instead of kept flat.
INTENTIONAL_REMOVED = {
    "brodie_lee_40104": {
        "sub01_yDefault": "unskinned flat shell pokes through the robe; "
                          "hide-test proved the robe is complete without it",
    },
}


def main():
    do_render = "--render" in sys.argv
    gj.INTENTIONAL_FLAT = INTENTIONAL_FLAT
    gj.INTENTIONAL_REMOVED = INTENTIONAL_REMOVED
    report = {}
    n_pass = n_fail = 0
    for name, cfg in sorted(MODELS.items()):
        gj.DDS_DIR = cfg["dds"]
        ok = gj.gate_one(name, cfg, do_render, report)
        n_pass += ok
        n_fail += (not ok)
        print(f"[{'PASS' if ok else 'FAIL'}] {name}")
        for cname, cok, detail in report[name]["checks"]:
            print(f"    {'ok ' if cok else 'BAD'} {cname}: {detail}")
    json.dump(report, open(os.path.join(HERE, "verify-gate-yobj.json"),
                           "w"), indent=1)
    print(f"\nYOBJ GATE: {n_pass} PASS, {n_fail} FAIL")
    print("report -> verify-gate-yobj.json")
    sys.exit(0 if n_fail == 0 else 1)


if __name__ == "__main__":
    main()
