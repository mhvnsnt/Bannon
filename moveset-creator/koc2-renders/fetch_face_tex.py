"""Download + decode all 155 face texture files (5136+face_id) into tex/."""
import concurrent.futures, json, os, subprocess, sys

WORKDIR = "/home/hatch/workspace/creator-koc2-renders"
TEXDIR = os.path.join(WORKDIR, "tex")
K = "/home/hatch/workspace/koc2-vpw2-moveside/sources/koc2/github-kactusken/tools"
BASE = "https://raw.githubusercontent.com/mhvnsnt/western-heart/muse/koc2-raw/raw/king-of-colosseum-2/jp/kc2fire001/file%05d.bin"

man = json.load(open(os.path.join(WORKDIR, "manifest.json")))
texfiles = sorted({5136 + e["face_id"] for e in man})
print("distinct face texture files:", len(texfiles))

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
    n = len([f for f in os.listdir(TEXDIR) if f.startswith(f"{tf:05d}_")])
    return tf, f"ok({n} pics)"

with concurrent.futures.ThreadPoolExecutor(max_workers=10) as ex:
    res = dict(ex.map(fetch, texfiles))
fails = {k: v for k, v in res.items() if v not in ("have",) and not v.startswith("ok")}
print("have:", sum(1 for v in res.values() if v == "have"),
      "fetched:", sum(1 for v in res.values() if v.startswith("ok")),
      "failed:", len(fails))
for k, v in fails.items():
    print("  FAIL", k, v)
