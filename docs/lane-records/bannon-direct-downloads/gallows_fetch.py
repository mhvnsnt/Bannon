#!/usr/bin/env python3
"""Recursively download a public Google Drive folder via embeddedfolderview,
preserving structure. Files fetched with drive_dl.py (handles virus-scan confirm).
Usage: gallows_fetch.py <root_folder_id> <outdir>
"""
import re, subprocess, sys, os

UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"
HERE = os.path.dirname(os.path.abspath(__file__))

def fetch(url, out):
    subprocess.run(["curl", "-sL", "-A", UA, url, "-o", out], check=True)
    return open(out, encoding="utf-8", errors="replace").read()

def list_folder(fid):
    html = fetch(f"https://drive.google.com/embeddedfolderview?id={fid}#list",
                 os.path.join(HERE, ".gallows_tmp.html"))
    entries = []
    for m in re.finditer(r'id="entry-([A-Za-z0-9_-]+)".*?href="https://drive\.google\.com/(drive/folders|file/d)/([A-Za-z0-9_-]+)[^"]*".*?flip-entry-title">([^<]+)', html, re.S):
        eid, kind, hid, title = m.group(1), m.group(2), m.group(3), m.group(4)
        entries.append((hid, title, kind == "drive/folders"))
    return entries

def walk(fid, outdir, depth=0):
    os.makedirs(outdir, exist_ok=True)
    entries = list_folder(fid)
    print(f"{'  '*depth}{outdir}: {len(entries)} entries")
    n_files = n_dirs = 0
    for hid, title, is_dir in entries:
        dest = os.path.join(outdir, title)
        if is_dir:
            n_dirs += 1
            walk(hid, dest, depth + 1)
        else:
            n_files += 1
            r = subprocess.run(["python3", os.path.join(HERE, "drive_dl.py"), hid, dest],
                               capture_output=True, text=True)
            print(f"{'  '*depth}  {title}: {r.stdout.strip() or r.stderr.strip()[:200]}")
            if r.returncode != 0:
                print(f"{'  '*depth}  !! FAILED {title} ({hid})")
    return n_files, n_dirs

if __name__ == "__main__":
    root, outdir = sys.argv[1], sys.argv[2]
    nf, nd = walk(root, outdir)
    print(f"DONE: {nf} files, {nd} subfolders -> {outdir}")
