#!/usr/bin/env python3
"""inject_ui_themes.py — inject the UI-THEMES brick into BOTH engine files.

UI/HUD/MENU PULL PROGRAM (Mars, 2026-11-20 ~14:35). Idempotent:
re-running replaces the brick block in place. Same pattern as
inject_2k26_ui.py / inject_frontend.py.

WHAT IT DOES (in BANNON_v150.html AND BANNON_v150.src.html):
  BANNON_UI_THEMES brick (from tools/frontend/bricks/BANNON_UI_THEMES.js):
  the swappable UI/HUD/menu theme registry — v2 ships 8 themes (2K26,
  No Mercy, KoC2, Wrestling MPire 2008, Wrestling Empire, Wrestling Encore,
  Hard Time, Tekken 7), two independent slots (MENU theme + HUD theme, mix
  and match),
  the theme picker overlay (play-menu tile + pause-menu button),
  accessibility toggles (high contrast, large text, reduce motion),
  localStorage persistence, and the BANNON_UI_THEME message to the parent
  frame.

The brick is authored in tools/frontend/bricks/ — never hand-edited in the
HTML. The injector verifies the brick with `node --check` before injection.
Brick order at the end of both files: ... -> FRONTEND -> 2K26_UI ->
UI_THEMES (this brick goes last, after the 2K26 UI brick it builds on).

Usage:
  python3 tools/frontend/inject_ui_themes.py [--check]
  --check verifies anchors + syntax without writing.
"""
import re
import subprocess
import sys
import tempfile
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent.parent
BRICKS = REPO / "tools" / "frontend" / "bricks"
FILES = [REPO / "BANNON_v150.html", REPO / "BANNON_v150.src.html"]
BRICK = "BANNON_UI_THEMES"

BEGIN = (f"// === {BRICK} (UI themes lane) — BEGIN — canonical source: "
         f"tools/frontend/bricks/{BRICK}.js ===")
END = f"// === {BRICK} — END ==="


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


def inject_brick(text, brick_js):
    """Insert or replace the brick AFTER the final </script> (before </html>)."""
    block = f"<script>\n{BEGIN}\n{brick_js.rstrip()}\n{END}\n</script>"
    pattern = re.compile(
        r"<script>\n" + re.escape(BEGIN) + r".*?" + re.escape(END) + r"\n</script>",
        re.S)
    if pattern.search(text):
        return pattern.sub(block, text, count=1), "replaced"
    idx = text.rfind("</script>")
    if idx < 0:
        raise SystemExit("no </script> found — cannot inject brick")
    after = idx + len("</script>")
    return text[:after] + "\n\n" + block + text[after:], "inserted"


def main():
    check = "--check" in sys.argv
    js = (BRICKS / f"{BRICK}.js").read_text()
    if not node_check(js, f"tools/frontend/bricks/{BRICK}.js"):
        sys.exit(1)
    print("brick passes node --check")

    for path in FILES:
        text = path.read_text()
        orig = text
        text, action = inject_brick(text, js)
        if text != orig and not check:
            path.write_text(text)
        print(f"{path.name}: {BRICK} {action}"
              + (" (check only)" if check else ""))
    print("done")


if __name__ == "__main__":
    main()
