# APPEND_FIX_TEST.py — isolated marker-logic test for APPEND_FIX.patch
# Run: python3 APPEND_FIX_TEST.py   (stdlib only, no repo checkout needed)
# Proves, without touching the repo:
#   (a) the OLD filename-derived marker() misses all 5 live bricks
#       -> running append_bricks.py unpatched would double-append them;
#   (b) the NEW exact-marker marker() finds all 5 -> skips them;
#   (c) the TIER0 brick needs its header fix first (old header is missed
#       by BOTH markers; fixed header is found by the new marker);
#   (d) every new pack-brick marker occurs in exactly ONE pack file
#       (unique -> no false skip from a cross-mention in another brick).
# Sources: bannon-missing-append-merge.md §0 (live grep, 2026-11-22 ~22:17 EST),
# bannon-list4-mcd-tier0-done.md §3.2 (BRICKS list + TIER0 header),
# bannon-2k26-percent-to-100.md §37 (marker bug). Live engine simulated
# from those verified greps, NOT from a checkout (none exists here).

import os
import sys

# --- the OLD marker(), as documented: derived from the filename --------
def marker_old(path):
    name = os.path.splitext(os.path.basename(path))[0]
    return "<!-- BANNON · " + name

# --- the NEW marker(), exactly as proposed in APPEND_FIX.patch ---------
EXACT_MARKERS = {
    # The 5 live bricks. MATCHTYPES / CREATION_EXT use the object name:
    # their "<!-- BANNON · 2K26 MATCHTYPES" / "CREATION EXT" headers are
    # ABSENT from the live file (0 hits), though the brick code is present.
    "BANNON_2K26_ENTRANCE.html": "<!-- BANNON · 2K26 ENTRANCE",
    "BANNON_2K26_CHAMPIONSHIPS.html": "<!-- BANNON · 2K26 CHAMPIONSHIPS",
    "BANNON_2K26_MATCHTYPES.html": "BANNON_2K26_MATCHTYPES",
    "BANNON_2K26_CREATION_EXT.html": "BANNON_2K26_CREATION_EXT",
    "BANNON_2K26_MODES.html": "<!-- BANNON · 2K26 MODES",
    # TIER0: only matches AFTER the header fix in the patch.
    "BANNON_2K26_TIER0.html": "<!-- BANNON · 2K26_TIER0",
    # Pack bricks: exact header-comment line (unique per brick, verified
    # against the pack files in test (d) below).
    "BANNON_MATCH_ENGINES.html": "BANNON_MATCH_ENGINES — draft brick",
    "BANNON_WEAPONS_2K26.html": "BANNON_WEAPONS_2K26 — draft brick",
    "BANNON_CAGES.html": "BANNON_CAGES — draft brick",
    "BANNON_MITB.html": "BANNON_MITB — draft brick",
    "BANNON_DIVING_FINISHERS.html": "BANNON_DIVING_FINISHERS — draft brick",
    "BANNON_COMEBACKS_MULTIMAN.html": "BANNON_COMEBACKS_MULTIMAN — draft brick",
    "BANNON_GAMEPLAY_SYSTEMS.html": "BANNON_GAMEPLAY_SYSTEMS — draft brick",
    "BANNON_MATCHTYPES_MODES.html": "BANNON_MATCHTYPES_MODES — draft brick",
    "BANNON_FILL_GAPS_WIRING.html": "BANNON_FILL_GAPS_WIRING — draft brick",
    "BANNON_OMG_MATCHCREATOR.html": "BANNON_OMG_MATCHCREATOR — draft brick",
    "BANNON_INTERGENDER_BLOOD.html": "BANNON_INTERGENDER_BLOOD — draft brick",
    "BANNON_CREATE_A_STORY.html": "BANNON_CREATE_A_STORY — draft brick",
    "BANNON_HIDDEN_ASSETS.html": "<!-- BANNON_HIDDEN_ASSETS.html — DRAFT brick",
    "BANNON_HIDDEN_PROPS_PICKER.html": "<!-- BANNON_HIDDEN_PROPS_PICKER.html — the picker",
    "BANNON_RING_NSIDED.html": "BANNON_RING_NSIDED — six-sided and eight-sided ring GLBs",
    "BANNON_MOVESET_CREATOR.html": "BANNON_MOVESET_CREATOR — moveset-creator wiring",
}


def marker_new(path):
    name = os.path.basename(path)
    if name in EXACT_MARKERS:
        return EXACT_MARKERS[name]
    stem = os.path.splitext(name)[0]
    return "<!-- BANNON · " + stem.replace("_", " ")


# --- simulated live engine, from the verified live greps ----------------
# Present in the live file (main @ eb352e4, 5,614,597 B): the space-form
# headers for ENTRANCE / CHAMPIONSHIPS / MODES (x1 each), the CREATION
# header (the CREATION_EXT brick's header), and all five object names.
# ABSENT from the live file: every filename-derived marker (underscores).
LIVE_ENGINE = """
<!-- BANNON · 2K26 ENTRANCE v2 — ...
window.BANNON_2K26_ENTRANCE = {...};
<!-- BANNON · 2K26 CHAMPIONSHIPS ...
window.BANNON_2K26_CHAMPIONSHIPS = {...};
window.BANNON_2K26_MATCHTYPES = {...};
<!-- BANNON · 2K26 CREATION ...
window.BANNON_2K26_CREATION_EXT = {...};
<!-- BANNON · 2K26 MODES ...
window.BANNON_2K26_MODES = {...};
window.BANNON_CREATE_SHOW_2K26 = {...};
window.BANNON_GODWITHIN_ISLAND = {...};
"""

