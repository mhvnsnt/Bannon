#!/usr/bin/env python3
"""run_gate_checks.py — run the source-free gate checks (A0/A1/A2/A5/A7)
from verify_gate.py on the re-rigged GLBs.

A3 (texture assignment) and A4 (parts complete) need the source .mcd/.mdl
files and are conversion checks — the re-rig touches neither textures nor
parts, so those results are inherited from the wave 3a conversion (14/14
PASS). The checks run here are the ones a re-rig can break:
  A0 indices, A1 structure, A2 UV orientation, A5 normals/winding,
  A7 skin-complete.
Usage: python3 run_gate_checks.py <glb> [glb ...]
"""
import sys

sys.path.insert(0, '.')
import verify_gate as vg


def main():
    all_ok = True
    for path in sys.argv[1:]:
        js, binary = vg.load_glb(path)
        log = []
        vg.check_indices(js, binary, log)
        vg.check_structure(js, binary, log)
        vg.check_uv_orientation(js, binary, log)
        vg.check_normals_winding(js, binary, log)
        vg.check_skin_complete(js, log)
        ok = all(c for _, c, _ in log)
        all_ok = all_ok and ok
        print(f"[{'PASS' if ok else 'FAIL'}] {path}")
        for name, cok, detail in log:
            print(f"    {'ok ' if cok else 'BAD'} {name}: {detail}")
    print(f"\nGATE: {'ALL PASS' if all_ok else 'FAILURES PRESENT'}")
    sys.exit(0 if all_ok else 1)


if __name__ == '__main__':
    main()
