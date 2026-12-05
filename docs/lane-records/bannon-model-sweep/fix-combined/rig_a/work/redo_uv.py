#!/usr/bin/env python3
"""redo_uv.py — redo the UV remap for the 7 refs with the v-matched
pairing rule (first-candidate rule mismatched 18 seam-twin verts
per file). Re-fetches originals (SHA-verified), re-runs reframe
(deterministic) + new uv_remap, re-verifies, replaces staged files.
Appends correction rows to results_uv_redo.jsonl.
Usage: redo_uv.py
"""
import json, os, subprocess, sys

WS = os.path.expanduser("~/workspace")
WD = os.path.join(WS, "bannon-model-sweep", "fix-combined", "rig_a")
WORK = os.path.join(WD, "work")
REF = os.path.join(WORK, "glbs", "referee_2_00_REF.glb")
POSE = os.path.join(WS, "bannon-jericho-eras", "tools",
                    "idle_pose_2k26.json")
CSV = os.path.join(WD, "..", "rig_a.csv")
REFSLUGS = ["2k26__referee_50_2019__base", "2k26__referee_2_30__base",
            "2k26__referee_2_40__base", "2k26__referee_90_2019__base",
            "2k26__referee_80_2019__base", "2k26__referee_10_2019__base",
            "2k26__referee_20_2019__base"]


def run(cmd, timeout=600):
    p = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
    return p.returncode, p.stdout + p.stderr


def main():
    res_path = os.path.join(WD, "results_uv_redo.jsonl")
    done = set()
    if os.path.exists(res_path):
        for line in open(res_path):
            try:
                r = json.loads(line)
                if r.get("status") == "done":
                    done.add(r["slug"])
            except json.JSONDecodeError:
                pass
    for slug in REFSLUGS:
        if slug in done:
            print(f"skip {slug} (redone)", flush=True)
            continue
        print(f"=== redo {slug} ===", flush=True)
        rec = {"slug": slug, "status": "started"}
        try:
            rc, out = run([sys.executable, os.path.join(WORK, "fetch.py"),
                           CSV, os.path.join(WORK, "glbs"), slug])
            print(out, flush=True)
            if rc != 0:
                raise RuntimeError(f"fetch failed: {out[-300:]}")
            orig = os.path.join(WORK, "glbs", slug + ".glb")
            rig_tmp = os.path.join(WORK, slug + ".rig2.glb")
            final = os.path.join(WD, "staging", slug + ".glb")
            rc, out = run([sys.executable, os.path.join(WORK, "reframe.py"),
                           orig, REF, rig_tmp])
            if rc != 0:
                raise RuntimeError(f"reframe failed: {out[-300:]}")
            rc, out = run([sys.executable, os.path.join(WORK, "uv_remap.py"),
                           rig_tmp, final])
            print(out, flush=True)
            if rc != 0:
                raise RuntimeError(f"uv_remap failed: {out[-300:]}")
            rec["uv_log"] = out
            rc, out = run([sys.executable,
                           os.path.join(WORK, "verify_fix.py"),
                           final, REF, POSE])
            rec["verify_after"] = {"exit": rc, "raw": out}
            diag = [l for l in out.splitlines() if l.startswith("diag:")]
            print(diag[0] if diag else out[-300:], flush=True)
            if rc != 0:
                raise RuntimeError("verify failed")
            os.remove(rig_tmp)
            os.remove(orig)
            rec["status"] = "done"
            print(f"{slug}: REDONE", flush=True)
        except Exception as e:
            rec["status"] = "failed"
            rec["error"] = str(e)
            print(f"{slug}: FAILED: {e}", flush=True)
        with open(res_path, "a") as f:
            f.write(json.dumps(rec) + "\n")


if __name__ == "__main__":
    main()
