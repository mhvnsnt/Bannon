#!/usr/bin/env python3
"""Lane (b)4 — pull the 22 remaining archive.org 2K26 mod packs.

Source: ~/workspace/2k26-preextracted-hunt/REPORT.md Find 1 + web-hunt.md
(identifiers, filenames, entry counts, .mcd counts — all Range-verified
by the hunt lane). Packs #1 Goldust + #12 Garcia are already in hand
(downloads/web/) and are NOT re-downloaded.

Order: JOEMASHUPS + era attires first, then the rest (stock base models),
Grix All In '18 (nested RAR) last.

Download: curl -sSL --fail -C - (archive.org 302s to ia*.us.archive.org;
-L is required or curl saves a 0-byte file). Staged in the hunt workdir
downloads/web/ alongside the 2 in-hand packs.

Verification per pack (no full extraction — test + list only):
  - exact byte size vs archive.org metadata API
  - archive integrity test (unzip -t / 7z t / unrar t)
  - entry count + .mcd inventory vs the hunt's Range listings
  - sha256 recorded in packs-manifest.json
Resumable: packs already downloaded + verified are skipped.
Grix All In '18: the outer RAR is extracted to a temp dir ONLY to list
the inner RAR, then the temp dir is deleted (222 MB transient).

Usage: pull_packs.py [--only N ...]   (N = pack number from the report)
Writes: packs-manifest.json + listings/<pack>.txt in the models workdir.
"""
import hashlib
import json
import os
import shutil
import subprocess
import sys
import traceback
import urllib.parse
import urllib.request

W = os.path.dirname(os.path.abspath(__file__))
HUNT = os.path.expanduser("~/workspace/2k26-preextracted-hunt")
STAGE = os.path.join(HUNT, "downloads", "web")
LISTINGS = os.path.join(W, "packs", "listings")
MANIFEST = os.path.join(W, "packs", "packs-manifest.json")

# (num, identifier, filename, expected_entries, expected_mcds, tag)
PACKS = [
    (4, "chris-jericho-08-joemashups", "Chris Jericho '08 JOEMASHUPS.zip",
     49, 2, "JOEMASHUPS+era"),
    (19, "liv-morgan-dirt", "LIV MORGAN (DIRT).rar", 87, 2, "JOEMASHUPS"),
    (6, "undashing-cody-rhodes", "Undashing Cody Rhodes.zip", 49, 2, "era"),
    (7, "undertaker-big-evil-2003", "Undertaker_BigEvil_2003.zip",
     56, 2, "era"),
    (15, "1371-cm-punk", "1371_CM_Punk.rar", 49, 2, "era"),
    (2, "422-randy-orton-10", "422_RandyOrton10.zip", 30, 2, "era"),
    (11, "kenta-update-daz", "KENTA UPDATE DAZ.zip", 182, 6, "era"),
    (23, "scottish-warrior-pack", "SCOTTISH WARRIOR PACK.rar",
     240, 6, "era"),
    (24, "the-visionary-pack", "THE VISIONARY PACK.rar", 291, 8, "era"),
    (16, "279-sheamus-2019", "279_Sheamus_2019.rar", 70, 2, "era"),
    (9, "miz-11", "MIZ_11.zip", 106, 4, "era"),
    (10, "summer-slam-09-jeff-hardy", "Summer Slam '09 Jeff Hardy.zip",
     70, 3, "era"),
    (5, "evan-bourne-09", "Evan Bourne '09.zip", 62, 2, "era"),
    (3, "1310-ted-di-biase-2018", "1310_Ted_DiBiase_2018.zip", 67, 2, "stock"),
    (8, "santina_202607", "SANTINA.zip", 76, 4, "stock"),
    (13, "hornswoggle-2-k-26", "Hornswoggle 2K26.rar", 27, 2, "stock"),
    (14, "billy-chuck-rico-2-k-26", "Billy, Chuck & Rico 2K26.rar",
     179, 6, "stock"),
    (17, "xxx-kenny-omega", "XXX_Kenny_Omega.rar", 45, 2, "stock"),
    (18, "wednesday-addams-2k-26", "WednesdayAddams2k26.rar", 44, 2, "stock"),
    (20, "ted-dibiase-jr", "Ted Dibiase JR.rar", 40, 2, "stock"),
    (21, "grix-rhett-titus", "Grix - Rhett Titus.rar", 56, 2, "stock"),
    (22, "grix-all-in-18-more", "Grix - All In '18  (+More).rar",
     None, None, "nested"),
]


def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def meta_size(identifier, filename):
    """Exact byte size from the archive.org metadata API."""
    url = f"https://archive.org/metadata/{identifier}"
    with urllib.request.urlopen(url, timeout=60) as r:
        meta = json.load(r)
    for f in meta.get("files", []):
        if f.get("name") == filename:
            return int(f["size"])
    return None


