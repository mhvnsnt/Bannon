import os, sys, json, hashlib
sys.path.insert(0, os.path.expanduser("~/workspace/.mega-venv/lib/python3.12/site-packages"))
from mega import Mega
STAGE = os.path.expanduser("~/workspace/hall-nash-hunt/downloads")
WANT = {
    2322: ("SCOTT_HALL_97_2K19_by_JustNot", "https://mega.nz/file/VDZlVQiS#VxHHyAQ8EPZfQEtXB4qrGNxOc7MeOKoNNE1KjgcbomE"),
    2323: ("KEVIN_NASH_97_2K19_by_JustNot", "https://mega.nz/file/Jf4QGYZT#NuI03B-D1GJfbFcFWI3fhiwlGA2AoYUSvFokIBRPzpE"),
}
m = Mega().login()
results = []
for pid, (label, url) in WANT.items():
    try:
        dest = m.download_url(url, dest_path=STAGE)
        ext = os.path.splitext(dest)[1]
        new = os.path.join(STAGE, label + ext)
        if dest != new:
            os.rename(dest, new)
        h = hashlib.sha256(open(new, "rb").read()).hexdigest()
        print(f"OK {label}{ext}: {os.path.getsize(new)} B sha256={h[:16]}...")
        results.append({"id": pid, "file": label + ext, "status": "ok", "bytes": os.path.getsize(new), "sha256": h})
    except Exception as e:
        print(f"FAIL {pid}: {e}")
        results.append({"id": pid, "status": "FAIL", "error": str(e)[:200]})
json.dump(results, open(os.path.expanduser("~/workspace/hall-nash-hunt/mega-retry97-results.json"), "w"), indent=1)
