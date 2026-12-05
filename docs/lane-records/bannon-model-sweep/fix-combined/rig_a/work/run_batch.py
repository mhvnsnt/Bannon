#!/usr/bin/env python3
"""run_batch.py — fix + verify all rig_a files (resumable).

Per file (slug from rig_a.csv):
  1. diag_fixed on the original (before state) + gate_crush before.
  2. reframe.py (rig fix) -> staging/<slug>.glb (goldust/Pablo final).
  3. refs only: uv_remap.py -> staging/<slug>.glb (final).
  4. verify_fix.py on the final file + gate_crush after.
  5. Append one JSONL row to results.jsonl; delete the original GLB.
Resumable: skips slugs already DONE in results.jsonl.
Usage: run_batch.py [slug ...]
"""
import csv, json, os, subprocess, sys

WS = os.path.expanduser("~/workspace")
WD = os.path.join(WS, "bannon-model-sweep", "fix-combined", "rig_a")
WORK = os.path.join(WD, "work")
REF = os.path.join(WORK, "glbs", "referee_2_00_REF.glb")
POSE = os.path.join(WS, "bannon-jericho-eras", "tools",
                    "idle_pose_2k26.json")
GATE = os.path.join(WS, "bannon-era-fix", "gate_crush.py")
CSV = os.path.join(WD, "..", "rig_a.csv")


def run(cmd, timeout=600):
    p = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
    return p.returncode, p.stdout + p.stderr


def diag(path):
    rc, out = run([sys.executable, os.path.join(WORK, "diag_fixed.py"),
                   path])
    d = {"raw": out}
    for line in out.splitlines():
        if "bind J_Head" in line:
            d["head"] = line.split(":", 1)[1].strip()
        if "IBM x bind" in line:
            d["ibm"] = line.split(":", 1)[1].strip()
    return d


def gate(path):
    rc, out = run([sys.executable, GATE, path])
    verdicts = {}
    for line in out.splitlines():
        if line.startswith("C1 ") or line.startswith("C2 ") or \
           line.startswith("C3 "):
            verdicts[line.split()[0]] = line.split()[1]
    return {"exit": rc, "verdicts": verdicts, "raw": out.strip()[-500:]}


def verify(path):
    rc, out = run([sys.executable, os.path.join(WORK, "verify_fix.py"),
                   path, REF, POSE])
    return {"exit": rc, "raw": out}


def main():
    only = set(sys.argv[1:])
    rows = list(csv.DictReader(open(CSV)))
    res_path = os.path.join(WD, "results.jsonl")
    done = set()
    if os.path.exists(res_path):
        for line in open(res_path):
            try:
                r = json.loads(line)
                if r.get("status") == "done":
                    done.add(r["slug"])
            except json.JSONDecodeError:
                pass
    staging = os.path.join(WD, "staging")
    os.makedirs(staging, exist_ok=True)
    for r in rows:
        slug = r["slug"]
        if only and slug not in only:
            continue
        if slug in done:
            print(f"skip {slug} (done)", flush=True)
            continue
        orig = os.path.join(WORK, "glbs", slug + ".glb")
        final = os.path.join(staging, slug + ".glb")
        is_ref = "referee" in slug and "goldust" not in slug
        print(f"=== {slug} (ref={is_ref}) ===", flush=True)
        rec = {"slug": slug, "shipped": r["shipped"], "status": "started"}
        try:
            rec["diag_before"] = diag(orig)
            rec["gate_before"] = gate(orig)
            rig_tmp = os.path.join(WORK, slug + ".rig.glb")
            rc, out = run([sys.executable, os.path.join(WORK, "reframe.py"),
                           orig, REF, rig_tmp])
            print(out, flush=True)
            if rc != 0:
                raise RuntimeError(f"reframe failed rc={rc}: {out[-500:]}")
            rec["reframe_log"] = out
            if is_ref:
                rc, out = run([sys.executable,
                               os.path.join(WORK, "uv_remap.py"),
                               rig_tmp, final])
                print(out, flush=True)
                if rc != 0:
                    raise RuntimeError(f"uv_remap failed rc={rc}: "
                                       f"{out[-500:]}")
                rec["uv_log"] = out
            else:
                os.replace(rig_tmp, final)
            if os.path.exists(rig_tmp):
                os.remove(rig_tmp)
            rec["verify_after"] = verify(final)
            rec["diag_after"] = diag(final)
            rec["gate_after"] = gate(final)
            rec["status"] = "done"
            # Disk discipline: delete the original once staged.
            os.remove(orig)
            print(f"{slug}: DONE, staged {os.path.getsize(final)} bytes",
                  flush=True)
        except Exception as e:
            rec["status"] = "failed"
            rec["error"] = str(e)
            print(f"{slug}: FAILED: {e}", flush=True)
        with open(res_path, "a") as f:
            f.write(json.dumps(rec) + "\n")


if __name__ == "__main__":
    main()
