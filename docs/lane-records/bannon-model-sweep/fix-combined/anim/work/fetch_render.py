#!/usr/bin/env python3
"""fetch_render.py — C-ANIM phase 1: per file, fetch the shipped blob from
repo main (contents API, raw Accept), verify SHA, decompress (meshopt),
probe facing, render BEFORE front+threeq+back + REST front, delete GLBs.

Resume-safe: appends one JSONL record per file to adjudications.jsonl;
skips shipped paths already present. At most ~200MB of GLBs on disk
at a time (1 shipped + 1 decomp + 1 stripped).

Usage: fetch_render.py --start N --count M [--log LOG]
"""
import argparse
import hashlib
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
SHARED_DECOMP = "/home/hatch/workspace/bannon-era-fix/universal-audit/decomp"
BLENDER = "/home/hatch/workspace/bin/blender-4.0.2-linux-x64/blender"
POSE = "/home/hatch/workspace/bannon-jericho-eras/tools/idle_pose_2k26.json"
RENDER = os.path.join(WORK, "render_anim.py")
STRIP = os.path.join(WORK, "strip_animation.py")
PROBE = os.path.join(WORK, "probe_facing.py")
META = os.path.join(WORK, "meta.jsonl")
OUT = os.path.join(WORK, "adjudications.jsonl")
FACING = os.path.join(WORK, "facing.json")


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


def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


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


def decomp(src, dst):
    p = subprocess.run([VENV_PY, DECOMP, src, dst],
                       capture_output=True, text=True, timeout=900)
    if p.returncode != 0:
        raise RuntimeError(f"decomp failed: {(p.stderr or p.stdout)[-300:]}")


def strip(src, dst):
    p = subprocess.run([sys.executable, STRIP, src, dst],
                       capture_output=True, text=True, timeout=300)
    if p.returncode != 0:
        raise RuntimeError(f"strip failed: {(p.stderr or p.stdout)[-300:]}")
    return p.stdout.strip()


def glb_json(path):
    with open(path, "rb") as f:
        hdr = f.read(20)
        jlen = struct.unpack("<I", hdr[12:16])[0]
        return json.loads(f.read(jlen))


def png_ok(path):
    """Cheap PNG validity: signature + IEND trailer present."""
    try:
        with open(path, "rb") as f:
            head = f.read(8)
            f.seek(-12, 2)
            tail = f.read(12)
        return head == b"\x89PNG\r\n\x1a\n" and tail[4:8] == b"IEND"
    except OSError:
        return False


