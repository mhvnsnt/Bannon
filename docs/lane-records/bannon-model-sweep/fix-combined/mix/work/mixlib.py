#!/usr/bin/env python3
"""mixlib — shared helpers for the C-MIX lane (fetch, scan, gate, render)."""
import json
import os
import subprocess
import sys
import time

WORK = os.path.dirname(os.path.abspath(__file__))
MIX = os.path.dirname(WORK)
RENDERS = os.path.join(MIX, "renders")
STAGING = os.path.join(MIX, "staging")
GH = "/home/hatch/workspace/bannon-merge-coordinator/gh.sh"
REPO = "mhvnsnt/Bannon"
BASE = "9ebfa7b3c57d43996edfb53702029fa717a9a74a"
SCAN_SEAM = os.path.expanduser(
    "~/workspace/bannon-model-sweep/scan-seam/work/scan_seam.py")
GATE = os.path.expanduser("~/workspace/bannon-era-fix/gate_crush.py")
POKE = os.path.expanduser(
    "~/workspace/bannon-crush-pokethrough-program/scans/scan_poke.py")
RENDER = os.path.join(WORK, "render_one.sh")
CROPS = os.path.join(WORK, "make_crops.py")
REPAIR = os.path.join(WORK, "repair_seams_general.py")
TIGHTEN = os.path.join(WORK, "tighten_garment.py")
VERIFY_C3 = os.path.expanduser(
    "~/workspace/bannon-crush-pokethrough-program/audit/verify_c3_normalized.py")

FILES = {
    "jericho": {
        "shipped": "assets/models/2k19/chris_jericho/chris_jericho_2003_entrance.glb",
        "sha": "4768e4d0af8191b7f68f36f1d2282ab3c4dd8f05",
        "slug": "2k19__chris_jericho__chris_jericho_2003_entrance",
    },
    "hawk": {
        "shipped": "assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa_entrance.glb",
        "sha": "aa3ee22ffd41944676a50735a8628a5a3520795c",
        "slug": "2k19__iron_tusk__iron_tusk_hawk_nwa_entrance",
    },
    "vincent": {
        "shipped": "assets/models/2k26/vincent_jean/vincent_jean_graft.glb",
        "sha": "874eb6d2a3c126be0ee54135476e8ae9ea71cec6",
        "slug": "2k26__vincent_jean__vincent_jean_graft",
    },
}


def slug_of(shipped):
    n = shipped
    for prefix in ("assets/models/", "assets/characters/"):
        if n.startswith(prefix):
            n = n[len(prefix):]
            break
    return n.replace("/", "__").replace(".glb", "")


def run(cmd, timeout=600, **kw):
    return subprocess.run(cmd, capture_output=True, text=True,
                          timeout=timeout, **kw)


def git_hash(path):
    return run(["git", "hash-object", path]).stdout.strip()


def download(shipped, dst):
    cmd = [GH, "api", "-H", "Accept: application/vnd.github.raw",
           f"repos/{REPO}/contents/{shipped}?ref=main"]
    last_err = None
    for attempt in range(3):
        try:
            with open(dst, "wb") as f:
                p = subprocess.run(cmd, stdout=f, stderr=subprocess.PIPE,
                                   timeout=600)
            if p.returncode == 0:
                return
            last_err = p.stderr.decode()[:300]
        except subprocess.TimeoutExpired:
            last_err = "timeout"
        print(f"  download attempt {attempt + 1} failed: {last_err}",
              flush=True)
        time.sleep(15 * (attempt + 1))
    raise RuntimeError(f"gh api failed 3x: {last_err}")


def fetch_verified(shipped, sha, dst):
    if os.path.exists(dst):
        os.remove(dst)
    for attempt in range(3):
        download(shipped, dst)
        h = git_hash(dst)
        if h == sha:
            print(f"  fetched + SHA verified {h[:8]}", flush=True)
            return
        print(f"  SHA mismatch {h[:8]} vs {sha[:8]} (attempt {attempt+1})",
              flush=True)
    raise RuntimeError(f"SHA mismatch after 3 attempts: {shipped}")


def scan_seam(path, shipped):
    p = run([sys.executable, SCAN_SEAM, path, "--shipped", shipped],
            timeout=900)
    if p.returncode != 0:
        raise RuntimeError("seam scan failed: " + (p.stderr or p.stdout)[-400:])
    return json.loads(p.stdout)


def seam_summary(rec):
    out = {}
    for pr in rec.get("pairs", []):
        if pr.get("seam_class") == "coincident":
            out[pr["pair"]] = {
                "mean": pr["mean_gap_mm"], "max": pr["max_gap_mm"],
                "n": pr["n_seam_verts"],
                "qual": pr["mean_gap_mm"] > 2.0 and pr["max_gap_mm"] > 5.0}
    return out


def gate(path):
    p = run([sys.executable, GATE, path], timeout=600)
    return {"exit": p.returncode,
            "out": (p.stdout + p.stderr).strip()[-600:]}


def poke(path):
    p = run([sys.executable, POKE, path], timeout=1200)
    if p.returncode != 0:
        raise RuntimeError("poke scan failed: " + (p.stderr or p.stdout)[-400:])
    return json.loads(p.stdout)


def render(path, name):
    p = run([RENDER, path, RENDERS, name], timeout=3600)
    if p.returncode != 0:
        raise RuntimeError("render failed: " + (p.stderr or p.stdout)[-400:])
    print(f"  rendered {name}", flush=True)


def crops(slug, tag):
    for view in ("front", "threeq"):
        png = os.path.join(RENDERS, f"{slug}_{tag}_idle_{view}.png")
        if os.path.exists(png):
            run([sys.executable, CROPS, png,
                 os.path.join(RENDERS, f"{slug}_{tag}_{view}")], timeout=300)


def results_path():
    return os.path.join(WORK, "results.jsonl")


def load_results():
    recs = {}
    rp = results_path()
    if os.path.exists(rp):
        for l in open(rp):
            try:
                r = json.loads(l)
                recs[r["key"]] = r
            except Exception:
                pass
    return recs


def append_result(rec):
    with open(results_path(), "a") as f:
        f.write(json.dumps(rec) + "\n")


def update_result(key, **kw):
    """Append a new JSONL row merging prior record for key with kw."""
    recs = load_results()
    rec = recs.get(key, {"key": key})
    rec.update(kw)
    append_result(rec)
    return rec
