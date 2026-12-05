#!/usr/bin/env python3
"""fetch_scan.py — S1 full-run driver: fetch each shipped GLB from repo
main (contents API, raw Accept), verify SHA, scan seams, delete the GLB.

- Local verified copies (128-lane orig/, hash-checked vs the current
  main tree) are used without re-downloading; their meshopt files use
  the 128-lane decomp/ copies (derived from those verified originals).
- Meshopt files fetched fresh are decompressed on the fly with
  decomp_meshopt.py (lossless), scanned, then both copies deleted.
- Results append per file to results JSONL (resume-safe: skips shipped
  paths already present). Disk: at most 1-2 GLBs held at a time.

Usage:
  fetch_scan.py --meta meta.jsonl --out results.jsonl [--start N] [--count M]
  fetch_scan.py --meta meta.jsonl --out results.jsonl --locals-only
"""
import argparse
import json
import os
import struct
import subprocess
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import scan_seam as ss  # noqa: E402

GH = "/home/hatch/workspace/bannon-merge-coordinator/gh.sh"
REPO = "mhvnsnt/Bannon"
ORIG128 = "/home/hatch/workspace/bannon-unscanned-128/orig"
DECOMP128 = "/home/hatch/workspace/bannon-unscanned-128/decomp"
VENV_PY = "/home/hatch/workspace/bannon-era-fix/universal-audit/venv/bin/python"
DECOMP = "/home/hatch/workspace/bannon-era-fix/universal-audit/decomp_meshopt.py"
POSE = os.path.expanduser(
    "~/workspace/bannon-newer-models-landing/conv-ws3/idle_pose_2k26.json")
WORK = os.path.dirname(os.path.abspath(__file__))


def name_of(path):
    n = path
    for prefix in ("assets/models/", "assets/characters/"):
        if n.startswith(prefix):
            n = n[len(prefix):]
            break
    return n.replace("/", "__")


def glb_json(path):
    """Read only the JSON chunk of a GLB (cheap meshopt check)."""
    with open(path, "rb") as f:
        hdr = f.read(20)
        jlen = struct.unpack("<I", hdr[12:16])[0]
        return json.loads(f.read(jlen))


def is_meshopt(path):
    try:
        js = glb_json(path)
    except Exception:
        return False
    return any("EXT_meshopt_compression" in bv.get("extensions", {})
               for bv in js.get("bufferViews", []))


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


def decomp(src, dst):
    p = subprocess.run([VENV_PY, DECOMP, src, dst],
                       capture_output=True, text=True, timeout=600)
    if p.returncode != 0:
        raise RuntimeError(f"decomp failed: {(p.stderr or p.stdout)[-300:]}")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--meta", required=True)
    ap.add_argument("--out", required=True)
    ap.add_argument("--start", type=int, default=0)
    ap.add_argument("--count", type=int, default=0)
    ap.add_argument("--locals-only", action="store_true")
    args = ap.parse_args()

    meta = [json.loads(l) for l in open(args.meta) if l.strip()]
    local_verified = set()
    lv_path = os.path.join(WORK, "local_verified.json")
    if os.path.exists(lv_path):
        local_verified = set(json.load(open(lv_path)))

    done = set()
    if os.path.exists(args.out):
        for l in open(args.out):
            try:
                done.add(json.loads(l)["shipped"])
            except Exception:
                pass
    print(f"meta={len(meta)} local_verified={len(local_verified)} "
          f"already_done={len(done)}", flush=True)

    # locals first (no download), then the rest in inventory order
    ordered = sorted([m for m in meta if m["shipped"] in local_verified],
                     key=lambda m: m["shipped"])
    ordered += [m for m in meta if m["shipped"] not in local_verified]
    if args.locals_only:
        ordered = ordered[:len(local_verified)]
    if args.count:
        ordered = ordered[args.start:args.start + args.count]
    elif args.start:
        ordered = ordered[args.start:]
    todo = [m for m in ordered if m["shipped"] not in done]
    print(f"this run: {len(todo)} files", flush=True)

    pose = json.load(open(POSE))
    tmpdl = os.path.join(WORK, f"tmp_dl_{os.getpid()}.glb")
    tmpdc = os.path.join(WORK, f"tmp_decomp_{os.getpid()}.glb")
    out = open(args.out, "a")
    n = 0
    for m in todo:
        shipped, sha = m["shipped"], m["sha"]
        rec = {"shipped": shipped, "sha": sha, "owner": m.get("owner", "")}
        scan_path = None
        source = None
        cleanup = []
        try:
            if shipped in local_verified:
                lp = os.path.join(ORIG128, name_of(shipped))
                if not os.path.exists(lp):
                    raise RuntimeError("verified local copy missing from disk")
                if is_meshopt(lp):
                    dp = os.path.join(DECOMP128, name_of(shipped))
                    if os.path.exists(dp):
                        scan_path, source = dp, "local128_decomp"
                    else:
                        decomp(lp, tmpdc)
                        scan_path, source = tmpdc, "local128_decomp_fresh"
                        cleanup.append(tmpdc)
                else:
                    scan_path, source = lp, "local128"
            else:
                for attempt in range(2):
                    if os.path.exists(tmpdl):
                        os.remove(tmpdl)
                    download(shipped, tmpdl)
                    if git_hash(tmpdl) == sha:
                        break
                    if attempt == 1:
                        raise RuntimeError(
                            f"SHA mismatch after retry: {git_hash(tmpdl)[:8]} "
                            f"vs {sha[:8]}")
                cleanup.append(tmpdl)
                if is_meshopt(tmpdl):
                    decomp(tmpdl, tmpdc)
                    scan_path, source = tmpdc, "fetched_decomp"
                    cleanup.append(tmpdc)
                else:
                    scan_path, source = tmpdl, "fetched"
            r = ss.scan(scan_path, pose, shipped=shipped)
            r["source"] = source
            r["meshopt"] = source.endswith("decomp") or "decomp" in source
            rec.update(r)
        except Exception as e:
            rec.update({"status": "ERROR",
                        "reason": f"{type(e).__name__}: {e}"})
        finally:
            for c in cleanup:
                try:
                    os.remove(c)
                except OSError:
                    pass
        out.write(json.dumps(rec) + "\n")
        out.flush()
        n += 1
        if n % 10 == 0:
            print(f"  {n}/{len(todo)} {shipped} -> "
                  f"{rec.get('status')} {rec.get('body_type','')} "
                  f"worst={rec.get('worst_max_mm')}", flush=True)
    print(f"DONE {n} files -> {args.out}", flush=True)


if __name__ == "__main__":
    main()
