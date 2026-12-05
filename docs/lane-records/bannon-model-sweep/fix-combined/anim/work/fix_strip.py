#!/usr/bin/env python3
"""fix_strip.py — C-ANIM phase 2 (U5's proven procedure): for each
verdict=STRIP file, re-fetch the shipped blob, verify SHA, decompress,
gate BEFORE, strip `animations` from the decomp copy, re-compress with
gltfpack -cc, re-decompress + KD-tree-verify + re-gate + re-render
after front+threeq+back, stage the fixed GLB in fixed/.

Reads verdicts.jsonl (verdict STRIP only). Appends fix records to
fixes.jsonl; skips names already present. Deletes all intermediates
except fixed/*.glb + after renders.
Usage: fix_strip.py [--names a,b] [--start N --count M]
"""
import argparse
import json
import os
import shutil
import struct
import subprocess
import sys
import time

WORK = os.path.dirname(os.path.abspath(__file__))
LANE = os.path.dirname(WORK)
GH = "/home/hatch/workspace/bannon-merge-coordinator/gh.sh"
REPO = "mhvnsnt/Bannon"
VENV_PY = "/home/hatch/workspace/bannon-era-fix/universal-audit/venv/bin/python"
DECOMP = "/home/hatch/workspace/bannon-era-fix/universal-audit/decomp_meshopt.py"
BLENDER = "/home/hatch/workspace/bin/blender-4.0.2-linux-x64/blender"
POSE = "/home/hatch/workspace/bannon-jericho-eras/tools/idle_pose_2k26.json"
RENDER = os.path.join(WORK, "render_anim.py")
STRIP = os.path.join(WORK, "strip_animation.py")
KDTREE = os.path.join(WORK, "kdtree_compare.py")
GATE = "/home/hatch/workspace/bannon-era-fix/gate_crush.py"
VERIFY_C3 = os.path.join(WORK, "verify_c3_normalized.py")
GLTFPACK = "/home/hatch/workspace/bin/gltfpack"
META = os.path.join(WORK, "meta.jsonl")
VERDICTS = os.path.join(WORK, "verdicts.jsonl")
OUT = os.path.join(WORK, "fixes.jsonl")
FACING = os.path.join(WORK, "facing.json")


def git_hash(path):
    return subprocess.run(["git", "hash-object", path],
                          capture_output=True, text=True).stdout.strip()


def download(shipped, dst):
    cmd = [GH, "api", "-H", "Accept: application/vnd.github.raw",
           f"repos/{REPO}/contents/{shipped}?ref=main"]
    last = ""
    for att in range(5):
        if os.path.exists(dst):
            os.remove(dst)
        with open(dst, "wb") as f:
            p = subprocess.run(cmd, stdout=f, stderr=subprocess.PIPE,
                               timeout=900)
        if p.returncode == 0 and os.path.getsize(dst) > 0:
            return
        last = p.stderr.decode()[:300]
        print(f"  download attempt {att+1} failed: {last}", flush=True)
        time.sleep([5, 10, 20, 40, 60][att])
    raise RuntimeError(f"download failed after 5 attempts: {last}")


def run(cmd, timeout=900):
    p = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
    return p


def decomp(src, dst):
    p = run([VENV_PY, DECOMP, src, dst])
    if p.returncode != 0:
        raise RuntimeError(f"decomp failed: {(p.stderr or p.stdout)[-300:]}")


def gate(glb, json_out):
    """Run gate_crush.py; return (results dict, exit code)."""
    p = run([sys.executable, GATE, "--json", json_out, glb], timeout=600)
    res = {}
    if os.path.exists(json_out):
        try:
            parsed = json.load(open(json_out))
            # gate_crush.py writes a LIST of per-file results; wrap it
            # so the _exit/_stdout_tail keys below are legal.
            res = {"results": parsed} if isinstance(parsed, list) else parsed
        except Exception:
            res = {"_parse_error": open(json_out).read()[:200]}
    res["_exit"] = p.returncode
    res["_stdout_tail"] = (p.stdout or "")[-500:]
    return res


