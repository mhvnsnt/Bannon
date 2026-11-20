#!/usr/bin/env python3
"""inject_easymoves.py — inject the easy-move lane's CAPTURES + PAIRS entries
into BOTH engine files (BANNON_v150.html AND BANNON_v150.src.html).

Easy-move lane, 2026-11-19. Idempotent: re-running skips entries already
present. Follows tools/aki/inject_bricks.py's pattern (workstream 3) — that
injector returns early on CAPTURES/PAIRS once the physics lane's entries are
present, so this lane has its own injector for its own entries. The brick
itself (BANNON_AKI_MOVES.js) is still injected by inject_bricks.py.

WHAT IT DOES (in both files):
  1. CAPTURES (inside the BANNON_OWNER_MOVES brick): 6 entries — the
     SHIPPING P1 / single clips of this batch (frame verdicts 2026-11-20,
     successor lane, PR #156 commit 655606d2: 5 PASS + 2 BORDERLINE-ship;
     the 9 FAIL strikes are NOT wired — v2 does NOT fix their folds, and
     only a yaw-capable converter (v3) can; see
     docs/handoff/web-upgrade-easymoves.md). __RECV clips are NOT
     CAPTURES entries (they are never equippable actions; they ride in
     PAIRS).
  2. PAIRS: 2 entries — the shipping clips with a receiver (Fallaway
     Slam, Tie Up). The Clothesline / Running Knee __RECV clips stay in
     the bank as data (for the v3 P1 clips) but have no PAIRS entry
     until their P1 ships.

Anchors: the last CAPTURES entry (MADE_PANTERA_tail_tip_lunge) and the last
PAIRS entry (AKI_STUNNER_P1) — identical in both files, so unlike the
physics injector no per-file anchor list is needed.

The injector verifies the CAPTURES + PAIRS objects with `node --check`
after injection (extracted the same way inject_bricks.py does).

Usage:
  python3 tools/aki/inject_easymoves.py [--check]
  --check verifies anchors + syntax without writing.
"""
import re
import subprocess
import sys
import tempfile
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent.parent
FILES = [REPO / "BANNON_v150.html", REPO / "BANNON_v150.src.html"]

# ── CAPTURES entries (6 — the shipping P1/single clips) ───────────────────────
CAPTURES = [
    ("AKI_FALLAWAY_SLAM_P1", "Fallaway Slam (AKI)", "grapple"),
    ("AKI_DIVING_ELBOW_P1", "Diving Elbow Drop (AKI)", "dive"),
    ("AKI_JAB", "Jab (AKI)", "strike"),
    ("AKI_HOOK_PUNCH", "Hook Punch (AKI)", "strike"),
    ("AKI_UPPERCUT", "Uppercut (AKI)", "strike"),
    ("AKI_TIE_UP_P1", "Tie Up (AKI)", "grapple"),
]
# ── PAIRS entries (2 — shipping clips with a receiver) ────────────────────────
PAIRS = [
    "AKI_FALLAWAY_SLAM_P1", "AKI_TIE_UP_P1",
]

CAPTURES_COMMENT = """    // EASY-MOVE RETARGET (2026-11-19/20, easy-move lane). The shipping
    // clips of the batch — frame verdicts 2026-11-20 (655606d2): 5 PASS +
    // 2 BORDERLINE-ship. The 9 FAIL strikes are NOT wired: v2 does not fix
    // their folds (the fold is in the clip data — converter yaw hinges),
    // only a yaw-capable converter (v3) can. Decoded No Mercy animation
    // (W3c-corrected decode), converted by the v2 converter (retarget-fix
    // lane, PR #152). Same rules as the workstream 3 block above: NOT
    // owner captures, no cover fraction."""
PAIRS_COMMENT = ("    // Easy-move lane (2026-11-19) — same __RECV convention.")


def captures_block():
    lines = [CAPTURES_COMMENT]
    for i, (clip, label, kind) in enumerate(CAPTURES):
        comma = "," if i < len(CAPTURES) - 1 else ""
        lines.append(f"    {clip}: {{ label:'{label}', kind:'{kind}' }}{comma}")
    return "\n".join(lines)


def pairs_block():
    lines = [PAIRS_COMMENT]
    for i, clip in enumerate(PAIRS):
        comma = "," if i < len(PAIRS) - 1 else ""
        lines.append(f"    {clip}: '{clip}__RECV'{comma}")
    return "\n".join(lines)


def node_check(js_source, label):
    with tempfile.NamedTemporaryFile("w", suffix=".js", delete=False) as f:
        f.write(js_source)
        path = f.name
    r = subprocess.run(["node", "--check", path], capture_output=True, text=True)
    Path(path).unlink()
    if r.returncode != 0:
        print(f"node --check FAILED for {label}:\n{r.stderr}")
        return False
    return True


def inject_captures_pairs(text, fname):
    """Insert the easy-move CAPTURES + PAIRS blocks. Returns (new_text, changed)."""
    # NOTE: check for the CAPTURES entry itself, not just the clip name —
    # the clip name also appears in the AKI_PIN table of the injected brick.
    if "AKI_FALLAWAY_SLAM_P1: { label:'Fallaway Slam (AKI)'" in text:
        return text, False  # already injected
    cap_anchor = ("    MADE_PANTERA_tail_tip_lunge: { label:'Tail-Tip Lunge (MADE)', "
                  "kind:'strike' }\n  };")
    pair_anchor = "    AKI_STUNNER_P1: 'AKI_STUNNER_P1__RECV'\n  };"
    if cap_anchor not in text:
        raise SystemExit(f"{fname}: no CAPTURES anchor found")
    new = cap_anchor[:-len("\n  };")] + ",\n" + captures_block() + "\n  };"
    text = text.replace(cap_anchor, new, 1)
    if pair_anchor not in text:
        raise SystemExit(f"{fname}: no PAIRS anchor found")
    new = pair_anchor[:-len("\n  };")] + ",\n" + pairs_block() + "\n  };"
    text = text.replace(pair_anchor, new, 1)
    return text, True


def verify_objects(text, fname):
    """Extract the CAPTURES + PAIRS objects and node --check them."""
    ok = True
    for var in ("CAPTURES", "PAIRS"):
        m = re.search(r"var " + var + r" = \{(.*?)\n  \};", text, re.S)
        if not m:
            print(f"{fname}: cannot extract var {var} for syntax check")
            return False
        src = f"var {var} = {{{m.group(1)}\n  }};"
        if not node_check(src, f"{fname} var {var}"):
            ok = False
    return ok


def main():
    check = "--check" in sys.argv
    for path in FILES:
        text = path.read_text()
        orig = text
        text, changed = inject_captures_pairs(text, path.name)
        if not verify_objects(text, path.name):
            sys.exit(1)
        if text != orig and not check:
            path.write_text(text)
        print(f"{path.name}: "
              + ("CAPTURES+PAIRS inserted" if changed else "CAPTURES+PAIRS already present")
              + (" (check only)" if check else ""))
    print("CAPTURES/PAIRS objects pass node --check in both files")


if __name__ == "__main__":
    main()
