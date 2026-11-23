#!/usr/bin/env python3
"""scaleup_run.py — resumable runner for the VPW2 scale-up render plan.

Reads work/scaleup_plan.json (built by scaleup_plan.py), renders each job
with work/compose.py --single on the real rigged body, verifies every output
with a full decode, and logs progress. Safe to re-run: jobs whose outputs
already exist and decode are skipped.

Outputs go DIRECTLY to renders/vpw2/<wrestler>/<move> (workspace) — /tmp was
wiped twice on 2026-11-20, so finished videos never sit only in /tmp. Frames
live in /tmp during a job and are deleted after assembly (no --keep-frames:
33k frames would not fit the 512M tmpfs).

Deduped jobs (same anims, many wrestlers) are rendered ONCE; the other
wrestlers' paths get HARD LINKS (same inode, zero extra disk).

Usage:
  python3 work/scaleup_run.py [--plan work/scaleup_plan.json]
      [--kind shared_exact|shared_family|vpw2_only] [--wrestler NAME]
      [--limit N] [--start-job ID] [--dry-run]
  Progress: work/scaleup_progress.jsonl (one JSON object per finished job).
  Stop anytime with Ctrl-C / kill: re-running resumes from the plan.
"""
import argparse
import json
import os
import subprocess
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
COMPOSE = os.path.join(HERE, "compose.py")
ANIMS = os.path.join(ROOT, "vpw2-clips", "anims")
CHAIN_DIR = "/tmp/scaleup_chain"


def log_progress(path, rec):
    with open(path, "a") as f:
        f.write(json.dumps(rec) + "\n")


def decode_ok(path):
    """Full-decode check: returns (ok, n_frames)."""
    if not os.path.exists(path) or os.path.getsize(path) == 0:
        return False, 0
    r = subprocess.run(["ffprobe", "-v", "error", "-count_frames",
                        "-select_streams", "v:0",
                        "-show_entries", "stream=nb_read_frames",
                        "-of", "csv=p=0", path],
                       capture_output=True, text=True)
    try:
        n = int(r.stdout.strip())
    except ValueError:
        return False, 0
    return n > 0, n


def chain_clips(file_ids, out_path):
    """Concatenate anim clip JSONs (seam de-dup, same rule as chain_clips.py).
    Single clip: copy as-is. Returns the path to use as the compose input."""
    if len(file_ids) == 1:
        return os.path.join(ANIMS, file_ids[0] + ".json")
    keys = []
    t_off = 0.0
    meta = None
    for i, fid in enumerate(file_ids):
        with open(os.path.join(ANIMS, fid + ".json")) as f:
            d = json.load(f)
        if meta is None:
            meta = {k: v for k, v in d.items() if k not in ("keys", "dur")}
            meta["_chained_from"] = []
        meta["_chained_from"].append(fid)
        ks = d["keys"]
        if i > 0:
            ks = ks[1:]
        for k in ks:
            keys.append({"t": round(k["t"] + t_off, 4), "pose": k["pose"]})
        t_off = keys[-1]["t"] + (1.0 / 60.0)
    out = {"dur": round(keys[-1]["t"] + 1.0 / 60.0, 4), "keys": keys}
    out.update(meta)
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    with open(out_path, "w") as f:
        json.dump(out, f)
    return out_path


def link_also_for(job, progress_path):
    """Hard-link the rendered outputs into each also_for wrestler path."""
    src_mp4 = os.path.join(ROOT, job["out"] + ".mp4")
    src_gif = os.path.join(ROOT, job["out"] + ".gif")
    n = 0
    for other in job.get("also_for", []):
        for ext, src in ((".mp4", src_mp4), (".gif", src_gif)):
            dst = os.path.join(ROOT, other["out"] + ext)
            if os.path.exists(dst):
                continue
            os.makedirs(os.path.dirname(dst), exist_ok=True)
            try:
                os.link(src, dst)
                n += 1
            except OSError:
                # fallback: plain copy (different fs — should not happen)
                import shutil
                shutil.copyfile(src, dst)
                n += 1
    return n


