#!/usr/bin/env python3
"""sbs_proof.py — compose the side-by-side proof set (VPW2 left / KoC2 right).

Reuses the already-rendered SINGLE frames (no re-render):
  /tmp/sbs_frames_v11/<vpw2-tag>/left/f_*.jpg  +  /tmp/sbs_frames_koc2/<koc2-tag>/left/f_*.jpg
symlinked (renumbered) into /tmp/sbs_frames/sbs-<move>/{left,right}/, then
compose.py --skip-render stacks them -> renders/sbs/<move>.mp4 + .gif.

VPW2 side is v1.1 clips ONLY (vpw2-clips-v11/ + work/chained_v11/) — the
v1 renders in renders/vpw2/ are SUPERSEDED (no pelvis pitch/roll, German
never flips). Updated 2026-11-20 (fourth resume): the original script
pointed at v1 paths and its VPW2 fallback re-rendered into renders/vpw2/.

ALIGNMENT: start-aligned (both throws start together at natural 60 fps;
the shorter side freeze-pads at its end pose — compose.py's honest timing).
Impact alignment was REJECTED for cross-game sbs: the phase structures
differ too much (VPW2 German 22 frames vs KoC2 161 with hold+release), so
impact-aligning would freeze the VPW2 side for 2+ seconds before it moves.

Mountain Bomb: the KoC2 run-up is TRIMMED in the sbs only (frames from
the throw onward) — the KoC2 single keeps the full move. The trim point
is render-timeline frame 28 (right_start=28), NOT the P1 phase boundary
(83): the driver samples P2 from t=0 (pose_at clamps the shorter clip),
so the receiver's whole throw plays at render f28-76 (flip 28-52, slam
f76 per the prep report) while P1 is still in its run phase. The old
value 86 would have cut the entire visible throw and left only the
aftermath. Fixed 2026-11-20 ~21:00 EST after eye-verifying the single
(work/mountain_check/throw8.png + trim4.png).

Fallback: if a side's /tmp frames are missing (wiped), the corresponding
single is re-rendered first (compose.py --single), then composition proceeds.

Usage: python3 work/sbs_proof.py [--move german_suplex] [--dry-run]
"""
import argparse
import glob
import json
import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.dirname(HERE)
sys.path.insert(0, HERE)
from compose import impact_frame  # noqa: E402  (for the report only)

FRAMES = "/tmp/sbs_frames"          # SBS staging root (bare move tags)
FRAMES_V11 = "/tmp/sbs_frames_v11"  # VPW2 v1.1 single frames
FRAMES_KOC2 = "/tmp/sbs_frames_koc2"
K = "work/chained_koc2"
V = "vpw2-clips-v11"  # v1.1 ONLY — vpw2-clips/ (v1) is superseded
CH = "work/chained_v11"

