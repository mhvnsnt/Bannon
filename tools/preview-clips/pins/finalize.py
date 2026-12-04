#!/usr/bin/env python3
"""Finalize pin previews: copy source-keyed intermediates to pin-keyed
copies (rewriting "move"), assemble, gate-check.

Layout:
  pins/intermediates/      Blender output, SOURCE-keyed (54 files)
  pins/pin-intermediates/  pin-keyed copies (77 files) — assembly input
  previews/                final 2k26_* previews (79 files)

The assembler is pointed ONLY at pins/pin-intermediates/ so no
source-named preview is ever written to previews/ (the batch child
owns the vpw2_/koc2_-named preview files).
"""
import json
import os
import subprocess
import sys

WORK = "/home/hatch/workspace/preview-clips"
sys.path.insert(0, os.path.join(WORK, "pins"))
from pin_utils import gate_check, reuse_intermediate  # noqa: E402


def main():
    src_to_pins = json.load(open(os.path.join(WORK, "pins",
                                              "source-to-pins.json")))
    work = json.load(open(os.path.join(WORK, "pins-worklist.json")))
    solo = {w["pin"]: w.get("solo") for w in work if "source" in w}
    pin_dir = os.path.join(WORK, "pins/pin-intermediates")
    os.makedirs(pin_dir, exist_ok=True)
    # The 2 German pin intermediates were first written to
    # pins/intermediates/ — move them to their proper home.
    for pin in ("2k26_2k26_german_suplex_7",
                "2k26_avalanche_german_suplex_1"):
        src = os.path.join(WORK, "pins/intermediates", pin + ".json")
        dst = os.path.join(pin_dir, pin + ".json")
        if os.path.exists(src) and not os.path.exists(dst):
            os.rename(src, dst)
            print(f"moved {pin} -> pin-intermediates/")
    copied, missing = [], []
    for cid, info in sorted(src_to_pins.items()):
        src = os.path.join(WORK, "pins/intermediates", cid + ".json")
        if not os.path.exists(src):
            missing.append(cid)
            continue
        for pin in info["pins"]:
            dst = os.path.join(pin_dir, pin + ".json")
            if os.path.exists(dst):
                continue
            reuse_intermediate(src, pin, pin_dir)
            copied.append(pin)
    print(f"copied {len(copied)} pin intermediates; "
          f"missing sources: {missing}")
    # Assemble (skips previews that already exist).
    r = subprocess.run(
        [sys.executable, os.path.join(WORK, "export/assemble_preview.py"),
         "--indir", pin_dir, "--outdir", os.path.join(WORK, "previews")],
        capture_output=True, text=True)
    print(r.stdout.strip())
    if r.returncode != 0:
        print(r.stderr)
        sys.exit(1)
    # Gate-check every 2k26_* preview.
    results = {}
    ok_n = 0
    for pin in sorted(solo):
        path = os.path.join(WORK, "previews", pin + ".json")
        if not os.path.exists(path):
            results[pin] = {"ok": False, "problems": ["preview missing"]}
            continue
        ok, probs, info = gate_check(
            path, expect_move=pin,
            expect_receiver=(not solo[pin]) if solo[pin] is not None
            else None)
        results[pin] = {"ok": ok, "problems": probs, "info": info}
        ok_n += 1 if ok else 0
    bad = {p: v for p, v in results.items() if not v["ok"]}
    print(f"GATE: {ok_n}/{len(results)} previews pass")
    for p, v in sorted(bad.items()):
        print(f"  FAIL {p}: {v['problems']}")
    json.dump(results, open(os.path.join(WORK, "pins/logs/finalize.json"),
                            "w"), indent=1)
    if missing or bad:
        sys.exit(1)


if __name__ == "__main__":
    main()
