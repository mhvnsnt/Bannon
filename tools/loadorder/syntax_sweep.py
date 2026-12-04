#!/usr/bin/env python3
"""syntax_sweep.py — node --check every inline <script> block of the engine files.

The engine is two ~4 MB single-file HTMLs with 200+ inline scripts each; a typo
in any one of them kills everything after it at parse time. Extracts each inline
<script> (no src=) to a temp file and runs node --check on it.

  python3 tools/loadorder/syntax_sweep.py [BANNON_v150.html ...]

Exit 0 when every block passes, 1 otherwise. Prints the failing block index and
the first line of the block so the fault is findable.
"""
import re
import subprocess
import sys
import tempfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
SCRIPT_RE = re.compile(r"<script(?![^>]*\bsrc=)[^>]*>(.*?)</script>", re.DOTALL)


def _check_one(args):
    i, code, td = args
    p = Path(td) / f"block_{i:03d}.js"
    p.write_text(code, encoding="utf-8")
    r = subprocess.run(["node", "--check", str(p)], capture_output=True, text=True)
    if r.returncode != 0:
        first = next((ln.strip() for ln in code.splitlines() if ln.strip()), "")
        return (i, first[:100], r.stderr.strip()[:400])
    return None


def check_file(fname):
    text = (ROOT / fname).read_text(encoding="utf-8")
    blocks = SCRIPT_RE.findall(text)
    jobs = [(i, code, None) for i, code in enumerate(blocks) if code.strip()]
    failures = []
    with tempfile.TemporaryDirectory() as td:
        jobs = [(i, code, td) for (i, code, _) in jobs]
        with ThreadPoolExecutor(max_workers=4) as ex:
            for res in ex.map(_check_one, jobs):
                if res:
                    failures.append(res)
    failures.sort()
    return len(blocks), failures


def main():
    files = sys.argv[1:] or ["BANNON_v150.html", "BANNON_v150.src.html"]
    total_fail = 0
    for fname in files:
        n, failures = check_file(fname)
        total_fail += len(failures)
        print(f"{fname}: {n} inline script blocks, {len(failures)} failures")
        for i, first, err in failures:
            print(f"  BLOCK {i}: {first}\n    {err}")
    print("SYNTAX: " + ("OK — 0 failures" if total_fail == 0 else f"{total_fail} FAILURES"))
    sys.exit(0 if total_fail == 0 else 1)


if __name__ == "__main__":
    main()
