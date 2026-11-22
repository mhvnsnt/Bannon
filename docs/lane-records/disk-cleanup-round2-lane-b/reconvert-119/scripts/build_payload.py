#!/usr/bin/env python3
"""Build the landing payload in bannon-clone/ from the re-converted GLBs.

Repo layout (matches the 2K26-models payload layout for characters):
  assets/models/2k26/<slug>/<attire>.glb     (80 character GLBs)
  assets/models/2k26/arena/<slug>.glb        (39 arena GLBs)
  assets/models/2k26/index.json              (this set, repo-relative paths)
  assets/models/2k26/README.md               (provenance + gate summary)
  assets/models/2k26/verify-gate-report.json (merged gate report)
  docs/2K26-COVERAGE-CORRECTION-119.md       (PR #194 coverage correction)

Reads checkpoints/batch_*.json (conversion records), jobs.json, and
checkpoints/gate_batch_*.json. Copies GLBs from out/ into the clone.
"""
import json, os, shutil

HERE = os.path.dirname(os.path.abspath(__file__))
CLONE = os.path.join(HERE, "bannon-clone")
DEST = os.path.join(CLONE, "assets", "models", "2k26")

CONVERTER = ("muse/joemashups-2k26 @ 945cd42354 (Bannon PR #198) — "
             "tools/mcd2glb/mcd.py + mcd2glb.py, raw V, no flip")