def verify_c3(glb):
    """Corrected C3: honors `normalized` uint8 weights (gate_crush.py's
    acc() sums raw 0-255 values and false-FAILS uint8-normalized files).
    Calls check_c3() from verify_c3_normalized.py directly on the GLB
    instead of running its main(), which audits a hardcoded file list
    and ignores its argv."""
    import importlib.util
    spec = importlib.util.spec_from_file_location(
        "v3n", os.path.join(WORK, "verify_c3_normalized.py"))
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    verdict, mn, mx, n_bad, norm = mod.check_c3(glb)
    return {"verdict": verdict, "min": mn, "max": mx,
            "n_bad": n_bad, "uint8_normalized": norm}


def glb_json(path):
    with open(path, "rb") as f:
        hdr = f.read(20)
        jlen = struct.unpack("<I", hdr[12:16])[0]
        return json.loads(f.read(jlen))


def png_ok(path):
    try:
        with open(path, "rb") as f:
            head = f.read(8)
            f.seek(-12, 2)
            tail = f.read(12)
        return head == b"\x89PNG\r\n\x1a\n" and tail[4:8] == b"IEND"
    except OSError:
        return False


def render(glbdir, outdir):
    os.makedirs("/tmp/xdg-runtime", exist_ok=True)
    env = dict(os.environ)
    env["XDG_RUNTIME_DIR"] = "/tmp/xdg-runtime"
    env.pop("WAYLAND_DISPLAY", None)
    env["LD_LIBRARY_PATH"] = os.path.expanduser(
        "~/workspace/.blender-libs/usr/lib/x86_64-linux-gnu")
    env["BANNON_IDLE_POSE"] = POSE
    env["BANNON_FACING_JSON"] = FACING
    cmd = ["xvfb-run", "-a", BLENDER, "-b", "--python", RENDER,
           "--", glbdir, outdir]
    log = os.path.join(LANE, "logs",
                       f"render_after_{os.path.basename(glbdir)}.log")
    with open(log, "w") as lf:
        p = subprocess.run(cmd, stdout=lf, stderr=subprocess.STDOUT,
                           env=env, timeout=3300)
    if p.returncode != 0:
        raise RuntimeError(f"blender failed (see {log})")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--names", default="")
    ap.add_argument("--start", type=int, default=0)
    ap.add_argument("--count", type=int, default=0)
    args = ap.parse_args()

    meta = {json.loads(l)["shipped"]: json.loads(l)
            for l in open(META) if l.strip()}
    verdicts = [json.loads(l) for l in open(VERDICTS) if l.strip()]
    strips = [v for v in verdicts if v.get("verdict") == "STRIP"]
    if args.names:
        want = set(args.names.split(","))
        strips = [v for v in strips if v["name"] in want]
    if args.count:
        strips = strips[args.start:args.start + args.count]
    elif args.start:
        strips = strips[args.start:]
    done = set()
    if os.path.exists(OUT):
        for l in open(OUT):
            try:
                done.add(json.loads(l)["name"])
            except Exception:
                pass
    todo = [v for v in strips if v["name"] not in done]
    print(f"strip verdicts={len(strips)} done={len(done)} "
          f"this run={len(todo)}", flush=True)

    tmpdir = os.path.join(WORK, "tmp")
    os.makedirs(tmpdir, exist_ok=True)
    fixed_dir = os.path.join(LANE, "fixed")
    after_dir = os.path.join(LANE, "renders", "after")
    os.makedirs(fixed_dir, exist_ok=True)
    os.makedirs(after_dir, exist_ok=True)

    out = open(OUT, "a")
    for v in todo:
        name, shipped = v["name"], v["shipped"]
        sha = meta[shipped]["sha"]
        rec = {"name": name, "shipped": shipped, "sha": sha,
               "clip": v["clip"], "channels": v["channels"]}
        print(f"=== FIX {name} ===", flush=True)
        tmp_ship = os.path.join(tmpdir, f"{name}__ship.glb")
        tmp_dec = os.path.join(tmpdir, f"{name}__decomp.glb")
        tmp_strip = os.path.join(tmpdir, f"{name}__stripped.glb")
        tmp_fixed = os.path.join(tmpdir, f"{name}__fixed.glb")
        tmp_fdec = os.path.join(tmpdir, f"{name}__fixed_decomp.glb")
        stage = os.path.join(tmpdir, f"stage_after_{name}")
        gate_b = os.path.join(tmpdir, f"{name}__gate_before.json")
        gate_a = os.path.join(tmpdir, f"{name}__gate_after.json")
        try:
            # Delete any stale after-renders for this file first (a
            # SIGTERM mid-render can leave a truncated PNG that the
            # render script's size>0 resume check would wrongly skip).
            for f in os.listdir(after_dir):
                if f.startswith(name + "_true_"):
                    os.remove(os.path.join(after_dir, f))
            t0 = time.time()
            download(shipped, tmp_ship)
            got = git_hash(tmp_ship)
            if got != sha:
                raise RuntimeError(
                    f"SHA mismatch: {got[:8]} vs expected {sha[:8]}")
            rec["fetch_sha_ok"] = True
            decomp(tmp_ship, tmp_dec)
            rec["gate_before"] = gate(tmp_dec, gate_b)
            rec["c3_before"] = verify_c3(tmp_dec)
            p = run([sys.executable, STRIP, tmp_dec, tmp_strip])
            if p.returncode != 0:
                raise RuntimeError(f"strip failed: {p.stderr[-300:]}")
            rec["strip_stdout"] = p.stdout.strip().splitlines()[0]
            p = run([GLTFPACK, "-cc", "-i", tmp_strip, "-o", tmp_fixed],
                    timeout=900)
            rec["gltfpack_stdout"] = ((p.stdout or "") +
                                      (p.stderr or ""))[-600:]
            if p.returncode != 0:
                raise RuntimeError(f"gltfpack failed: {p.stderr[-300:]}")
            rec["fixed_bytes"] = os.path.getsize(tmp_fixed)
            rec["fixed_sha256"] = __import__("hashlib").sha256(
                open(tmp_fixed, "rb").read()).hexdigest()
            # fixed file must carry NO animations key
            fjs = glb_json(tmp_fixed)
            rec["fixed_has_animations"] = "animations" in fjs
            if "animations" in fjs:
                raise RuntimeError("fixed file still has animations key")
            decomp(tmp_fixed, tmp_fdec)
            p = run([sys.executable, KDTREE, tmp_dec, tmp_fdec, "50000"],
                    timeout=900)
            rec["kdtree_stdout"] = (p.stdout or "")[-1200:]
            if p.returncode != 0:
                raise RuntimeError("KD-tree geometry check FAILED:\n"
                                   + (p.stdout or "")[-800:])
            for line in (p.stdout or "").splitlines():
                if line.startswith("JSON "):
                    rec["kdtree"] = json.loads(line[5:])
            rec["gate_after"] = gate(tmp_fdec, gate_a)
            rec["c3_after"] = verify_c3(tmp_fdec)
            # after-renders from the re-decompressed fixed file
            os.makedirs(stage, exist_ok=True)
            shutil.copy(tmp_fdec, os.path.join(stage, f"{name}.glb"))
            render(stage, after_dir)
            renders = {k: png_ok(os.path.join(
                after_dir, f"{name}_true_{k}.png"))
                for k in ("front", "threeq", "back")}
            rec["renders_ok"] = renders
            if not all(renders.values()):
                raise RuntimeError(f"after-render PNG check failed: {renders}")
            shutil.copy(tmp_fixed,
                        os.path.join(fixed_dir, f"{name}.glb"))
            rec["status"] = "FIXED"
            rec["elapsed_s"] = round(time.time() - t0, 1)
            print(f"  FIXED in {rec['elapsed_s']}s "
                  f"fixed={rec['fixed_bytes']}B", flush=True)
        except Exception as e:
            rec["status"] = "ERROR"
            rec["reason"] = f"{type(e).__name__}: {e}"
            print(f"  ERROR: {e}", flush=True)
        finally:
            for pth in (tmp_ship, tmp_dec, tmp_strip, tmp_fixed, tmp_fdec,
                        gate_b, gate_a):
                try:
                    os.remove(pth)
                except OSError:
                    pass
            shutil.rmtree(stage, ignore_errors=True)
        out.write(json.dumps(rec) + "\n")
        out.flush()
    out.close()
    print("DONE", flush=True)


if __name__ == "__main__":
    main()
