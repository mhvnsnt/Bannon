#!/usr/bin/env python3
"""Build the PR tree for muse/body-morph-unlock.

Starts from api_tree/ (fresh web-upgrade files fetched via the API) and
applies the lane's edits:
  1. Cap lift: copy the 3 edited TS/TSX files from the local clone
     (verified: web-upgrade == clone HEAD for these files, untouched by
     merges, so the clone's edited copies apply cleanly).
  2. model_sources.json: append the MELISSA_KENNEDY character entry
     (surgical text insert — the file is NOT re-dumped, its key order
     varies by entry and a dump would reorder the whole file).
  3. Both HTMLs: insert the MELISSA_KENNEDY CHAR_MODEL_DEFAULTS row after
     EDWIN_KENNEDY + append the BANNON_BODY_MORPHS brick at EOF
     (byte-identical in both, per the PR #210/#257 append pattern).

Verifies every edit afterwards. Idempotent: refuses to double-insert.
Usage: python3 build_api_tree.py
"""
import json
import os
import shutil
import sys

WORK = os.path.dirname(os.path.abspath(__file__))
TREE = os.path.join(WORK, "api_tree")
CLONE = os.path.expanduser("~/workspace/bannon-upgrade")
BRICK = os.path.join(WORK, "BANNON_BODY_MORPHS.html")
BRICK_MARKER = "<!-- BANNON · BODY MORPHS"

MELISSA_ROW = """  // MELISSA KENNEDY — Stephanie McMahon 2002 body-morphed toward Chyna (Body_Chyna @ 0.5, face stays Stephanie's). The BANNON_BODY_MORPHS brick drives the blend; the GLB's default weight is 0.5.
  MELISSA_KENNEDY:{url:'assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb',name:'MELISSA KENNEDY · Stephanie→Chyna Blend'},
"""

MELISSA_ENTRY = """    {
      "archetype": "technician",
      "astrology": null,
      "attires": {
        "entrance1": {
          "glb": "assets/models/2k26/melissa_kennedy/melissa_kennedy_hairswap.glb",
          "label": "Chyna Hair"
        },
        "ring1": {
          "glb": "assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb",
          "label": "Stephanie→Chyna Blend"
        }
      },
      "bio": "Melissa Kennedy — Mars's book character (Stephanie McMahon + Chyna blend, Book 6; Corporate Structure). NOT a third character: Stephanie McMahon 2002 body-morphed toward Chyna (Body_Chyna morph target @ 0.5, face stays Stephanie's). JOEMASHUPS 2K26 mods. Numbers not computed.",
      "canon_name": "Melissa Kennedy",
      "default_model": "assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb",
      "faction": "Corporate Structure",
      "key": "MELISSA_KENNEDY",
      "label": "The Heiress Authority",
      "legacy_default": null,
      "model_sources": [
        {
          "attire": "Stephanie→Chyna Blend",
          "game": "WWE 2K26 (JOEMASHUPS mod, body-morph blend)",
          "glb": "assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb",
          "measured_height_m": 1.926,
          "rig": "398-joint 2K26 (native)",
          "rigged": true,
          "scale": 1.0,
          "status": "rigged"
        },
        {
          "attire": "Chyna Hair",
          "game": "WWE 2K26 (JOEMASHUPS mod, body-morph blend + hair swap)",
          "glb": "assets/models/2k26/melissa_kennedy/melissa_kennedy_hairswap.glb",
          "measured_height_m": 1.926,
          "rig": "398-joint 2K26 (native)",
          "rigged": true,
          "scale": 1.0,
          "status": "rigged"
        }
      ],
      "name": "Stephanie McMahon / Chyna (blend)",
      "numerology": null,
      "parts": [],
      "proc": {
        "accent": 12632304,
        "attire": "LONG_TIGHTS",
        "body": {
          "fat": 0.2,
          "musc": 0.42
        },
        "col": 2750264,
        "hair": "PONYTAIL",
        "skin": 14869266
      },
      "status": "canon",
      "target_height_m": 1.926,
      "target_height_source": "measured from the blend GLB itself (bind pose)"
    }"""


def fail(msg):
    print("FAIL: " + msg)
    sys.exit(1)


def main():
    # 1. Cap-lift files (clone's edited copies; base verified identical).
    for f in ("src/data/layers.ts",
              "src/components/wwe2k/K2Counters.tsx",
              "src/components/wwe2k/AttireScreen.tsx"):
        src = os.path.join(CLONE, f)
        dst = os.path.join(TREE, f)
        shutil.copyfile(src, dst)
        print(f"  copied {f} (cap lift)")

    # 2. model_sources.json — surgical append of the MELISSA entry.
    ms_path = os.path.join(TREE, "src/data/model_sources.json")
    text = open(ms_path, encoding="utf-8").read()
    if '"MELISSA_KENNEDY"' in text:
        fail("model_sources.json already has MELISSA_KENNEDY (double-run?)")
    before = len(json.loads(text)["characters"])
    anchor = '\n  ],\n  "version": 1\n}'
    if anchor not in text:
        fail("model_sources.json tail anchor not found")
    text = text.replace(anchor, ",\n" + MELISSA_ENTRY + anchor, 1)
    open(ms_path, "w", encoding="utf-8").write(text)
    d = json.loads(text)
    keys = [c["key"] for c in d["characters"]]
    assert keys[-1] == "MELISSA_KENNEDY", keys[-1]
    assert len(keys) == before + 1, (before, len(keys))
    print(f"  model_sources.json: MELISSA_KENNEDY appended ({before} -> {len(keys)} characters)")

    # 3. HTMLs: CHAR_MODEL_DEFAULTS row + brick append.
    brick = open(BRICK, encoding="utf-8").read()
    assert brick.startswith(BRICK_MARKER), "brick marker mismatch"
    edwin_anchor = ("  EDWIN_KENNEDY:{url:'assets/characters/edwin_kennedy/"
                    "edwin_kennedy_attire02.glb',name:'EDWIN J. KENNEDY · Mustached Mogul'},\n")
    for eng in ("BANNON_v150.html", "BANNON_v150.src.html"):
        p = os.path.join(TREE, eng)
        t = open(p, encoding="utf-8", errors="surrogateescape").read()
        if "MELISSA_KENNEDY:{url:" in t:
            fail(f"{eng} already has the MELISSA row (double-run?)")
        if BRICK_MARKER in t:
            fail(f"{eng} already has the brick (double-run?)")
        if edwin_anchor not in t:
            fail(f"{eng}: EDWIN_KENNEDY anchor not found")
        t = t.replace(edwin_anchor, edwin_anchor + MELISSA_ROW, 1)
        if not t.endswith("\n"):
            t += "\n"
        t += brick
        if not brick.endswith("\n"):
            t += "\n"
        open(p, "w", encoding="utf-8", errors="surrogateescape").write(t)
        # verify
        t2 = open(p, encoding="utf-8", errors="surrogateescape").read()
        assert t2.count("MELISSA_KENNEDY:{url:") == 1, eng
        assert t2.count(BRICK_MARKER) == 1, eng
        print(f"  {eng}: MELISSA row + brick appended ({len(t2)} bytes)")

    print("API TREE BUILT — verify with: git diff --stat equivalent + node --check on the brick script")


if __name__ == "__main__":
    main()
