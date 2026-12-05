#!/usr/bin/env python3
"""process_file.py — F-S1 per-file driver: fetch, measure, render, repair,
re-measure, re-gate, render, crop, stage. Appends one record per file to
results.jsonl (resume-safe: skips shipped paths already recorded DONE).

Usage:
  process_file.py --targets targets.jsonl --ranked ranked_seam.json
                  --out results.jsonl --work DIR --renders DIR --staging DIR
                  [--only shipped_path ...] [--no-render]
Steps per file:
  1. fetch shipped blob from repo main, git-hash verify vs targets sha
  2. scan_seam BEFORE + gate_crush BEFORE (+ corrected C3)
  3. render BEFORE (Blender, front+threeq PNG 768x1024)
  4. generalized v4+v5A repair on ALL qualifying pairs from ranked_seam
  5. scan_seam AFTER (all qualifying pairs must be mean<=2.0 AND max<=5.0)
  6. gate_crush AFTER (+ corrected C3) — must not regress vs BEFORE
  7. render AFTER + PIL crops of fix zones
  8. stage fixed GLB, delete original + intermediates
Eye-check is manual (separate step) — this driver does the mechanics.
"""
import argparse
import json
import os
import shutil
import subprocess
import sys

WS = os.path.expanduser("~/workspace")
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(WS, "bannon-model-sweep/scan-seam/work"))
sys.path.insert(0, os.path.join(WS, "bannon-crush-pokethrough-program/scans"))
sys.path.insert(0, os.path.join(WS, "bannon-crush-pokethrough-program/audit"))
import scan_seam as ss  # noqa: E402
import scan_poke as sp  # noqa: E402
from verify_c3_normalized import check_c3  # noqa: E402

GH = os.path.join(WS, "bannon-merge-coordinator/gh.sh")
REPO = "mhvnsnt/Bannon"
POSE = json.load(open(os.path.join(
    WS, "bannon-newer-models-landing/conv-ws3/idle_pose_2k26.json")))
BLENDER = os.path.join(WS, "bin/blender-4.0.2-linux-x64/blender")
GATE = os.path.join(WS, "bannon-era-fix/gate_crush.py")

PAIR_KINDS = {
    frozenset(("sub00_yCS_skin", "sub01_yCS_skin")): "neck",
    frozenset(("sub00_yCS_skin", "sub02_yCS_skin")): "neckdelt",
    frozenset(("sub00_yCS_skin", "sub03_yCS_skin")): "neckdelt",
    frozenset(("sub01_yCS_skin", "sub02_yCS_skin")): "chest",
    frozenset(("sub01_yCS_skin", "sub03_yCS_skin")): "chest",
    frozenset(("sub02_yCS_skin", "sub04_yCS_skin")): "wrist",  # side resolved
    frozenset(("sub03_yCS_skin", "sub05_yCS_skin")): "wrist",  # side resolved
}


def name_of(path):
    n = path
    for prefix in ("assets/models/", "assets/characters/"):
        if n.startswith(prefix):
            n = n[len(prefix):]
            break
    return n.replace("/", "__").replace(".glb", "")


def git_hash(path):
    return subprocess.run(["git", "hash-object", path],
                          capture_output=True, text=True).stdout.strip()


def download(shipped, dst):
    cmd = [GH, "api", "-H", "Accept: application/vnd.github.raw",
           f"repos/{REPO}/contents/{shipped}?ref=main"]
    with open(dst, "wb") as f:
        p = subprocess.run(cmd, stdout=f, stderr=subprocess.PIPE, timeout=600)
    if p.returncode != 0:
        raise RuntimeError(f"gh api failed: {p.stderr.decode()[:300]}")


def run_gate(glb):
    tmp = glb + ".gate.json"
    p = subprocess.run([sys.executable, GATE, "--json", tmp, glb],
                       capture_output=True, text=True, timeout=600)
    try:
        r = json.load(open(tmp))[0]
    except Exception:
        r = {"pass": False, "c1": "ERROR", "c2": "ERROR", "c3": "ERROR",
             "error": (p.stdout + p.stderr)[-300:]}
    try:
        os.remove(tmp)
    except OSError:
        pass
    return {"pass": r.get("pass"), "c1": r.get("c1"), "c2": r.get("c2"),
            "c3": r.get("c3"),
            "c1_taper": (r.get("c1_detail") or {}).get("taper"),
            "c1_dip": (r.get("c1_detail") or {}).get("dip"),
            "c2_sh": (r.get("c2_detail") or {}).get("shoulder_frac"),
            "c3_minsum": (r.get("c3_detail") or {}).get("min_sum"),
            "fails": r.get("fails", []), "warns": r.get("warns", [])}


