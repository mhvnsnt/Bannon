#!/usr/bin/env python3
"""S2 gap-scan driver: gate + poke-scan + y-band probe the 193 shipped
paths never scanned. Fetches each blob from repo main @ 9ebfa7b3 via the
contents API (raw Accept), verifies the git blob SHA, scans, appends one
JSONL row per file, deletes the GLB. Resumable via results.jsonl.

Usage: scan_gap.py [--limit N] [--only SUBSTR]
"""
import argparse, csv, hashlib, json, os, re, subprocess, sys

WS = os.path.expanduser("~/workspace")
WD = os.path.join(WS, "bannon-model-sweep", "scan-gap193")
GH = os.path.join(WS, "bannon-merge-coordinator", "gh.sh")
REPO = "mhvnsnt/Bannon"
REF = "9ebfa7b3"
POSE = os.path.join(WS, "bannon-newer-models-landing", "conv-ws3",
                    "idle_pose_2k26.json")
DECOMP_PY = os.path.join(WS, "bannon-era-fix", "universal-audit",
                         "decomp_meshopt.py")
DECOMP_VENV = os.path.join(WS, "bannon-era-fix", "universal-audit",
                           "venv", "bin", "python")
PROBE = os.path.join(WS, "bannon-three-crush-fix", "work",
                     "yband_probe.py")

sys.path.insert(0, os.path.join(WS, "bannon-era-fix"))
sys.path.insert(0, os.path.join(WS, "bannon-crush-pokethrough-program",
                                "scans"))
sys.path.insert(0, os.path.join(WS, "bannon-crush-pokethrough-program",
                                "audit"))
import gate_crush
import scan_poke
from verify_c3_normalized import check_c3 as check_c3_corrected

BAND_RE = re.compile(r"y (\d+\.\d+)-(\d+\.\d+): (\d+\.\d+) \(n=(\d+)\)")


def gh_json(endpoint):
    p = subprocess.run([GH, "api", endpoint], capture_output=True,
                       text=True, timeout=120)
    if p.returncode != 0:
        raise RuntimeError(f"gh api {endpoint}: {p.stderr[:300]}")
    return json.loads(p.stdout)


def fetch_blob(shipped, dst):
    meta = gh_json(f"repos/{REPO}/contents/{shipped}?ref={REF}")
    sha = meta["sha"]
    cmd = [GH, "api", "-H", "Accept: application/vnd.github.raw",
           f"repos/{REPO}/contents/{shipped}?ref={REF}"]
    with open(dst, "wb") as f:
        p = subprocess.run(cmd, stdout=f, stderr=subprocess.PIPE,
                           timeout=300)
    if p.returncode != 0:
        raise RuntimeError(f"fetch {shipped}: {p.stderr[:300]}")
    h = subprocess.run(["git", "hash-object", dst], capture_output=True,
                       text=True).stdout.strip()
    if h != sha:
        raise RuntimeError(f"SHA mismatch {shipped}: {h[:8]} vs {sha[:8]}")
    return sha, meta.get("size")


def is_meshopt(path):
    import struct as st
    data = open(path, "rb").read()
    jlen = st.unpack("<I", data[12:16])[0]
    js = json.loads(data[20:20 + jlen])
    return "EXT_meshopt_compression" in (js.get("extensionsUsed") or [])


