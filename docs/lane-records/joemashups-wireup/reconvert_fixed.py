#!/usr/bin/env python3
"""Re-convert ALL JOEMASHUPS GLBs with the FIXED mcd.py (raw V, no flip).

Driven from converted/index.json (the recorded source file list per GLB),
NOT from batch_convert_joemashups.py's JOBS list — JOBS is missing PAC,
Neville, and the SES_HEAD retro Ortons, which the index has.

The fix: mcd.py uvs() used to return (u, 1-v); it now returns raw (u, v).
Geometry is unchanged — mesh/vert/tri counts must match the old index
exactly; only UV values differ. Verifies that per GLB.
"""
import json, os, subprocess, sys

WORK = os.path.expanduser("~/workspace/joemashups-wireup")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.expanduser(
    "~/workspace/bannon-2k26-models/payload/tools/mcd2glb/mcd2glb.py")

def run_one(outpath, label, srcs):
    r = subprocess.run(
        [sys.executable, MCD2GLB, outpath, label] + srcs,
        capture_output=True, text=True)
    meshes = verts = tris = 0
    for line in r.stdout.splitlines():
        if "meshes," in line and "verts" in line:
            try:
                parts = line.split(":")[1].split(",")
                meshes = int(parts[0].split()[0])
                verts = int(parts[1].split()[0])
                tris = int(parts[2].split()[0])
            except Exception:
                pass
    return r.returncode, meshes, verts, tris, r.stderr[-300:]

def main():
    idx = json.load(open(os.path.join(OUT, "index.json")))
    total = ok = 0
    mismatches = []
    for slug, ch in sorted(idx["characters"].items()):
        for att, a in sorted(ch["attires"].items()):
            outname = os.path.basename(a["glb"])
            outpath = os.path.join(OUT, outname)
            srcs = [os.path.join(EXT, f) for f in a["files"]]
            missing = [s for s in srcs if not os.path.exists(s)]
            if missing:
                print(f"FAIL {outname}: missing source {missing}")
                continue
            rc, m, v, t, err = run_one(outpath, f"{slug} {att}", srcs)
            total += 1
            if rc != 0 or not os.path.exists(outpath):
                print(f"FAIL {outname}: converter failed: {err}")
                continue
            # geometry must be IDENTICAL to the old conversion
            if (m, v, t) != (a["meshes"], a["verts"], a["tris"]):
                mismatches.append(
                    (outname, (a["meshes"], a["verts"], a["tris"]), (m, v, t)))
                print(f"GEOMETRY MISMATCH {outname}: old "
                      f"{a['meshes']}/{a['verts']}/{a['tris']} new {m}/{v}/{t}")
            a["bytes"] = os.path.getsize(outpath)
            ok += 1
            print(f"OK {outname}: {m} meshes, {v} verts, {t} tris")
    # towel prop
    for name, p in sorted(idx.get("props", {}).items()):
        outname = os.path.basename(p["glb"])
        outpath = os.path.join(OUT, outname)
        srcs = [os.path.join(EXT, f) for f in p["files"]]
        rc, m, v, t, err = run_one(outpath, "John Cena Towel (prop)", srcs)
        total += 1
        if rc == 0 and os.path.exists(outpath):
            p["bytes"] = os.path.getsize(outpath)
            ok += 1
            print(f"OK {outname}: {m} meshes, {v} verts, {t} tris")
        else:
            print(f"FAIL {outname}: {err}")
    idx["_totals"]["glbs"] = total
    idx["_totals"]["bytes"] = sum(
        a["bytes"] for ch in idx["characters"].values()
        for a in ch["attires"].values()) + sum(
        p["bytes"] for p in idx.get("props", {}).values())
    idx["_doc"] += (" Re-converted 2026-11-20 with the UV fix (raw V, no "
                    "flip) — see RENDER_FIX_REPORT.md.")
    with open(os.path.join(OUT, "index.json"), "w") as f:
        json.dump(idx, f, indent=1)
    print(f"\nDONE: {ok}/{total} re-converted, "
          f"{len(mismatches)} geometry mismatches")
    if mismatches:
        print("MISMATCHES:", mismatches)

if __name__ == "__main__":
    main()
