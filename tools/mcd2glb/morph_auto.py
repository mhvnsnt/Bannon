#!/usr/bin/env python3
"""morph_auto.py — adaptive-peak torso morph.

The fixed +0.16 peak (morph_torso.py default) fixes moderate crushes
(Lita taper 0.226 -> 0.116, FAIL -> WARN) but under-corrects severe
ones (a 35% synthetic crush: taper 0.283 -> 0.215, still FAIL on dip).
This wrapper measures the model's C1 taper with gate_crush.py first
and sets the peak from it, so one pass lands in the PASS/WARN band:

  peak = clamp((taper - 0.10) / 0.7, 0.16, 0.45)

Calibration (2026-11-23): a +0.16 peak moves the measured taper by
~11pp on Lita (0.226 -> 0.116) and ~7pp on the synthetic crush, so
the effective edge factor is ~0.7. The 0.10 target leaves the model
in the PASS band with margin; the 0.16 floor is the era-fix lane's
proven peak; the 0.45 cap avoids over-widening (a peak above 0.45
would move the torso edge >6 cm — beyond any natural correction).

Models that already PASS C1 are left untouched (no-op, exit 0).
WARN models are morphed ONLY with --include-warn (the lean zone
needs an eye-check first — NOAH is WARN and must NOT be morphed).
INCONCLUSIVE models are refused (route to C2 + arms-down re-measure).

After morphing, the wrapper re-gates the output and reports the
before/after C1 values. If the output still FAILS C1 (extreme crush),
it exits 1 with the numbers — run a second pass by hand with a
higher --peak-max, or eye-check whether the source body is meant
to be that narrow.

Usage: python3 morph_auto.py <in.glb> <out.glb> [--include-warn]
       [--peak-max 0.45] [--tools-dir DIR]
"""
import argparse
import os
import subprocess
import sys

_HERE = os.path.dirname(os.path.abspath(__file__))
# gate_crush.py lives in tools/ (the parent of tools/mcd2glb/); also
# support running from a workdir copy where both sit side by side.
sys.path.insert(0, os.path.dirname(_HERE))
sys.path.insert(0, _HERE)
import gate_crush


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("inp")
    ap.add_argument("out")
    ap.add_argument("--include-warn", action="store_true",
                    help="also morph WARN (lean-zone) models")
    ap.add_argument("--peak-max", type=float, default=0.45)
    ap.add_argument("--tools-dir",
                    default=os.path.dirname(os.path.abspath(__file__)))
    args = ap.parse_args()

    js, bin_data = gate_crush.load_glb(args.inp)
    verdict, detail = gate_crush.check_c1(js, bin_data)
    taper = detail.get("taper")
    dip = detail.get("dip")
    print(f"{args.inp}: C1 {verdict} taper={taper} dip={dip}")
    if verdict == "PASS":
        print("already PASS — no morph needed (copying input to output)")
        import shutil
        shutil.copy2(args.inp, args.out)
        return 0
    if verdict == "INCONCLUSIVE":
        print("INCONCLUSIVE — refusing to morph (route to C2 + "
              "arms-down re-measure)")
        return 2
    if verdict == "WARN" and not args.include_warn:
        print("WARN (lean zone) — refusing to morph without "
              "--include-warn (eye-check vs the source game's look first; "
              "NOAH is WARN and must NOT be morphed)")
        return 2
    peak = max(0.16, min(args.peak_max, (taper - 0.10) / 0.7))
    print(f"morphing with adaptive peak {peak:.3f}")
    morph = os.path.join(args.tools_dir, "morph_torso.py")
    r = subprocess.run([sys.executable, morph, args.inp, args.out,
                        "--peak", f"{peak:.3f}"],
                       capture_output=True, text=True)
    print(r.stdout.strip().splitlines()[-1] if r.stdout.strip() else "")
    if r.returncode != 0:
        print(r.stderr[-500:])
        return r.returncode
    js2, bd2 = gate_crush.load_glb(args.out)
    v2, d2 = gate_crush.check_c1(js2, bd2)
    print(f"after morph: C1 {v2} taper={d2.get('taper')} "
          f"dip={d2.get('dip')}")
    return 0 if v2 in ("PASS", "WARN") else 1


if __name__ == "__main__":
    sys.exit(main())