def run(cmd, **kw):
    return subprocess.run(cmd, capture_output=True, text=True, **kw)


def list_7z_slt(path):
    """Parse `7z l -slt` output into [(name, size)]. Works for .7z and
    .rar (RAR4+RAR5) — the reliable lister; unrar's table output parses
    badly (pack19 returned 0 entries under the old parser)."""
    p = run(["7z", "l", "-slt", path])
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


def list_archive(path):
    """Return (entries, mcds) — entries = list of (name, size)."""
    low = path.lower()
    if low.endswith(".zip"):
        p = run(["unzip", "-l", path])
        if p.returncode != 0:
            return None, f"unzip -l failed: {p.stderr[:300]}"
        entries = []
        for line in p.stdout.splitlines():
            parts = line.split()
            if len(parts) >= 4 and parts[0].isdigit():
                entries.append((" ".join(parts[3:]), int(parts[0])))
        return entries, None
    if low.endswith(".rar"):
        if shutil.which("7z"):
            return list_7z_slt(path)
        if not shutil.which("unrar"):
            return None, "no RAR lister installed (need 7z or unrar)"
        p = run(["unrar", "l", "-v", path])
        if p.returncode != 0:
            return None, f"unrar l failed: {p.stderr[:300]}"
        entries = []
        lines = p.stdout.splitlines()
        # unrar -v lists: name line, then a details line starting with size
        for i, line in enumerate(lines):
            if line.startswith(" ") and i + 1 < len(lines):
                pass
        # simpler: parse with `unrar lb -v`? fall back to `unrar l` table
        # rows: name on its own line, next line has size in col 2
        for i, line in enumerate(lines):
            s = line.strip()
            if not s or s.startswith(("UNRAR", "Archive:", "Details:",
                                      "----------", "Total", "Volume")):
                continue
            if "/" in s or s.lower().endswith(
                    (".mcd", ".dds", ".mtls", ".jmtl", ".hpl", ".ywa",
                     ".wdf", ".ycl", ".bk2", ".wem", ".json", ".png",
                     ".mdl", ".rar")):
                # next non-empty line holds the size
                for j in range(i + 1, min(i + 3, len(lines))):
                    toks = lines[j].split()
                    if toks and toks[0].isdigit():
                        entries.append((s, int(toks[0])))
                        break
        return entries, None
    if low.endswith(".7z"):
        if not shutil.which("7z"):
            return None, "7z not installed"
        return list_7z_slt(path)
    return None, "unknown archive type"


def test_archive(path):
    low = path.lower()
    if low.endswith(".zip"):
        p = run(["unzip", "-t", path])
    elif low.endswith(".rar"):
        # unrar FIRST for testing: p7zip 16.02's `7z t` fails RAR5 packs
        # with "Unsupported Method" (tool limitation, not file corruption)
        # while unrar 7.00 tests them clean. 7z stays the preferred
        # LISTER (its -slt output parses reliably).
        if shutil.which("unrar"):
            p = run(["unrar", "t", path])
        elif shutil.which("7z"):
            p = run(["7z", "t", path])
        else:
            return False, "no RAR tool installed (need 7z or unrar)"
    elif low.endswith(".7z"):
        if not shutil.which("7z"):
            return False, "7z not installed"
        p = run(["7z", "t", path])
    else:
        return False, "unknown archive type"
    ok = p.returncode == 0
    tail = (p.stdout + p.stderr)[-200:]
    return ok, tail


