#!/usr/bin/env python3
"""Syntax-check every inline <script> block in a Bannon HTML file with node --check."""
import re, subprocess, sys, tempfile, os

def check(path):
    with open(path, "r", encoding="utf-8") as f:
        html = f.read()
    # match <script ...>...</script> (non-greedy), capture attrs + body
    blocks = re.findall(r"<script([^>]*)>(.*?)</script>", html, re.S)
    print(f"{path}: {len(blocks)} script blocks")
    failures = 0
    checked = 0
    for i, (attrs, body) in enumerate(blocks):
        if "src=" in attrs:
            continue
        m = re.search(r'type=["\']([^"\']+)["\']', attrs)
        typ = m.group(1) if m else "text/javascript"
        if typ not in ("text/javascript", "module", "text/module", ""):
            continue  # JSON, templates, etc.
        if not body.strip():
            continue
        ext = ".mjs" if typ in ("module", "text/module") else ".js"
        with tempfile.NamedTemporaryFile("w", suffix=ext, delete=False, encoding="utf-8") as tf:
            tf.write(body)
            tmp = tf.name
        try:
            r = subprocess.run(["node", "--check", tmp], capture_output=True, text=True, timeout=60)
            checked += 1
            if r.returncode != 0:
                failures += 1
                # find the block's line number in the original file
                line_no = html[:html.find(body[:80])].count("\n") + 1 if body[:80] in html else "?"
                print(f"  FAIL block {i} (near line {line_no}): {r.stderr.strip()[:300]}")
        finally:
            os.unlink(tmp)
    print(f"  checked {checked} blocks, {failures} failures")
    return failures

total = 0
for p in sys.argv[1:]:
    total += check(p)
print("OK — all script blocks pass" if total == 0 else f"{total} FAILURES")
sys.exit(1 if total else 0)
