#!/usr/bin/env python3
"""inject_bricks.py — inject the AKI retarget's HTML edits into BOTH engine files.

Workstream 3 (PHYSICS MOVES), 2026-11-19. Idempotent: re-running replaces
the brick blocks in place and skips CAPTURES/PAIRS entries already present.

WHAT IT DOES (in BANNON_v150.html AND BANNON_v150.src.html):
  1. CAPTURES + PAIRS (inside the BANNON_OWNER_MOVES brick): 25 AKI/MADE
     CAPTURES entries + 20 PAIRS entries. NOTE: the two files DIVERGE here —
     v150 has the full-pull lane's 6 WRESTLING_* entries, .src.html ends at
     FLYING_HEADBUTT (pre-existing drift, not this lane's to fix). The
     injector anchors on each file's own last entry.
  2. BANNON_AKI_MOVES brick (from tools/aki/bricks/BANNON_AKI_MOVES.js):
     new GRAPPLE_POSITIONS, SPINEBUSTER mocap binding, FROG_SPLASH dive type.
  3. BANNON_MOVESET_SOURCES brick (from
     tools/aki/bricks/BANNON_MOVESET_SOURCES.js): the per-game moveset
     registry loader + slot()/pick() wrapper.

Bricks are authored in tools/aki/bricks/ — never hand-edited in the HTML.
The injector verifies every injected script with `node --check` before and
after injection (bricks standalone, CAPTURES/PAIRS objects extracted).

Usage:
  python3 tools/aki/inject_bricks.py [--check]
  --check verifies anchors + syntax without writing.
"""
import re
import subprocess
import sys
import tempfile
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent.parent
BRICKS = REPO / "tools" / "aki" / "bricks"
FILES = [REPO / "BANNON_v150.html", REPO / "BANNON_v150.src.html"]

# ── CAPTURES entries (25) ─────────────────────────────────────────────────────
CAPTURES = [
    ("AKI_STUNNER_P1", "Stunner (AKI)", "grapple"),
    ("AKI_PILEDRIVER_P1", "Piledriver (AKI)", "grapple"),
    ("AKI_ANGLE_SLAM_P1", "Angle Slam (AKI)", "grapple"),
    ("AKI_GERMAN_SUPLEX_PIN_P1", "German Suplex Pin (AKI)", "grapple"),
    ("AKI_GERMAN_SUPLEX_PIN_REPEAT", "German Suplex Pin, hold (AKI)", "grapple"),
    ("AKI_GERMAN_SUPLEX_PIN_RELEASE", "German Suplex Pin, release (AKI)", "grapple"),
    ("AKI_GERMAN_SUPLEX_PIN_WIN", "German Suplex Pin, win (AKI)", "grapple"),
    ("AKI_GERMAN_SUPLEX_PIN_BREAKUP", "German Suplex Pin, breakup (AKI)", "grapple"),
    ("AKI_ROLLING_GERMANS_P1", "Rolling Germans, setup (AKI)", "grapple"),
    ("AKI_ROLLING_GERMANS_REPEAT", "Rolling Germans, loop (AKI)", "grapple"),
    ("AKI_SPINEBUSTER_P1", "Spinebuster (AKI)", "grapple"),
    ("AKI_ROCK_BOTTOM_P1", "Rock Bottom (AKI)", "grapple"),
    ("AKI_LOU_THESZ_PRESS_P1", "Lou Thesz Press (AKI)", "strike"),
    ("AKI_SPEAR_P1", "Spear / Gore (AKI)", "strike"),
    ("AKI_SPINNING_HEEL_KICK", "Spinning Heel Kick (AKI)", "strike"),
    ("AKI_SENTON_SPLASH_P1", "Senton Splash (AKI)", "strike"),
    ("AKI_FROG_SPLASH_P1", "Frog Splash (AKI)", "dive"),
    ("AKI_ANKLE_LOCK_P1", "Ankle Lock (AKI)", "submission"),
    ("AKI_ANKLE_LOCK_REPEAT", "Ankle Lock, hold (AKI)", "submission"),
    ("AKI_ANKLE_LOCK_RELEASE", "Ankle Lock, release (AKI)", "submission"),
    ("AKI_ANKLE_LOCK_WIN", "Ankle Lock, win (AKI)", "submission"),
    ("AKI_ANKLE_LOCK_BREAKUP", "Ankle Lock, breakup (AKI)", "submission"),
    ("MADE_PANTERA_battle_itself", "Battle Itself (MADE)", "strike"),
    ("MADE_PANTERA_honest_hold", "Honest Hold (MADE)", "strike"),
    ("MADE_PANTERA_tail_tip_lunge", "Tail-Tip Lunge (MADE)", "strike"),
]
# ── PAIRS entries (20) ────────────────────────────────────────────────────────
PAIRS = [
    "AKI_ANGLE_SLAM_P1", "AKI_ANKLE_LOCK_BREAKUP", "AKI_ANKLE_LOCK_P1",
    "AKI_ANKLE_LOCK_RELEASE", "AKI_ANKLE_LOCK_REPEAT", "AKI_ANKLE_LOCK_WIN",
    "AKI_FROG_SPLASH_P1", "AKI_GERMAN_SUPLEX_PIN_BREAKUP",
    "AKI_GERMAN_SUPLEX_PIN_P1", "AKI_GERMAN_SUPLEX_PIN_RELEASE",
    "AKI_GERMAN_SUPLEX_PIN_REPEAT", "AKI_GERMAN_SUPLEX_PIN_WIN",
    "AKI_LOU_THESZ_PRESS_P1", "AKI_PILEDRIVER_P1", "AKI_ROCK_BOTTOM_P1",
    "AKI_ROLLING_GERMANS_P1", "AKI_ROLLING_GERMANS_REPEAT", "AKI_SPEAR_P1",
    "AKI_SPINEBUSTER_P1", "AKI_STUNNER_P1",
]

