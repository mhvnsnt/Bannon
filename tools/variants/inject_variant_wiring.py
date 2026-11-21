#!/usr/bin/env python3
"""inject_variant_wiring.py — inject the variant system's HTML edits into BOTH engine files.

Variants lane, 2026-11-19. Idempotent: re-running replaces the brick block
in place and skips CAPTURES/PAIRS entries already present.

WHAT IT DOES (in BANNON_v150.html AND BANNON_v150.src.html):
  1. CAPTURES + PAIRS (inside the BANNON_OWNER_MOVES brick): 5 variant
     CAPTURES entries (WRESTLING_CHOKESLAM_2..6) + 5 PAIRS entries. Both
     files currently end CAPTURES at MADE_PANTERA_tail_tip_lunge and PAIRS
     at AKI_STUNNER_P1 (the frontend lane's WRESTLING_* sync held); the
     injector anchors on those last entries in each file.
  2. BANNON_VARIANT_MOVES brick (from
     tools/variants/bricks/BANNON_VARIANT_MOVES.js): the variant grapple
     positions, the base CHOKESLAM delivery binding, the AI-pool
     registration, and the VARIANT PIN on __resolveMoveClip.

Bricks are authored in tools/variants/bricks/ — never hand-edited in the
HTML. The injector verifies every injected script with `node --check`
before and after injection (brick standalone, CAPTURES/PAIRS objects
extracted).

Usage:
  python3 tools/variants/inject_variant_wiring.py [--check]
  --check verifies anchors + syntax without writing.
"""
import re
import subprocess
import sys
import tempfile
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent.parent
BRICKS = REPO / "tools" / "variants" / "bricks"
FILES = [REPO / "BANNON_v150.html", REPO / "BANNON_v150.src.html"]

# ── CAPTURES entries (5) ──────────────────────────────────────────────────────
CAPTURES = [
    ("WRESTLING_CHOKESLAM_2", "Chokeslam 2 (Bannon variant)", "grapple"),
    ("WRESTLING_CHOKESLAM_3", "Chokeslam 3 (Bannon variant)", "grapple"),
    ("WRESTLING_CHOKESLAM_4", "Chokeslam 4 (Bannon variant)", "grapple"),
    ("WRESTLING_CHOKESLAM_5", "Chokeslam 5 (Bannon variant)", "grapple"),
    ("WRESTLING_CHOKESLAM_6", "Chokeslam 6 (Bannon variant)", "grapple"),
]
# ── PAIRS entries (5) ─────────────────────────────────────────────────────────
PAIRS = [
    "WRESTLING_CHOKESLAM_2", "WRESTLING_CHOKESLAM_3", "WRESTLING_CHOKESLAM_4",
    "WRESTLING_CHOKESLAM_5", "WRESTLING_CHOKESLAM_6",
]

CAPTURES_COMMENT = """    // BANNON VARIANT MOVES (2026-11-19, variants lane). Numbered derivations
    // of the WRESTLING_CHOKESLAM capture (tools/moves/derive_clip_variants.py,
    // harvest.py's own recipes written as real files): SNAP / DELAYED /
    // MIRROR / SITOUT / HARD. Each is a full library move (Chokeslam 2..6)
    // with its own clip, its own grapple position, and its own __RECV pair."""
PAIRS_COMMENT = ("    // Bannon variant moves (2026-11-19, variants lane) — same __RECV convention.")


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
    """Insert the variant CAPTURES + PAIRS blocks. Returns (new_text, changed)."""
    if "WRESTLING_CHOKESLAM_2" in text:
        return text, False  # already injected
    # Both files currently end CAPTURES at MADE_PANTERA_tail_tip_lunge and
    # PAIRS at AKI_STUNNER_P1 (verified 2026-11-19 in this checkout).
    cap_anchor = ("    MADE_PANTERA_tail_tip_lunge: { label:'Tail-Tip Lunge (MADE)', kind:'strike' }\n  };")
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


def inject_brick(text, brick_name, brick_js):
    """Insert or replace one brick AFTER the final </script> (before </html>).

    Bricks go AFTER the last </script>: inserting BEFORE it nests the new
    <script> tag INSIDE the final script block — a JS syntax error (the AKI
    injector hit this 2026-11-19 and fixed it the same day).
    """
    begin = (f"// === {brick_name} (variants lane) — BEGIN — canonical source: "
             f"tools/variants/bricks/{brick_name}.js ===")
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
    js = (BRICKS / "BANNON_VARIANT_MOVES.js").read_text()
    if not node_check(js, "tools/variants/bricks/BANNON_VARIANT_MOVES.js"):
        sys.exit(1)
    print("brick passes node --check")

    for path in FILES:
        text = path.read_text()
        orig = text
        text, changed_cp = inject_captures_pairs(text, path.name)
        actions = []
        if changed_cp:
            actions.append("CAPTURES+PAIRS inserted")
        else:
            actions.append("CAPTURES+PAIRS already present")
        text, action = inject_brick(text, "BANNON_VARIANT_MOVES", js)
        actions.append(f"BANNON_VARIANT_MOVES {action}")
        if not verify_objects(text, path.name):
            sys.exit(1)
        if text != orig and not check:
            path.write_text(text)
        print(f"{path.name}: {'; '.join(actions)}"
              + (" (check only)" if check else ""))
    print("CAPTURES/PAIRS objects pass node --check in both files")


if __name__ == "__main__":
    main()
