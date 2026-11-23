#!/usr/bin/env python3
"""Hall/Nash download driver: MediaFire + Google Drive (+ Drive folders)."""
import os, re, sys, json, subprocess, hashlib, urllib.request, urllib.parse

STAGE = os.path.expanduser("~/workspace/hall-nash-hunt/downloads")
os.makedirs(STAGE, exist_ok=True)
UA = {"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/120 Safari/537.36"}

def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()

def mediafire_direct(page_url):
    req = urllib.request.Request(page_url, headers=UA)
    html = urllib.request.urlopen(req, timeout=60).read().decode("utf-8", "ignore")
    m = re.search(r'href="(https://download\d*\.mediafire\.com/[^"]+)"', html)
    if not m:
        m = re.search(r'"(https://download[^"]*\.mediafire\.com[^"]*)"', html)
    if not m:
        raise RuntimeError("no mediafire direct link found")
    return m.group(1).replace("&amp;", "&")

def drive_file_id(url):
    m = re.search(r'/file/d/([A-Za-z0-9_-]+)', url) or re.search(r'[?&]id=([A-Za-z0-9_-]+)', url)
    return m.group(1) if m else None

def drive_folder_files(folder_id):
    """List inner files of a public Drive folder via embeddedfolderview."""
    url = f"https://drive.google.com/embeddedfolderview?id={folder_id}#list"
    req = urllib.request.Request(url, headers=UA)
    html = urllib.request.urlopen(req, timeout=60).read().decode("utf-8", "ignore")
    out = []
    for fid, name in re.findall(r'/file/d/([A-Za-z0-9_-]+)[^>]*>([^<]+)<', html):
        out.append((fid, name.strip()))
    # dedupe preserving order
    seen, res = set(), []
    for fid, name in out:
        if fid not in seen:
            seen.add(fid); res.append((fid, name))
    return res

def curl_download(url, dest):
    cmd = ["curl", "-sSL", "--connect-timeout", "20", "--max-time", "1800",
           "-A", UA["User-Agent"], "-o", dest, url]
    r = subprocess.run(cmd, capture_output=True, text=True)
    if r.returncode != 0:
        raise RuntimeError(f"curl failed rc={r.returncode}: {r.stderr[:300]}")
    if not os.path.exists(dest) or os.path.getsize(dest) == 0:
        raise RuntimeError("empty download")
    return dest

def download(kind, url, name):
    dest = os.path.join(STAGE, name)
    if os.path.exists(dest) and os.path.getsize(dest) > 0:
        print(f"SKIP exists: {name} ({os.path.getsize(dest)} B)")
        return dest
    if kind == "mediafire":
        direct = mediafire_direct(url)
        print(f"MF {name}: direct -> {direct[:70]}...")
        curl_download(direct, dest)
    elif kind == "drive":
        fid = drive_file_id(url)
        dl = f"https://drive.usercontent.google.com/download?id={fid}&export=download&confirm=t"
        curl_download(dl, dest)
    else:
        raise ValueError(kind)
    print(f"OK {name}: {os.path.getsize(dest)} B sha256={sha256(dest)[:16]}...")
    return dest

JOBS = json.load(open(sys.argv[1]))
results = []
for job in JOBS:
    try:
        if job["kind"] == "drive_folder":
            fid = drive_file_id(job["url"]) or re.search(r'/folders/([A-Za-z0-9_-]+)', job["url"]).group(1)
            files = drive_folder_files(fid)
            print(f"FOLDER {job['name']}: {len(files)} inner files")
            sub = os.path.join(STAGE, job["name"])
            os.makedirs(sub, exist_ok=True)
            for inner_id, inner_name in files:
                inner_dest = os.path.join(sub, inner_name)
                if os.path.exists(inner_dest) and os.path.getsize(inner_dest) > 0:
                    print(f"  SKIP exists: {inner_name}")
                    continue
                dl = f"https://drive.usercontent.google.com/download?id={inner_id}&export=download&confirm=t"
                curl_download(dl, inner_dest)
                print(f"  OK {inner_name}: {os.path.getsize(inner_dest)} B")
            results.append({"name": job["name"], "status": "ok", "files": len(files)})
        else:
            p = download(job["kind"], job["url"], job["name"])
            results.append({"name": job["name"], "status": "ok", "bytes": os.path.getsize(p), "sha256": sha256(p)})
    except Exception as e:
        print(f"FAIL {job['name']}: {e}")
        results.append({"name": job["name"], "status": "FAIL", "error": str(e)})
json.dump(results, open(sys.argv[2], "w"), indent=1)
print("SUMMARY:", sum(1 for r in results if r["status"] == "ok"), "ok /", len(results))
