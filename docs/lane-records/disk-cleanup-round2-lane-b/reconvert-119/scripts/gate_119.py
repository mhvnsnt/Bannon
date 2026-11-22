#!/usr/bin/env python3
"""Gate the 119 re-converted GLBs with the PR #198 permanent gate
(tools/mcd2glb/verify_gate.py) — adapted for the untextured 2K26 models.

What runs, per GLB (from verify_gate.py itself, unmodified):
  A1 structure      — joints in range, no zero-weight verts.
  A3 texture assign — no mesh on DEFAULT_FLAT grey; DDS pixel-match skipped
                      (no source DDS exist for 2K26 models — textures were
                      never pulled; WORKLOG records that as a separate pass).
  A4 parts complete — every mesh in the source .mcd files is in the GLB
                      (minus the converter's documented skips).

A2 (UV orientation) ADAPTATION — the gate's texture-sampling A2 cannot run
on untextured GLBs (there is no embedded body/head texture to sample).
Instead A2' proves the flip is gone NUMERICALLY against the known-flipped
old GLB: for every mesh present in both, u_new == u_old and
v_new == 1 - v_old (the old GLB's V is provably 1-raw-V — verified on Cody
before this run). A2-texture MUST run when textures land; until then A2'
is the equivalent proof, and the converter itself is the PR #198 fixed
one (proven on 31 textured models + a negative control).
Also recorded per mesh: max |POSITION| diff new-vs-old (expect ~0 — the
flip was the only converter change; anything else is investigated).

Arena GLBs: A1 + A3 + A4 + A2' (no body regions — same as the gate's
props path, plus the UV proof).

Usage:
  python3 gate_119.py [--only cody_rhodes/default_attire] [--batch N --batches 6]
Writes checkpoints/gate.json (+ per-batch gate_batch_N.json). Exit 0 = all pass.
"""
import argparse, json, os, struct, sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "fixed-tools"))
import verify_gate as vg

MODELS = os.path.expanduser("~/workspace/bannon-2k26-models")
PULL = os.path.join(MODELS, "mcd-pull", "all")
OLD = os.path.join(MODELS, "converted")
OUT = os.path.join(HERE, "out")

vg.EXT = PULL  # A4 source lookup: .mcd files live under mcd-pull/all

_FMTS = {5120: "b", 5121: "B", 5122: "h", 5123: "H", 5125: "I", 5126: "f"}
_NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}


def acc_np(js, binary, idx):
    """Fast numpy read of an accessor (no per-vertex Python loop)."""
    acc = js["accessors"][idx]
    bv = js["bufferViews"][acc["bufferView"]]
    off = bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    ncomp = _NCOMP[acc["type"]]
    dt = np.dtype("<" + _FMTS[acc["componentType"]])
    n = acc["count"]
    stride = bv.get("byteStride")
    if stride is None or stride == ncomp * dt.itemsize:
        arr = np.frombuffer(binary, dtype=dt, count=n * ncomp, offset=off)
    else:
        arr = np.empty(n * ncomp, dtype=dt)
        raw = np.frombuffer(binary, dtype=np.uint8, offset=off,
                            count=(n - 1) * stride + ncomp * dt.itemsize)
        for i in range(n):
            arr[i * ncomp:(i + 1) * ncomp] = np.frombuffer(
                raw[i * stride:i * stride + ncomp * dt.itemsize],
                dtype=dt)
    return arr.reshape(n, ncomp) if ncomp > 1 else arr


def mesh_uv_pos(js, binary):
    """mesh name -> (uv array or None, pos array or None)."""
    out = {}
    for mesh in js.get("meshes", []):
        prim = mesh["primitives"][0]
        attrs = prim["attributes"]
        uv = acc_np(js, binary, attrs["TEXCOORD_0"]) \
            if "TEXCOORD_0" in attrs else None
        pos = acc_np(js, binary, attrs["POSITION"]) \
            if "POSITION" in attrs else None
        out[mesh["name"]] = (uv, pos)
    return out