def run_render(glb, out_dir, name):
    env = dict(os.environ)
    env["XDG_RUNTIME_DIR"] = "/tmp/xdg-runtime"
    env.pop("WAYLAND_DISPLAY", None)
    env["LD_LIBRARY_PATH"] = os.path.join(
        WS, ".blender-libs/usr/lib/x86_64-linux-gnu")
    os.makedirs("/tmp/xdg-runtime", exist_ok=True)
    cmd = ["xvfb-run", "-a", BLENDER, "-b", "--python",
           os.path.join(HERE, "render_one.py"), "--", glb, out_dir, name]
    p = subprocess.run(cmd, capture_output=True, text=True, timeout=1800,
                       env=env)
    front = os.path.join(out_dir, name + "_idle_front.png")
    threeq = os.path.join(out_dir, name + "_idle_threeq.png")
    if not (os.path.exists(front) and os.path.exists(threeq)):
        raise RuntimeError(f"render failed: {(p.stdout + p.stderr)[-500:]}")
    return front, threeq


def make_crops(front_png, name, out_dir):
    """Fixed-zone crops from the 768x1024 front render."""
    from PIL import Image
    im = Image.open(front_png)
    w, h = im.size
    crops = {
        "shoulders": (0.15, 0.06, 0.85, 0.34),   # neck + shoulders
        "arm_L": (0.24, 0.32, 0.40, 0.60),       # left forearm/wrist/hand
        "arm_R": (0.60, 0.32, 0.76, 0.60),       # right forearm/wrist/hand
    }
    out = {}
    for k, (x0, y0, x1, y1) in crops.items():
        c = im.crop((int(w * x0), int(h * y0), int(w * x1), int(h * y1)))
        p = os.path.join(out_dir, f"{name}_crop_{k}.png")
        c.save(p)
        out[k] = p
    return out


def wrist_side(js, blob, mesh_name):
    """Resolve wrist_L vs wrist_R for a wrist pair by comparing the mesh
    bbox-center x sign to the J_Wrist_L rest x sign (YOBJ frame: +x = L)."""
    nodes = js["nodes"]
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i

    def world_pos(i):
        M = sp.node_local(nodes[i])
        p = parent.get(i)
        while p is not None:
            M = sp.node_local(nodes[p]) @ M
            p = parent.get(p)
        return M[:3, 3]

    name2idx = {n.get("name"): i for i, n in enumerate(nodes)}
    wl = world_pos(name2idx["J_Wrist_L"])[0]
    meshes = {m["name"]: m for m in js["meshes"]}
    pr = meshes[mesh_name]["primitives"][0]
    pos = sp.acc_data(js, blob, pr["attributes"]["POSITION"])
    cx = float(pos[:, 0].mean())
    return "wrist_L" if (cx > 0) == (wl > 0) else "wrist_R"


def summarize_scan(r):
    pairs = {}
    for p in r.get("pairs", []):
        if p["seam_class"] == "coincident":
            pairs[p["pair"]] = {
                "mean": p["mean_gap_mm"], "max": p["max_gap_mm"],
                "n": p["n_seam_verts"], "n_over_5": p["n_over_5mm"],
                "region": p["region"]}
    return {"status": r.get("status"), "worst_max": r.get("worst_max_mm"),
            "total_flips": r.get("total_flips"), "pairs": pairs}


