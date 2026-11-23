#!/usr/bin/env python3
"""Verification gate driver for the Will Ospreay (2K19 FKR) attires.

Drives tools/yobj2glb/verify_gate_jboy.py's checks with Ospreay's
MODELS / DDS dirs / INTENTIONAL_FLAT instead of Gangrel's. The check
functions are imported, not copied — the gate logic stays single-source.

Per-model DDS dirs (osprey-dds/): merged symlinks of the pac's 000A +
000C texlibs, because A3 looks up every embedded texture by stem in ONE
dir. Entrance attires also link their entrance pac's jacket DDS files.
The hair DDS is linked under both "Hair.dds" and "hair.dds" (the
texture table says "hair", the texlib entry is "Hair").

Intentionally flat: sub14 + sub15 (cmm_mouth — a shared game texture,
not in the .pac) on all four attires. Gangrel had only sub15 flat;
Ospreay's sub14 is a second mouth mesh with the same binding (decoded
from his own param records).

Usage: python3 osprey_gate.py [--render]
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

PAC = os.path.join(HERE, "osprey-pac-out")
RB = "ch72502_red&black/EMD /00072502"
WP = "ch72512_white&purple/EMD /00072512"
RBE = "ch72504red&black entrance/EMD /00072504"
WPE = "ch72514 white purple entrance/EMD /00072514"

MAIN_SOURCES = [
    os.path.join(PAC, RB, "0000.yobj"),
    os.path.join(PAC, RB, "2715.yobj"),
    os.path.join(PAC, RB, "2716.yobj"),
    os.path.join(PAC, RB, "2717.yobj"),
]

MODELS = {
    "osprey_default": {
        "glb": os.path.join(HERE, "osprey-merged", "osprey_default.glb"),
        "sources": MAIN_SOURCES,
        "render": os.path.join(HERE, "renders", "osprey_default_front.png"),
        "body_tex": "all_color",
        "head_tex": "head",
        "dds": os.path.join(HERE, "osprey-dds", "rb"),
    },
    "osprey_white_purple": {
        "glb": os.path.join(HERE, "osprey-merged", "osprey_white_purple.glb"),
        "sources": MAIN_SOURCES,
        "render": os.path.join(HERE, "renders", "osprey_white_purple_front.png"),
        "body_tex": "all_color",
        "head_tex": "head",
        "dds": os.path.join(HERE, "osprey-dds", "wp"),
    },
    "osprey_entrance_rb": {
        "glb": os.path.join(HERE, "osprey-merged", "osprey_entrance_rb.glb"),
        "sources": MAIN_SOURCES + [os.path.join(PAC, RBE, "2718.yobj")],
        "render": os.path.join(HERE, "renders", "osprey_entrance_rb_front.png"),
        "body_tex": "all_color",
        "head_tex": "head",
        "dds": os.path.join(HERE, "osprey-dds", "rb-entrance"),
    },
    "osprey_entrance_wp": {
        "glb": os.path.join(HERE, "osprey-merged", "osprey_entrance_wp.glb"),
        "sources": MAIN_SOURCES + [os.path.join(PAC, WPE, "2718.yobj")],
        "render": os.path.join(HERE, "renders", "osprey_entrance_wp_front.png"),
        "body_tex": "all_color",
        "head_tex": "head",
        "dds": os.path.join(HERE, "osprey-dds", "wp-entrance"),
    },
}

FLAT_MOUTH = {"sub14_yCS_skin": "cmm_mouth not in .pac",
              "sub15_yCS_skin": "cmm_mouth not in .pac"}
INTENTIONAL_FLAT = {name: dict(FLAT_MOUTH) for name in MODELS}


def main():
    do_render = "--render" in sys.argv
    gj.INTENTIONAL_FLAT = INTENTIONAL_FLAT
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
    json.dump(report, open(os.path.join(HERE, "verify-gate-osprey.json"),
                           "w"), indent=1)
    print(f"\nOSPREAY GATE: {n_pass} PASS, {n_fail} FAIL")
    print("report -> verify-gate-osprey.json")
    sys.exit(0 if n_fail == 0 else 1)


if __name__ == "__main__":
    main()
