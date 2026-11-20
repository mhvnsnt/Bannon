#!/usr/bin/env python3
"""inject_easymoves.py — inject the easy-move lane's CAPTURES + PAIRS entries
into BOTH engine files (BANNON_v150.html AND BANNON_v150.src.html).

Easy-move lane, 2026-11-19. Idempotent: re-running skips entries already
present. Follows tools/aki/inject_bricks.py's pattern (workstream 3) — that
injector returns early on CAPTURES/PAIRS once the physics lane's entries are
present, so this lane has its own injector for its own entries. The brick
itself (BANNON_AKI_MOVES.js) is still injected by inject_bricks.py.

WHAT IT DOES (in both files):
  1. CAPTURES (inside the BANNON_OWNER_MOVES brick): 15 entries — the P1 /
     single clips of this batch. __RECV clips are NOT CAPTURES entries
     (they are never equippable actions; they ride in PAIRS).
  2. PAIRS: 5 entries — the clips with a receiver (Clothesline, Lariat,
     Fallaway Slam, Running Knee Strike, Tie Up).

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

# ── CAPTURES entries (15) ─────────────────────────────────────────────────────
CAPTURES = [
    ("AKI_CLOTHESLINE_P1", "Clothesline (AKI)", "strike"),
    ("AKI_CLOTHESLINE_FROM_HELL_P1", "Clothesline from Hell (AKI)", "strike"),
    ("AKI_LARIAT_P1", "Lariat (AKI)", "grapple"),
    ("AKI_FLYING_LARIAT_P1", "Flying Lariat (AKI)", "strike"),
    ("AKI_BIG_BOOT", "Big Boot (AKI)", "strike"),
    ("AKI_FALLAWAY_SLAM_P1", "Fallaway Slam (AKI)", "grapple"),
    ("AKI_RUNNING_KNEE_STRIKE_P1", "Running Knee Strike (AKI)", "strike"),
    ("AKI_DIVING_ELBOW_P1", "Diving Elbow Drop (AKI)", "dive"),
    ("AKI_DOWNWARD_ELBOW", "Downward Elbow Strike (AKI)", "strike"),
    ("AKI_ELBOW_DROP_P1", "Elbow Drop (AKI)", "strike"),
    ("AKI_JAB", "Jab (AKI)", "strike"),
    ("AKI_STRAIGHT_PUNCH", "Straight Punch (AKI)", "strike"),
    ("AKI_HOOK_PUNCH", "Hook Punch (AKI)", "strike"),
    ("AKI_UPPERCUT", "Uppercut (AKI)", "strike"),
    ("AKI_TIE_UP_P1", "Tie Up (AKI)", "grapple"),
]
# ── PAIRS entries (5) ─────────────────────────────────────────────────────────
PAIRS = [
    "AKI_CLOTHESLINE_P1", "AKI_LARIAT_P1", "AKI_FALLAWAY_SLAM_P1",
    "AKI_RUNNING_KNEE_STRIKE_P1", "AKI_TIE_UP_P1",
]

CAPTURES_COMMENT = """    // EASY-MOVE RETARGET (2026-11-19, easy-move lane). The four missing moves
    // (clothesline, lariat, big boot, fallaway slam) + punch styles + the
    // wrong-map fixes. Decoded No Mercy animation (W3c-corrected decode),
    // converted by tools/aki/aki_to_bannon.py. Same rules as the workstream 3
    // block above: NOT owner captures, no cover fraction."""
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
    if "AKI_CLOTHESLINE_P1: { label:'Clothesline (AKI)'" in text:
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
