#!/usr/bin/env python3
"""Push the hunt-72 unblocked-5 PR via the Git Data API (no local clone).

Creates blobs -> tree (base_tree = web-upgrade HEAD, re-checked at push
time) -> commit -> ref muse/hunt72-unblocked5. The PR itself is created
by create_pr_u5.py afterwards.

Usage: python3 api_push_u5.py
Prereqs: renders look-checked, gates PASS, wiring generated on the
current head (wiring/ vs wiring/newhead/ diff reviewed).
"""
import base64
import json
import os
import re
import urllib.error
import urllib.request

WORK = os.path.dirname(os.path.abspath(__file__))
BRANCH = "muse/hunt72-unblocked5"
BASE_BRANCH = "muse/web-upgrade"
# The head the wiring was generated on. The push ABORTS if the live head
# differs — update only after re-generating on the new head.
EXPECTED_BASE = "fb3fc0d7138f9a8810b4a61c48cf86a9e0d76ab4"

CT = os.path.join(WORK, "converted-textured")
WIR = os.path.join(WORK, "wiring")

# (repo path, local path) — everything the PR carries
FILES = [
    # --- the 6 GLBs ---
    ("assets/models/2k26/the_vandal/the_vandal_hollywood_hogan_98.glb",
     os.path.join(CT, "the_vandal_hollywood_hogan_98.glb")),
    ("assets/models/2k26/the_cubist/the_cubist_vader_raw_12.glb",
     os.path.join(CT, "the_cubist_vader_raw_12.glb")),
    ("assets/models/2k26/kid_glide/kid_glide_neville_nxt.glb",
     os.path.join(CT, "kid_glide_neville_nxt.glb")),
    ("assets/models/2k26/air_jordan/air_jordan_americano_dark.glb",
     os.path.join(CT, "air_jordan_americano_dark.glb")),
    ("assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa.glb",
     os.path.join(CT, "iron_tusk_hawk_nwa.glb")),
    ("assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa_entrance.glb",
     os.path.join(CT, "iron_tusk_hawk_nwa_entrance.glb")),
    # --- wiring (generated on the push-time head) ---
    ("src/data/model_sources.json",
     os.path.join(WIR, "src", "data", "model_sources.json")),
    ("BANNON_v150.html", os.path.join(WIR, "BANNON_v150.html")),
    ("BANNON_v150.src.html", os.path.join(WIR, "BANNON_v150.src.html")),
    ("tools/models/gen_model_wiring.py",
     os.path.join(WIR, "tools", "models", "gen_model_wiring.py")),
    # --- converter / texturer updates ---
    # mcd.py: UNION of PR #264 (Euler ZYX + pal>512 + top-4 weights) and
    # the wave-3h BONE-variant (33B) detection — the two canonical copies
    # each lacked the other's fix. Differs from the wave3h copy ONLY by
    # the pal>512 guard + one comment; from #264's ONLY by the 33B block.
    ("tools/mcd2glb/mcd.py", os.path.join(WORK, "tools", "mcd2glb", "mcd.py")),
    # texture_glbs.py: new-head file + ONLY the u5 additions (3 hair
    # colours + eye->eye_l alias). Wave3h's additions are wave3h's to land.
    ("tools/mcd2glb/texture_glbs.py",
     os.path.join(WORK, "tools", "mcd2glb", "texture_glbs.py")),
    # --- lane fix scripts (reproducibility; headers document each defect) ---
    ("tools/mcd2glb/convert_hogan.py",
     os.path.join(WORK, "convert_hogan.py")),
    ("tools/mcd2glb/recolor_air_jordan.py",
     os.path.join(WORK, "recolor_air_jordan.py")),
    ("tools/yobj2glb/inflate_hawk_gear.py",
     os.path.join(WORK, "inflate_hawk_gear.py")),
    # repair_skin.py: wave-3h's skin tool (header attributes wave 3h);
    # the shipped GLBs' skins depend on it (vector-weight fix) and it
    # is not yet in the repo.
    ("tools/yobj2glb/repair_skin.py",
     os.path.join(WORK, "tools", "yobj2glb", "repair_skin.py")),
    # --- lane record ---
    ("docs/lane-records/hunt72-unblocked5/REPORT.md",
     os.path.join(WORK, "docs", "REPORT.md")),
    ("docs/lane-records/hunt72-unblocked5/index.json",
     os.path.join(WORK, "converted", "index.json")),
]

RENDER_FILES = [
    "air_jordan_americano_dark_front.png",
    "air_jordan_americano_dark_posed.png",
    "iron_tusk_hawk_nwa_front.png",
    "iron_tusk_hawk_nwa_posed.png",
    "iron_tusk_hawk_nwa_entrance_front.png",
    "iron_tusk_hawk_nwa_entrance_posed.png",
    "kid_glide_neville_nxt_front.png",
    "kid_glide_neville_nxt_posed.png",
    "the_cubist_vader_raw_12_front.png",
    "the_cubist_vader_raw_12_posed.png",
    "the_vandal_hollywood_hogan_98_front.png",
    "the_vandal_hollywood_hogan_98_posed.png",
]

