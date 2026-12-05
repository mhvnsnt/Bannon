#!/usr/bin/env python3
"""process_file.py — rig_b per-file pipeline (resumable per stage).

Stages per file (slug from rig_b.csv):
  1. fetch shipped blob -> work/<slug>.orig.glb (SHA-verified)
  2. BEFORE: corrected diag_flip + gate_crush + render (PNG 768x1024)
  3. rig reframe method B -> work/<slug>.rig.glb (+ diag verify)
  4. UV fix (uv lane's diag_uv.py) -> staging/<slug>.glb
     (on refusal: fall back to rig file as final, flag for eye-check)
  5. AFTER: diag + gate + render; geometry hash; append results.jsonl
  6. delete orig + rig GLBs (keep staging + renders only)

Usage: process_file.py <slug> [<slug> ...]
Skips files with status=done in results.jsonl; skips stages whose
outputs already exist. Blender env set internally.
"""
import csv, hashlib, json, os, subprocess, sys

WS = os.path.expanduser("~/workspace")
WD = os.path.join(WS, "bannon-model-sweep", "fix-combined", "rig_b")
WORK = os.path.join(WD, "work")
RENDERS = os.path.join(WD, "renders")
STAGING = os.path.join(WD, "staging")
BLENDER = os.path.join(WS, "bin", "blender-4.0.2-linux-x64", "blender")
DIAG = os.path.join(WS, "bannon-model-sweep", "scan-gap193", "diag_flip.py")
GATE = os.path.join(WS, "bannon-era-fix", "gate_crush.py")
UVFIX = os.path.join(WS, "bannon-model-sweep", "fix-combined", "uv",
                     "work", "diag_uv.py")
CANON = os.path.join(WORK, "ref_2_00_canon.glb")
RESULTS = os.path.join(WD, "results.jsonl")

sys.path.insert(0, WORK)
from fetch import fetch_blob  # noqa: E402


def run(cmd, timeout=600, env=None):
    p = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout,
                       env=env)
    return p.returncode, p.stdout, p.stderr


def blender_env():
    env = dict(os.environ)
    env["XDG_RUNTIME_DIR"] = "/tmp/xdg-runtime"
    env.pop("WAYLAND_DISPLAY", None)
    env["LD_LIBRARY_PATH"] = os.path.join(
        WS, ".blender-libs", "usr", "lib", "x86_64-linux-gnu")
    os.makedirs("/tmp/xdg-runtime", exist_ok=True)
    return env


def render(glb, name):
    front = os.path.join(RENDERS, name + "_idle_front.png")
    threeq = os.path.join(RENDERS, name + "_idle_threeq.png")
    if os.path.exists(front) and os.path.getsize(front) > 0 \
            and os.path.exists(threeq) and os.path.getsize(threeq) > 0:
        print(f"  render {name}: exists, skip", flush=True)
        return
    rc, out, err = run(["xvfb-run", "-a", BLENDER, "-b", "--python",
                        os.path.join(WORK, "render_one.py"), "--",
                        glb, RENDERS, name],
                       timeout=900, env=blender_env())
    ok = ("rendered" in out and os.path.exists(front)
          and os.path.exists(threeq))
    print(f"  render {name}: rc={rc} ok={ok}", flush=True)
    if not ok:
        print(out[-2000:], err[-2000:], flush=True)
        raise RuntimeError(f"render failed for {name}")


def diag(path):
    rc, out, err = run([sys.executable, DIAG, path], timeout=300)
    if rc != 0:
        raise RuntimeError(f"diag failed on {path}: {err[-500:]}")
    return out


def gate(path):
    rc, out, err = run([sys.executable, GATE, path], timeout=600)
    return rc, out


def geometry_hash(path):
    """Hash of skeleton locals + M_Body skin signature (dedupe key)."""
    sys.path.insert(0, "/home/hatch/workspace/bannon-model-sweep/scan-gap193")
    import struct as st
    import numpy as np
    from diag_flip import acc_array
    data = open(path, "rb").read()
    clen, _ = st.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + clen])
    blen, _ = st.unpack("<II", data[20 + clen:28 + clen])
    blob = data[28 + clen:28 + clen + blen]
    h = hashlib.sha256()
    sk = js["skins"][0]
    for ni in sk["joints"]:
        n = js["nodes"][ni]
        h.update(json.dumps([n.get("name"),
                             n.get("translation"), n.get("rotation"),
                             n.get("scale")],
                            sort_keys=True).encode())
    for m in js["meshes"]:
        if m["name"] == "M_Body":
            prim = m["primitives"][0]
            pos = acc_array(js, blob, prim["attributes"]["POSITION"])
            h.update(np.ascontiguousarray(
                np.sort(pos, axis=0)).tobytes())
            j = acc_array(js, blob, prim["attributes"]["JOINTS_0"])
            w = acc_array(js, blob, prim["attributes"]["WEIGHTS_0"])
            rows = sorted([tuple(sorted(
                [(int(j[i, k]), round(float(w[i, k]), 4))
                 for k in range(4) if w[i, k] > 0]))
                for i in range(len(j))])
            h.update(repr(rows).encode())
    return h.hexdigest()[:16]


