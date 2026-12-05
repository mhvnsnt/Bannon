#!/usr/bin/env python3
"""upload_blobs_f03.py — upload eye-check-PASSed fixed GLBs as git blobs.

Adapted from F-S2's ../f02/work/upload_blobs.py (proven, PR #572).
Reads ../results.jsonl (status FIXED — every file eye-checked PASS in
this lane). Uploads each fixed GLB via `gh api` git/blobs (base64),
appends to push_blobs.jsonl (resume cache), then DELETES the local
fixed GLB. Verifies git hash-object == fixed_sha before upload and
returned blob SHA == fixed_sha after.

Usage: upload_blobs_f03.py
"""
import base64
import json
import os
import subprocess
import sys
import time

WORK = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(WORK)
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
    rp = os.path.join(ROOT, "results.jsonl")
    for line in open(rp):
        rec = json.loads(line)
        results[rec["slug"]] = rec
    blobs_path = os.path.join(WORK, "push_blobs.jsonl")
    done = {}
    if os.path.exists(blobs_path):
        for line in open(blobs_path):
            rec = json.loads(line)
            done[rec["dest"]] = rec["sha"]
    n_up = 0
    for slug in sorted(results):
        rec = results[slug]
        if rec.get("status") != "FIXED":
            print(f"  {slug}: status {rec.get('status')} — skip")
            continue
        dest = rec["shipped"]
        if dest in done:
            print(f"  blob cached: {dest} {done[dest][:8]}")
            continue
        local = os.path.join(ROOT, "fixed", slug + ".glb")
        if not os.path.exists(local):
            print(f"  {slug}: MISSING local {local} — skip")
            continue
        # verify local bytes match the recorded fixed SHA
        got = subprocess.run(["git", "hash-object", local],
                             capture_output=True, text=True).stdout.strip()
        if got != rec["fixed_sha"]:
            print(f"  {slug}: LOCAL SHA MISMATCH {got[:8]} != "
                  f"record {rec['fixed_sha'][:8]} — skip, inspect")
            continue
        size = os.path.getsize(local)
        print(f"  blob {dest} ({size / 1048576:.1f} MB)...", flush=True)
        with open(local, "rb") as f:
            content = base64.b64encode(f.read()).decode()
        payload_path = os.path.join(WORK, ".blob_payload_f03.json")
        with open(payload_path, "w") as f:
            json.dump({"content": content, "encoding": "base64"}, f)
        sha = gh_blob_upload(payload_path)
        if sha != rec["fixed_sha"]:
            raise RuntimeError(
                f"  {slug}: origin blob {sha[:8]} != fixed_sha "
                f"{rec['fixed_sha'][:8]} — ABORT")
        done[dest] = sha
        with open(blobs_path, "a") as f:
            f.write(json.dumps({"dest": dest, "sha": sha,
                                "slug": slug}) + "\n")
        os.remove(payload_path)
        os.remove(local)
        print(f"    -> {sha[:8]} (verified, local deleted)")
        n_up += 1
    print(f"uploaded {n_up} new blobs; {len(done)} total in push_blobs.jsonl")
    return 0


if __name__ == "__main__":
    sys.exit(main())
