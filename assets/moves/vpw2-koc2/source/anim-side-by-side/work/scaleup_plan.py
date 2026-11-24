#!/usr/bin/env python3
"""scaleup_plan.py — build the VPW2 scale-up render plan from manifest_full.json.

One job per (move, variant-chain): paired P1/P2 where both exist, chained
multi-component moves (base -> loop -> finish), attacker-only where no P2.

Chain rules (from PROOF_SET.md + the VPW2 clip lane's component vocabulary):
  * Group clips by moveset_anims entry: each entry anim_id starts a chain;
    a clip belongs to the nearest entry with start anim_id <= clip anim_id.
    (Handles multi-pair moves like Dragon Screw: 2 entries -> 2 variants.)
  * Within a group, order components by the canonical sequence and pick ONE
    ending: finish_submit > finish_pinfall > finish_normal. finish_breakup /
    finish_combo / finish_special are alternate endings -> separate variant
    jobs (suffix --breakup etc.) only when the primary chain exists.
  * Reversal components (*_reversal, reversal_*) form their own variant job
    (suffix --reversal[-N]) — they are a different move beat, not a
    continuation of the base chain.
  * 'attempt' side ATT clips render attacker-only (suffix --attempt).
  * P3 side clips: compose.py supports 2 bodies only — P3 is dropped and the
    job is flagged p3_dropped.
  * P1b side: second P1 variant -> separate variant job (suffix --alt).
  * Variant families (frankensteiner_*, small_package_*, northern_lights_*,
    fisherman_suplex_*, etc.): each family root with its own loop/finish
    suffixes is its own variant job (suffix --<family>).
  * The German Suplex family is flagged german_weak (v1 converter: receiver
    never inverts) — render for internal comparison only, never as correct.

Outputs: work/scaleup_plan.json — {"jobs": [...], "stats": {...}}.
Each job: {id, wrestler, move, kind, slot, variant, p1: [clip files...],
p2: [clip files...] | null, out: renders/vpw2/<wrestler>/<move>[--variant],
flags: [...], n_frames_est}.

Usage: python3 work/scaleup_plan.py [--out work/scaleup_plan.json]
"""
import collections
import json
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
MANIFEST = os.path.join(ROOT, "vpw2-clips", "manifest_full.json")
ANIMS = os.path.join(ROOT, "vpw2-clips", "anims")
FLAGS = os.path.join(ROOT, "vpw2-clips", "validation_flags.json")

# canonical in-chain order (lower = earlier); anything not listed sorts last
ORDER = {
    "base": 0, "part_2": 1, "walk_loop": 2, "loop": 3,
    "pin_loop": 4, "pin_loop_p1": 4, "pin_loop_p2": 4,
    "headlock": 1, "headlock_loop": 3, "headlock_finish_normal": 5,
    "finish_submit": 5, "finish_pinfall": 5, "finish_normal": 5,
    "normal_landing": 6, "pin_landing": 6, "non_pin_landing": 6,
    "knees_up_landing": 6, "missed_landing": 6,
}
ENDINGS = ["finish_submit", "finish_pinfall", "finish_normal"]
ALT_ENDINGS = ["finish_breakup", "finish_combo", "finish_special"]
# family roots: prefix groups with their own loop/finish vocabulary
FAMILY_SUFFIXES = ("_loop", "_finish_normal", "_finish_submit",
                   "_finish_breakup", "_finish_pinfall", "_pin_loop",
                   "_pin_reversal", "_finish_combo")


def slug(s):
    s = s.lower()
    s = re.sub(r"[^a-z0-9]+", "-", s)
    return s.strip("-") or "move"


def family_of(component):
    """Split 'small_package_finish_normal' -> ('small_package', 'finish_normal').
    Returns (family, suffix) or (None, component) for the base family."""
    if component in ORDER or component in ENDINGS or component in ALT_ENDINGS:
        return None, component
    for suf in sorted(FAMILY_SUFFIXES, key=len, reverse=True):
        if component.endswith(suf):
            return component[: -len(suf)], suf[1:]
    if component.endswith("_reversal") or component.startswith("reversal"):
        return "reversal", component
    return component, "base"  # standalone family root (e.g. 'frankensteiner')