# (move_key, wrestler, move_title, vpw2_tag, koc2_tag,
#  vpw2_p1, vpw2_p2, koc2_p1, koc2_p2, right_start_frame_or_1, recv_offset,
#  vpw2_no_align)
# vpw2_no_align: camel + kobashi are phase-locked pairs — impact alignment
# MISALIGNS them (camel: bogus -31f shift; kobashi: -21f, receiver starts
# inverted). Matches batch_v11.sh.
MOVES = [
    ("german-suplex", "Chono", "German Suplex",
     "chono-german-suplex", "chono-german-suplex",
     f"{V}/chono/german_suplex__base__P1.json",
     f"{V}/chono/german_suplex__base__P2.json",
     f"{K}/german_suplex__full__P1.json",
     f"{K}/german_suplex__full__P2.json", 1, 0.20, False),
    ("powerbomb-pin", "Chono", "Powerbomb Pin",
     "chono-powerbomb-pin", "chono-powerbomb-pin",
     f"{V}/chono/powerbomb_pin__base__P1.json",
     f"{V}/chono/powerbomb_pin__base__P2.json",
     f"{K}/powerbomb_pin__full__P1.json",
     f"{K}/powerbomb_pin__full__P2.json", 1, 0.65, False),
    ("bodyslam", "Chono", "Bodyslam",
     "chono-bodyslam", "chono-bodyslam",
     f"{V}/chono/bodyslam__base__P1.json",
     f"{V}/chono/bodyslam__base__P2.json",
     f"{K}/bodyslam__full__P1.json",
     f"{K}/bodyslam__full__P2.json", 1, 0.65, False),
    ("camel-clutch", "Chono", "Camel Clutch",
     "chono-camel-clutch", "chono-camel-clutch",
     "work/chained_v11/camel_clutch_full__P1.json",
     "work/chained_v11/camel_clutch_full__P2.json",
     f"{K}/camel_clutch__full__P1.json",
     f"{K}/camel_clutch__full__P2.json", 1, 0.15, True),
    ("stf", "Chono", "STF",
     "chono-stf", "chono-stf",
     "work/chained_v11/stf_full__P1.json",
     "work/chained_v11/stf_full__P2.json",
     f"{K}/stf__full__P1.json",
     f"{K}/stf__full__P2.json", 1, 0.10, False),
    ("tiger-driver", "Misawa", "Tiger Driver",
     "misawa-tiger-driver", "misawa-tiger-driver",
     f"{V}/misawa/tiger_driver__base__P1.json",
     f"{V}/misawa/tiger_driver__base__P2.json",
     f"{K}/tiger_driver__full__P1.json",
     f"{K}/tiger_driver__full__P2.json", 1, 0.65, False),
    ("frog-splash", "Misawa", "Frog Splash",
     "misawa-frog-splash", "misawa-frog-splash",
     "work/chained_v11/frog_splash_full__P1.json", None,
     f"{K}/frog_splash__full__P1.json",
     f"{K}/frog_splash__full__P2.json", 1, 0.35, False),
    ("mountain-bomb", "Tenzan", "Mountain Bomb",
     "tenzan-mountain-bomb", "tenzan-mountain-bomb",
     f"{V}/tenzan/mountain_bomb__base__P1.json",
     f"{V}/tenzan/mountain_bomb__base__P2.json",
     f"{K}/mountain_bomb__full__P1.json",
     f"{K}/mountain_bomb__full__P2.json", 28, 0.65, False),
    ("powerbomb", "Kobashi", "Powerbomb",
     "kobashi-powerbomb", "kobashi-powerbomb",
     f"{V}/kobashi/powerbomb__base__P1.json",
     f"{V}/kobashi/powerbomb__base__P2.json",
     f"{K}/powerbomb__full__P1.json",
     f"{K}/powerbomb__full__P2.json", 1, 0.65, True),
    ("emerald-flowsion", "Misawa", "Emerald Flowsion",
     "misawa-emerald-flowsion", "misawa-emerald-flowsion",
     f"{V}/misawa/emerald_flowsion__base__P1.json",
     f"{V}/misawa/emerald_flowsion__base__P2.json",
     f"{K}/emerald_flowsion__full__P1.json",
     f"{K}/emerald_flowsion__full__P2.json", 1, 0.65, False),
]


def run(cmd):
    print("+", " ".join(str(c) for c in cmd), flush=True)
    r = subprocess.run(cmd)
    if r.returncode != 0:
        raise SystemExit(f"FAILED ({r.returncode}): {cmd[0]}")


def frame_count(d):
    return len(glob.glob(os.path.join(d, "f_*.jpg")))


def rerender_single(out, move, wrestler, p1, p2, offset, koc2,
                    no_align=False, frames_root=None):
    """Re-render a missing single (fallback when /tmp frames were wiped)."""
    print(f"FRAMES MISSING for {out} — re-rendering the single")
    cmd = ["python3", "work/compose.py", "--keep-frames", "--single",
           "--move", move, "--wrestler", wrestler,
           "--left", p1, "--out", out,
           "--recv-offset", str(offset)]
    if koc2:
        cmd.append("--no-align")
        cmd += ["--frames-root", FRAMES_KOC2]
    else:
        if no_align:
            cmd.append("--no-align")
        cmd += ["--frames-root", frames_root or FRAMES_V11]
    if p2:
        cmd += ["--left-recv", p2]
    run(cmd)


