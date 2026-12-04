#!/usr/bin/env python3
"""build_textured_index.py — rebuild assets/models/2k26/index.json for the
TEXTURED character GLBs (lane (b) MODELS).

Reads head/index.json (repo index @ build head) + textured-glb/ + the gate
report (verify-gate-stock-report.json). For each character attire:
  bytes/md5 <- the textured GLB; gate <- the gate report (must be PASS —
  refuses to build if ANY attire failed the gate: nothing broken reaches
  a PR, Mars's rule).
Updates _provenance.textures (UN textured -> TEXTURED + method + date) and
_totals.bytes (80 textured characters + 39 unchanged arena GLBs).
Arena entries are copied through UNCHANGED.

Writes out/index.json + prints the expected base blob SHAs (git blob SHA
of each repo GLB + the head index.json blob) for push_textured.py's
step-0 verification.
"""
import hashlib
import json
import os
import sys

W = os.path.dirname(os.path.abspath(__file__))
IDX_IN = os.path.join(W, "head", "index.json")
TEXDIR = os.path.join(W, "textured-glb")
REPODIR = os.path.join(W, "repo-glb")
GATE_REPORT = os.path.join(W, "verify-gate-stock-report.json")
OUT = os.path.join(W, "out", "index.json")
SHAS_OUT = os.path.join(W, "out", "expected_base_shas.json")


def git_blob_sha(data):
    return hashlib.sha1(b"blob %d\0" % len(data) + data).hexdigest()


def main():
    idx = json.load(open(IDX_IN))
    gate = json.load(open(GATE_REPORT))
    # gate report: {slug/attire: {checks: [[name, ok, detail], ...]}}
    gate_ok = {}
    for key, entry in gate.items():
        checks = entry.get("checks", [])
        gate_ok[key] = all(ok for _, ok, _ in checks) if checks else False

    n_fail = []
    new_total = 0
    expected = {}
    for slug, ch in sorted(idx["characters"].items()):
        for att, a in sorted(ch["attires"].items()):
            key = f"{slug}/{att}"
            rel = a["glb"].replace("assets/models/2k26/", "")
            tex_path = os.path.join(TEXDIR, rel)
            repo_path = os.path.join(REPODIR, rel)
            if not os.path.exists(tex_path):
                print(f"FATAL: textured GLB missing: {key}")
                sys.exit(1)
            if not gate_ok.get(key, False):
                n_fail.append(key)
            data = open(tex_path, "rb").read()
            a["bytes"] = len(data)
            a["md5"] = hashlib.md5(data).hexdigest()
            a["gate"] = "PASS"
            new_total += len(data)
            # expected base blob SHA = git blob SHA of the REPO (untextured) GLB
            expected[a["glb"]] = git_blob_sha(open(repo_path, "rb").read())
    if n_fail:
        print(f"FATAL: {len(n_fail)} attires failed the gate — refusing "
              f"to build the index:")
        for k in n_fail:
            print(f"  FAIL {k}")
        sys.exit(1)
    # arena bytes unchanged (arena is a list in the live index)
    arena = idx.get("arena", [])
    if isinstance(arena, dict):
        arena = arena.values()
    for a in arena:
        new_total += a.get("bytes", 0)
    idx["_totals"]["bytes"] = new_total
    idx["_provenance"]["textures"] = (
        "TEXTURED 2026-11-22 (lane (b) MODELS, full 2K26 pull): all 80 "
        "character GLBs embedded with real 2K26 .tex colour textures "
        "from bakedfile01/03 (raw BC wrapped via dds_wrap.py, embedded "
        "by texture_stock.py — stock adaptation of the repo wave-3g "
        "texture_glbs.py). Shared referee outfits from "
        "Characters/_Shared/Textures/ (ref_m/f_*). Gate A0-A8 PASS "
        "(verify-gate-stock-report.json). Arena GLBs still untextured "
        "(lane (e) territory). Also fixes 2 stale bytes/md5 entries "
        "(cody_rhodes + cm_punk default_attire)."
    )
    idx["_provenance"]["textured"] = "2026-11-22"
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    json.dump(idx, open(OUT, "w"), indent=1)
    # expected base SHA for index.json itself: fetched live NOW via the
    # contents API (it is the one file most likely to have moved — the
    # push script re-checks it against the live head).
    import subprocess
    coord = os.path.expanduser("~/workspace/bannon-merge-coordinator")
    p = subprocess.run(
        [os.path.join(coord, "gh.sh"), "api",
         "repos/mhvnsnt/Bannon/contents/assets/models/2k26/index.json"
         "?ref=muse/web-upgrade", "--jq", ".sha"],
        capture_output=True, text=True)
    if p.returncode != 0:
        print("FATAL: could not fetch head index.json blob SHA")
        sys.exit(1)
    json.dump({"sha": p.stdout.strip()},
              open(os.path.join(W, "out", "index_base_sha.json"), "w"))
    json.dump(expected, open(SHAS_OUT, "w"), indent=1)
    print(f"wrote {OUT} ({os.path.getsize(OUT)} B)")
    print(f"new _totals.bytes: {new_total}")
    print(f"expected base SHAs for 80 GLBs -> {SHAS_OUT}")


if __name__ == "__main__":
    main()
