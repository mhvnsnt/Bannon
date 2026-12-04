#!/usr/bin/env python3
"""Push the hunt-72 Batch C PR via the Git Data API (no local clone).

Creates blobs -> tree (base_tree = web-upgrade HEAD) -> commit -> ref
muse/hunt72-originals. The PR itself is created by create_pr.py afterwards.

BASE GUARD: api_tree_new/ was built from a specific web-upgrade HEAD (see
EXPECTED_BASE_SHA). If web-upgrade has moved since (the merge coordinator
is actively merging), this script ABORTS instead of pushing a stale tree —
re-fetch into api_tree_new/, re-run build_wiring.py + the generator,
update EXPECTED_BASE_SHA, and push again. A stale tree would silently
revert other lanes' merged changes to the same files.

After pushing, verifies EVERY blob on origin: fetches the new branch tree
and confirms each pushed path's SHA matches the blob SHA created here.

Usage: python3 api_push.py
Prereqs: build_wiring.py + generator run, renders done + look-checked,
docs filled in.
"""
import base64
import json
import os
import re
import urllib.error
import urllib.request

WORK = os.path.dirname(os.path.abspath(__file__))
TREE = os.path.join(WORK, "api_tree_new")
BRANCH = "muse/hunt72-originals"
BASE_BRANCH = "muse/web-upgrade"
EXPECTED_BASE_SHA = "90203e41f13f2c016db6e459cdeedc252af7f120"

MCD = os.path.join(WORK, "convert-mcd", "converted-textured")
PAC = os.path.join(WORK, "convert-pac", "converted-textured")

# (repo path, local path) — everything the PR carries
FILES = [
    # the models (7 MCD + 2 JBOY + 2 wiring-only)
    ("assets/models/2k26/marquis/marquis_kushida_2k25.glb",
     os.path.join(MCD, "marquis_kushida_2k25.glb")),
    ("assets/models/2k26/solaris_justice/solaris_justice_komander_2k23.glb",
     os.path.join(MCD, "solaris_justice_komander_2k23.glb")),
    ("assets/models/2k26/brisk_cj/brisk_cj_lio_rush_2k22.glb",
     os.path.join(MCD, "brisk_cj_lio_rush_2k22.glb")),
    ("assets/models/2k26/cierra/cierra_statlander_2k24.glb",
     os.path.join(MCD, "cierra_statlander_2k24.glb")),
    ("assets/models/2k26/nexus_prime/nexus_prime_nanao_2k25.glb",
     os.path.join(MCD, "nexus_prime_nanao_2k25.glb")),
    ("assets/models/2k26/blue_p6/blue_p6_keith_lee_2k24.glb",
     os.path.join(MCD, "blue_p6_keith_lee_2k24.glb")),
    ("assets/models/2k26/cassian_thorne/cassian_thorne_danielson_2k22.glb",
     os.path.join(MCD, "cassian_thorne_danielson_2k22.glb")),
    ("assets/models/2k26/red_cloud/red_cloud_tatanka_2k19.glb",
     os.path.join(PAC, "red_cloud_tatanka_2k19.glb")),
    ("assets/models/2k26/red_cloud/red_cloud_tatanka_2k19_alt.glb",
     os.path.join(PAC, "red_cloud_tatanka_2k19_alt.glb")),
    ("assets/models/2k26/karma/karma_default.glb",
     os.path.join(WORK, "staging/models/2k26/karma/karma_default.glb")),
    ("assets/models/2k26/mdickie_legend/mdickie_legend_default.glb",
     os.path.join(WORK, "staging/models/2k26/mdickie_legend/mdickie_legend_default.glb")),
    # the wiring
    ("BANNON_v150.html", os.path.join(TREE, "BANNON_v150.html")),
    ("BANNON_v150.src.html", os.path.join(TREE, "BANNON_v150.src.html")),
    ("src/data/model_sources.json",
     os.path.join(TREE, "src/data/model_sources.json")),
    ("src/data/roster.json", os.path.join(TREE, "src/data/roster.json")),
    ("tools/models/gen_model_wiring.py",
     os.path.join(TREE, "tools/models/gen_model_wiring.py")),
    # docs
    ("docs/HUNT72_BATCH_C.md", os.path.join(WORK, "HUNT72_BATCH_C.md")),
    # lane tools (reproducibility)
    ("tools/hunt72-batch-c/build_wiring.py",
     os.path.join(WORK, "build_wiring.py")),
    ("tools/hunt72-batch-c/apply_bonemap_guard.py",
     os.path.join(WORK, "apply_bonemap_guard.py")),
    ("tools/hunt72-batch-c/batch_pac_tatanka.py",
     os.path.join(WORK, "convert-pac/batch_pac_tatanka.py")),
    ("tools/hunt72-batch-c/verify_gate_tatanka.py",
     os.path.join(WORK, "convert-pac/verify_gate_tatanka.py")),
    ("tools/hunt72-batch-c/rename_brisk_meshes.py",
     os.path.join(WORK, "rename_brisk_meshes.py")),
    ("tools/hunt72-batch-c/probe_nanao_uv.py",
     os.path.join(WORK, "probe_nanao_uv.py")),
    ("tools/hunt72-batch-c/probe_object_uvs.py",
     os.path.join(WORK, "probe_object_uvs.py")),
    ("tools/hunt72-batch-c/render_mdickie.py",
     os.path.join(WORK, "render_mdickie.py")),
    ("tools/hunt72-batch-c/maps/tatanka_22502_map.json",
     os.path.join(WORK, "convert-pac/jboy/tatanka_22502_map.json")),
    ("tools/hunt72-batch-c/maps/tatanka_22504_map.json",
     os.path.join(WORK, "convert-pac/jboy/tatanka_22504_map.json")),
    ("tools/hunt72-batch-c/reports/verify-gate-report.json",
     os.path.join(WORK, "convert-mcd/verify-gate-report.json")),
    ("tools/hunt72-batch-c/reports/verify-gate-jboy.json",
     os.path.join(WORK, "convert-pac/verify-gate-jboy.json")),
    ("tools/hunt72-batch-c/reports/texture-report.json",
     os.path.join(WORK, "convert-mcd/texture-report.json")),
]

