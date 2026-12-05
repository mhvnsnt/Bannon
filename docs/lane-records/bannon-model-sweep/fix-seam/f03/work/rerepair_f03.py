#!/usr/bin/env python3
"""rerepair_f03.py — re-repair F-S3 files from pristine bytes with the
patched fix_one.py (F-S2 supplement pairs + F-S2 repair engine).

F-S2 steer 2026-11-24: files already FIXED without their supplement
pair (near-miss / gray-zone) are re-repaired from pristine shipped
bytes WITH the extra pair included, then re-measured + re-gated +
re-rendered. Follows F-S2's rerepair.py pattern, adapted to the f03
layout (fix_one.py does the whole pipeline; this driver only swaps
the record + backs up the old outputs).

Safety: the old fixed GLB + old renders are moved to work/rerepair_backup/
and restored if the re-repair ends BLOCKED; the backup is deleted only
on success. results.jsonl is backed up before the old record is dropped.

Usage: rerepair_f03.py <shipped> [<shipped> ...]
"""
import json
import os
import shutil
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
F03 = os.path.dirname(HERE)
RESULTS = os.path.join(F03, "results.jsonl")
BACKUP = os.path.join(HERE, "rerepair_backup")


def slug(shipped):
    n = shipped
    for prefix in ("assets/models/", "assets/characters/"):
        if n.startswith(prefix):
            n = n[len(prefix):]
            break
    return n.replace("/", "__").replace(".glb", "")


def main():
    shipped_list = sys.argv[1:]
    if not shipped_list:
        print("usage: rerepair_f03.py <shipped> [...]")
        return 2
    os.makedirs(BACKUP, exist_ok=True)
    # backup results.jsonl once
    shutil.copy2(RESULTS, RESULTS + ".pre-rerepair.bak")
    for shipped in shipped_list:
        s = slug(shipped)
        print(f"\n=== RE-REPAIR {shipped} ===", flush=True)
        recs = [json.loads(l) for l in open(RESULTS)]
        old = [r for r in recs if r["shipped"] == shipped]
        if not old:
            print(f"  no existing record for {shipped} — skipping",
                  flush=True)
            continue
        old = old[-1]
        print(f"  old record: {old['status']} "
              f"fixed_sha={old.get('fixed_sha', '?')[:12]}", flush=True)
        # back up old outputs
        fixed_glb = os.path.join(F03, "fixed", s + ".glb")
        rend_dir = os.path.join(F03, "renders", s)
        bak_glb = os.path.join(BACKUP, s + ".glb")
        bak_rend = os.path.join(BACKUP, s + "_renders")
        if os.path.exists(fixed_glb):
            shutil.move(fixed_glb, bak_glb)
        if os.path.exists(rend_dir):
            if os.path.exists(bak_rend):
                shutil.rmtree(bak_rend)
            shutil.move(rend_dir, bak_rend)
        # drop the old record (fix_one appends a fresh one)
        with open(RESULTS, "w") as f:
            for r in recs:
                if r["shipped"] != shipped:
                    f.write(json.dumps(r) + "\n")
        # run the patched fix_one (full pipeline from pristine)
        p = subprocess.run(
            ["python3", os.path.join(HERE, "fix_one.py"), shipped,
             "--results", RESULTS])
        # read back the new record
        new_recs = [json.loads(l) for l in open(RESULTS)]
        new = [r for r in new_recs if r["shipped"] == shipped]
        if not new:
            print(f"  !! NO NEW RECORD for {shipped} — restoring backup",
                  flush=True)
            if os.path.exists(bak_glb):
                shutil.move(bak_glb, fixed_glb)
            if os.path.exists(bak_rend):
                shutil.move(bak_rend, rend_dir)
            # restore the old record too
            with open(RESULTS, "a") as f:
                f.write(json.dumps(old) + "\n")
            continue
        new = new[-1]
        status = new.get("status")
        print(f"  --> {shipped}: {status} "
              f"{new.get('status_detail', '')}", flush=True)
        if status in ("FIXED", "NEEDS_REVIEW"):
            # annotate + drop backups
            new["rerepair"] = {
                "reason": "F-S2 steer: supplement pair(s) "
                          "(near-miss/gray-zone) added",
                "old_fixed_sha": old.get("fixed_sha"),
                "old_scan_after": old.get("scan_after", {}).get("pairs"),
            }
            with open(RESULTS, "w") as f:
                for r in new_recs:
                    if r["shipped"] == shipped:
                        r = new
                    f.write(json.dumps(r) + "\n")
            if os.path.exists(bak_glb):
                os.remove(bak_glb)
            if os.path.exists(bak_rend):
                shutil.rmtree(bak_rend)
            print("  old outputs deleted (re-repair kept)", flush=True)
        else:
            print(f"  !! re-repair {status} — restoring old outputs",
                  flush=True)
            if os.path.exists(bak_glb):
                if os.path.exists(fixed_glb):
                    os.remove(fixed_glb)
                shutil.move(bak_glb, fixed_glb)
            if os.path.exists(bak_rend):
                if os.path.exists(rend_dir):
                    shutil.rmtree(rend_dir)
                shutil.move(bak_rend, rend_dir)
            # keep ONLY the old FIXED record (drop the BLOCKED attempt
            # so a later re-repair finds the good record as current)
            with open(RESULTS, "w") as f:
                for r in new_recs:
                    if r["shipped"] == shipped:
                        f.write(json.dumps(old) + "\n")
                    else:
                        f.write(json.dumps(r) + "\n")
    print("\nDONE")
    return 0


if __name__ == "__main__":
    sys.exit(main())
