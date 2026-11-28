#!/usr/bin/env python3
"""Lane (b)5 — RAR post-pass + full verification for the archive.org packs.

RUN ONLY AFTER pull_packs.py has finished (it rewrites the whole manifest
after every pack; editing the manifest mid-run gets clobbered).

1. Re-lists any manifest-OK RAR pack whose inventory is empty (pack19 was
   checkpointed OK by (b)4's run with 0 entries — the old unrar parser
   returned nothing). Uses `7z l -slt` (handles RAR4+RAR5).
2. Re-verifies EVERY manifest-OK pack on disk: exact size + sha256 vs the
   manifest, plus a fresh integrity test.
3. Writes packs-verified.json (per-pack verification record) + updates
   packs-manifest.json in place for re-listed packs only.

Usage: list_rar_postpass.py
"""
import hashlib
import json
import os
import shutil
import subprocess
import sys

W = os.path.dirname(os.path.abspath(__file__))
MANIFEST = os.path.join(W, "packs", "packs-manifest.json")
LISTINGS = os.path.join(W, "packs", "listings")
OUT = os.path.join(W, "packs", "packs-verified.json")


def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def list_7z_slt(path):
    p = subprocess.run(["7z", "l", "-slt", path],
                       capture_output=True, text=True)
    if p.returncode != 0:
        return None, f"7z l failed: {p.stderr[:300]}"
    entries = []
    name = size = None
    archive_base = os.path.basename(path)
    for line in p.stdout.splitlines():
        if line.startswith("Path = "):
            name = line[7:]
        elif line.startswith("Size = "):
            try:
                size = int(line[7:])
            except ValueError:
                size = 0
        elif line.strip() == "" and name is not None:
            # Skip the archive-header block: its Path is the path
            # argument passed to 7z (absolute), or the bare archive
            # name — otherwise entry counts inflate by 1 vs the hunt.
            if name != path and name != archive_base:
                entries.append((name, size or 0))
            name = size = None
    return entries, None


def test_archive(path):
    low = path.lower()
    if low.endswith(".zip"):
        p = subprocess.run(["unzip", "-t", path],
                           capture_output=True, text=True)
    elif low.endswith(".rar"):
        # unrar first: p7zip 16.02 `7z t` fails RAR5 with
        # "Unsupported Method" (tool limitation, not corruption).
        if shutil.which("unrar"):
            p = subprocess.run(["unrar", "t", path],
                               capture_output=True, text=True)
        else:
            p = subprocess.run(["7z", "t", path],
                               capture_output=True, text=True)
    elif low.endswith(".7z"):
        p = subprocess.run(["7z", "t", path],
                           capture_output=True, text=True)
    else:
        return False
    return p.returncode == 0


def main():
    manifest = json.load(open(MANIFEST))
    verified = {}
    relisted = []
    for key in sorted(manifest):
        rec = manifest[key]
        path = rec.get("staged_path", "")
        v = {"pack": rec["pack"], "identifier": rec["identifier"],
             "file": rec["file"], "manifest_status": rec.get("status")}
        if rec.get("status") != "OK":
            v["verified"] = False
            v["reason"] = f"manifest status {rec.get('status')}"
            verified[key] = v
            print(f"[{rec['pack']}] {rec['identifier']}: SKIP "
                  f"(manifest {rec.get('status')})", flush=True)
            continue
        if not os.path.exists(path):
            v["verified"] = False
            v["reason"] = "file missing on disk"
            verified[key] = v
            print(f"[{rec['pack']}] {rec['identifier']}: MISSING",
                  flush=True)
            continue
        size = os.path.getsize(path)
        sha = sha256_file(path)
        v["size_on_disk"] = size
        v["size_match"] = (size == rec.get("size") == rec.get("metadata_size"))
        v["sha256"] = sha
        v["sha_match"] = (sha == rec.get("sha256"))
        v["integrity_test"] = test_archive(path)
        # Re-list EVERY RAR pack: pack19 was checkpointed with 0 entries
        # by (b)4's run, and pass 2's RAR counts are +1 (the archive
        # header block slipped past the first skip fix). 7z -slt is
        # the source of truth; overwrite entries/mcds + drop stale notes.
        if path.lower().endswith(".rar"):
            entries, err = list_7z_slt(path)
            if entries is None:
                v["relist"] = f"FAILED: {err}"
            else:
                mcds = [(n, s) for n, s in entries
                        if n.lower().endswith(".mcd")]
                with open(os.path.join(
                        LISTINGS,
                        f"pack{rec['pack']:02d}-{rec['identifier']}.txt"),
                        "w") as f:
                    for n, s in entries:
                        f.write(f"{s}\t{n}\n")
                rec["entries"] = len(entries)
                rec["mcds"] = [{"path": n, "size": s} for n, s in mcds]
                rec["mcd_count"] = len(mcds)
                rec.pop("entry_count_note", None)
                rec.pop("mcd_count_note", None)
                rec["relisted_by"] = "list_rar_postpass.py"
                v["relist"] = (f"OK: {len(entries)} entries, "
                               f"{len(mcds)} .mcds")
                relisted.append(key)
        v["verified"] = bool(v["size_match"] and v["sha_match"]
                             and v["integrity_test"])
        verified[key] = v
        print(f"[{rec['pack']}] {rec['identifier']}: "
              f"{'VERIFIED' if v['verified'] else 'FAIL'} "
              f"size_match={v['size_match']} sha_match={v['sha_match']} "
              f"integrity={v['integrity_test']}"
              + (f" relist: {v['relist']}" if "relist" in v else ""),
              flush=True)
    json.dump(manifest, open(MANIFEST, "w"), indent=1)
    json.dump(verified, open(OUT, "w"), indent=1)
    n_ok = sum(1 for v in verified.values() if v["verified"])
    print(f"\nVERIFIED: {n_ok}/{len(verified)} packs; "
          f"re-listed: {relisted or 'none'}")
    sys.exit(0 if n_ok == len(verified) else 1)


if __name__ == "__main__":
    main()
