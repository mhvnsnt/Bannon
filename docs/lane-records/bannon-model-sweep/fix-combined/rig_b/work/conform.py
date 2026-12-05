#!/usr/bin/env python3
"""conform.py — conform rig_b files to C-RIG-A's method exactly (steer).

Per file (slug from rig_b.csv):
  1. fetch original from main + rig_b fixed file from branch
     muse/sweep-rig-b (both SHA-verified)
  2. run rig_a reframe.py on the original -> rig_a skeleton reference
  3. run uv_check.py on the rig_b file (rig_a UV criteria)
  4. merge_riga.py: rig_a skeleton + rig_b TEXCOORD_0 -> staging
  5. rig_a diag_fixed + verify_fix + gate_crush on the merged file
  6. re-render after front+threeq from the merged file
  7. delete intermediates; append conformance record to results.jsonl

Resumable: skips files with a conformance record; skips stages whose
outputs exist.
Usage: conform.py <slug> [<slug> ...]
"""
import csv, json, os, subprocess, sys

WS = os.path.expanduser("~/workspace")
WD = os.path.join(WS, "bannon-model-sweep", "fix-combined", "rig_b")
WORK = os.path.join(WD, "work")
RENDERS = os.path.join(WD, "renders")
STAGING = os.path.join(WD, "staging")
RIGA = os.path.join(WS, "bannon-model-sweep", "fix-combined", "rig_a", "work")
CANON = os.path.join(WORK, "ref_2_00_canon.glb")
POSE = os.path.join(WS, "bannon-jericho-eras", "tools", "idle_pose_2k26.json")
GATE = os.path.join(WS, "bannon-era-fix", "gate_crush.py")
RESULTS = os.path.join(WD, "results.jsonl")
BRANCH = "muse/sweep-rig-b"

sys.path.insert(0, WORK)
from fetch import fetch_blob  # noqa: E402
import process_file as pf  # noqa: E402


def run(cmd, timeout=600, env=None):
    p = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout,
                       env=env)
    return p.returncode, p.stdout, p.stderr


def load_csv():
    rows = {}
    with open(os.path.join(WD, "..", "rig_b.csv")) as f:
        for row in csv.DictReader(f):
            rows[row["slug"]] = row
    return rows


def load_results():
    recs = {}
    if os.path.exists(RESULTS):
        for line in open(RESULTS):
            if not line.strip():
                continue
            r = json.loads(line)
            if "rework" not in r:
                recs.setdefault(r["slug"], r)
    return recs


def load_push_blobs():
    blobs = {}
    for line in open(os.path.join(WORK, "push_blobs_rigb.jsonl")):
        r = json.loads(line)
        blobs[r["dest"]] = r["sha"]
    return blobs


def conformed():
    done = set()
    if os.path.exists(RESULTS):
        for line in open(RESULTS):
            if not line.strip():
                continue
            r = json.loads(line)
            if r.get("conformance") == "riga":
                done.add(r["slug"])
    return done


def conform(slug, row, orig_rec, push_blobs):
    shipped = row["shipped"]
    rec = {"slug": slug, "shipped": shipped, "status": "done",
           "conformance": "riga"}
    orig = os.path.join(WORK, slug + ".c_orig.glb")
    mine = os.path.join(WORK, slug + ".c_mine.glb")
    riga = os.path.join(WORK, slug + ".c_riga.glb")
    merged = os.path.join(STAGING, slug + ".glb")
    os.makedirs(STAGING, exist_ok=True)

    # 1. fetch original (main) + rig_b file (branch), SHA-verified
    if not os.path.exists(orig):
        sha, _ = fetch_blob(shipped, orig, "main")
        assert sha == orig_rec["blob_sha"], (
            f"{slug}: main blob moved since lane start: "
            f"{sha[:8]} vs {orig_rec['blob_sha'][:8]}")
        print(f"  orig fetched {sha[:8]}", flush=True)
    if not os.path.exists(mine):
        sha, _ = fetch_blob(shipped, mine, BRANCH)
        assert sha == push_blobs[shipped], (
            f"{slug}: branch blob mismatch: {sha[:8]} vs "
            f"{push_blobs[shipped][:8]}")
        print(f"  branch file fetched {sha[:8]}", flush=True)

    # 2. rig_a reframe on the original
    if not os.path.exists(riga):
        rc, out, err = run([sys.executable, os.path.join(RIGA, "reframe.py"),
                            orig, CANON, riga], timeout=300)
        assert rc == 0, f"rig_a reframe failed: {err[-500:]}"
        print("  rig_a reframe ok", flush=True)
        rec["riga_reframe"] = out.strip().splitlines()[-8:]

    # 3. UV check on the rig_b file (rig_a criteria)
    rc, out, err = run([sys.executable, os.path.join(WORK, "uv_check.py"),
                        mine], timeout=300)
    print(f"  uv_check rc={rc}", flush=True)
    print(out, flush=True)
    rec["uv_check"] = json.loads(out[out.index("{"):])
    rec["uv_check_pass"] = (rc == 0)
    if rc != 0:
        print(f"  !! UV CHECK FAILED for {slug} — needs waistband pass",
              flush=True)

    # 4. merge
    if not os.path.exists(merged):
        rc, out, err = run([sys.executable, os.path.join(WORK, "merge_riga.py"),
                            riga, mine, merged], timeout=300)
        assert rc == 0, f"merge failed: {out[-1000:]}\n{err[-500:]}"
        print("  merge ok", flush=True)
        rec["merge"] = json.loads(out[out.index("{"):])

    # 5. verify merged: rig_a diag + verify_fix + gate
    rc, out, err = run([sys.executable, os.path.join(RIGA, "diag_fixed.py"),
                        merged], timeout=300)
    assert rc == 0, f"diag_fixed failed: {err[-500:]}"
    rec["diag_merged"] = out
    rc, out, err = run([sys.executable, os.path.join(RIGA, "verify_fix.py"),
                        merged, CANON, POSE], timeout=300)
    assert rc == 0, f"verify_fix failed: {err[-500:]}"
    rec["verify_fix"] = out
    rc, out, err = run([sys.executable, GATE, merged], timeout=600)
    rec["gate_merged_rc"] = rc
    rec["gate_merged"] = out.strip().splitlines()[-3:]
    print(f"  gate merged rc={rc}", flush=True)
    print(out, flush=True)
    assert rc == 0, f"gate failed on merged {slug}"

    # 6. re-render after views from the merged file
    for suffix in ("_idle_front.png", "_idle_threeq.png"):
        p = os.path.join(RENDERS, slug + "_after" + suffix)
        if os.path.exists(p):
            os.remove(p)
    pf.render(merged, slug + "_after")

    # 7. cleanup + record
    for p in (orig, mine, riga):
        try:
            os.remove(p)
        except OSError:
            pass
    with open(RESULTS, "a") as f:
        f.write(json.dumps(rec) + "\n")
    print(f"{slug}: CONFORMED", flush=True)
    return rec


def main():
    rows = load_csv()
    orig_recs = load_results()
    push_blobs = load_push_blobs()
    done = conformed()
    for slug in sys.argv[1:]:
        if slug in done:
            print(f"{slug}: already conformed, skip", flush=True)
            continue
        print(f"=== {slug} ===", flush=True)
        conform(slug, rows[slug], orig_recs[slug], push_blobs)


if __name__ == "__main__":
    main()
