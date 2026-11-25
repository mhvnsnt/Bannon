#!/usr/bin/env python3
"""Batch VPW2 conversion with the Mixamo REST (preview-clips pipeline).

WHY THIS DRIVER EXISTS: the converter's own `--batch` mode has two
gaps vs the lane's proven German pair:

  1. `--batch` DROPS `--rest`: main() line ~1593 builds the StanceRef
     WITHOUT `rest=rest`, so batch output is Bannon-proportioned
     (pelvis 0.90) even when `--rest rest_mixamo.json` is passed.
     Verified 2026-11-21: batch German P1 f0 pelvis 0.8603 m vs the
     lane's 1.0371 m; ratio 0.8295 == 0.90/1.085 exactly.
  2. `--batch` does NOT apply the v1.3 pair lift (apply_pair_lift is
     only called by --pair-convert and --verify).

This driver calls the converter's OWN functions in-process (no edits
to export/*.py) with the correct REST:

  * StanceRef(bank, rest=rest_mixamo) — same as --pair-convert.
  * Pair policy copied VERBATIM from --batch: fit the grapple offset
    ONLY for german_suplex pairs (the waistlock fit returns garbage
    for front grapples/submissions — see the batch code comment);
    DEFAULT_GRAPPLE_M (0.35) for every other P2.
  * apply_pair_lift per pair (the converter's own v1.3 function),
    recorded in the clip meta as pair_lift_m (same as --pair-convert).
  * fk_clip + author_clip per clip, anim_id from the bank manifest.

Validation target: the German pair must reproduce the lane's
vpw2-clips-v13/mixamo/german_suplex__P1/P2.json to ~0.0000 m.

Usage:
  python3 vpw2_batch_mixamo.py --manifest <{name: fid}.json>
      --outdir <dir> [--bank <dir>] [--rest <json>]
      [--skip-existing] [--summary <json>]
"""
import argparse
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "export"))
import vpw2_to_bannon_v13 as v13  # noqa: E402


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--manifest", required=True)
    ap.add_argument("--outdir", required=True)
    ap.add_argument("--bank", default="/home/hatch/workspace/"
                    "koc2-vpw2-moveside/anim-side-by-side/work/bank")
    ap.add_argument("--rest", default=os.path.join(HERE, "export",
                                                   "rest_mixamo.json"))
    ap.add_argument("--skip-existing", action="store_true",
                    help="skip clips whose output file already exists")
    ap.add_argument("--summary", default=None,
                    help="write a {done, skipped, failed} summary JSON")
    args = ap.parse_args()

    man = json.load(open(args.manifest))
    os.makedirs(args.outdir, exist_ok=True)
    rest = v13.load_rest(args.rest)
    stance = v13.StanceRef(args.bank, order=v13.EULER_ORDER,
                           base_mode=v13.BASE_MODE, rest=rest)
    manifest = json.load(open(os.path.join(args.bank, "manifest.json")))
    anim_ids = {c["file_id"].lower(): c.get("anim_id")
                for c in manifest.get("clips", [])}

    # Pair detection (same rule as --batch).
    pairs = {}
    for name, fid in man.items():
        if name.endswith("__P1"):
            pairs.setdefault(name[:-4], {})["P1"] = fid
        elif name.endswith("__P2"):
            pairs.setdefault(name[:-4], {})["P2"] = fid

    # Grapple-offset fits (German pairs only, same rule as --batch).
    offsets = {}
    for base, pr in pairs.items():
        if "P1" in pr and "P2" in pr and "german_suplex" in base:
            d, info = v13.fit_grapple_offset(
                args.bank, pr["P1"], pr["P2"], stance, verbose=False,
                order=v13.EULER_ORDER, root_scale=v13.ROOT_SCALE,
                root_model=v13.ROOT_MODEL,
                local_mode="matrix", fk_mode="chain")
            offsets[base] = (d, info)
            print(f"{base}: fitted offset {d:.3f} m "
                  f"(belly mean {info['hand_to_belly_m']['mean']:.3f} m)",
                  flush=True)

    kw = {"order": v13.EULER_ORDER, "root_scale": v13.ROOT_SCALE,
          "root_model": v13.ROOT_MODEL, "local_mode": "matrix",
          "fk_mode": "chain"}
    done, skipped, failed = [], [], []
    # Convert pair-by-pair (so the pair lift applies), solos singly.
    # Resume rule: a pair skips ONLY if BOTH sides exist — otherwise
    # the pair lift would be inconsistent between the two sides.
    for base, pr in sorted(pairs.items()):
        sides = []
        names = [f"{base}__{s}" for s in ("P1", "P2") if s in pr]
        if (args.skip_existing
                and all(os.path.exists(os.path.join(args.outdir,
                                                    f"{n}.json"))
                        for n in names)):
            skipped.extend(names)
            continue
        for side in ("P1", "P2"):
            if side not in pr:
                continue
            name = f"{base}__{side}"
            fid = pr[side]
            is_p2 = side == "P2"
            start, extra = (0.0, 0.0), None
            if is_p2 and base in offsets:
                d, info = offsets[base]
                start = (d, 0.0)
                extra = {"grapple_offset_m": round(d, 4),
                         "grapple_offset_source": "fitted waistlock",
                         "grapple_fit": {
                             "hand_to_belly_mean_m":
                                 round(info["hand_to_belly_m"]["mean"], 4),
                             "hand_to_waist_center_mean_m":
                                 round(info["hand_to_waist_center_m"]["mean"],
                                       4)}}
            elif is_p2:
                start = (v13.DEFAULT_GRAPPLE_M, 0.0)
                extra = {"grapple_offset_m": v13.DEFAULT_GRAPPLE_M,
                         "grapple_offset_source":
                         "default (waistlock fit does not apply to this "
                         "move type)"}
            try:
                frames, roots, n_reps = v13.fk_clip(
                    v13.load_clip(args.bank, fid), stance,
                    root_start=start, **kw)
            except Exception as e:
                print(f"FAIL {name} ({fid}): {e}", flush=True)
                failed.append({"name": name, "fid": fid,
                               "error": str(e)})
                continue
            sides.append((name, fid, frames, roots, n_reps, extra))
        if len(sides) == 2:
            (n1, f1, fr1, r1, nr1, e1), (n2, f2, fr2, r2, nr2, e2) = sides
            fr1, fr2, lifts = v13.apply_pair_lift(fr1, fr2)
            lift_meta = {"pair_lift_m": {
                "max": round(max(lifts), 4) if lifts else 0.0,
                "mean": round(sum(lifts) / len(lifts), 4)
                if lifts else 0.0}}
            e1 = {**(e1 or {}), **lift_meta}
            e2 = {**(e2 or {}), **lift_meta}
            sides = [(n1, f1, fr1, r1, nr1, e1),
                     (n2, f2, fr2, r2, nr2, e2)]
        for name, fid, frames, roots, n_reps, extra in sides:
            cj = v13.author_clip(
                frames, roots, fid,
                anim_id=anim_ids.get(f"0x{fid.lower()}"),
                extra_meta=extra, order=v13.EULER_ORDER,
                root_scale=v13.ROOT_SCALE, root_model=v13.ROOT_MODEL,
                n_reps=n_reps)
            p = os.path.join(args.outdir, f"{name}.json")
            json.dump(cj, open(p, "w"))
            print(f"{name}: {fid} {len(frames)}f dur {cj['dur']}s "
                  f"root {roots[0]} -> {p}", flush=True)
            done.append(name)
    # Solos (manifest entries without a __P1/__P2 suffix).
    for name, fid in sorted(man.items()):
        if name.endswith("__P1") or name.endswith("__P2"):
            continue
        out = os.path.join(args.outdir, f"{name}.json")
        if args.skip_existing and os.path.exists(out):
            skipped.append(name)
            continue
        try:
            frames, roots, n_reps = v13.fk_clip(
                v13.load_clip(args.bank, fid), stance,
                root_start=(0.0, 0.0), **kw)
        except Exception as e:
            print(f"FAIL {name} ({fid}): {e}", flush=True)
            failed.append({"name": name, "fid": fid, "error": str(e)})
            continue
        cj = v13.author_clip(frames, roots, fid,
                             anim_id=anim_ids.get(f"0x{fid.lower()}"),
                             extra_meta=None, order=v13.EULER_ORDER,
                             root_scale=v13.ROOT_SCALE,
                             root_model=v13.ROOT_MODEL, n_reps=n_reps)
        json.dump(cj, open(out, "w"))
        print(f"{name}: {fid} {len(frames)}f dur {cj['dur']}s -> {out}",
              flush=True)
        done.append(name)

    print(f"VPW2 BATCH DONE: {len(done)} converted, {len(skipped)} "
          f"skipped, {len(failed)} failed")
    if args.summary:
        json.dump({"done": done, "skipped": skipped, "failed": failed},
                  open(args.summary, "w"), indent=1)


if __name__ == "__main__":
    main()