def process(row):
    slug = row["slug"]
    shipped = row["shipped"]
    rec = {"slug": slug, "shipped": shipped}
    orig = os.path.join(WORK, slug + ".orig.glb")
    rig = os.path.join(WORK, slug + ".rig.glb")
    final = os.path.join(STAGING, slug + ".glb")
    os.makedirs(RENDERS, exist_ok=True)
    os.makedirs(STAGING, exist_ok=True)

    # 1. fetch
    if not os.path.exists(orig):
        sha, size = fetch_blob(shipped, orig)
        print(f"  fetched {slug} sha={sha[:12]} size={size}", flush=True)
        rec["blob_sha"] = sha
        rec["blob_size"] = size
    else:
        print(f"  orig exists, skip fetch", flush=True)
        h = subprocess.run(["git", "hash-object", orig],
                           capture_output=True, text=True).stdout.strip()
        rec["blob_sha"] = h
        rec["blob_size"] = os.path.getsize(orig)

    # 2. BEFORE
    rec["diag_before"] = diag(orig)
    rc, gout = gate(orig)
    rec["gate_before_rc"] = rc
    rec["gate_before"] = gout.strip().splitlines()[-3:]
    render(orig, slug + "_before")

    # 3. rig reframe (method B) — always re-run (cheap, deterministic)
    # so the record is complete even when the rig file pre-exists.
    rc, out, err = run([sys.executable,
                        os.path.join(WORK, "reframe_rig.py"),
                        "--method", "B", orig, CANON, rig],
                       timeout=600)
    if rc != 0:
        raise RuntimeError(f"reframe failed for {slug}:\n{out}\n{err}")
    print(f"  reframe B ok", flush=True)
    rec["reframe"] = json.loads(out)
    rec["diag_rig"] = diag(rig)

    # 4. UV fix (stock tool; on refusal, uv_fix_v2 with the
    # isolated-remap revert + leftover closure)
    uv_rec = None
    if not os.path.exists(final):
        rc, out, err = run([sys.executable, UVFIX, "fix", rig, final],
                           timeout=900)
        if rc == 0:
            print(f"  UV fix ok", flush=True)
            rec["uv_status"] = "fixed"
            try:
                uv_rec = json.loads(out[out.index("{\n"):])
            except Exception:
                uv_rec = {"raw_tail": out[-1000:]}
            rec["uv"] = uv_rec
        else:
            print(f"  UV fix (stock) REFUSED for {slug}, trying v2",
                  flush=True)
            rec["uv_stock_refusal"] = (out + err)[-1500:]
            rc2, out2, err2 = run(
                [sys.executable, os.path.join(WORK, "uv_fix_v2.py"),
                 rig, final], timeout=900)
            if rc2 == 0:
                print(f"  UV fix v2 ok", flush=True)
                rec["uv_status"] = "fixed_v2"
                try:
                    uv_rec = json.loads(out2[out2.index("{\n"):])
                except Exception:
                    uv_rec = {"raw_tail": out2[-1000:]}
                rec["uv"] = uv_rec
            else:
                print(f"  UV fix v2 REFUSED for {slug}:\n"
                      f"{out2[-1500:]}\n{err2[-500:]}", flush=True)
                rec["uv_status"] = "refused"
                rec["uv_refusal"] = (out2 + err2)[-1500:]
                # fall back: rig file is the final (eye-check adjudicates)
                import shutil
                shutil.copyfile(rig, final)
    else:
        print(f"  final exists, skip UV fix", flush=True)
        rec["uv_status"] = "pre-existing final"

    # 5. AFTER
    rec["diag_after"] = diag(final)
    rc, gout = gate(final)
    rec["gate_after_rc"] = rc
    rec["gate_after"] = gout.strip().splitlines()[-3:]
    render(final, slug + "_after")
    rec["geometry_hash"] = geometry_hash(orig)
    rec["status"] = "done"

    with open(RESULTS, "a") as f:
        f.write(json.dumps(rec) + "\n")

    # 6. delete intermediates
    for p in (orig, rig):
        try:
            os.remove(p)
            print(f"  deleted {p}", flush=True)
        except OSError:
            pass
    return rec


def main():
    rows = {r["slug"]: r for r in
            csv.DictReader(open(os.path.join(WD, "..", "rig_b.csv")))}
    done = set()
    if os.path.exists(RESULTS):
        for line in open(RESULTS):
            line = line.strip()
            if line:
                r = json.loads(line)
                if r.get("status") == "done":
                    done.add(r["slug"])
    targets = sys.argv[1:] or list(rows)
    for slug in targets:
        if slug in done:
            print(f"{slug}: DONE already, skip", flush=True)
            continue
        if slug not in rows:
            print(f"{slug}: not in rig_b.csv, skip", flush=True)
            continue
        print(f"=== {slug} ===", flush=True)
        try:
            process(rows[slug])
            print(f"{slug}: DONE", flush=True)
        except Exception as e:
            print(f"{slug}: FAILED: {e}", flush=True)
            with open(RESULTS, "a") as f:
                f.write(json.dumps({"slug": slug,
                                    "shipped": rows[slug]["shipped"],
                                    "status": "failed",
                                    "error": str(e)[:2000]}) + "\n")


if __name__ == "__main__":
    main()
