#!/usr/bin/env python3
"""Inject the BANNON_SELECT_OPT brick (EARLY half only) into Bannon HTML files.

EARLY half (BANNON_SELECT_OPT.js, same directory): right after the fflate
vendor script tag — the same anchor the BANNON_PLAYABILITY early half uses.
The select opens long before the 4 MB file finishes executing on a phone, so
the brick must be early; its pollers + self-healing wraps install everything.

Usage (from the repo root):
  python3 tools/frontend/inject_select_opt.py [BANNON_v150.html ...]
  (defaults: BANNON_v150.html BANNON_v150.src.html)
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
EARLY = os.path.join(HERE, "BANNON_SELECT_OPT.js")
ANCHOR = '<script src="assets/vendor/fflate.min.js"></script>'


def main(paths):
    with open(EARLY) as f:
        early = f.read()
    assert "BANNON_SELECT_OPT (early half)" in early
    early_block = "<script>\n" + early + "\n</script>\n"
    for path in paths:
        with open(path) as f:
            content = f.read()
        assert "BANNON_SELECT_OPT" not in content, f"{path}: already injected (reset first)"
        assert ANCHOR in content, f"{path}: fflate anchor not found"
        idx = content.index(ANCHOR)
        nl = content.index("\n", idx)
        content = content[:nl + 1] + early_block + content[nl + 1:]
        with open(path, "w") as f:
            f.write(content)
        print(f"injected into {path} (early +{len(early_block)})")


if __name__ == "__main__":
    main(sys.argv[1:] or ["BANNON_v150.html", "BANNON_v150.src.html"])