def link_side(src_dir, dst_dir, start=1):
    """Symlink src frames [start..] into dst as f_0001.. (renumbered)."""
    os.makedirs(dst_dir, exist_ok=True)
    for old in glob.glob(os.path.join(dst_dir, "f_*.jpg")):
        os.remove(old)
    srcs = sorted(glob.glob(os.path.join(src_dir, "f_*.jpg")))
    n = 0
    for i, s in enumerate(srcs):
        fnum = i + 1
        if fnum < start:
            continue
        n += 1
        os.symlink(os.path.abspath(s),
                   os.path.join(dst_dir, f"f_{n:04d}.jpg"))
    return n


def compose_one(m, dry_run=False):
    (tag, wrestler, move, vtag, ktag, vp1, vp2, kp1, kp2,
     rstart, offset, v_no_align) = m
    out = f"renders/sbs/{tag}"
    if os.path.exists(out + ".mp4") and os.path.exists(out + ".gif") \
            and os.path.getsize(out + ".mp4") > 0 \
            and os.path.getsize(out + ".gif") > 0:
        print(f"SKIP (already done): {out}")
        return
    vdir = os.path.join(FRAMES_V11, vtag, "left")
    kdir = os.path.join(FRAMES_KOC2, ktag, "left")
    if frame_count(vdir) == 0:
        if dry_run:
            print(f"DRY-RUN: {tag} needs VPW2 v1.1 re-render ({vdir} empty)")
            return
        rerender_single(f"renders/vpw2-v11/{vtag}", move,
                        f"{wrestler} (VPW2)",
                        vp1, vp2, 0.65, False, no_align=v_no_align)
    if frame_count(kdir) == 0:
        if dry_run:
            print(f"DRY-RUN: {tag} needs KoC2 re-render ({kdir} empty)")
            return
        rerender_single(f"renders/koc2/{ktag}", move, f"{wrestler} (KoC2)",
                        kp1, kp2, offset, True)
    # report the timing facts (start-aligned by design)
    with open(vp1) as f:
        vi = impact_frame(json.load(f))
    with open(kp1) as f:
        ki = impact_frame(json.load(f))
    nl, nr = frame_count(vdir), max(0, frame_count(kdir) - rstart + 1)
    print(f"{tag}: VPW2 {nl} frames (P1 impact f{vi}) | "
          f"KoC2 {nr} frames (P1 impact f{ki}, right start f{rstart}) — "
          f"start-aligned, freeze-pad to {max(nl, nr)} frames")
    if dry_run:
        return
    nl = link_side(vdir, os.path.join(FRAMES, tag, "left"))
    nr = link_side(kdir, os.path.join(FRAMES, tag, "right"),
                   start=rstart)
    cmd = ["python3", "work/compose.py", "--skip-render", "--keep-frames",
           "--move", move, "--wrestler", wrestler,
           "--left", vp1, "--right", kp1,
           "--left-label", "VPW2", "--right-label", "KoC2",
           "--out", out]
    if vp2:
        cmd += ["--left-recv", vp2]
    if kp2:
        cmd += ["--right-recv", kp2]
    run(cmd)
    for ext in (".mp4", ".gif"):
        sz = os.path.getsize(out + ext)
        assert sz > 0, f"empty output {out}{ext}"
    print(f"DONE {out}.mp4 + .gif")


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--move", default=None, help="move key, e.g. german-suplex")
    p.add_argument("--dry-run", action="store_true")
    args = p.parse_args()
    os.chdir(BASE)
    os.makedirs("renders/sbs", exist_ok=True)
    for m in MOVES:
        if args.move and m[0] != args.move:
            continue
        print(f"===== {m[0]} =====")
        compose_one(m, args.dry_run)
    if not args.dry_run:
        run(["python3", "work/verify_outputs.py", "renders/sbs"])
    print("===== SBS PROOF SET DONE =====")


if __name__ == "__main__":
    main()
