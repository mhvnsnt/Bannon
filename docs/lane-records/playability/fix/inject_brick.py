#!/usr/bin/env python3
"""Inject the BANNON_PLAYABILITY brick (TWO halves) into both Bannon HTML files.
  EARLY half (bannon_playability_early.js): right after the fflate vendor script
    tag — the same anchor the load gate's early half uses in the live file.
    Present in both .html (line ~549) and .src.html (line ~502).
  LATE half (bannon_playability_late.js): before </html> (the old end-brick spot).
Run from a clean checkout (git checkout -- the HTML files first) — asserts neither
half is already present.
"""
import sys

EARLY = "/home/hatch/workspace/bannon-playability/fix/bannon_playability_early.js"
LATE = "/home/hatch/workspace/bannon-playability/fix/bannon_playability_late.js"
FILES = [
    "/home/hatch/workspace/bannon-upgrade/BANNON_v150.html",
    "/home/hatch/workspace/bannon-upgrade/BANNON_v150.src.html",
]
ANCHOR = '<script src="assets/vendor/fflate.min.js"></script>'
SKEL_ANCHOR = """<script>if(typeof THREE!=='undefined'&&!THREE.GLTFLoader){document.write('<script src="https://unpkg.com/three@0.128.0/examples/js/loaders/GLTFLoader.js"><\\/script>');}</script>"""
SKEL_BLOCK = """<!-- SkeletonUtils (three r128, MIT, vendored — same treatment as GLTFLoader) — the parse cache
     clones skinned GLBs through it. Without it the cache stays off and loads behave as before. -->
<script src="assets/vendor/SkeletonUtils.js"></script>
<script>if(typeof THREE!=='undefined'&&!THREE.SkeletonUtils){document.write('<script src="https://cdn.jsdelivr.net/npm/three@0.128.0/examples/js/utils/SkeletonUtils.js"><\\/script>');}</script>
<script>if(typeof THREE!=='undefined'&&!THREE.SkeletonUtils){document.write('<script src="https://unpkg.com/three@0.128.0/examples/js/utils/SkeletonUtils.js"><\\/script>');}</script>
"""

with open(EARLY, "r", encoding="utf-8") as f:
    early = f.read()
with open(LATE, "r", encoding="utf-8") as f:
    late = f.read()
assert "BANNON_PLAYABILITY (early half)" in early
assert "BANNON_PLAYABILITY (late half)" in late
early_block = "<script>\n" + early + "\n</script>\n"
late_block = "<script>\n" + late + "\n</script>\n\n"

for path in FILES:
    with open(path, "r", encoding="utf-8") as f:
        content = f.read()
    assert "BANNON_PLAYABILITY" not in content, f"{path}: already injected (reset first)"
    assert "SkeletonUtils" not in content, f"{path}: SkeletonUtils already present (reset first)"
    # SkeletonUtils tags after the GLTFLoader CDN fallbacks (cache dependency)
    idx = content.find(SKEL_ANCHOR)
    assert idx >= 0, f"{path}: SkeletonUtils anchor not found"
    end = idx + len(SKEL_ANCHOR)
    nl = content.find("\n", end)
    assert nl >= 0
    content = content[:nl + 1] + SKEL_BLOCK + content[nl + 1:]
    # early half after the fflate tag
    idx = content.find(ANCHOR)
    assert idx >= 0, f"{path}: anchor not found: {ANCHOR}"
    end = idx + len(ANCHOR)
    # insert after the anchor line's newline
    nl = content.find("\n", end)
    assert nl >= 0
    content = content[:nl + 1] + early_block + content[nl + 1:]
    # late half before </html>
    assert content.rstrip().endswith("</html>"), f"{path}: does not end with </html>"
    idx = content.rfind("</html>")
    content = content[:idx] + late_block + content[idx:]
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)
    print(f"injected into {path} (early +{len(early_block)}, late +{len(late_block)})")
print("OK")