COMMIT_MSG = """Hunt-72 unblocked-5: real models for Air Jordan, Iron Tusk, Kid Glide, The Cubist, The Vandal

Mars unblocked all 5 (2026-11-21) under the indie stand-in rule: closest
people, nobody stays procedural. All 5 wired as MAIN defaults (GRAVE
pattern: model_sources entry under the character's own canon key).

- THE_VANDAL: Hollywood Hogan Halloween Havoc '98 (pudabrown 2K26).
  Source defect fixed: the mod's base.mcd carries TWO models named
  M_Head (the real head + the full body mislabeled); convert_hogan.py
  renames the body-sized one to M_Body in memory. 233 joints.
- THE_CUBIST: Vader RAW '12 (Breezus 2K26) — the blocky monster.
  175 joints.
- KID_GLIDE: Adrian Neville NXT (JOEMASHUPS 2K26) — "The Man That
  Gravity Forgot". 287 joints.
- IRON_TUSK: Road Warrior Hawk NWA (Maze/matt2282p 2K19 .pac), ring +
  entrance (spiked collar + studded wrists). JBOY pipeline, 433 joints.
  Ring gear: the mod's elbow/kneepads are buried inside the body (built
  for a thinner body) and invisible; two inflation repairs were attempted
  and REVERTED (the pads are open shells with detached trim — inflation
  renders them shredded; see REPORT.md). Note: the
  .pac's u_acce is the spiked COLLAR, not the book's spiked shoulder
  pads — no shoulder-pad mesh exists in either .pac.
- AIR_JORDAN: Shackle III confirmed ("Air" Jordan). Bandido hunt
  exhausted (Patreon paywall, dead FKR thread, passworded packs);
  El Grande Americano base recolored to dark steel (recolor_air_jordan.py)
  — no geometry invented. Frame blend REFUSED (mean dist 309mm Neville /
  960mm Balor — 2K26 male bodies don't share vertex order).

Skin repair (all 3 MCD GLBs): the fixed converter leaves 'vector'
joint-0 weights that the gate cannot catch (A7 gap, also hit Batch A):
Vandal 8,481 verts (hair + gloves + belt), Cubist 1,202, Kid Glide
1,223 — fixed via repair_skin.py; all 6 GLBs now 0 vector-weighted
verts. Posed renders re-checked after the fix (the pre-fix renders
showed meter-long glove blades).

Gates: .mcd 4/4 PASS (the 2 iron_tusk "FAIL"s are the wrong gate for
.pac sources); JBOY 2/2 PASS. 12/12 renders look-checked.
model_sources.json 98 -> 103 characters.

Converter: mcd.py is the UNION of PR #264 + wave-3h BONE-variant
detection (each canonical copy lacked the other's fix).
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
                 "User-Agent": "muse-hunt72-u5-lane"},
        method=method)
    with urllib.request.urlopen(req, timeout=600) as resp:
        return json.load(resp)


def main():
    files = list(FILES)
    for rf in RENDER_FILES:
        p = os.path.join(WORK, "renders", rf)
        assert os.path.exists(p), f"missing render: {p}"
        files.append(
            (f"docs/lane-records/hunt72-unblocked5/renders/{rf}", p))
    total = sum(os.path.getsize(p) for _, p in files)
    print(f"pushing {len(files)} files, {total / 1e6:.1f} MB total")
    for rp, lp in files:
        assert os.path.exists(lp), f"missing: {lp}"

    # Re-check the head AT PUSH TIME (base moves every ~20 min while the
    # coordinator merges; a stale base silently reverts other lanes).
    # ABORT on mismatch — never push stale wiring onto a newer head.
    head = api(f"/repos/mhvnsnt/Bannon/branches/{BASE_BRANCH}")
    base_sha = head["commit"]["sha"]
    tree_sha = head["commit"]["commit"]["tree"]["sha"]
    print(f"base {BASE_BRANCH}: {base_sha}")
    if base_sha != EXPECTED_BASE:
        raise SystemExit(
            f"ABORT: head moved (expected {EXPECTED_BASE[:12]}, got "
            f"{base_sha[:12]}). Re-generate on the new head first, then "
            f"update EXPECTED_BASE and re-run.")

    entries = []
    for rp, lp in files:
        with open(lp, "rb") as f:
            raw = f.read()
        blob = api("/repos/mhvnsnt/Bannon/git/blobs",
                   {"content": base64.b64encode(raw).decode(),
                    "encoding": "base64"}, method="POST")
        entries.append({"path": rp, "mode": "100644", "type": "blob",
                        "sha": blob["sha"]})
        print(f"  blob {rp} ({len(raw)} bytes -> {blob['sha'][:12]})")

    tree = api("/repos/mhvnsnt/Bannon/git/trees",
               {"base_tree": tree_sha, "tree": entries}, method="POST")
    print(f"tree {tree['sha']}")
    commit = api("/repos/mhvnsnt/Bannon/git/commits",
                 {"message": COMMIT_MSG, "tree": tree["sha"],
                  "parents": [base_sha]}, method="POST")
    print(f"commit {commit['sha']}")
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
    # Save the blob SHAs for origin verification.
    manifest = {rp: e["sha"] for rp, e in zip([f[0] for f in files], entries)}
    manifest["_commit"] = commit["sha"]
    manifest["_base"] = base_sha
    json.dump(manifest, open(os.path.join(WORK, "push_manifest.json"), "w"),
              indent=1)
    print("API PUSH DONE — manifest -> push_manifest.json")


if __name__ == "__main__":
    main()
