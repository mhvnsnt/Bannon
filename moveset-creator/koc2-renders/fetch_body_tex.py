"""Download + decode all distinct body texture files from mapping.json."""
import concurrent.futures, json, os, subprocess

WORKDIR = "/home/hatch/workspace/creator-koc2-renders"
TEXDIR = os.path.join(WORKDIR, "tex", "body")
os.makedirs(TEXDIR, exist_ok=True)
K = "/home/hatch/workspace/koc2-vpw2-moveside/sources/koc2/github-kactusken/tools"
BASE = "https://raw.githubusercontent.com/mhvnsnt/western-heart/muse/koc2-raw/raw/king-of-colosseum-2/jp/kc2fire001/file%05d.bin"

m = json.load(open("/home/hatch/workspace/koc2-bodytex-map/mapping.json"))
files = set()
for w in m["wrestlers"]:
    for cat, part in w["parts"].items():
        if cat == "face":
            continue
        for sub, f in part["files"].items():
            files.add(f)
files = sorted(files)
print("distinct body texture files:", len(files))

def fetch(tf):
    png0 = os.path.join(TEXDIR, f"{tf:05d}_0.png")
    if os.path.exists(png0):
        return tf, "have"
    binpath = os.path.join(TEXDIR, f"file{tf:05d}.bin")
    r = subprocess.run(["curl", "-s", "-f", "-o", binpath, BASE % tf],
                       capture_output=True, timeout=60)
    if r.returncode != 0:
        return tf, "DL-FAIL"
    r = subprocess.run(["python3", os.path.join(K, "tim2.py"), "png", binpath,
                        os.path.join(TEXDIR, f"{tf:05d}")],
                       capture_output=True, timeout=120)
    os.remove(binpath)
    if r.returncode != 0:
        return tf, "DECODE-FAIL"
    return tf, "ok"

with concurrent.futures.ThreadPoolExecutor(max_workers=12) as ex:
    res = dict(ex.map(fetch, files))
fails = {k: v for k, v in res.items() if v not in ("have", "ok")}
print("have:", sum(1 for v in res.values() if v == "have"),
      "fetched:", sum(1 for v in res.values() if v == "ok"),
      "failed:", len(fails))
for k, v in sorted(fails.items()):
    print("  FAIL", k, v)