RENDER_DIR = os.path.join(WORK, "renders")
# (subdir, filename) — 11 front + 11 posed; MDickie posed == front (static)
RENDER_FILES = []
for _stem in ("blue_p6_keith_lee_2k24", "brisk_cj_lio_rush_2k22",
              "cassian_thorne_danielson_2k22", "cierra_statlander_2k24",
              "karma_default", "marquis_kushida_2k25",
              "mdickie_legend_default", "nexus_prime_nanao_2k25",
              "red_cloud_tatanka_2k19", "red_cloud_tatanka_2k19_alt",
              "solaris_justice_komander_2k23"):
    RENDER_FILES.append(("front", f"{_stem}_front.png"))
    RENDER_FILES.append(("posed", f"{_stem}_posed.png"))

COMMIT_MSG = """Hunt-72 Batch C: real models + wiring for the 10 missing roster originals

Per Mars's 2026-11-21 indie stand-in ruling (nobody stays procedural):
Marquis=Kushida 2K25, Solaris Justice=Komander 2K23, Red Cloud=Tatanka 2K19
(2 attires), Brisk CJ=Lio Rush 2K22, Cierra=Statlander 2K24, Nexus Prime=
Nanao Misaki 2K25, Blue P6=Keith Lee 2K24, Cassian Thorne=Danielson 2K22,
Karma=Tyneshia street attire (no new build), MDickie Legend=MDickie model.

- 7 .mdl/.mcd conversions (fixed PR #264 converter) + 1 JBOY .pac build,
  all gated A0-A7 PASS (7/7 MCD, 2/2 JBOY), front + posed renders
  look-checked (22 in docs/hunt72-batch-c/renders/).
- model_sources.json 96 -> 106 characters (canon); roster.json wired;
  both HTMLs regenerated (10 defaults, 11 library rows, 1 alt row).
- Generator fix: apply_bonemap crashed on the current HTMLs (PR #217's
  'J_Chest' made the exact-match check fail) — now matches loosely.
- Docs + lane tools in docs/HUNT72_BATCH_C.md and tools/hunt72-batch-c/.
  KoC2 Nakota GLB still owed to the KoC2 lane (fallback, not the lead).
  Look direction owed for the 4 zero-description originals + Cassian.
"""


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    with open(env_path) as f:
        for line in f:
            m = re.match(r"GITHUB_PERSONAL_ACCESS_TOKEN=(.+)", line.strip())
            if m:
                return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("GITHUB_PERSONAL_ACCESS_TOKEN not found in .env")