LIVE_BRICKS = [
    "tools/bricks-2k26/BANNON_2K26_ENTRANCE.html",
    "tools/bricks-2k26/BANNON_2K26_CHAMPIONSHIPS.html",
    "tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html",
    "tools/bricks-2k26/BANNON_2K26_CREATION_EXT.html",
    "tools/bricks-2k26/BANNON_2K26_MODES.html",
]

failures = []


def check(label, cond, detail=""):
    print(("PASS  " if cond else "FAIL  ") + label + ((" — " + detail) if detail else ""))
    if not cond:
        failures.append(label)


# (a) OLD marker misses all 5 live bricks -> would double-append.
old_hits = [b for b in LIVE_BRICKS if marker_old(b) in LIVE_ENGINE]
check("(a) old marker() misses all 5 live bricks (bug reproduced)",
      old_hits == [], "old marker found: %s" % (old_hits or "none"))

# (b) NEW marker finds all 5 -> skips, no double-append.
new_hits = [b for b in LIVE_BRICKS if marker_new(b) in LIVE_ENGINE]
check("(b) new marker() finds all 5 live bricks (no double-append)",
      new_hits == LIVE_BRICKS, "found %d/5" % len(new_hits))

# (c) TIER0: old header missed by both; fixed header found by new marker.
tier0_old_header = "<!-- BANNON_2K26_TIER0 v1.0.0 — Tier 0 decodes"
tier0_fixed_header = "<!-- BANNON · 2K26_TIER0 v1.0.0 — Tier 0 decodes"
tier0 = "tools/bricks-2k26/BANNON_2K26_TIER0.html"
check("(c1) old TIER0 header missed by old marker (header fix required)",
      marker_old(tier0) not in tier0_old_header)
check("(c2) old TIER0 header missed by new marker too (header fix required)",
      marker_new(tier0) not in tier0_old_header)
check("(c3) fixed TIER0 header found by new marker",
      marker_new(tier0) in tier0_fixed_header)

# (d) Every new pack-brick marker occurs in exactly ONE pack file.
pack_root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "tools")
pack_files = []
for dirpath, _dirs, files in os.walk(pack_root):
    for f in files:
        if f.endswith(".html"):
            pack_files.append(os.path.join(dirpath, f))
if not pack_files:
    # The test must sit beside the pack's tools/ dir (bannon-land-all/).
    # In a repo checkout, copy tools/ from the pack next to this file.
    check("(d) pack tools/ found next to this test file", False,
          "no .html under %s — copy the pack tools/ dir next to this test" % pack_root)
    new_bricks = []
new_bricks = [k for k in EXACT_MARKERS
              if k not in [os.path.basename(b) for b in LIVE_BRICKS]
              and k != "BANNON_2K26_TIER0.html"]
for brick in sorted(new_bricks):
    marker = EXACT_MARKERS[brick]
    hits = []
    for pf in pack_files:
        with open(pf, encoding="utf-8", errors="replace") as fh:
            if marker in fh.read():
                hits.append(pf)
    # Known exception: BANNON_DIVING_FINISHERS.html exists in TWO pack
    # variants (diving-finishers/ lane copy + fill-gaps/ precracked-removed
    # copy) with the same header line. Only the diving-finishers/ copy is
    # listed in BRICKS; the fill-gaps/ copy must NOT also be appended.
    expected = 2 if brick == "BANNON_DIVING_FINISHERS.html" else 1
    check("(d) marker for %s in exactly %d pack file(s)" % (brick, expected),
          len(hits) == expected and all(os.path.basename(h) == brick for h in hits),
          "found in: %s" % ([os.path.relpath(h, pack_root) for h in hits] or "none"))
    # and: a fresh engine (no pack bricks) does NOT contain it -> appends once.
    check("(d) marker for %s absent from fresh engine (will append)" % brick,
          marker not in LIVE_ENGINE)

# (e) Idempotency round-trip: append once, second run skips.
engine = LIVE_ENGINE
appended = []
for brick in ["tools/bricks-2k26/BANNON_2K26_TIER0.html"] + \
        ["tools/bricks-2k26/" + b for b in sorted(new_bricks)]:
    if marker_new(brick) not in engine:
        engine += "\n" + marker_new(brick) + " ...brick body...\n"
        appended.append(os.path.basename(brick))
second_run_skips = [b for b in appended if marker_new("tools/bricks-2k26/" + b) in engine]
check("(e) second run skips all %d newly appended bricks" % len(appended),
      len(second_run_skips) == len(appended) and len(appended) == 1 + len(new_bricks),
      "appended %d, skipped on re-run %d" % (len(appended), len(second_run_skips)))

print()
if failures:
    print("RESULT: FAIL — %d check(s) failed: %s" % (len(failures), failures))
    sys.exit(1)
print("RESULT: PASS — all checks green (5 live bricks protected, "
      "TIER0 header fix proven necessary, %d new-brick markers verified "
      "(1 known 2-variant exception: DIVING_FINISHERS), "
      "append-once / skip-on-rerun proven)" % len(new_bricks))
