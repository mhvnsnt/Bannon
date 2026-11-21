#!/usr/bin/env python3
"""inject_2k26_ui.py — inject the 2K26-UI brick into BOTH engine files.

2K26 UI pull (workstream 4 of the FULL 2K26 PULL), 2026-11-20. Idempotent:
re-running replaces the brick block in place. Same pattern as
inject_frontend.py.

WHAT IT DOES (in BANNON_v150.html AND BANNON_v150.src.html):
  BANNON_2K26_UI brick (from tools/frontend/bricks/BANNON_2K26_UI.js):
  the 2K26-mapped settings store (difficulty, music volume, match music,
  lower-third/subtitles via BANNON_PRESENT, stored-only rows), the K2-styled
  settings panel (pause-menu SETTINGS button + play-menu SETTINGS tile),
  the mode doors (BANNON_OPEN_MODE clicks the engine's real pm* buttons),
  and the BANNON_SET_SETTINGS / BANNON_OPEN_MODE message handlers.

The brick is authored in tools/frontend/bricks/ — never hand-edited in the
HTML. The injector verifies the brick with `node --check` before injection.
Brick order at the end of both files: ... -> MODEL_SOURCES -> FRONTEND ->
2K26_UI (this brick goes last).

Usage:
  python3 tools/frontend/inject_2k26_ui.py [--check]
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
BRICK = "BANNON_2K26_UI"

BEGIN = (f"// === {BRICK} (2K26 UI lane) — BEGIN — canonical source: "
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
