#!/usr/bin/env python3
"""inject_attire.py — splice the BANNON_ATTIRE brick into both engine files.

Lane (j4c). Appends the canonical brick (BANNON_ATTIRE.js, same directory)
as the FINAL <script> block of BANNON_v150.html and BANNON_v150.src.html.
Never rebuilds the dist; the splice is identical in both files.

Guards (aborts loudly instead of corrupting):
  - the brick marker must be ABSENT from the input (no double-inject);
  - the input must end with the known tail (the BANNON_CROWD_PLACEMENT
    brick close `})();\\n</script>` + trailing blank lines) — the tails of
    both engine files are byte-identical at base 3e65f2ab;
  - the brick file must parse (node --check) before splicing.

Usage:
  python3 inject_attire.py <base_dir> <brick_js> <out_dir>
  Defaults: base_dir=../base brick_js=BANNON_ATTIRE.js out_dir=../stage
"""
import hashlib
import os
import subprocess
import sys

TAIL_MARKER = "})();\n</script>"
BRICK_MARKER = "BANNON_ATTIRE v1.0.1"


def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def main():
    here = os.path.dirname(os.path.abspath(__file__))
    base_dir = sys.argv[1] if len(sys.argv) > 1 else os.path.join(here, "..", "base")
    brick_js = sys.argv[2] if len(sys.argv) > 2 else os.path.join(here, "BANNON_ATTIRE.js")
    out_dir = sys.argv[3] if len(sys.argv) > 3 else os.path.join(here, "..", "stage")
    os.makedirs(out_dir, exist_ok=True)

    # 1. Brick must parse.
    r = subprocess.run(["node", "--check", brick_js], capture_output=True, text=True)
    if r.returncode != 0:
        print("BRICK SYNTAX FAIL:\n" + r.stderr)
        return 1
    with open(brick_js, "r", encoding="utf-8") as f:
        brick = f.read()
    assert BRICK_MARKER in brick, "brick marker missing from brick source"

    block = (
        "\n<script>\n"
        "// BANNON_ATTIRE v1.0.1 — removable attire + spring-bone + twist driver.\n"
        "// Canonical source: tools/attire/BANNON_ATTIRE.js (lane j4c). Do not edit\n"
        "// inline — edit the canonical file and re-run tools/attire/inject_attire.py.\n"
        + brick
        + "\n</script>\n"
    )

    for name in ("BANNON_v150.html", "BANNON_v150.src.html"):
        src = os.path.join(base_dir, name)
        with open(src, "r", encoding="utf-8") as f:
            text = f.read()
        if BRICK_MARKER in text:
            print(f"{name}: BRICK ALREADY PRESENT — refusing to double-inject")
            return 1
        stripped = text.rstrip("\n")
        if not stripped.endswith(TAIL_MARKER):
            print(f"{name}: TAIL MISMATCH — file does not end with the expected marker.")
            print("Last 200 chars: " + repr(text[-200:]))
            return 1
        out = stripped + "\n" + block
        dst = os.path.join(out_dir, name)
        with open(dst, "w", encoding="utf-8") as f:
            f.write(out)
        print(f"{name}: {len(text)} -> {len(out)} bytes, sha256={sha256_file(dst)[:16]}...")
    print("INJECT OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