def chain_order_key(component):
    fam, suf = family_of(component)
    base = ORDER.get(suf if fam else component, 50)
    return base


def build_jobs(manifest, flagmap):
    jobs = []
    stats = collections.Counter()
    for mv in manifest["moves"]:
        wrestler, move = mv["wrestler"], mv["move"]
        clips = mv["clips"]
        starts = sorted(a["anim_id"] for a in mv["moveset_anims"])
        # group clips by chain start
        groups = collections.defaultdict(list)
        for c in clips:
            g = None
            for s in starts:
                if s <= c["anim_id"]:
                    g = s
                else:
                    break
            groups[g if g is not None else starts[0]].append(c)
        for gi, (start, gclips) in enumerate(sorted(groups.items())):
            variant = "" if len(groups) == 1 else f"--v{gi + 1}"
            jobs += build_group_jobs(mv, gclips, variant, flagmap, stats)
    return jobs, stats


def build_group_jobs(mv, gclips, variant, flagmap, stats):
    """Build jobs for one chain-start group. Returns a list of job dicts."""
    wrestler, move = mv["wrestler"], mv["move"]
    out_jobs = []
    # split by family
    fams = collections.defaultdict(list)
    for c in gclips:
        fam, _ = family_of(c["component"])
        fams[fam].append(c)
    # ATT-only clips: attacker-only job
    att = [c for c in gclips if c["side"] == "ATT"]
    if att:
        out_jobs.append(make_job(mv, variant + "--attempt", att, None,
                                 flagmap, stats, note="attempt anim"))
    # P1b: alternate P1
    p1b = [c for c in gclips if c["side"] == "P1b"]
    # base family first (fam None), then other families, then reversals last
    fam_order = sorted(fams.keys(),
                       key=lambda f: (f == "reversal", f is not None,
                                      f or ""))
    for fam in fam_order:
        fclips = [c for c in fams[fam]
                  if c["side"] in ("P1", "P2", "P3")]
        if not fclips:
            continue
        fsuffix = "" if fam is None else f"--{slug(fam)}"
        if fam == "reversal":
            fsuffix = "--reversal"
        out_jobs += build_family_jobs(mv, fclips, variant + fsuffix,
                                      flagmap, stats)
    if p1b:
        out_jobs.append(make_job(mv, variant + "--alt", p1b, None,
                                 flagmap, stats, note="P1b alternate"))
    return out_jobs


def build_family_jobs(mv, fclips, variant, flagmap, stats):
    """One family -> primary job (+ alternate-ending variant jobs)."""
    jobs = []
    p1 = [c for c in fclips if c["side"] == "P1"]
    p2 = [c for c in fclips if c["side"] == "P2"]
    p3 = [c for c in fclips if c["side"] == "P3"]

    def pick_chain(side_clips):
        """Pick the primary chain: ordered components, one ending."""
        by_comp = collections.defaultdict(list)
        for c in side_clips:
            _, suf = family_of(c["component"])
            by_comp[suf].append(c)
        chain = []
        for suf in sorted(by_comp, key=lambda s: ORDER.get(s, 50)):
            if suf in ALT_ENDINGS:
                continue
            if suf in ENDINGS:
                continue  # ending picked below
            chain += sorted(by_comp[suf], key=lambda c: c["anim_id"])
        for end in ENDINGS:
            if end in by_comp:
                chain += sorted(by_comp[end], key=lambda c: c["anim_id"])
                break
        return chain

    def alt_chains(side_clips):
        """Alternate endings as (suffix, chain) pairs."""
        by_comp = collections.defaultdict(list)
        for c in side_clips:
            _, suf = family_of(c["component"])
            by_comp[suf].append(c)
        base = []
        for suf in sorted(by_comp, key=lambda s: ORDER.get(s, 50)):
            if suf in ENDINGS or suf in ALT_ENDINGS:
                continue
            base += sorted(by_comp[suf], key=lambda c: c["anim_id"])
        out = []
        for alt in ALT_ENDINGS:
            if alt in by_comp:
                out.append((alt, base + sorted(by_comp[alt],
                                               key=lambda c: c["anim_id"])))
        return out

    flags = []
    if p3:
        flags.append("p3_dropped")
    p1_chain = pick_chain(p1)
    p2_chain = pick_chain(p2) if p2 else None
    if p1_chain:
        jobs.append(make_job(mv, variant, p1_chain, p2_chain, flagmap,
                             stats, extra_flags=flags))
    # alternate endings (only when a primary chain exists on that side)
    for alt, _ in alt_chains(p1):
        a1 = [c for suf, ch in alt_chains(p1) if suf == alt for c in ch]
        a2 = None
        for suf2, ch2 in alt_chains(p2):
            if suf2 == alt:
                a2 = ch2
        jobs.append(make_job(mv, variant + "--" + slug(alt), a1, a2,
                             flagmap, stats, extra_flags=flags))
    return jobs


