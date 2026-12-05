#!/usr/bin/env python3
"""process_uv.py — C-UV per-file driver: fetch, gate, render BEFORE,
UV-remap (diag_uv.apply_fix), gate, render AFTER + leg A/B sheet,
stage. Appends one record per file to results.jsonl (resume-safe:
skips shipped paths already recorded DONE).

Usage:
  process_uv.py --targets targets.jsonl --out results.jsonl
                --work DIR --renders DIR --staging DIR
                [--only shipped_path ...]
Steps per file:
  1. fetch shipped blob from repo main, git-hash verify vs targets sha
  2. gate_crush BEFORE
  3. render BEFORE (Blender, front+threeq PNG 768x1024, real 2K26 idle)
  4. diag_uv.apply_fix (diagnose + copy-remap + verify; raises on any
     verification failure — no guesses shipped)
  5. gate_crush AFTER — must equal BEFORE (UV-only edit)
  6. render AFTER + leg-crop A/B sheet
  7. stage fixed GLB, delete original + intermediates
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
sys.path.insert(0, HERE)
import diag_uv  # noqa: E402

GH = os.path.join(WS, "bannon-merge-coordinator/gh.sh")
REPO = "mhvnsnt/Bannon"
BLENDER = os.path.join(WS, "bin/blender-4.0.2-linux-x64/blender")
GATE = os.path.join(WS, "bannon-era-fix/gate_crush.py")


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


def make_leg_sheet(renders_dir, nm):
    """Before|after leg-crop A/B sheet from the front renders."""
    from PIL import Image
    b = Image.open(os.path.join(renders_dir, nm + "_before_idle_front.png"))
    a = Image.open(os.path.join(renders_dir, nm + "_after_idle_front.png"))
    w, h = b.size
    box = (int(w * 0.18), int(h * 0.42), int(w * 0.82), int(h * 0.92))
    bc = b.crop(box)
    ac = a.crop(box)
    bc = bc.resize((bc.width * 2, bc.height * 2), Image.LANCZOS)
    ac = ac.resize((ac.width * 2, ac.height * 2), Image.LANCZOS)
    sheet = Image.new("RGB", (bc.width + ac.width + 12, bc.height),
                      (40, 40, 40))
    sheet.paste(bc, (0, 0))
    sheet.paste(ac, (bc.width + 12, 0))
    p = os.path.join(renders_dir, nm + "_ab_legs.png")
    sheet.save(p)
    return p


def process_one(t, args):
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
        # 2. gate BEFORE
        rec["gate_before"] = run_gate(orig)
        print(f"[{nm}] gate BEFORE={rec['gate_before']['c1']}/"
              f"{rec['gate_before']['c2']}/{rec['gate_before']['c3']}",
              flush=True)
        # 3. render BEFORE
        run_render(orig, args.renders, nm + "_before")
        print(f"[{nm}] BEFORE renders done", flush=True)
        # 4. UV fix (diagnose + remap + verify; raises on failure)
        fix_rec = diag_uv.apply_fix(orig, fixed)
        rec["fix"] = fix_rec
        print(f"[{nm}] UV fix OK: bad={fix_rec['bad_side']} "
              f"axis={fix_rec['axis_fallback']:.5f} "
              f"changed={fix_rec['n_changed_u']}u "
              f"stageB={fix_rec['n_stageB_remapped']}", flush=True)
        # 5. gate AFTER — must equal BEFORE
        rec["gate_after"] = run_gate(fixed)
        gb, ga = rec["gate_before"], rec["gate_after"]
        gate_same = (gb["c1"] == ga["c1"] and gb["c2"] == ga["c2"]
                     and gb["c3"] == ga["c3"]
                     and gb["c1_taper"] == ga["c1_taper"]
                     and gb["c1_dip"] == ga["c1_dip"])
        rec["gate_same"] = gate_same
        print(f"[{nm}] gate AFTER={ga['c1']}/{ga['c2']}/{ga['c3']} "
              f"same={gate_same}", flush=True)
        if not gate_same:
            raise RuntimeError("gate values changed after UV-only edit")
        # 6. render AFTER + leg A/B sheet
        run_render(fixed, args.renders, nm + "_after")
        rec["leg_sheet"] = make_leg_sheet(args.renders, nm)
        print(f"[{nm}] AFTER renders + leg sheet done", flush=True)
        # 7. stage + cleanup
        staged = os.path.join(args.staging, nm + ".glb")
        os.makedirs(args.staging, exist_ok=True)
        shutil.move(fixed, staged)
        rec["staged"] = staged
        rec["sha_after"] = git_hash(staged)
        rec["status"] = "DONE"
    except Exception as e:
        rec["status"] = "ERROR"
        rec["error"] = f"{type(e).__name__}: {e}"
        print(f"[{nm}] ERROR: {e}", flush=True)
    finally:
        for c in (orig,):
            try:
                os.remove(c)
            except OSError:
                pass
        # a failed fixed file must not linger unstaged
        if rec.get("status") == "ERROR" and os.path.exists(fixed):
            try:
                os.remove(fixed)
            except OSError:
                pass
    return rec


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--targets", required=True)
    ap.add_argument("--out", required=True)
    ap.add_argument("--work", required=True)
    ap.add_argument("--renders", required=True)
    ap.add_argument("--staging", required=True)
    ap.add_argument("--only", nargs="*", default=[])
    args = ap.parse_args()
    targets = [json.loads(l) for l in open(args.targets) if l.strip()]
    done = set()
    if os.path.exists(args.out):
        for l in open(args.out):
            try:
                r = json.loads(l)
                if r.get("status") in ("DONE",):
                    done.add(r["shipped"])
            except Exception:
                pass
    todo = [t for t in targets
            if t["shipped"] not in done
            and (not args.only or t["shipped"] in args.only)]
    print(f"todo: {len(todo)} files", flush=True)
    out = open(args.out, "a")
    for t in todo:
        rec = process_one(t, args)
        out.write(json.dumps(rec) + "\n")
        out.flush()
        print(f"== {rec['name']}: {rec['status']}", flush=True)
    print("ALL DONE", flush=True)


if __name__ == "__main__":
    main()
