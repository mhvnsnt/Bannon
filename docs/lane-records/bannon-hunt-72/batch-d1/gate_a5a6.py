#!/usr/bin/env python3
"""A5/A6 gate driver for .mcd GLBs (wave 3g).

A5 (normals/winding agreement >=99%) + A6 (torso-outward) live in PR
#216's verify_gate.py (check_normals_winding) — the .mcd gate (PR #221 /
PR #222) does not carry them. Per that function's own docstring, A6 is
JBOY-only and SKIPPED for .mcd: M_Body is the whole body in one mesh, so
a centroid-outward test is meaningless (67-70% on known-good models).
So for .mcd GLBs this driver reports A5 + "A6 skipped", matching the
wave-3a table (their A5/A6 percentages are the A5 agreement fractions).

Usage: python3 gate_a5a6.py
Exit 0 = all pass. Exit 1 = at least one failure.
"""
import glob
import os
import sys

WORK = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(WORK, "tools"))

import importlib.util
_spec = importlib.util.spec_from_file_location(
    "verify_gate_216", os.path.join(WORK, "tools", "verify_gate_216.py"))
vg216 = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(vg216)


def main():
    glbs = sorted(glob.glob(os.path.join(WORK, "converted-textured",
                                         "*.glb")))
    n_pass = n_fail = 0
    for path in glbs:
        name = os.path.splitext(os.path.basename(path))[0]
        js, binary = vg216.load_glb(path)
        log = []
        vg216.check_normals_winding(js, binary, log)  # no torso_names -> A6 skipped
        ok = all(c for _, c, _ in log)
        n_pass += ok
        n_fail += (not ok)
        print(f"[{'PASS' if ok else 'FAIL'}] {name}")
        for cname, cok, detail in log:
            print(f"    {'ok ' if cok else 'BAD'} {cname}: {detail}")
    print(f"\nA5/A6 GATE: {n_pass} PASS, {n_fail} FAIL")
    sys.exit(0 if n_fail == 0 else 1)


if __name__ == "__main__":
    main()