def run_job(job, progress_path):
    out_base = os.path.join(ROOT, job["out"])
    mp4, gif = out_base + ".mp4", out_base + ".gif"
    ok1, _ = decode_ok(mp4)
    ok2, _ = decode_ok(gif)
    if ok1 and ok2:
        return "skipped"
    os.makedirs(os.path.dirname(out_base), exist_ok=True)
    os.makedirs(CHAIN_DIR, exist_ok=True)
    tag = job["id"]
    p1 = chain_clips(job["p1"], os.path.join(CHAIN_DIR, tag + "__P1.json"))
    p2 = None
    if job["p2"]:
        p2 = chain_clips(job["p2"],
                         os.path.join(CHAIN_DIR, tag + "__P2.json"))
    cmd = [sys.executable, COMPOSE, "--single",
           "--move", job["move"], "--wrestler", f"{job['wrestler']} (VPW2)",
           "--left", p1, "--out", out_base]
    if p2:
        cmd += ["--left-recv", p2]
    t0 = time.time()
    r = subprocess.run(cmd, capture_output=True, text=True)
    dur = time.time() - t0
    # clean chained temp files (single-clip inputs were never copied)
    for tmp in (os.path.join(CHAIN_DIR, tag + "__P1.json"),
                os.path.join(CHAIN_DIR, tag + "__P2.json")):
        try:
            os.remove(tmp)
        except OSError:
            pass
    if r.returncode != 0:
        tail = (r.stdout + r.stderr)[-800:]
        log_progress(progress_path, {"job": job["id"], "status": "failed",
                                     "secs": round(dur, 1), "err": tail})
        print(f"FAILED {job['id']} ({dur:.0f}s)\n{tail}", flush=True)
        return "failed"
    ok1, n1 = decode_ok(mp4)
    ok2, n2 = decode_ok(gif)
    if not (ok1 and ok2):
        log_progress(progress_path, {"job": job["id"], "status": "bad_output",
                                     "secs": round(dur, 1),
                                     "mp4_frames": n1, "gif_frames": n2})
        print(f"BAD OUTPUT {job['id']} (mp4 {n1}f / gif {n2}f)", flush=True)
        return "bad_output"
    nlinks = link_also_for(job, progress_path)
    rec = {"job": job["id"], "status": "done", "secs": round(dur, 1),
           "mp4_frames": n1, "gif_frames": n2,
           "mp4_bytes": os.path.getsize(mp4),
           "gif_bytes": os.path.getsize(gif),
           "links": nlinks, "flags": job["flags"]}
    log_progress(progress_path, rec)
    print(f"DONE {job['id']} ({dur:.0f}s, {n1}f, +{nlinks} links) "
          f"[{','.join(job['flags']) or 'clean'}]", flush=True)
    return "done"


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--plan", default=os.path.join(HERE, "scaleup_plan.json"))
    p.add_argument("--kind", default=None)
    p.add_argument("--wrestler", default=None)
    p.add_argument("--limit", type=int, default=0)
    p.add_argument("--start-job", default=None)
    p.add_argument("--dry-run", action="store_true")
    args = p.parse_args()
    plan = json.load(open(args.plan))
    jobs = plan["jobs"]
    if args.kind:
        jobs = [j for j in jobs if j["kind"] == args.kind]
    if args.wrestler:
        jobs = [j for j in jobs
                if args.wrestler.lower() in j["wrestler"].lower()]
    if args.start_job:
        idx = [j["id"] for j in jobs].index(args.start_job)
        jobs = jobs[idx:]
    if args.limit:
        jobs = jobs[: args.limit]
    print(f"{len(jobs)} jobs selected")
    if args.dry_run:
        for j in jobs:
            print(f"  {j['id']}: P1={j['p1']} P2={j['p2']} "
                  f"-> {j['out']} [{','.join(j['flags']) or 'clean'}]")
        return
    progress_path = os.path.join(HERE, "scaleup_progress.jsonl")
    counts = {"done": 0, "failed": 0, "bad_output": 0, "skipped": 0}
    for i, job in enumerate(jobs):
        print(f"[{i + 1}/{len(jobs)}] {job['id']} "
              f"({job['wrestler']} - {job['move']})", flush=True)
        try:
            st = run_job(job, progress_path)
        except KeyboardInterrupt:
            print("INTERRUPTED — re-run to resume")
            raise SystemExit(1)
        except Exception as e:
            print(f"ERROR {job['id']}: {e!r}", flush=True)
            st = "failed"
        counts[st] = counts.get(st, 0) + 1
    print(f"RUN COMPLETE: {counts}")


if __name__ == "__main__":
    main()