def uv_proof(new_path, old_path):
    """A2': new UVs must be the old UVs with V un-flipped (v_new = 1-v_old,
    u unchanged), and positions must be unchanged. Returns (ok, detail)."""
    njs, nbin = vg.load_glb(new_path)
    ojs, obin = vg.load_glb(old_path)
    nmp = mesh_uv_pos(njs, nbin)
    omp = mesh_uv_pos(ojs, obin)
    new_names, old_names = set(nmp), set(omp)
    problems, details = [], []
    if new_names != old_names:
        problems.append(f"mesh set differs: only-new={sorted(new_names - old_names)}, "
                        f"only-old={sorted(old_names - new_names)}")
    max_du = max_dv = max_dp = 0.0
    n_uv = 0
    for name in sorted(new_names & old_names):
        nuv, npos = nmp[name]
        ouv, opos = omp[name]
        if npos is not None and opos is not None:
            if npos.shape != opos.shape:
                problems.append(f"{name}: POSITION shape {npos.shape} vs {opos.shape}")
            else:
                max_dp = max(max_dp, float(np.abs(npos - opos).max()))
        if nuv is None and ouv is None:
            continue
        if nuv is None or ouv is None:
            problems.append(f"{name}: TEXCOORD_0 present in one GLB only")
            continue
        if nuv.shape != ouv.shape:
            problems.append(f"{name}: UV shape {nuv.shape} vs {ouv.shape}")
            continue
        n_uv += len(nuv)
        max_du = max(max_du, float(np.abs(nuv[:, 0] - ouv[:, 0]).max()))
        max_dv = max(max_dv, float(np.abs(nuv[:, 1] - (1.0 - ouv[:, 1])).max()))
    details.append(f"{n_uv} UV verts checked, max|du|={max_du:.2e}, "
                   f"max|v_new-(1-v_old)|={max_dv:.2e}, "
                   f"max|dpos|={max_dp:.2e}")
    if max_du > 1e-5 or max_dv > 1e-5:
        problems.append("UV proof FAILED: new UVs are not old UVs un-flipped")
    if max_dp > 1e-4:
        problems.append(f"positions changed (max|dpos|={max_dp:.2e}) — "
                        "converter changed more than UVs, investigate")
    return (not problems), "; ".join(details + problems)


def gate_one(job):
    kind, slug, att, glb_rel, files = job
    new_path = os.path.join(OUT, glb_rel)
    old_path = os.path.join(OLD, glb_rel)
    key = glb_rel
    entry = {"glb": glb_rel, "kind": kind, "checks": []}
    if not os.path.exists(new_path):
        entry["checks"].append(("exists", False, "re-converted GLB missing"))
        return key, entry, False
    js, binary = vg.load_glb(new_path)
    log = entry["checks"]
    vg.check_structure(js, binary, log)
    vg.check_texture_assignment(js, binary, slug, att, log, tex_files=[])
    vg.check_parts_complete(js, files, log)
    if os.path.exists(old_path):
        ok, detail = uv_proof(new_path, old_path)
        log.append(("A2'-uv-unflip-vs-old", ok, detail))
    else:
        log.append(("A2'-uv-unflip-vs-old", False,
                    "old GLB missing — cannot prove un-flip"))
    ok = all(c for _, c, _ in log)
    return key, entry, ok


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--only", default=None)
    ap.add_argument("--batch", type=int, default=None)
    ap.add_argument("--batches", type=int, default=6)
    args = ap.parse_args()

    jobs = json.load(open(os.path.join(HERE, "jobs.json")))
    if args.only:
        jobs = [j for j in jobs
                if (j[1] and j[2] and f"{j[1]}/{j[2]}" == args.only)
                or j[3].endswith(args.only)]
        tag = "single"
    elif args.batch is not None:
        n = len(jobs)
        per = (n + args.batches - 1) // args.batches
        jobs = jobs[args.batch * per:min(n, (args.batch + 1) * per)]
        tag = f"batch_{args.batch}"
    else:
        tag = "all"

    report = {}
    n_pass = n_fail = 0
    for job in jobs:
        key, entry, ok = gate_one(job)
        report[key] = entry
        n_pass += ok
        n_fail += (not ok)
        print(f"[{'PASS' if ok else 'FAIL'}] {key}")
        for name, cok, detail in entry["checks"]:
            print(f"    {'ok ' if cok else 'BAD'} {name}: {detail}")
    ckpt = os.path.join(HERE, "checkpoints", f"gate_{tag}.json")
    json.dump(report, open(ckpt, "w"), indent=1)
    print(f"\nGATE {tag}: {n_pass} PASS, {n_fail} FAIL -> {ckpt}")
    sys.exit(0 if n_fail == 0 else 1)


if __name__ == "__main__":
    main()
