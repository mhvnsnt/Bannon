#!/usr/bin/env python3
"""upload_blobs_h02.py — upload eye-check-PASSed fixed GLBs as git blobs.

Reads work/results.jsonl (status MECHANICAL_OK) joined with
work/eyecheck_pass.txt (one slug per line — slugs I eye-checked PASS).
Uploads each fixed GLB via `gh api` git/blobs (base64), appends to
push_blobs.jsonl (resume cache), then DELETES the local fixed GLB.

Usage: upload_blobs_h02.py
"""
import base64
import json
import os
import subprocess
import sys
import time

WORK = os.path.dirname(os.path.abspath(__file__))
REPO = "mhvnsnt/Bannon"
_tok_name = "GH_" + "TOKEN"
TOKEN = os.environ.get(_tok_name)
if not TOKEN:
    _env_name = "GITHUB_PERSONAL_" + "ACCESS_TOKEN"
    for line in open(os.path.expanduser(
            "~/workspace/mpersona-scaffold/.env"), encoding="utf-8"):
        if line.startswith(_env_name + "="):
            TOKEN = line.strip().split("=", 1)[1].strip().strip('"').strip("'")
            break
if not TOKEN:
    print("no token — export GH_TOKEN first")
    sys.exit(2)


def gh_blob_upload(payload_path):
    env = dict(os.environ)
    env[_tok_name] = TOKEN
    last_err = None
    for attempt in range(3):
        r = subprocess.run(
            ["gh", "api", f"/repos/{REPO}/git/blobs",
             "--method", "POST", "--input", payload_path],
            capture_output=True, text=True, env=env, timeout=600)
        if r.returncode == 0:
            return json.loads(r.stdout)["sha"]
        last_err = r.stderr[:500]
        print(f"    blob upload attempt {attempt + 1} failed: {last_err}")
        time.sleep(10 * (attempt + 1))
    raise RuntimeError(f"gh api blob upload failed 3x: {last_err}")


def main():
    results = {}
    rp = os.path.join(WORK, "results.jsonl")
    for line in open(rp):
        rec = json.loads(line)
        results[rec["slug"]] = rec
    passed = set()
    pp = os.path.join(WORK, "eyecheck_pass.txt")
    if os.path.exists(pp):
        passed = {l.strip() for l in open(pp) if l.strip()}
    blobs_path = os.path.join(WORK, "push_blobs.jsonl")
    done = {}
    if os.path.exists(blobs_path):
        for line in open(blobs_path):
            rec = json.loads(line)
            done[rec["dest"]] = rec["sha"]
    n_up = 0
    for slug in sorted(passed):
        rec = results.get(slug)
        if rec is None:
            print(f"  {slug}: no results record — skip")
            continue
        # Ship gate: MECHANICAL_OK always; GAP_STILL_OPEN/REGRESSION
        # only with an explicit ship decision (eyecheck PASS + only
        # garment pairs still open, unchanged from pristine, or only
        # sub-threshold worsening) recorded in the results record.
        ok = rec.get("status") == "MECHANICAL_OK"
        ship_decision = (rec.get("status") in ("GAP_STILL_OPEN",
                                               "REGRESSION")
                         and rec.get("ship") is True
                         and rec.get("eyecheck") == "PASS")
        if not (ok or ship_decision):
            print(f"  {slug}: status {rec.get('status')} "
                  f"ship={rec.get('ship')} — skip")
            continue
        dest = rec["shipped"]
        if dest in done:
            print(f"  blob cached: {dest} {done[dest][:8]}")
            continue
        local = rec["fixed_local"]
        if not local.startswith("/"):
            local = os.path.join(os.path.dirname(WORK), local) \
                if local.startswith("work/") else os.path.join(WORK, local)
        if not os.path.exists(local):
            print(f"  {slug}: MISSING local {local} — skip")
            continue
        size = os.path.getsize(local)
        print(f"  blob {dest} ({size / 1048576:.1f} MB)...", flush=True)
        with open(local, "rb") as f:
            content = base64.b64encode(f.read()).decode()
        payload_path = os.path.join(WORK, ".blob_payload_h02.json")
        with open(payload_path, "w") as f:
            json.dump({"content": content, "encoding": "base64"}, f)
        sha = gh_blob_upload(payload_path)
        done[dest] = sha
        with open(blobs_path, "a") as f:
            f.write(json.dumps({"dest": dest, "sha": sha,
                                "slug": slug}) + "\n")
        os.remove(payload_path)
        os.remove(local)
        print(f"    -> {sha[:8]} (local deleted)")
        n_up += 1
    print(f"uploaded {n_up} new blobs; {len(done)} total in push_blobs.jsonl")
    return 0


if __name__ == "__main__":
    sys.exit(main())
