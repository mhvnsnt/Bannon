#!/usr/bin/env python3
"""inject_menu_layouts.py — inject the MENU-LAYOUTS brick into BOTH engine files.

MENU LAYOUT PICKER (Mars, 2026-11-20 ~15:30): a second picker like the UI
themes picker, but for the exact menu LAYOUT from each game. Idempotent:
re-running replaces the brick block in place. Same pattern as
inject_ui_themes.py / inject_2k26_ui.py.

WHAT IT DOES (in BANNON_v150.html AND BANNON_v150.src.html):
  BANNON_MENU_LAYOUTS brick (from tools/frontend/bricks/BANNON_MENU_LAYOUTS.js):
  the swappable menu-layout registry — v1 ships 8 layouts (2K26, No Mercy,
  KoC2, Wrestling MPire 2008, Wrestling Empire, Wrestling Encore, Hard Time,
  Tekken 7), one independent slot (layout picks separately from theme and
  HUD theme, mix and match), the layout picker overlay (play-menu tile +
  pause-menu button),
  localStorage persistence, and the BANNON_UI_LAYOUT message to the parent
  frame.

The brick is authored in tools/frontend/bricks/ — never hand-edited in the
HTML. The injector verifies the brick with `node --check` before injection.
Brick order at the end of both files: ... -> FRONTEND -> 2K26_UI ->
UI_THEMES -> MENU_LAYOUTS (this brick goes last, after the UI THEMES brick
it composes with).

Usage:
  python3 tools/frontend/inject_menu_layouts.py [--check]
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
BRICK = "BANNON_MENU_LAYOUTS"

BEGIN = (f"// === {BRICK} (menu layouts lane) — BEGIN — canonical source: "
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