def make_job(mv, variant, p1_chain, p2_chain, flagmap, stats,
             extra_flags=None, note=None):
    wrestler, move = mv["wrestler"], mv["move"]
    flags = list(extra_flags or [])
    if "german suplex" in move.lower():
        flags.append("german_weak")
    files = [c["file_id"] for c in (p1_chain or [])]
    if p2_chain:
        files += [c["file_id"] for c in p2_chain]
    for f in files:
        flags += flagmap.get(f, [])
    flags = sorted(set(flags))
    job_id = f"{slug(wrestler)}--{slug(move)}{variant}"
    out = os.path.join("renders", "vpw2", slug(wrestler),
                       slug(move) + variant)
    stats["jobs"] += 1
    stats["paired" if p2_chain else "single"] += 1
    for fl in flags:
        stats["flag_" + fl] += 1
    return {
        "id": job_id,
        "wrestler": wrestler,
        "move": move,
        "kind": mv["kind"],
        "slot": mv["slot"],
        "variant": variant or "primary",
        "p1": [c["file_id"] for c in (p1_chain or [])],
        "p2": [c["file_id"] for c in p2_chain] if p2_chain else None,
        "out": out,
        "flags": flags,
        "note": note or "",
    }


def load_flags():
    flagmap = collections.defaultdict(list)
    if not os.path.exists(FLAGS):
        return flagmap
    vf = json.load(open(FLAGS))
    for entry in vf.get("below_floor", []):
        flagmap[entry["file_id"]].append("below_floor")
    for entry in vf.get("teleport", []):
        flagmap[entry["file_id"]].append("teleport")
    for entry in vf.get("spike", []):
        flagmap[entry["file_id"]].append("spike")
    return flagmap


def main():
    out_path = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
        HERE, "scaleup_plan.json")
    manifest = json.load(open(MANIFEST))
    flagmap = load_flags()
    jobs, stats = build_jobs(manifest, flagmap)
    # dedupe identical jobs (same p1/p2 clip lists under different wrestlers
    # happen when the same anims back the same move for two wrestlers)
    seen = {}
    unique = []
    for j in jobs:
        key = (tuple(j["p1"]), tuple(j["p2"] or []))
        if key in seen:
            seen[key]["also_for"].append(
                {"wrestler": j["wrestler"], "move": j["move"],
                 "out": j["out"]})
            stats["deduped"] += 1
            continue
        j["also_for"] = []
        seen[key] = j
        unique.append(j)
    plan = {"source": MANIFEST, "jobs": unique,
            "stats": dict(stats)}
    with open(out_path, "w") as f:
        json.dump(plan, f, indent=1)
    print(f"jobs: {len(unique)} unique ({len(jobs)} total, "
          f"{stats.get('deduped', 0)} deduped)")
    print(f"stats: {dict(stats)}")
    print(f"wrote {out_path}")


if __name__ == "__main__":
    main()