CAPTURES_COMMENT = """    // AKI (WWF No Mercy) RETARGET (2026-11-19, workstream 3). Decoded No Mercy
    // animation (W3c-corrected decode), converted by tools/aki/aki_to_bannon.py.
    // NOT owner captures and NOT FBX: no cover fraction (that measures tracked
    // frames in a capture). Pin/sub phase clips (REPEAT/RELEASE/WIN/BREAKUP) are
    // warmed now so a future pin-phase player finds attacker + receiver
    // resident. MADE clips are ADAPTATIONS, not decoded motion."""
PAIRS_COMMENT = ("    // AKI retarget (2026-11-19, workstream 3) — same __RECV convention.")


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
    """Insert the AKI CAPTURES + PAIRS blocks. Returns (new_text, changed)."""
    if "AKI_STUNNER_P1" in text:
        return text, False  # already injected
    # CAPTURES anchor: the file's own last entry (v150: WRESTLING_TOMBSTONE,
    # .src.html: FLYING_HEADBUTT — the files diverge, see module docstring).
    cap_anchors = [
        "    WRESTLING_TOMBSTONE:      { label:'Tombstone Piledriver (FBX)', kind:'grapple' }\n  };",
        "    FLYING_HEADBUTT:          { label:'Flying Headbutt',        kind:'dive',       cover:0.37 }\n  };",
    ]
    pair_anchors = [
        "    WRESTLING_TOMBSTONE:      'WRESTLING_TOMBSTONE__RECV'\n  };",
        "    FLYING_HEADBUTT:          'FLYING_HEADBUTT__RECV'\n  };",
    ]
    for anchor in cap_anchors:
        if anchor in text:
            new = anchor[:-len("\n  };")] + ",\n" + captures_block() + "\n  };"
            text = text.replace(anchor, new, 1)
            break
    else:
        raise SystemExit(f"{fname}: no CAPTURES anchor found")
    for anchor in pair_anchors:
        if anchor in text:
            new = anchor[:-len("\n  };")] + ",\n" + pairs_block() + "\n  };"
            text = text.replace(anchor, new, 1)
            break
    else:
        raise SystemExit(f"{fname}: no PAIRS anchor found")
    return text, True


def inject_brick(text, brick_name, brick_js):
    """Insert or replace one brick AFTER the final </script> (before </html>).

    NOTE (2026-11-19, fixed same day): the first version inserted BEFORE the
    last </script>, which nested the new <script> tag INSIDE the final script
    block — a JS syntax error the full-file node --check caught (HEAD passes,
    the broken edit failed). Bricks go after the final block closes.
    """
    begin = (f"// === {brick_name} (workstream 3) — BEGIN — canonical source: "
             f"tools/aki/bricks/{brick_name}.js ===")
    end = f"// === {brick_name} — END ==="
    block = f"<script>\n{begin}\n{brick_js.rstrip()}\n{end}\n</script>"
    pattern = re.compile(
        r"<script>\n" + re.escape(begin) + r".*?" + re.escape(end) + r"\n</script>",
        re.S)
    if pattern.search(text):
        return pattern.sub(block, text, count=1), "replaced"
    # insert AFTER the LAST </script> in the file (the final block's close)
    idx = text.rfind("</script>")
    if idx < 0:
        raise SystemExit("no </script> found — cannot inject brick")
    after = idx + len("</script>")
    return text[:after] + "\n\n" + block + text[after:], "inserted"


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
    bricks = {}
    for name in ("BANNON_AKI_MOVES", "BANNON_MOVESET_SOURCES"):
        js = (BRICKS / f"{name}.js").read_text()
        if not node_check(js, f"tools/aki/bricks/{name}.js"):
            sys.exit(1)
        bricks[name] = js
    print("bricks pass node --check")

    for path in FILES:
        text = path.read_text()
        orig = text
        text, changed_cp = inject_captures_pairs(text, path.name)
        actions = []
        if changed_cp:
            actions.append("CAPTURES+PAIRS inserted")
        else:
            actions.append("CAPTURES+PAIRS already present")
        for name, js in bricks.items():
            text, action = inject_brick(text, name, js)
            actions.append(f"{name} {action}")
        if not verify_objects(text, path.name):
            sys.exit(1)
        if text != orig and not check:
            path.write_text(text)
        print(f"{path.name}: {'; '.join(actions)}"
              + (" (check only)" if check else ""))
    print("CAPTURES/PAIRS objects pass node --check in both files")


if __name__ == "__main__":
    main()
