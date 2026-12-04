#!/usr/bin/env python3
"""Stage the creator renders + switcher PR (arcade handoffs, 2026-11-22).

Builds the LIVE image set (switcher workdir pre-color set + the 111 KoC2-only
full-color overlays from the 2026-11-22 ~04:29 deploy), chunks all 418 JPGs
into base64 text via the retry-lane chunk.py pattern, and splits everything
into <= ~2.5 MB push-files batches (the snapshot-push transport 413s above
~3.5 MB escaped).

Layout (repo-relative, under moveset-creator/app/):
  app.js, index.html                          (live switcher versions)
  data/moveset_priority_209.json              (new)
  portraits/<slug>.jpg.b64.00 + .manifest.json (209)
  headshots/<slug>.jpg.b64.00 + .manifest.json (209)
  portraits/decode-all.py, headshots/decode-all.py
  RENDERS.md                                  (what this is + how to decode)

styles.css is DELIBERATELY NOT included: the live file (30,825 B) carries a
STALE .np-init comment; the repo version at a03bf3ea (30,779 B) already has
the v9.1 fix. No functional difference; the repo copy is correct.

Outputs in this workdir:
  live-images/{portraits,headshots}/  (the reconstructed live JPG set)
  push-staging/                        (chunked + text files, repo layout)
  batch-<name>.paths                   (NUL-delimited repo-relative paths)
  stage-report.json                    (counts, sizes, md5s per batch)
"""
import base64
import hashlib
import json
import os
import shutil
import sys

W = os.path.expanduser("~/workspace/arcade-handoffs-2026-11-22")
SWITCHER_APP = os.path.expanduser("~/workspace/moveset-creator-switcher/app")
KOC2 = os.path.expanduser("~/workspace/creator-koc2-renders")
sys.path.insert(0, W)
from chunk import chunk_file  # noqa: E402  (copied from sweep-binary-retry)

LIVE = os.path.join(W, "live-images")
STAGE = os.path.join(W, "push-staging")
REPO = "moveset-creator/app"
BATCH_MAX = 2_500_000  # escaped bytes budget per push-files call


def md5(path):
    h = hashlib.md5()
    with open(path, "rb") as f:
        for b in iter(lambda: f.read(1 << 20), b""):
            h.update(b)
    return h.hexdigest()


def build_live_set():
    """switcher pre-color set + 111 full-color overlays = the live VM set."""
    dep = json.load(open(os.path.join(KOC2, "deploy_111.json")))
    only111 = dep["koc2_only_111"]
    overlap44 = dep["overlap_44"]
    assert len(only111) == 111 and len(overlap44) == 44
    overlaid = []
    for sub in ("portraits", "headshots"):
        src = os.path.join(SWITCHER_APP, sub)
        dst = os.path.join(LIVE, sub)
        os.makedirs(dst, exist_ok=True)
        for f in sorted(os.listdir(src)):
            if f.endswith(".jpg"):
                shutil.copy2(os.path.join(src, f), os.path.join(dst, f))
        color = os.path.join(KOC2, f"{sub}_color")
        for slug in only111:
            name = f"{slug}.jpg"
            cpath = os.path.join(color, name)
            assert os.path.exists(cpath), f"missing color file {cpath}"
            shutil.copy2(cpath, os.path.join(dst, name))
            overlaid.append(f"{sub}/{name}")
        n = len([f for f in os.listdir(dst) if f.endswith(".jpg")])
        assert n == 209, f"{sub}: expected 209, got {n}"
    # Overlap-44 must NOT have been touched (they keep the VPW2 versions).
    for slug in overlap44:
        for sub in ("portraits", "headshots"):
            a = os.path.join(SWITCHER_APP, sub, f"{slug}.jpg")
            b = os.path.join(LIVE, sub, f"{slug}.jpg")
            assert md5(a) == md5(b), f"overlap file changed: {sub}/{slug}"
    # Overlaid files must differ from the gray originals (else the overlay
    # would be a no-op and the color claim is false).
    changed = 0
    for rel in overlaid:
        if md5(os.path.join(SWITCHER_APP, rel)) != md5(os.path.join(LIVE, rel)):
            changed += 1
    print(f"live set built: 209 portraits + 209 headshots; "
          f"{len(overlaid)} overlaid, {changed} actually changed vs gray")
    assert changed == len(overlaid), "some color overlays are byte-identical to gray"
    return overlaid


