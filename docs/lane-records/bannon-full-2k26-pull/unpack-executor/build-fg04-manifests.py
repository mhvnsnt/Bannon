#!/usr/bin/env python3
"""build-fg04-manifests.py — prepare the fg-04 repo push (lane k).

Runs ON the Oracle VM after fg04-extract.sh completes. Steps:
  1. Split WWE2K26_x64.exe into 25,000,000-byte pieces under
     /data/2k/extracted/fg04-pieces/ (29 pieces; verify by reassembly
     sha256 against the fg04 catalog).
  2. Extract DenuvOwO_SRC_V4.rar with unrar into /data/2k/extracted/fg04-src/
     (verify with `unrar t` first; fallback: push the .rar only).
  3. Build push manifests (Bannon + WWE-2k-repo) for push_vm.py:
     - commit 1: decodable data -> assets/reference/wwe2k26/fg04/
       (steam_settings/* incl. achievement jpgs, .ini/.txt/.nfo, 0.sfv,
       DenuvOwO source, fg04 catalog + manifest)
     - commit 2: exe pieces -> 2k26-raw/extracted/fg04/ + MANIFEST.fg04.tsv
       + reassemble note; the .rar itself as a raw mirror file.
  DLLs/drivers/other exes are NOT pushed (task scope: decodable data +
  the exe); they stay staged on the VM at /data/2k/extracted/fg04/.

Usage: python3 build-fg04-manifests.py
Writes: /data/2k/extracted/manifest-fg04-bannon.json,
        /data/2k/extracted/manifest-fg04-wwe.json,
        /data/2k/extracted/pr-k-fg04.md, MANIFEST.fg04.tsv
"""
import hashlib
import json
import os
import subprocess
import sys

EXTRACTED = "/data/2k/extracted"
FG04 = os.path.join(EXTRACTED, "fg04")
PIECES = os.path.join(EXTRACTED, "fg04-pieces")
SRC = os.path.join(EXTRACTED, "fg04-src")
PIECE_SIZE = 25_000_000

EXE = "WWE2K26_x64.exe"
RAR = "DenuvOwO_SRC_V4.rar"


