#!/usr/bin/env python3
"""Apply the #264-form bonemap guard to a fresh gen_model_wiring.py copy.

The guard text is VERBATIM identical to PR #302's (Locomotive perfected),
which hit the same crash independently — whichever PR merges first, the
other rebases clean on this hunk. Run after every api_tree re-fetch, before
the generator: the base generator crashes on current HTMLs (the Spine2 row
already carries 'Chest' AND 'J_Chest' from PR #264's merged 2K bone map).

Usage: python3 apply_bonemap_guard.py [path-to-gen_model_wiring.py]
"""
import sys

GUARD = """    # #264 form: PR #264 merged the 2K bone map, so the Spine2 row
    # already carries 'Chest' AND 'J_Chest' — the Chest addition is
    # satisfied; do not re-add or assert.
    new264 = "[['mixamorigSpine2','Spine2','spine_03','Chest','J_Chest'], 'spineMid','chest'],"
    if new264 in text:
        log.append('bonemap: already applied (#264 form)')
        return text
"""

ANCHOR = """    if new in text:
        log.append('bonemap: already applied')
        return text
    assert text.count(old) == 1, 'BONE_MAP_EXACT Spine2 row count != 1 (%d)' % text.count(old)"""


def main():
    path = sys.argv[1] if len(sys.argv) > 1 else (
        "api_tree_new/tools/models/gen_model_wiring.py")
    text = open(path, encoding="utf-8").read()
    if "already applied (#264 form)" in text:
        print("bonemap guard already present")
        return
    assert text.count(ANCHOR) == 1, "bonemap anchor not found"
    replacement = """    if new in text:
        log.append('bonemap: already applied')
        return text
""" + GUARD + """    assert text.count(old) == 1, 'BONE_MAP_EXACT Spine2 row count != 1 (%d)' % text.count(old)"""
    open(path, "w", encoding="utf-8").write(
        text.replace(ANCHOR, replacement, 1))
    print("bonemap guard applied (verbatim #302 form)")


if __name__ == "__main__":
    main()