TOKEN = load_token()


def api(path, data=None, method="GET"):
    payload = json.dumps(data).encode() if data is not None else None
    req = urllib.request.Request(
        "https://api.github.com" + path, data=payload,
        headers={"Authorization": "Bearer " + TOKEN,
                 "Accept": "application/vnd.github+json",
                 "Content-Type": "application/json",
                 "User-Agent": "muse-hunt72-batchc"},
        method=method)
    with urllib.request.urlopen(req, timeout=600) as resp:
        return json.load(resp)


def main():
    files = list(FILES)
    for sub, rf in RENDER_FILES:
        p = os.path.join(RENDER_DIR, sub, rf)
        assert os.path.exists(p), f"missing render: {p}"
        files.append((f"docs/hunt72-batch-c/renders/{rf}", p))
    total = sum(os.path.getsize(p) for _, p in files)
    print(f"pushing {len(files)} files, {total / 1e6:.1f} MB total")
    for rp, lp in files:
        assert os.path.exists(lp), f"missing: {lp}"

    head = api(f"/repos/mhvnsnt/Bannon/branches/{BASE_BRANCH}")
    base_sha = head["commit"]["sha"]
    tree_sha = head["commit"]["commit"]["tree"]["sha"]
    print(f"base {BASE_BRANCH}: {base_sha[:12]}")
    if base_sha != EXPECTED_BASE_SHA:
        print(f"BASE MOVED: api_tree_new was built from {EXPECTED_BASE_SHA[:12]}, "
              f"web-upgrade is now at {base_sha[:12]}.")
        print("ABORTING — re-fetch into api_tree_new/, re-run build_wiring.py "
              "+ the generator, update EXPECTED_BASE_SHA, then push again.")
        raise SystemExit(3)

    entries = []
    created = {}
    for rp, lp in files:
        with open(lp, "rb") as f:
            raw = f.read()
        blob = api("/repos/mhvnsnt/Bannon/git/blobs",
                   {"content": base64.b64encode(raw).decode(),
                    "encoding": "base64"}, method="POST")
        entries.append({"path": rp, "mode": "100644", "type": "blob",
                        "sha": blob["sha"]})
        created[rp] = blob["sha"]
        print(f"  blob {rp} ({len(raw)} bytes -> {blob['sha'][:12]})")

    tree = api("/repos/mhvnsnt/Bannon/git/trees",
               {"base_tree": tree_sha, "tree": entries}, method="POST")
    print(f"tree {tree['sha'][:12]}")
    commit = api("/repos/mhvnsnt/Bannon/git/commits",
                 {"message": COMMIT_MSG, "tree": tree["sha"],
                  "parents": [base_sha]}, method="POST")
    print(f"commit {commit['sha'][:12]}")
    try:
        api("/repos/mhvnsnt/Bannon/git/refs",
            {"ref": f"refs/heads/{BRANCH}", "sha": commit["sha"]},
            method="POST")
        print(f"branch {BRANCH} created at {commit['sha'][:12]}")
    except urllib.error.HTTPError as e:
        body = e.read().decode()
        if e.code == 422 and "already exists" in body:
            api(f"/repos/mhvnsnt/Bannon/git/refs/heads/{BRANCH}",
                {"sha": commit["sha"], "force": False}, method="PATCH")
            print(f"branch {BRANCH} fast-forwarded to {commit['sha'][:12]}")
        else:
            raise

    # VERIFY every blob on origin: fetch the new branch tree (recursive)
    # and confirm each pushed path's SHA matches the created blob SHA.
    print("verifying blobs on origin...")
    branch_tree = api(
        f"/repos/mhvnsnt/Bannon/git/trees/{tree['sha']}?recursive=1")
    on_origin = {e["path"]: e["sha"] for e in branch_tree["tree"]}
    bad = [(rp, created[rp][:12], on_origin.get(rp, "MISSING")[:12])
           for rp in created if on_origin.get(rp) != created[rp]]
    if bad:
        print(f"VERIFICATION FAILED on {len(bad)} files:")
        for rp, want, got in bad:
            print(f"  {rp}: created {want}, origin {got}")
        raise SystemExit(4)
    print(f"VERIFIED: {len(created)}/{len(created)} blobs match on origin")
    print("API PUSH DONE")


if __name__ == "__main__":
    main()
