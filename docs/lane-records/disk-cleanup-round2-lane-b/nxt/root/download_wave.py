#!/usr/bin/env python3
"""NXT wave download driver. Reads URLs from mod_details.json (never transcribed).
Sequential downloads; Mega file via mega_dl.py, Mega folder via mega_folder.py,
Drive via drive_dl.py, MediaFire via page scrape -> download*.mediafire.com link.
Output: ~/workspace/bannon-nxt-hunt/downloads/ with clean names.
Usage: download_wave.py [key ...]  (default: all, in order)
"""
import json, os, re, subprocess, sys, urllib.request

HERE = os.path.expanduser("~/workspace/bannon-nxt-hunt")
OUT = os.path.join(HERE, "downloads")
DD = os.path.expanduser("~/workspace/bannon-direct-downloads")
os.makedirs(OUT, exist_ok=True)

JOBS = [
    ("fiend_2k25port_mal", "FIEND_2K25PORT_MALLET_by_MJey_2K26"),
    ("bray_2016", "BRAY_WYATT_2016_by_Breezus_2K25"),
    ("ryback_2013_2016", "RYBACK_2013_2016_by_Breezus_2K25"),
    ("skip_sheffield_10", "SKIP_SHEFFIELD_10_by_Breezus_2K19"),
    ("bray_13", "BRAY_WYATT_13_by_Breezus_2K24"),
    ("bray_pack_joe", "BRAY_WYATT_PACK_by_JOEMASHUPS_2K23"),
    ("fiend_joe", "FIEND_by_JOEMASHUPS_2K23"),
    ("harper_bladez", "LUKE_HARPER_by_bladez_2K24"),
    ("harper_zeepybee", "LUKE_HARPER_by_zeepybee_2K22"),
    ("brodie_joe", "BRODIE_LEE_by_JOEMASHUPS_2K19"),
    ("brodie_don_grix", "BRODIE_LEE_DON_by_Grix_2K19"),
    ("trevor_lee", "TREVOR_LEE_TNA18_by_gg_2K24"),
    ("big_e_12", "BIG_E_12_by_brad_2K24"),
    ("demon_finn_20", "DEMON_FINN_BALOR_20_by_NeoArmstrong_2K26"),
    ("finn_takeover31", "FINN_BALOR_NXT_TAKEOVER31_by_landrajames_2K19"),
    ("ryback_13_jj", "RYBACK_13_by_JJ2001_2K25"),
    ("bray_23", "BRAY_WYATT_23_by_Breezus_2K22"),
    ("husky_harris_joe", "HUSKY_HARRIS_by_JOEMASHUPS_2K23"),
    ("skip_sheffield_joe", "SKIP_SHEFFIELD_by_JOEMASHUPS_2K23"),
]

UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"

def run(cmd):
    print("  $ " + " ".join(cmd), flush=True)
    r = subprocess.run(cmd)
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
    print(f"  MediaFire direct: {dl[:80]}...", flush=True)
    return run(["curl", "-sL", "-C", "-", "--retry", "3", "--retry-delay", "5", "-A", UA, "-o", out_path, dl])

def main():
    details = json.load(open(os.path.join(HERE, "mod_details.json")))
    only = set(sys.argv[1:]) if len(sys.argv) > 1 else None
    results = {}
    for key, base in JOBS:
        if only and key not in only:
            continue
        d = details.get(key, {})
        url = d.get("url", "")
        print(f"=== {key} ({d.get('platform')}) ===", flush=True)
        print(f"    url={url}", flush=True)
        if "mega.nz/file/" in url:
            rc = run(["python3", os.path.join(DD, "mega_dl.py"), base, url, OUT])
        elif "mega.nz/folder/" in url:
            rc = run(["python3", os.path.join(DD, "mega_folder.py"), url, os.path.join(OUT, base)])
        elif "drive.google.com" in url:
            fid = re.search(r"/d/([^/]+)", url).group(1)
            rc = run(["python3", os.path.join(DD, "drive_dl.py"), fid, os.path.join(OUT, base)])
        elif "mediafire.com" in url:
            rc = mediafire_dl(url, os.path.join(OUT, base))
        else:
            print(f"  UNKNOWN HOST for {key}")
            rc = 9
        print(f"    rc={rc}", flush=True)
        p = os.path.join(OUT, base)
        if os.path.exists(p):
            if os.path.isdir(p):
                total = sum(os.path.getsize(os.path.join(dp, f)) for dp, _, fs in os.walk(p) for f in fs)
                n = sum(len(fs) for _, _, fs in os.walk(p))
                print(f"    on disk: dir, {n} files, {total} bytes", flush=True)
                results[key] = {"rc": rc, "bytes": total, "files": n}
            else:
                print(f"    on disk: {os.path.getsize(p)} bytes", flush=True)
                results[key] = {"rc": rc, "bytes": os.path.getsize(p)}
        else:
            results[key] = {"rc": rc, "bytes": 0}
    json.dump(results, open(os.path.join(HERE, "download_results.json"), "w"), indent=1)
    print("saved download_results.json", flush=True)

if __name__ == "__main__":
    main()