def pull_one(num, ident, fname, exp_entries, exp_mcds, tag):
    url = ("https://archive.org/download/"
           + urllib.parse.quote(ident) + "/"
           + urllib.parse.quote(fname))
    dest = os.path.join(STAGE, fname)
    rec = {"pack": num, "identifier": ident, "file": fname,
           "url": url, "tag": tag, "staged_path": dest}
    os.makedirs(STAGE, exist_ok=True)
    os.makedirs(LISTINGS, exist_ok=True)
    print(f"[{num}] {ident}/{fname}", flush=True)
    want_size = meta_size(ident, fname)
    rec["metadata_size"] = want_size
    print(f"    metadata size: {want_size}", flush=True)
    if os.path.exists(dest) and want_size and \
            os.path.getsize(dest) == want_size:
        print("    already staged at exact size — verifying", flush=True)
    else:
        p = run(["curl", "-sSL", "--fail", "-C", "-", "-o", dest, url],
                timeout=1800)
        if p.returncode != 0:
            rec["status"] = "DOWNLOAD-FAILED"
            rec["error"] = (p.stderr or p.stdout)[-500:]
            print(f"    DOWNLOAD FAILED: {rec['error']}", flush=True)
            return rec
    size = os.path.getsize(dest)
    rec["size"] = size
    if want_size and size != want_size:
        rec["status"] = "SIZE-MISMATCH"
        print(f"    SIZE MISMATCH: got {size}, want {want_size}", flush=True)
        return rec
    rec["sha256"] = sha256_file(dest)
    ok, tail = test_archive(dest)
    rec["integrity_test"] = "OK" if ok else "FAIL"
    if not ok:
        rec["status"] = "INTEGRITY-FAIL"
        rec["error"] = tail
        print(f"    INTEGRITY FAIL: {tail}", flush=True)
        return rec
    entries, err = list_archive(dest)
    if entries is None:
        rec["status"] = "LIST-FAILED"
        rec["error"] = err
        print(f"    LIST FAILED: {err}", flush=True)
        return rec
    mcds = [(n, s) for n, s in entries if n.lower().endswith(".mcd")]
    rec["entries"] = len(entries)
    rec["mcds"] = [{"path": n, "size": s} for n, s in mcds]
    rec["mcd_count"] = len(mcds)
    with open(os.path.join(LISTINGS, f"pack{num:02d}-{ident}.txt"),
              "w") as f:
        for n, s in entries:
            f.write(f"{s}\t{n}\n")
    if exp_entries is not None and len(entries) != exp_entries:
        rec["entry_count_note"] = (
            f"hunt listed {exp_entries}, archive lists {len(entries)}")
        print(f"    NOTE: {rec['entry_count_note']}", flush=True)
    if exp_mcds is not None and len(mcds) != exp_mcds:
        rec["mcd_count_note"] = (
            f"hunt listed {exp_mcds} .mcds, archive lists {len(mcds)}")
        print(f"    NOTE: {rec['mcd_count_note']}", flush=True)
    # Grix All In '18: list the nested inner RAR (extract outer to temp)
    if num == 22:
        tmpd = os.path.join(W, "packs", "tmp-grix18")
        os.makedirs(tmpd, exist_ok=True)
        if shutil.which("7z"):
            p = run(["7z", "x", f"-o{tmpd}", "-y", dest])
        elif shutil.which("unrar"):
            p = run(["unrar", "x", "-o+", dest, tmpd + "/"])
        else:
            p = None
            rec["inner_error"] = "no RAR extractor installed"
        inner = [f for f in os.listdir(tmpd)
                 if f.lower().endswith(".rar")] if p is not None else []
        if inner:
            ipath = os.path.join(tmpd, inner[0])
            ientries, ierr = list_archive(ipath)
            if ientries is not None:
                imcds = [(n, s) for n, s in ientries
                         if n.lower().endswith(".mcd")]
                rec["inner_rar"] = inner[0]
                rec["inner_entries"] = len(ientries)
                rec["inner_mcds"] = [{"path": n, "size": s}
                                     for n, s in imcds]
                with open(os.path.join(
                        LISTINGS, "pack22-grix-all-in-18-more-inner.txt"),
                        "w") as f:
                    for n, s in ientries:
                        f.write(f"{s}\t{n}\n")
                print(f"    inner RAR: {len(ientries)} entries, "
                      f"{len(imcds)} .mcds", flush=True)
            else:
                rec["inner_error"] = ierr
        # clear the temp dir (transient 222 MB)
        subprocess.run(["rm", "-rf", tmpd])
    rec["status"] = "OK"
    print(f"    OK: {size} B, sha256 {rec['sha256'][:12]}…, "
          f"{len(entries)} entries, {len(mcds)} .mcds", flush=True)
    return rec


def main():
    only = set()
    if "--only" in sys.argv:
        i = sys.argv.index("--only")
        only = {int(x) for x in sys.argv[i + 1:]}
    manifest = {}
    if os.path.exists(MANIFEST):
        manifest = json.load(open(MANIFEST))
    for num, ident, fname, exp_e, exp_m, tag in PACKS:
        if only and num not in only:
            continue
        key = f"pack{num:02d}"
        if manifest.get(key, {}).get("status") == "OK":
            print(f"[{num}] {ident} — already OK, skipping", flush=True)
            continue
        try:
            rec = pull_one(num, ident, fname, exp_e, exp_m, tag)
        except Exception:
            rec = {"pack": num, "identifier": ident, "file": fname,
                   "tag": tag, "status": "ERROR",
                   "error": traceback.format_exc()[-800:]}
            print(f"    ERROR (continuing to next pack):\n"
                  f"{traceback.format_exc()[-800:]}", flush=True)
        manifest[key] = rec
        os.makedirs(os.path.dirname(MANIFEST), exist_ok=True)
        json.dump(manifest, open(MANIFEST, "w"), indent=1)
        print(f"    checkpointed {key} -> {rec['status']}", flush=True)
    ok = sum(1 for r in manifest.values() if r.get("status") == "OK")
    print(f"\nPACKS: {ok}/{len(PACKS)} OK")
    sys.exit(0 if ok == len(PACKS) else 1)


if __name__ == "__main__":
    main()