def run_probe(path):
    p = subprocess.run([sys.executable, PROBE, path], capture_output=True,
                       text=True, timeout=300)
    bands = {}
    for m in BAND_RE.finditer(p.stdout):
        lo, hi, frac, n = float(m.group(1)), float(m.group(2)), \
            float(m.group(3)), int(m.group(4))
        key = (lo, hi)
        if key not in bands or frac > bands[key][0]:
            bands[key] = (frac, n)
    above = {k: v for k, v in bands.items() if k[0] >= 1.50}
    sig = {k: v for k, v in above.items()
           if not (k[0] >= 1.65 and v[1] < 20)}
    if sig:
        worst = max(sig.items(), key=lambda kv: kv[1][0])
        maxf, worst_band = worst[1][0], f"{worst[0][0]:.2f}-{worst[0][1]:.2f} (n={worst[1][1]})"
    else:
        maxf, worst_band = 0.0, ""
    band_str = ";".join(f"{lo:.2f}:{f:.2f}(n={n})"
                        for (lo, _), (f, n) in sorted(bands.items()))
    return {"max_above_150": round(maxf, 3), "worst_band": worst_band,
            "flag": "FLAG" if maxf > 0.50 else "clear",
            "bands": band_str}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--limit", type=int, default=0)
    ap.add_argument("--only", default="")
    ap.add_argument("--shard", type=int, default=0)
    ap.add_argument("--nshards", type=int, default=1)
    ap.add_argument("--tag", default="")
    args = ap.parse_args()
    import time
    workdir = os.path.join(WD, "work" + args.tag)
    os.makedirs(workdir, exist_ok=True)
    pose = json.load(open(POSE))
    targets = list(csv.DictReader(open(os.path.join(WD, "targets.csv"))))
    done = set()
    res_path = os.path.join(WD, "results" + args.tag + ".jsonl")
    # resume: also honor the merged results.jsonl if it exists
    for rp in (res_path, os.path.join(WD, "results.jsonl")):
        if os.path.exists(rp):
            for line in open(rp):
                if line.strip():
                    done.add(json.loads(line)["shipped"])
    todo = [t for i, t in enumerate(targets)
            if t["shipped_path"] not in done
            and i % args.nshards == args.shard
            and (not args.only or args.only in t["shipped_path"])]
    if args.limit:
        todo = todo[:args.limit]
    print(f"targets total {len(targets)}, done {len(done)}, "
          f"this run {len(todo)}", flush=True)
    out = open(res_path, "a")
    n = 0
    for t in todo:
        t0 = time.time()
        shipped = t["shipped_path"]
        rec = {"shipped": shipped, "characters": t["characters"],
               "inv_gate": {"c1": t["gate_c1"], "c2": t["gate_c2"],
                            "c3": t["gate_c3"]}}
        glb = os.path.join(workdir, "cur.glb")
        dec = os.path.join(workdir, "cur_decomp.glb")
        try:
            sha, size = fetch_blob(shipped, glb)
            rec["blob_sha"] = sha
            rec["size"] = size
            scan_path = glb
            rec["meshopt"] = is_meshopt(glb)
            if rec["meshopt"]:
                p = subprocess.run([DECOMP_VENV, DECOMP_PY, glb, dec],
                                   capture_output=True, text=True,
                                   timeout=300)
                if p.returncode != 0:
                    raise RuntimeError("decomp failed: "
                                       + p.stderr[-300:])
                scan_path = dec
            g = gate_crush.measure(scan_path)
            rec["gate"] = {"c1": g["c1"], "c1_detail": g.get("c1_detail"),
                           "c2": g["c2"], "c2_detail": g.get("c2_detail"),
                           "c3": g["c3"], "c3_detail": g.get("c3_detail"),
                           "error": g.get("error")}
            # corrected C3 whenever the gate says FAIL (normalized bug)
            if g["c3"] == "FAIL":
                v, mn, mx, nb, norm = check_c3_corrected(scan_path)
                rec["c3_corrected"] = {"verdict": v, "min": mn,
                                       "max": mx, "n_bad": nb,
                                       "normalized_u8": norm}
            try:
                rec["probe"] = run_probe(scan_path)
            except Exception as e:
                rec["probe"] = {"error": f"{type(e).__name__}: {e}"}
            try:
                r = scan_poke.scan(scan_path, pose)
                r.pop("local", None)
                rec["poke"] = r
            except Exception as e:
                rec["poke"] = {"status": "ERROR",
                               "reason": f"{type(e).__name__}: {e}"}
        except Exception as e:
            rec["error"] = f"{type(e).__name__}: {e}"
        finally:
            for f in (glb, dec):
                try:
                    os.remove(f)
                except OSError:
                    pass
        out.write(json.dumps(rec) + "\n")
        out.flush()
        n += 1
        g = rec.get("gate", {})
        pk = rec.get("poke", {})
        print(f"[{n}/{len(todo)}] {time.time()-t0:.0f}s {shipped} gate={g.get('c1')}/{g.get('c2')}/{g.get('c3')} "
              f"probe={rec.get('probe', {}).get('flag')} poke={pk.get('status')} "
              f"exp={pk.get('n_exposed')} {rec.get('error', '')}", flush=True)
    out.close()
    print(f"RUN DONE: {n} files", flush=True)


if __name__ == "__main__":
    main()