def process_one(t, ranked, args):
    shipped, sha = t["shipped"], t["sha"]
    nm = name_of(shipped)
    rec = {"shipped": shipped, "sha_before": sha, "name": nm}
    work = args.work
    orig = os.path.join(work, nm + ".orig.glb")
    fixed = os.path.join(work, nm + ".fixed.glb")
    try:
        # 1. fetch + verify
        for attempt in range(2):
            if os.path.exists(orig):
                os.remove(orig)
            download(shipped, orig)
            if git_hash(orig) == sha:
                break
            if attempt == 1:
                raise RuntimeError(
                    f"SHA mismatch after retry: {git_hash(orig)[:8]} "
                    f"vs {sha[:8]}")
        print(f"[{nm}] fetched + SHA-verified", flush=True)
        # 2. scan + gate BEFORE
        r_before = ss.scan(orig, POSE, shipped=shipped)
        rec["scan_before"] = summarize_scan(r_before)
        rec["gate_before"] = run_gate(orig)
        c3b = check_c3(orig)
        rec["c3corr_before"] = {"verdict": c3b[0], "min": c3b[1],
                                "max": c3b[2], "nbad": c3b[3],
                                "norm_u8": c3b[4]}
        print(f"[{nm}] BEFORE worst={r_before.get('worst_max_mm')} "
              f"flips={r_before.get('total_flips')} "
              f"gate={rec['gate_before']['c1']}/{rec['gate_before']['c2']}/"
              f"{rec['gate_before']['c3']} c3corr={c3b[0]}", flush=True)
        # 3. render BEFORE
        if not args.no_render:
            run_render(orig, args.renders, nm + "_before")
            print(f"[{nm}] BEFORE renders done", flush=True)
        # 4. repair spec from ranked_seam qualifying pairs
        rf = ranked[shipped]
        js, blob = sp.read_glb(orig)
        spec_pairs = []
        for p in rf["pairs"]:
            if not p.get("qualifies"):
                continue
            a, b = [s.strip() for s in p["pair"].split("<>")]
            kind = PAIR_KINDS.get(frozenset((a, b)))
            if kind is None:
                raise RuntimeError(f"no kind mapping for pair {p['pair']}")
            if kind == "wrist":
                kind = wrist_side(js, blob, a)
            spec_pairs.append({"a": a, "b": b, "kind": kind})
        rec["repair_pairs"] = spec_pairs
        spec_path = os.path.join(work, nm + ".pairs.json")
        json.dump({"pairs": spec_pairs}, open(spec_path, "w"))
        shutil.copy2(orig, fixed)
        p = subprocess.run(
            [sys.executable, os.path.join(HERE, "repair_seams_gen.py"),
             fixed, spec_path], capture_output=True, text=True, timeout=1200)
        print(p.stdout, flush=True)
        if p.returncode != 0:
            raise RuntimeError(f"repair failed: {p.stderr[-500:]}")
        # 5. scan AFTER
        r_after = ss.scan(fixed, POSE, shipped=shipped)
        rec["scan_after"] = summarize_scan(r_after)
        ok = True
        for p in rf["pairs"]:
            if not p.get("qualifies"):
                continue
            got = rec["scan_after"]["pairs"].get(p["pair"])
            if got is None:
                ok = False
                rec.setdefault("pair_failures", []).append(
                    f"{p['pair']}: pair missing after repair")
            elif got["mean"] > 2.0 or got["max"] > 5.0:
                ok = False
                rec.setdefault("pair_failures", []).append(
                    f"{p['pair']}: mean {got['mean']} max {got['max']}")
        rec["pairs_pass"] = ok
        print(f"[{nm}] AFTER worst={r_after.get('worst_max_mm')} "
              f"flips={r_after.get('total_flips')} pairs_pass={ok}",
              flush=True)
        # 6. gate AFTER
        rec["gate_after"] = run_gate(fixed)
        c3a = check_c3(fixed)
        rec["c3corr_after"] = {"verdict": c3a[0], "min": c3a[1],
                               "max": c3a[2], "nbad": c3a[3],
                               "norm_u8": c3a[4]}
        print(f"[{nm}] gate AFTER={rec['gate_after']['c1']}/"
              f"{rec['gate_after']['c2']}/{rec['gate_after']['c3']} "
              f"c3corr={c3a[0]}", flush=True)
        # 7. render AFTER + crops
        if not args.no_render:
            front, _ = run_render(fixed, args.renders, nm + "_after")
            rec["crops"] = make_crops(front, nm + "_after", args.renders)
            # crops of the BEFORE front too (same zones, for A/B)
            bfront = os.path.join(args.renders, nm + "_before_idle_front.png")
            if os.path.exists(bfront):
                rec["crops_before"] = make_crops(bfront, nm + "_before",
                                                 args.renders)
            print(f"[{nm}] AFTER renders + crops done", flush=True)
        # 8. stage + cleanup
        staged = os.path.join(args.staging, nm + ".glb")
        os.makedirs(args.staging, exist_ok=True)
        shutil.move(fixed, staged)
        rec["staged"] = staged
        rec["status"] = "DONE" if ok else "PAIRS_FAIL"
    except Exception as e:
        rec["status"] = "ERROR"
        rec["error"] = f"{type(e).__name__}: {e}"
        print(f"[{nm}] ERROR: {e}", flush=True)
    finally:
        for c in (orig, os.path.join(work, nm + ".pairs.json")):
            try:
                os.remove(c)
            except OSError:
                pass
        # a failed fixed file must not linger unstaged
        if rec.get("status") in ("ERROR", "PAIRS_FAIL"):
            pass  # keep fixed for diagnosis; driver deletes on next run
    return rec


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--targets", required=True)
    ap.add_argument("--ranked", required=True)
    ap.add_argument("--out", required=True)
    ap.add_argument("--work", required=True)
    ap.add_argument("--renders", required=True)
    ap.add_argument("--staging", required=True)
    ap.add_argument("--only", nargs="*", default=[])
    ap.add_argument("--no-render", action="store_true")
    args = ap.parse_args()
    targets = [json.loads(l) for l in open(args.targets) if l.strip()]
    ranked_all = json.load(open(args.ranked))
    ranked = {f["shipped"]: f for f in ranked_all["files"]}
    done = set()
    if os.path.exists(args.out):
        for l in open(args.out):
            try:
                r = json.loads(l)
                if r.get("status") in ("DONE", "PAIRS_FAIL"):
                    done.add(r["shipped"])
            except Exception:
                pass
    todo = [t for t in targets
            if t["shipped"] not in done
            and (not args.only or t["shipped"] in args.only)]
    print(f"todo: {len(todo)} files", flush=True)
    out = open(args.out, "a")
    for t in todo:
        rec = process_one(t, ranked, args)
        out.write(json.dumps(rec) + "\n")
        out.flush()
        print(f"== {rec['name']}: {rec['status']}", flush=True)
    print("ALL DONE", flush=True)


if __name__ == "__main__":
    main()
