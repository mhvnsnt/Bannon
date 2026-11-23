import json, os, sys, hashlib
sys.path.insert(0, os.path.expanduser("~/workspace/.mega-venv/lib/python3.12/site-packages"))
from mega import Mega
RAW = os.path.expanduser("~/workspace/hall-nash-hunt/raw")
STAGE = os.path.expanduser("~/workspace/hall-nash-hunt/downloads")
os.makedirs(STAGE, exist_ok=True)
WANT = {
    10431: "NWO_KEVIN_NASH_2K23_by_keno",
    10061: "KEVIN_NASH_2K23_PORT_2K19_by_ScorPioNIXX",
    2322: "SCOTT_HALL_97_2K19_by_JustNot",
    2323: "KEVIN_NASH_97_2K19_by_JustNot",
}
urls = {}
for fn in os.listdir(RAW):
    if not fn.endswith(".json"):
        continue
    d = json.load(open(os.path.join(RAW, fn)))
    for it in d.get("data", []):
        if it.get("id") in WANT:
            urls[it["id"]] = it["url"]
print("found URLs:", len(urls), list(urls))
mega = Mega()
m = mega.login()  # anonymous
results = []
for pid, label in WANT.items():
    url = urls.get(pid)
    if not url:
        print(f"NO URL for {pid}")
        results.append({"id": pid, "status": "FAIL", "error": "no url"})
        continue
    try:
        print(f"DL {pid} {label}: {url}")
        dest = m.download_url(url, dest_path=STAGE)
        # rename to our label, keeping extension
        ext = os.path.splitext(dest)[1]
        new = os.path.join(STAGE, label + ext)
        if dest != new:
            os.rename(dest, new)
        size = os.path.getsize(new)
        h = hashlib.sha256(open(new, "rb").read()).hexdigest()
        print(f"OK {label}{ext}: {size} B sha256={h[:16]}...")
        results.append({"id": pid, "file": label + ext, "status": "ok", "bytes": size, "sha256": h})
    except Exception as e:
        print(f"FAIL {pid} {label}: {e}")
        results.append({"id": pid, "status": "FAIL", "error": str(e)[:300]})
json.dump(results, open(os.path.expanduser("~/workspace/hall-nash-hunt/mega-files-results.json"), "w"), indent=1)
print("SUMMARY:", sum(1 for r in results if r["status"] == "ok"), "ok /", len(results))
