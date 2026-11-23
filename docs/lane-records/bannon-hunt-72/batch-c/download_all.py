#!/usr/bin/env python3
"""Batch C mod downloads — leads from the PWM hunt (rounds 1-4).
Drive via drive_dl.py, Mega file via mega_from_pwm.py, Mega folder via
mega_folder.py, MediaFire via page scrape (lane6 pattern).
Verifies each download on disk by size + magic bytes + sha256.
Usage: python3 download_all.py [key ...]  (default: all)"""
import hashlib
import json
import os
import re
import subprocess
import sys
import urllib.request

WORK = os.path.dirname(os.path.abspath(__file__))
DL = os.path.join(WORK, "downloads")
os.makedirs(DL, exist_ok=True)
DD = os.path.expanduser("~/workspace/bannon-direct-downloads")
UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"

# key -> (kind, source, outname)
JOBS = {
    "tatanka_2k19": ("drive", "1c5V1ua4WDdvjqLkE_DqUCBehCZV2ODMp", "tatanka_2k19"),
    "kushida_2k25": ("mediafire", "https://www.mediafire.com/file/86tj1kwvz4ffri3/KUSHIDA_2K22.rar/file", "kushida_2k25.rar"),
    "komander_2k23": ("drive", "1oQYu6n2N6uesGWInlxALUVTGr8OMGXT_", "komander_2k23"),
    "lio_rush_2k22": ("mega", "311b9c24eec6887f445eed2bdb427aa8", "lio_rush_2k22"),
    "statlander_2k24": ("mediafire", "https://www.mediafire.com/file/pdiigzc1duq0gbf/Kris_Statlander_%2721_Refat.7z/file", "statlander_2k24.7z"),
    "nanao_2k25": ("mediafire", "https://www.mediafire.com/file_premium/cqad1iefysgr7sm/Nanao.7z/file", "nanao_2k25.7z"),
    "keith_lee_2k25": ("drive", "1DMo6gn0xm5sS2Khwp44ponsl0rR_-Pyr", "keith_lee_2k25"),
    "danielson_2k22": ("drive", "1Fagag1ER5HYyZxL-nwQBUeDV0Ew6ie2Q", "danielson_2k22"),
    "dragon_lee_2k24": ("megafolder", "https://mega.nz/folder/keR1QbhQ#louz6kGpCJJ0DCcTBhNs7A", "dragon_lee_2k24"),
    "keith_lee_2k24": ("mega", "e183638cf7c35022ad74e4abf49292f1", "keith_lee_2k24"),
    "wardlow_2k23": ("drive", "1FYurNiV-cHFblx07S3BB0P9AeFhw6-oq", "wardlow_2k23"),
}


def run(cmd, cwd=None):
    print("  $ " + " ".join(cmd))
    r = subprocess.run(cmd, cwd=cwd)
    return r.returncode


def mediafire_dl(page_url, out_path):
    req = urllib.request.Request(page_url, headers={"User-Agent": UA})
    with urllib.request.urlopen(req, timeout=60) as r:
        html = r.read().decode("utf-8", "ignore")
    if "Invalid or Deleted" in html or "invalid or deleted" in html.lower():
        print("  MediaFire: file DELETED")
        return 4
    m = re.search(r'https://download\d+\.mediafire\.com/[^"\'\\ ]+', html)
    if not m:
        print("  MediaFire: no download link found on page")
        return 5
    dl = m.group(0)
    print(f"  MediaFire direct: {dl[:80]}...")
    return run(["curl", "-sL", "-A", UA, "-o", out_path, dl])


def magic(path):
    with open(path, "rb") as f:
        h = f.read(8)
    if h.startswith(b"Rar!"):
        return "RAR"
    if h.startswith(b"PK\x03\x04"):
        return "ZIP"
    if h.startswith(b"7z\xbc\xaf\x27\x1c"):
        return "7Z"
    if h.startswith(b"<!DOCTYPE") or h.startswith(b"<html"):
        return "HTML-ERROR-PAGE"
    return "UNKNOWN:" + h[:4].hex()


def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def main():
    only = set(sys.argv[1:]) if len(sys.argv) > 1 else None
    manifest = {}
    if os.path.exists(os.path.join(WORK, "DOWNLOAD_MANIFEST.json")):
        manifest = json.load(open(os.path.join(WORK, "DOWNLOAD_MANIFEST.json")))
    for key, (kind, src, out) in JOBS.items():
        if only and key not in only:
            continue
        out_path = os.path.join(DL, out)
        print(f"=== {key} [{kind}] ===")
        if kind == "drive":
            rc = run(["python3", os.path.join(DD, "drive_dl.py"), src, out_path])
        elif kind == "mega":
            rc = run(["python3", os.path.join(DD, "mega_from_pwm.py"), src, out_path], cwd=DL)
        elif kind == "megafolder":
            rc = run(["python3", os.path.join(DD, "mega_folder.py"), src, out_path])
            if rc == 0:
                for root, _, files in os.walk(out_path):
                    for fn in files:
                        p = os.path.join(root, fn)
                        print(f"    folder file: {p} ({os.path.getsize(p)} bytes, {magic(p)})")
            manifest[key] = {"kind": kind, "rc": rc, "out": out}
            continue
        elif kind == "mediafire":
            rc = mediafire_dl(src, out_path)
        else:
            rc = 9
        if os.path.exists(out_path):
            sz = os.path.getsize(out_path)
            mg = magic(out_path)
            print(f"    on disk: {sz} bytes, {mg}, sha256={sha256(out_path)[:16]}...")
            manifest[key] = {"kind": kind, "rc": rc, "out": out, "bytes": sz,
                             "magic": mg, "sha256": sha256(out_path)}
        else:
            print("    MISSING after download rc=%d" % rc)
            manifest[key] = {"kind": kind, "rc": rc, "out": out, "error": "missing"}
    json.dump(manifest, open(os.path.join(WORK, "DOWNLOAD_MANIFEST.json"), "w"), indent=1)
    print("saved DOWNLOAD_MANIFEST.json")


if __name__ == "__main__":
    main()