def stage_text():
    files = [
        ("app.js", os.path.join(SWITCHER_APP, "app.js")),
        ("index.html", os.path.join(SWITCHER_APP, "index.html")),
        ("data/moveset_priority_209.json",
         os.path.join(SWITCHER_APP, "data/moveset_priority_209.json")),
    ]
    rels = []
    for rel, src in files:
        dst = os.path.join(STAGE, REPO, rel)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        shutil.copy2(src, dst)
        rels.append(f"{REPO}/{rel}")
    # decode-all.py in each image dir + RENDERS.md at the app root.
    for sub in ("portraits", "headshots"):
        dst = os.path.join(STAGE, REPO, sub, "decode-all.py")
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        shutil.copy2(os.path.join(W, "decode-all.py"), dst)
        rels.append(f"{REPO}/{sub}/decode-all.py")
    renders_md = """# Creator renders (portraits + headshots) — chunked storage

The 209 full-body portraits (`portraits/<slug>.jpg`, 300x400) and 209
headshots (`headshots/<slug>.jpg`) are the LIVE creator renders (deployed
2026-11-21 ~16:08; the 111 KoC2-only images re-colored full-color
2026-11-22 ~04:29). 98 are VPW2-textured, 111 are KoC2 full-color.

They are stored here as base64 text because the GitHub connector cannot
push binary files (`create_or_update_file` double-base64-encodes them;
there is no blob API in the MCP catalog; git CLI in a fresh clone is
blocked by the execution-risk flag). Each JPG is one chunk:

- `portraits/<slug>.jpg.b64.00` — base64 (76-col wrapped) of the JPG
- `portraits/<slug>.jpg.manifest.json` — original name, size, SHA-256
- same under `headshots/`

To rebuild: `cd portraits && python3 decode-all.py` (same for headshots).
The script verifies every rebuilt file's SHA-256 against its manifest.

Provenance: KoC2 renders from `~/workspace/creator-koc2-renders/`
(155 GLBs + full-color pipeline); VPW2 renders from
`~/workspace/creator-vpw2-renders/` (re-extracted from the ROM with real
textures; VPW2 wins on the 44 overlap wrestlers). The 111 re-colored
files are listed in `creator-koc2-renders/deploy_111.json`
(`koc2_only_111`).

Do NOT hand-edit a .b64 file — regenerate from the JPG source.
"""
    with open(os.path.join(STAGE, REPO, "RENDERS.md"), "w") as f:
        f.write(renders_md)
    rels.append(f"{REPO}/RENDERS.md")
    return rels


def stage_images():
    rels = []
    for sub in ("portraits", "headshots"):
        for name in sorted(os.listdir(os.path.join(LIVE, sub))):
            if not name.endswith(".jpg"):
                continue
            src = os.path.join(LIVE, sub, name)
            info = chunk_file(src, STAGE, f"{REPO}/{sub}")
            for p in info["pieces"]:
                rels.append(f"{REPO}/{sub}/{p}")
            rels.append(f"{REPO}/{sub}/{name}.manifest.json")
    return rels


def write_batches(text_rels, image_rels):
    """Split into batches <= BATCH_MAX bytes (staged file sizes)."""
    def size(rel):
        return os.path.getsize(os.path.join(STAGE, rel))
    batches = []
    # Text batch first (small).
    batches.append(("text", text_rels))
    # Images: sequential split by cumulative size.
    cur, cur_size = [], 0
    for rel in image_rels:
        s = size(rel)
        if cur and cur_size + s > BATCH_MAX:
            batches.append((f"img-{len(batches)}", cur))
            cur, cur_size = [], 0
        cur.append(rel)
        cur_size += s
    if cur:
        batches.append((f"img-{len(batches)}", cur))
    report = {}
    for name, rels in batches:
        paths_file = os.path.join(W, f"batch-{name}.paths")
        with open(paths_file, "wb") as f:
            for r in rels:
                f.write(r.encode() + b"\x00")
        total = sum(size(r) for r in rels)
        report[name] = {"files": len(rels), "bytes": total,
                        "paths_file": paths_file}
        print(f"batch-{name}: {len(rels)} files, {total} bytes")
    return report


def main():
    overlaid = build_live_set()
    text_rels = stage_text()
    image_rels = stage_images()
    print(f"staged: {len(text_rels)} text + {len(image_rels)} image files")
    report = write_batches(text_rels, image_rels)
    # Combined md5 of the live set (compare with the VM when SSH lands).
    h = hashlib.md5()
    for sub in ("portraits", "headshots"):
        for name in sorted(os.listdir(os.path.join(LIVE, sub))):
            if name.endswith(".jpg"):
                h.update(md5(os.path.join(LIVE, sub, name)).encode())
    combined = h.hexdigest()
    # The exact form the VM check computes: run the SAME pipeline locally.
    import subprocess
    vmform = subprocess.run(
        "find portraits headshots -type f | sort | xargs md5sum | md5sum",
        shell=True, cwd=LIVE, capture_output=True, text=True).stdout.split()[0]
    print(f"live-set combined md5 (per-file list): {combined}")
    print(f"live-set md5 in VM form (md5sum output piped to md5): {vmform}")
    with open(os.path.join(W, "stage-report.json"), "w") as f:
        json.dump({"batches": report, "overlaid_111": len(overlaid),
                   "live_combined_md5": combined, "live_vmform_md5": vmform,
                   "app_js_md5": md5(os.path.join(SWITCHER_APP, "app.js")),
                   "index_md5": md5(os.path.join(SWITCHER_APP, "index.html")),
                   "priority_md5": md5(os.path.join(
                       SWITCHER_APP, "data/moveset_priority_209.json"))},
                  f, indent=1)
    print("stage-report.json written")


if __name__ == "__main__":
    main()
