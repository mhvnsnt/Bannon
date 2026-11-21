#!/usr/bin/env python3
"""Build tools/2k26-boltin-creation/harness.html from harness.template.html by
inlining the stream-5 creation brick. Run from the repo root:

    python3 tools/2k26-boltin-creation/build_harness.py
"""
import os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
BRICKS = {
    "CREATION": "tools/bricks-2k26/BANNON_2K26_CREATION.html",
}

def main():
    tpl = open(os.path.join(HERE, "harness.template.html"), encoding="utf-8").read()
    for name, rel in BRICKS.items():
        path = os.path.join(REPO, rel)
        if not os.path.exists(path):
            print(f"missing brick: {path}", file=sys.stderr)
            return 1
        brick = open(path, encoding="utf-8").read()
        marker = f"<!-- BRICK:{name} -->"
        if marker not in tpl:
            print(f"template missing marker {marker}", file=sys.stderr)
            return 1
        tpl = tpl.replace(marker, brick)
    out = os.path.join(HERE, "harness.html")
    open(out, "w", encoding="utf-8").write(tpl)
    print(f"wrote {out} ({len(tpl)} bytes)")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
