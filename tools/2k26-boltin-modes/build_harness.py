#!/usr/bin/env python3
"""Build tools/2k26-boltin-modes/harness.html from harness.template.html by
inlining the 4 stream-5 bricks. Run from the repo root:

    python3 tools/2k26-boltin-modes/build_harness.py

Optional: --with-modes-brick PATH swaps the BANNON_2K26_MODES stand-in block
for the real PR #174 brick file (for proof screenshots against the real data):

    python3 tools/2k26-boltin-modes/build_harness.py \
        --with-modes-brick /path/to/BANNON_2K26_MODES.html \
        --out /tmp/harness-real-modes.html
"""
import argparse, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
BRICKS = {
    "RENAMES": "tools/bricks-2k26/BANNON_2K26_RENAMES.html",
    "MODE_SCREENS": "tools/bricks-2k26/BANNON_2K26_MODE_SCREENS.html",
    "SETTINGS": "tools/bricks-2k26/BANNON_2K26_SETTINGS.html",
    "HUDS": "tools/bricks-2k26/BANNON_2K26_HUDS.html",
}

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--with-modes-brick", default=None)
    ap.add_argument("--out", default=os.path.join(HERE, "harness.html"))
    args = ap.parse_args()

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
    if args.with_modes_brick:
        real = open(args.with_modes_brick, encoding="utf-8").read()
        tpl, n = re.subn(r"<!-- MODES-STUB-START -->.*<!-- MODES-STUB-END -->",
                         lambda m: real, tpl, count=1, flags=re.S)
        if n != 1:
            print("modes stub block not found in template", file=sys.stderr)
            return 1
    open(args.out, "w", encoding="utf-8").write(tpl)
    print(f"wrote {args.out} ({len(tpl)} bytes)")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