def sha256_of(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def main():
    man = json.load(open(os.path.join(EXTRACTED, "fg04-manifest.json")))
    by_path = {e["path"]: e for e in man["entries"]}
    exe_info = by_path[EXE]
    exe_path = os.path.join(FG04, EXE)
    assert os.path.getsize(exe_path) == exe_info["size"], "exe size mismatch"
    assert sha256_of(exe_path) == exe_info["sha256"], "exe sha mismatch"
    print(f"exe verified: {exe_info['size']} B sha256 {exe_info['sha256'][:16]}...")

    # ---- 1. split exe ----
    os.makedirs(PIECES, exist_ok=True)
    n_pieces = (exe_info["size"] + PIECE_SIZE - 1) // PIECE_SIZE
    piece_files = []
    for i in range(n_pieces):
        p = os.path.join(PIECES, f"{EXE}.part{i:03d}")
        piece_files.append(p)
    need_split = any(not os.path.exists(p) for p in piece_files)
    if need_split:
        print(f"splitting exe into {n_pieces} x {PIECE_SIZE} B pieces...")
        with open(exe_path, "rb") as f:
            for i, p in enumerate(piece_files):
                with open(p, "wb") as out:
                    out.write(f.read(PIECE_SIZE))
        # verify reassembly
        h = hashlib.sha256()
        for p in piece_files:
            with open(p, "rb") as f:
                for chunk in iter(lambda: f.read(1 << 20), b""):
                    h.update(chunk)
        assert h.hexdigest() == exe_info["sha256"], "reassembly sha mismatch"
        print("split verified by reassembly sha256")
    else:
        print(f"pieces already present ({n_pieces})")

    # ---- 2. extract DenuvOwO source ----
    rar_path = os.path.join(FG04, RAR)
    src_files = []
    if os.path.exists(rar_path):
        t = subprocess.run(["unrar", "t", rar_path],
                           capture_output=True, text=True)
        if t.returncode == 0 and "All OK" in t.stdout:
            os.makedirs(SRC, exist_ok=True)
            r = subprocess.run(["unrar", "x", "-o+", rar_path, SRC + "/"],
                               capture_output=True, text=True)
            if r.returncode == 0:
                for root, _, names in os.walk(SRC):
                    for n in names:
                        src_files.append(os.path.join(root, n))
                print(f"DenuvOwO source extracted: {len(src_files)} files")
            else:
                print("WARNING: unrar x failed; pushing the .rar only")
        else:
            print("WARNING: unrar t failed; pushing the .rar only")
    else:
        print("WARNING: DenuvOwO rar missing from extract")

    # ---- 3. build file lists ----
    # decodable data -> assets/reference/wwe2k26/fg04/
    decoded = []
    for rel in sorted(by_path):
        if rel == EXE or rel == RAR:
            continue
        # skip binaries: DLLs, drivers, other exes, .bin/.owo/.sys/.com
        low = rel.lower()
        if low.endswith((".dll", ".bin", ".owo", ".sys", ".com", ".exe")):
            continue
        decoded.append((os.path.join(FG04, rel),
                        "assets/reference/wwe2k26/fg04/" + rel.replace("\\", "/")))
    # DenuvOwO source files
    for f in sorted(src_files):
        rel = os.path.relpath(f, SRC)
        decoded.append((f, "assets/reference/wwe2k26/fg04/DenuvOwO_SRC_V4/" + rel))
    # catalog + manifest
    decoded.append((os.path.join(EXTRACTED, "fg04-catalog.tsv"),
                    "assets/reference/wwe2k26/fg04/fg04-catalog.tsv"))
    decoded.append((os.path.join(EXTRACTED, "fg04-manifest.json"),
                    "assets/reference/wwe2k26/fg04/fg04-manifest.json"))

    # raw mirror: exe pieces + rar + manifest tsv
    manifest_lines = [
        "# fg-04 raw files — WWE 2K26 FitGirl v1.06 (lane k, 2026-11-22)",
        "# exe split into 25,000,000-byte pieces; reassemble with: cat WWE2K26_x64.exe.part* > WWE2K26_x64.exe",
        "# Columns: repo_path<TAB>size_bytes<TAB>sha256",
        f"2k26-raw/extracted/fg04/{EXE}\t{exe_info['size']}\t{exe_info['sha256']}",
    ]
    raw = []
    for i, p in enumerate(piece_files):
        raw.append((p, f"2k26-raw/extracted/fg04/{EXE}.part{i:03d}"))
        manifest_lines.append(
            f"2k26-raw/extracted/fg04/{EXE}.part{i:03d}\t{os.path.getsize(p)}\t{sha256_of(p)}")
    if os.path.exists(rar_path):
        raw.append((rar_path, f"2k26-raw/extracted/fg04/{RAR}"))
        manifest_lines.append(
            f"2k26-raw/extracted/fg04/{RAR}\t{os.path.getsize(rar_path)}\t{sha256_of(rar_path)}")
    manifest_tsv = os.path.join(EXTRACTED, "MANIFEST.fg04.tsv")
    open(manifest_tsv, "w").write("\n".join(manifest_lines) + "\n")
    raw.append((manifest_tsv, "2k26-raw/extracted/fg04/MANIFEST.fg04.tsv"))

    print(f"decoded files: {len(decoded)}; raw files: {len(raw)}")

    pr_body = f"""2K26 fg-04 launcher layer (lane k)

Extracted from fg-04.bin (WWE 2K26 [FitGirl HV Repack] v1.06) on
bannon-oracle-vm with the proven Wine+FreeArc toolchain. All 166 files
verified (784,665,539 B total; catalog in assets/reference/wwe2k26/fg04/).

- WWE2K26_x64.exe (708,933,592 B, sha256 {exe_info['sha256']}) in
  {n_pieces} x 25 MB pieces under 2k26-raw/extracted/fg04/ — reassemble
  with `cat WWE2K26_x64.exe.part* > WWE2K26_x64.exe` (sha256 in
  MANIFEST.fg04.tsv).
- DenuvOwO bypass source (extracted from DenuvOwO_SRC_V4.rar, {len(src_files)} files)
  + the .rar itself as a raw mirror.
- coldclient configs: steam_settings/ (configs, achievements.json,
  items.json, achievement images), ColdClientLoader.ini, DenuvOwO.ini,
  DenuvOwO.nfo, 0.sfv.
- DLLs/drivers/other binaries NOT pushed (task scope); staged on the VM
  at /data/2k/extracted/fg04/.

Part of Mars's 100% unpack order (2026-11-22). Same files land in
WWE-2k-repo under the same paths (two-repo order).
"""
    open(os.path.join(EXTRACTED, "pr-k-fg04.md"), "w").write(pr_body)

    commit_msg = f"""2K26 fg-04 launcher layer: exe + decodable data (lane k)

fg-04.bin extracted (166 files, 784,665,539 B, all sha256-verified).
WWE2K26_x64.exe {exe_info['size']} B sha256 {exe_info['sha256']} in
{n_pieces} x 25 MB pieces (2k26-raw/extracted/fg04/). Decodable data
(DenuvOwO source, coldclient configs, achievements/items json, .ini,
0.sfv, catalogs) under assets/reference/wwe2k26/fg04/.
Part of Mars's 100% unpack order (2026-11-22)."""

    def build_manifest(branch, base, ckpt):
        return {
            "branch": branch, "base": base, "checkpoint": ckpt, "workers": 4,
            "commits": [
                {"message": commit_msg,
                 "files": [{"local": l, "repo": r} for l, r in decoded + raw]},
            ],
            "pr": {"title": "2K26 fg-04 launcher layer: exe + decodable data (lane k)",
                   "body_file": os.path.join(EXTRACTED, "pr-k-fg04.md")},
        }

    json.dump(build_manifest("muse/k-fg04-launcher", "muse/web-upgrade",
                             os.path.join(EXTRACTED, "push-k-fg04-bannon.json")),
              open(os.path.join(EXTRACTED, "manifest-fg04-bannon.json"), "w"), indent=1)
    json.dump(build_manifest("muse/k-fg04-launcher", "main",
                             os.path.join(EXTRACTED, "push-k-fg04-wwe.json")),
              open(os.path.join(EXTRACTED, "manifest-fg04-wwe.json"), "w"), indent=1)
    print("manifests written: manifest-fg04-bannon.json, manifest-fg04-wwe.json")


if __name__ == "__main__":
    main()
