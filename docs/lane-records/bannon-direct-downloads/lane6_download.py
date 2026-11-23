#!/usr/bin/env python3
"""Lane 6 download driver: Matt Bloom in all forms.
Reads URLs from lane6_details.json (never transcribed).
Sequential downloads; Mega via mega_dl.py, Drive via drive_dl.py,
MediaFire via page scrape -> download*.mediafire.com link.
Output: ~/workspace/joemashups-pull/sources/pwm-free/ with clean names.
Usage: lane6_download.py [key ...]  (default: all, in order)
"""
import json, os, re, subprocess, sys, urllib.request

OUT = os.path.expanduser("~/workspace/joemashups-pull/sources/pwm-free")
os.makedirs(OUT, exist_ok=True)

# title -> (clean filename base, host kind)
JOBS = [
    ("Lord Tensai \\'12", "LORD_TENSAI_12_by_Breezus_2K24"),
    ("Albert W/ 2 attires", "ALBERT_2_ATTIRES_by_pudabrown_2K23"),
    ("Albert", "ALBERT_by_Kanetaru_2K23"),
    ("Giant Bernard", "GIANT_BERNARD_by_Grix_2K19"),
    ("Prince Albert", "PRINCE_ALBERT_by_rahmanrefat16_2K19"),
    ("Giant Bernard GFX", "GIANT_BERNARD_GFX_by_Mil_E_Dangerously_2K24"),
    ("PRINCE ALBERT RETRO GFX (WWF)", "PRINCE_ALBERT_RETRO_GFX_by_dwun1986_2K24"),
    ("SVR WRESTLERS", "SVR_WRESTLERS_by_Badboy77747_2K23"),
]

UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"

def run(cmd):
    print("  $ " + " ".join(cmd))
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
    print(f"  MediaFire direct: {dl[:80]}...")
    return run(["curl", "-sL", "-A", UA, "-o", out_path, dl])

def main():
    details = json.load(open("lane6_details.json"))
    only = set(sys.argv[1:]) if len(sys.argv) > 1 else None
    for title, base in JOBS:
        if only and base not in only:
            continue
        d = details[title]
        url = d.get("url", "")
        print(f"=== {title} ({d.get('platform')}) ===")
        print(f"    url={url}")
        if "mega.nz/file/" in url:
            rc = run(["python3", "mega_dl.py", base, url, OUT])
        elif "drive.google.com" in url:
            fid = re.search(r"/d/([^/]+)", url).group(1)
            rc = run(["python3", "drive_dl.py", fid, os.path.join(OUT, base)])
        elif "mediafire.com" in url:
            rc = mediafire_dl(url, os.path.join(OUT, base))
        else:
            print(f"  UNKNOWN HOST for {title}")
            rc = 9
        print(f"    rc={rc}")
        # report size if present
        p = os.path.join(OUT, base)
        if os.path.exists(p):
            print(f"    on disk: {os.path.getsize(p)} bytes")

if __name__ == "__main__":
    main()
