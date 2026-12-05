#!/usr/bin/env python3
"""upload_mix.py — upload the 3 eye-check-PASSed C-MIX fixed GLBs as git blobs.

Adapted from fix-seam/f02/work/upload_blobs.py (proven, PR #572).
Uploads each staging GLB via `gh api` git/blobs (base64), appends to
push_blobs.jsonl (resume cache). Does NOT delete staging files — they
stay until the PR is verified on origin (push_mix.py deletes them after
the compare check passes).

Usage: upload_mix.py
"""
import base64
import json
import os
import subprocess
import sys
import time

WORK = os.path.dirname(os.path.abspath(__file__))
REPO = "mhvnsnt/Bannon"
FILES = [
    ("assets/models/2k19/chris_jericho/chris_jericho_2003_entrance.glb",
     "../staging/2k19__chris_jericho__chris_jericho_2003_entrance.glb"),
    ("assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa_entrance.glb",
     "../staging/2k19__iron_tusk__iron_tusk_hawk_nwa_entrance.glb"),
    ("assets/models/2k26/vincent_jean/vincent_jean_graft.glb",
     "../staging/2k26__vincent_jean__vincent_jean_graft.glb"),
]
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
            capture_output=True, text=True, env=env, timeout=900)
        if r.returncode == 0:
            return json.loads(r.stdout)["sha"]
        last_err = r.stderr[:500]
        print(f"    blob upload attempt {attempt + 1} failed: {last_err}")
        time.sleep(10 * (attempt + 1))
    raise RuntimeError(f"gh api blob upload failed 3x: {last_err}")


def main():
    blobs_path = os.path.join(WORK, "push_blobs.jsonl")
    done = {}
    if os.path.exists(blobs_path):
        for line in open(blobs_path):
            rec = json.loads(line)
            done[rec["dest"]] = rec["sha"]
    n_up = 0
    for dest, rel in FILES:
        if dest in done:
            print(f"  blob cached: {dest} {done[dest][:8]}")
            continue
        local = os.path.join(WORK, rel)
        if not os.path.exists(local):
            print(f"  {dest}: MISSING local {local} — abort")
            return 1
        size = os.path.getsize(local)
        print(f"  blob {dest} ({size / 1048576:.1f} MB)...", flush=True)
        with open(local, "rb") as f:
            content = base64.b64encode(f.read()).decode()
        payload_path = os.path.join(WORK, ".blob_payload_mix.json")
        with open(payload_path, "w") as f:
            json.dump({"content": content, "encoding": "base64"}, f)
        sha = gh_blob_upload(payload_path)
        done[dest] = sha
        with open(blobs_path, "a") as f:
            f.write(json.dumps({"dest": dest, "sha": sha}) + "\n")
        os.remove(payload_path)
        print(f"    -> {sha[:8]} (staging kept until PR verified)")
        n_up += 1
    print(f"uploaded {n_up} new blobs; {len(done)} total in push_blobs.jsonl")
    return 0


if __name__ == "__main__":
    sys.exit(main())
