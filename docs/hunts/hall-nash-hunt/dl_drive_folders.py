import json, os, subprocess, hashlib
STAGE = os.path.expanduser("~/workspace/hall-nash-hunt/downloads")
UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/120 Safari/537.36"
data = json.load(open(os.path.expanduser("~/workspace/hall-nash-hunt/drive_folders.json")))
results = []
for label, files in data.items():
    for f in files:
        dest = os.path.join(STAGE, f["path"])
        os.makedirs(os.path.dirname(dest), exist_ok=True)
        if os.path.exists(dest) and os.path.getsize(dest) > 0:
            print(f"SKIP {f['path']}")
            continue
        dl = f"https://drive.usercontent.google.com/download?id={f['id']}&export=download&confirm=t"
        r = subprocess.run(["curl", "-sSL", "--connect-timeout", "20", "--max-time", "600",
                            "-A", UA, "-o", dest, dl], capture_output=True, text=True)
        if r.returncode != 0 or not os.path.exists(dest) or os.path.getsize(dest) == 0:
            print(f"FAIL {f['path']}: {r.stderr[:150]}")
            results.append({"path": f["path"], "status": "FAIL", "error": r.stderr[:200]})
            continue
        # sanity: HTML error pages are small and start with <
        with open(dest, "rb") as fh:
            head = fh.read(16)
        if head.startswith(b"<!DOCTYPE") or head.startswith(b"<html"):
            print(f"FAIL {f['path']}: got HTML page")
            os.remove(dest)
            results.append({"path": f["path"], "status": "FAIL", "error": "HTML page"})
            continue
        h = hashlib.sha256(open(dest, "rb").read()).hexdigest()
        print(f"OK {f['path']}: {os.path.getsize(dest)} B")
        results.append({"path": f["path"], "status": "ok", "bytes": os.path.getsize(dest), "sha256": h})
json.dump(results, open(os.path.expanduser("~/workspace/hall-nash-hunt/drive-folders-results.json"), "w"), indent=1)
print("SUMMARY:", sum(1 for r in results if r["status"] == "ok"), "ok /", len(results),
      "bytes:", sum(r.get("bytes", 0) for r in results if r["status"] == "ok"))