def main():
    jobs = json.load(open(os.path.join(HERE, "jobs.json")))
    conv = {}
    for b in range(6):
        ck = json.load(open(os.path.join(HERE, "checkpoints",
                                         f"batch_{b}.json")))
        for r in ck["results"]:
            conv[r["glb"]] = r
        assert not ck["failures"], f"batch {b} has failures: {ck['failures']}"
    gate = {}
    for b in range(6):
        rep = json.load(open(os.path.join(HERE, "checkpoints",
                                          f"gate_batch_{b}.json")))
        gate.update(rep)
    assert len(conv) == 119, len(conv)
    assert len(gate) == 119, len(gate)
    for k, e in gate.items():
        assert all(c for _, c, _ in e["checks"]), f"gate FAIL: {k}"

    # --- copy GLBs into the repo layout ---
    n_copied = 0
    for kind, slug, att, glb_rel, files in jobs:
        src = os.path.join(HERE, "out", glb_rel)
        if kind == "char":
            dst = os.path.join(DEST, slug, os.path.basename(glb_rel))
            repo_rel = f"assets/models/2k26/{slug}/{os.path.basename(glb_rel)}"
        else:
            dst = os.path.join(DEST, "arena", os.path.basename(glb_rel))
            repo_rel = f"assets/models/2k26/arena/{os.path.basename(glb_rel)}"
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        shutil.copyfile(src, dst)
        n_copied += 1
    print(f"copied {n_copied} GLBs into the clone")

    # --- index.json ---
    index = {
        "_doc": ("WWE 2K26 pulled models, RE-CONVERTED with the fixed "
                 "converter (PR #198: raw V, no (u, 1-v) flip). The "
                 "first conversion (2K26-models payload) was built with "
                 "the flipped converter — every texture mirrored "
                 "vertically. These 119 GLBs replace that set. "
                 "Characters + arena. Paths are repo-relative. "
                 "sources: bakedfile03 is newest; bakedfile01 versions "
                 "are kept as separate attires."),
        "_provenance": {
            "converter": CONVERTER,
            "converter_md5": {
                "mcd.py": "8433a88baf6cc6853b901ae59dbdfe2c",
                "mcd2glb.py": "4a99f6feb3361d4ae3f50dfaf3d04022",
            },
            "reconverted": "2026-11-21",
            "gate": ("119/119 PASS — tools/mcd2glb/verify_gate.py "
                     "(PR #198) A1 + A3 + A4, plus A2' numeric UV proof "
                     "vs the flipped GLBs (v_new == 1 - v_old, bit-exact). "
                     "See verify-gate-report.json and README.md."),
            "textures": ("UN textured: no .DDS colour textures were ever "
                         "pulled for these 2K26 models, so texture_glbs.py "
                         "has nothing to embed and the gate's "
                         "texture-sampling A2 cannot run yet. When "
                         "textures land, run texture_glbs.py + A2-texture."),
            "sources_mcd": "157 .mcd files from 6 extracted CAKs "
                           "(bakedfile01/02/03/52); 0 missing.",
        },
        "characters": {},
        "arena": [],
        "failures": [],
    }
    tot_verts = tot_tris = tot_bytes = 0
    for kind, slug, att, glb_rel, files in jobs:
        r = conv[glb_rel]
        tot_verts += r["verts"]
        tot_tris += r["tris"]
        tot_bytes += r["bytes"]
        baked = sorted({f.split("/")[0] for f in files})
        if kind == "char":
            repo_rel = (f"assets/models/2k26/{slug}/"
                        f"{os.path.basename(glb_rel)}")
            entry = index["characters"].setdefault(
                slug, {"bakedfiles": baked, "attires": {}})
            entry["bakedfiles"] = sorted(set(entry["bakedfiles"]) | set(baked))
            entry["attires"][att] = {
                "glb": repo_rel, "meshes": r["meshes"], "verts": r["verts"],
                "tris": r["tris"], "bytes": r["bytes"], "md5": r["md5"],
                "sources": baked, "files": files, "gate": "PASS",
            }
        else:
            index["arena"].append({
                "glb": ("assets/models/2k26/arena/"
                        f"{os.path.basename(glb_rel)}"),
                "meshes": r["meshes"], "verts": r["verts"],
                "tris": r["tris"], "bytes": r["bytes"], "md5": r["md5"],
                "source": files[0], "gate": "PASS",
            })
    index["arena"].sort(key=lambda a: a["glb"])
    index["_totals"] = {
        "characters": len(index["characters"]),
        "glbs": len(conv),
        "verts": tot_verts, "tris": tot_tris, "bytes": tot_bytes,
    }
    with open(os.path.join(DEST, "index.json"), "w") as f:
        json.dump(index, f, indent=2)
    print(f"index.json: {len(index['characters'])} chars, "
          f"{len(conv)} GLBs, {tot_bytes/1e6:.1f} MB")

    # --- merged gate report ---
    report = {
        "_doc": ("Verification gate report for the 119 re-converted 2K26 "
                 "GLBs. Gate: tools/mcd2glb/verify_gate.py from PR #198 "
                 "(A1 structure, A3 texture assignment, A4 parts "
                 "complete — run unmodified) + A2' numeric UV proof "
                 "(the gate's texture-sampling A2 cannot run on "
                 "untextured GLBs; A2' proves v_new == 1 - v_old "
                 "against the known-flipped GLBs instead — see README)."),
        "gate": "119/119 PASS, 0 FAIL",
        "results": gate,
    }
    with open(os.path.join(DEST, "verify-gate-report.json"), "w") as f:
        json.dump(report, f, indent=1)
    print("verify-gate-report.json written")

    # --- README.md ---
    readme = f"""# WWE 2K26 pulled models — re-converted (fixed UVs)

119 GLBs: 80 character attires across 57 characters + 39 arena pieces,
converted from 157 `.mcd` files pulled from 6 extracted 2K26 CAKs
(`bakedfile01/02/03/52`). Layout: `assets/models/2k26/<slug>/<attire>.glb`
(characters) and `assets/models/2k26/arena/<slug>.glb` (arena).
`index.json` is the manifest (meshes/verts/tris/bytes/md5 + source files).

## Why "re-converted"

The first conversion of these models (the 2K26-models payload) was built
with a converter that flipped V (`(u, 1-v)` in `mcd.py`). 2K stores UVs in
DirectX convention (v=0 at TOP), which is already glTF convention — so the
flip mirrored every texture vertically (skin-pattern thighs, hand-print
stomachs, black chest squares, wrong beards). The JOEMASHUPS render-fix
lane (PR #198) proved the root cause and fixed the converter. These 119
GLBs were re-converted from the same `.mcd` sources with that fixed
converter and gated before landing. **Never wire the flipped GLBs.**

Converter: `{CONVERTER}`.
`mcd.py` md5 `8433a88baf6cc6853b901ae59dbdfe2c`,
`mcd2glb.py` md5 `4a99f6feb3361d4ae3f50dfaf3d04022`
(byte-identical to the PR #198 branch copies).

## Gate: 119/119 PASS

Every GLB passed `tools/mcd2glb/verify_gate.py` (PR #198, run unmodified):

- **A1 structure** — joints in range, no zero-weight verts.
- **A3 texture assignment** — no mesh on DEFAULT_FLAT grey.
- **A4 parts complete** — every mesh in the source `.mcd` files is in the
  GLB (minus the converter's documented skips).
- **A2' UV proof** — the gate's texture-sampling A2 cannot run on
  untextured GLBs (see below), so the flip is proven gone numerically
  against the known-flipped GLBs: for every mesh, `u` unchanged and
  `v_new == 1 - v_old`, **bit-exact (max diff 0.0) on all 119** — and
  positions bit-identical too, so the un-flip is the ONLY change.

Full per-model report: `verify-gate-report.json`.

## Textures: not yet (follow-up)

These GLBs are **untextured** (one white `2k26_default` material +
`COLOR_0` vertex mask/AO). No `.DDS` colour textures were ever pulled for
these 2K26 models — the `.mcd` files carry no textures, and the texture
pull is a separate pass. So `texture_glbs.py` has nothing to embed here,
and the gate's texture-sampling A2 must run when textures land. Until
then the UVs are proven correct by A2' + the fact that this is the same
fixed converter proven on 31 textured models in PR #198 (with a negative
control: a flipped-UV GLB fails A2 decisively).

## Counts

- Characters: {len(index['characters'])} ({sum(len(c['attires']) for c in index['characters'].values())} attires)
- Arena: {len(index['arena'])} pieces
- Total: {len(conv)} GLBs, {tot_verts:,} verts, {tot_tris:,} tris,
  {tot_bytes/1e6:.1f} MB
- Sources: 157/157 `.mcd` files present, 0 missing
"""
    with open(os.path.join(DEST, "README.md"), "w") as f:
        f.write(readme)
    print("README.md written")

    # --- coverage correction doc ---
    corr = """# 2K26 coverage correction — the 119 re-converted GLBs

`docs/2K26-COVERAGE.md` (PR #194) counts the 119 already-converted 2K26
GLBs as "pulled" (8.1% of models). That count needs a correction: **those
119 GLBs were built with the flipped converter** (`mcd.py` did `(u, 1-v)`
when 2K's raw V is already glTF convention), so every texture on them was
mirrored vertically. They counted as pulled, but they were not good
models — the "good models" count for that set was **0**, not 119.

This PR (re-convert 119) fixes that: all 119 GLBs were re-converted from
the same 157 `.mcd` sources with the fixed converter from PR #198
(`muse/joemashups-2k26` @ `945cd42354`, raw V, no flip) and gated
(`tools/mcd2glb/verify_gate.py` A1 + A3 + A4, plus a numeric UV proof
against the flipped GLBs — `v_new == 1 - v_old`, bit-exact on all 119).
**When this PR merges, the "good models" count goes from 0 (flipped) to
119 (fixed).**

Notes:

- The flipped GLBs must never be wired into the game. The re-converted
  set lands at `assets/models/2k26/` (characters) and
  `assets/models/2k26/arena/` (arena pieces) with a manifest at
  `assets/models/2k26/index.json`.
- The 119 are still **untextured** — no `.DDS` colour textures were ever
  pulled for these 2K26 models. The texture pull + `texture_glbs.py`
  pass + the gate's texture-sampling A2 are a follow-up. The UVs are
  proven correct now (A2' numeric proof + the PR #198 fixed converter,
  proven on 31 textured models with a negative control).
- PR #194's branch was not edited (it is under review); this correction
  lives in the re-convert PR.
"""
    os.makedirs(os.path.join(CLONE, "docs"), exist_ok=True)
    with open(os.path.join(CLONE, "docs",
                           "2K26-COVERAGE-CORRECTION-119.md"), "w") as f:
        f.write(corr)
    print("docs/2K26-COVERAGE-CORRECTION-119.md written")


if __name__ == "__main__":
    main()
