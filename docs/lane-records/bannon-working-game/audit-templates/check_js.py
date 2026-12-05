#!/usr/bin/env python3
"""Extract inline <script> blocks from an HTML file and node --check each one.
Usage: check_js.py <html-file> — prints per-block pass/fail, exits nonzero on any fail.
"""
import re, subprocess, sys, tempfile, os

def main():
    path = sys.argv[1]
    html = open(path, encoding="utf-8", errors="replace").read()
    # inline scripts only (no src=); skip JSON-LD / non-JS types
    blocks = []
    for m in re.finditer(r"<script(?![^>]*\bsrc=)([^>]*)>(.*?)</script>", html, re.S | re.I):
        attrs = m.group(1)
        if re.search(r'type\s*=\s*["\'](?!text/javascript|module|application/javascript)', attrs, re.I):
            continue
        blocks.append((m.start(), m.group(2)))
    print(f"{path}: {len(blocks)} inline script blocks")
    fails = 0
    for i, (pos, code) in enumerate(blocks):
        if not code.strip():
            continue
        with tempfile.NamedTemporaryFile("w", suffix=".js", delete=False) as f:
            f.write(code)
            tmp = f.name
        p = subprocess.run(["node", "--check", tmp], capture_output=True, text=True)
        os.unlink(tmp)
        if p.returncode != 0:
            fails += 1
            line_no = html[:pos].count("\n") + 1
            print(f"  BLOCK {i} (starts ~line {line_no}): FAIL")
            print("   ", (p.stderr or p.stdout).strip().split("\n")[0][:300])
    print(f"  {'ALL PASS' if fails == 0 else f'{fails} FAILURES'}")
    sys.exit(1 if fails else 0)

if __name__ == "__main__":
    main()