def render(glbdir, outdir, facing_json):
    os.makedirs("/tmp/xdg-runtime", exist_ok=True)
    env = dict(os.environ)
    env["XDG_RUNTIME_DIR"] = "/tmp/xdg-runtime"
    env.pop("WAYLAND_DISPLAY", None)
    env["LD_LIBRARY_PATH"] = (os.path.expanduser(
        "~/workspace/.blender-libs/usr/lib/x86_64-linux-gnu"))
    env["BANNON_IDLE_POSE"] = POSE
    env["BANNON_FACING_JSON"] = facing_json
    cmd = ["xvfb-run", "-a", BLENDER, "-b", "--python", RENDER,
           "--", glbdir, outdir]
    log = os.path.join(LANE, "logs",
                       f"render_{os.path.basename(glbdir)}.log")
    with open(log, "w") as lf:
        p = subprocess.run(cmd, stdout=lf, stderr=subprocess.STDOUT,
                           env=env, timeout=3300)
    if p.returncode != 0:
        raise RuntimeError(f"blender failed (see {log})")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--start", type=int, default=0)
    ap.add_argument("--count", type=int, default=0)
    args = ap.parse_args()

    meta = [json.loads(l) for l in open(META) if l.strip()]
    done = set()
    if os.path.exists(OUT):
        for l in open(OUT):
            try:
                done.add(json.loads(l)["shipped"])
            except Exception:
                pass
    facing = {}
    if os.path.exists(FACING):
        facing = json.load(open(FACING))
    todo = meta[args.start:args.start + args.count] if args.count \
        else meta[args.start:]
    todo = [m for m in todo if m["shipped"] not in done]
    print(f"meta={len(meta)} done={len(done)} this run={len(todo)}",
          flush=True)

    tmpdir = os.path.join(WORK, "tmp")
    os.makedirs(tmpdir, exist_ok=True)
    before_dir = os.path.join(LANE, "renders", "before")
    rest_dir = os.path.join(LANE, "renders", "rest")
    os.makedirs(before_dir, exist_ok=True)
    os.makedirs(rest_dir, exist_ok=True)

    out = open(OUT, "a")
    for m in todo:
        shipped, sha = m["shipped"], m["sha"]
        name = name_of(shipped)
        rec = {"shipped": shipped, "sha": sha, "clip": m["clip"],
               "channels_csv": m["channels"], "name": name}
        print(f"=== {name} ({m['clip']} {m['channels']}ch) ===", flush=True)
        tmp_ship = os.path.join(tmpdir, f"{name}__ship.glb")
        tmp_dec = os.path.join(tmpdir, f"{name}__decomp.glb")
        stage = os.path.join(tmpdir, f"stage_{name}")
        try:
            # Delete any stale renders for this file first: a SIGTERM
            # mid-render can leave a truncated PNG that the render
            # script's size>0 resume check would wrongly skip (U5
            # lesson). Each file's render is atomic per driver run.
            for d, pat in ((before_dir, name), (rest_dir, name + "__rest")):
                for f in os.listdir(d):
                    if f.startswith(pat + "_true_"):
                        os.remove(os.path.join(d, f))
            t0 = time.time()
            download(shipped, tmp_ship)
            got = git_hash(tmp_ship)
            if got != sha:
                raise RuntimeError(
                    f"SHA mismatch: {got[:8]} vs expected {sha[:8]}")
            rec["fetch_sha_ok"] = True
            rec["shipped_bytes"] = os.path.getsize(tmp_ship)
            decomp(tmp_ship, tmp_dec)
            rec["decomp_bytes"] = os.path.getsize(tmp_dec)
            # shared-decomp comparison (5 Idle files have one)
            shared = os.path.join(
                SHARED_DECOMP,
                "bannon-movement__fix__repo__assets__characters__"
                + name.replace("__", "__") + ".glb.glb")
            if os.path.exists(shared):
                rec["shared_decomp_match"] = (
                    sha256_file(shared) == sha256_file(tmp_dec))
            js = glb_json(tmp_dec)
            anims = js.get("animations", [])
            rec["animations"] = [
                {"name": a.get("name"),
                 "channels": len(a.get("channels", []))}
                for a in anims]
            rec["n_meshes"] = len(js.get("meshes", []))
            rec["n_skins"] = len(js.get("skins", []))
            # facing probe on the decomp copy
            p = subprocess.run([sys.executable, PROBE, tmp_dec],
                               capture_output=True, text=True, timeout=300)
            if p.returncode != 0:
                raise RuntimeError(f"probe failed: {p.stderr[-300:]}")
            pr = json.loads(p.stdout.strip().splitlines()[0])
            facing[name] = pr
            facing[name + "__rest"] = dict(pr, name=name + "__rest")
            json.dump(facing, open(FACING, "w"), indent=1)
            rec["facing"] = pr
            # stage + strip + render
            os.makedirs(stage, exist_ok=True)
            shutil.copy(tmp_dec, os.path.join(stage, f"{name}.glb"))
            strip_out = strip(tmp_dec,
                              os.path.join(stage, f"{name}__rest.glb"))
            rec["strip_stdout"] = strip_out.splitlines()[0] \
                if strip_out else ""
            render(stage, before_dir, FACING)
            # move rest render(s) to renders/rest/
            for f in os.listdir(before_dir):
                if f.startswith(name + "__rest_"):
                    shutil.move(os.path.join(before_dir, f),
                                os.path.join(rest_dir, f))
            renders = {
                "front": png_ok(os.path.join(
                    before_dir, f"{name}_true_front.png")),
                "threeq": png_ok(os.path.join(
                    before_dir, f"{name}_true_threeq.png")),
                "back": png_ok(os.path.join(
                    before_dir, f"{name}_true_back.png")),
                "rest_front": png_ok(os.path.join(
                    rest_dir, f"{name}__rest_true_front.png")),
            }
            if os.path.exists(os.path.join(
                    before_dir, f"{name}_true_side.png")):
                renders["side"] = png_ok(os.path.join(
                    before_dir, f"{name}_true_side.png"))
            rec["renders_ok"] = renders
            if not all(renders.values()):
                raise RuntimeError(f"render PNG check failed: {renders}")
            rec["status"] = "RENDERED"
            rec["elapsed_s"] = round(time.time() - t0, 1)
            print(f"  RENDERED in {rec['elapsed_s']}s facing={pr['facing']} "
                  f"(v1 {pr['v1']} v2 {pr['v2']} agree={pr['agree_axis']})",
                  flush=True)
        except Exception as e:
            rec["status"] = "ERROR"
            rec["reason"] = f"{type(e).__name__}: {e}"
            print(f"  ERROR: {e}", flush=True)
        finally:
            for pth in (tmp_ship, tmp_dec):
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
