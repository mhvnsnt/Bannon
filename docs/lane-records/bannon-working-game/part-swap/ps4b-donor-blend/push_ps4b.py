#!/usr/bin/env python3
"""Push the PS-4b donor-blend bake pipeline PR via the GitHub Data API
(no local clone — the workspace clone is on another branch).

Flow: blobs (sequential via `gh api` — urllib FAILS on large POSTs
through the sandbox proxy, AGENTS.md 2026-11-23) -> tree (base_tree =
web-upgrade HEAD tree) -> commit -> ref muse/part-swap-ps4b-donor-blend
-> PR vs muse/web-upgrade.

ALL FILES ARE NEW (no existing file is modified), so a moving base
cannot silently revert another lane's work — but the script still
verifies at push time that (a) the base head is recorded, and (b) none
of the pushed paths already exist on the base tree. If a path exists,
it aborts instead of overwriting.

Usage:
  GH_TOKEN=... python3 push_ps4b.py [--blobs-only] [--pr-only]
  --blobs-only: upload blobs + write push_blobs.jsonl, stop.
  --pr-only: create the PR from the existing branch ref (after a
             successful blob/tree/commit/ref run).
"""
import base64
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.request

WORK = os.path.dirname(os.path.abspath(__file__))
REPO = "mhvnsnt/Bannon"
BASE_BRANCH = "muse/web-upgrade"
BRANCH = "muse/part-swap-ps4b-donor-blend"
API = "https://api.github.com"

TOKEN = os.environ.get("GH_TOKEN")
if not TOKEN:
    print("GH_TOKEN not set — export it from the .env first")
    sys.exit(2)

RENDERS = [
    "sting_tensai_000_bind.png",
    "sting_tensai_050_bind.png",
    "sting_tensai_100_bind.png",
    "sting_tensai_000_posed.png",
    "sting_tensai_100_posed.png",
    "sting_tensai_000_posed2.png",
    "sting_tensai_100_posed2.png",
    "sting_tensai_050_bodyonly.png",
    "sting_tensai_baked50.png",
]

FILES = [
    ("tools/body-morphs/bake_donor_blend.py",
     os.path.join(WORK, "bake_donor_blend.py")),
    ("tools/body-morphs/render_ps4b.py",
     os.path.join(WORK, "render_ps4b.py")),
    ("docs/2K26-DONOR-BLEND-BAKE.md",
     os.path.join(WORK, "2K26-DONOR-BLEND-BAKE.md")),
    ("assets/models/2k26/sting/sting_havoc89_tensai_blend.glb",
     os.path.join(WORK, "out", "sting_havoc89_tensai_blend.glb")),
    ("docs/2k26-donor-blend-bake/sting_tensai_bake_report.json",
     os.path.join(WORK, "ship", "sting_tensai_bake_report.json")),
] + [
    (f"docs/2k26-donor-blend-bake/renders/{r}",
     os.path.join(WORK, "renders", r))
    for r in RENDERS
]

COMMIT_MSG = """PS-4b: donor-blend bake pipeline (generalize the Melissa build)

Turn the one-off Melissa blend into a repeatable BAKE STEP: any donor
body -> Body_<Donor> morph target on the base body + all body-worn
meshes. The bake script (check / bake / batch) imports the Melissa
recipe from blend_bodies.py and adds auto-detection of the body-mesh
pair, append-aware targets (a second blend can land on an already-
blended GLB), flip counts, JSON reports, and batch mode.

Proven on a second donor pair from the DONE pool: Sting havoc89 (base)
+ Tensai 2012 (donor) -> Body_Tensai on 6 meshes, 9 renders eye-checked
(bind + posed at 0.0 / 0.5 / 1.0). The blend GLB lands as a proof
artifact, unwired — wiring is the coordinator's call.

Build-time tool only: no runtime code touched (BANNON_CUSTOMIZE.html
and BANNON_BODY_MORPHS.html untouched — PS-2 owns them). No
channel->region-name mapping assumed (PS-1's open hypothesis).
"""

PR_TITLE = "PS-4b: donor-blend bake pipeline + Sting/Tensai proof blend"

PR_BODY = """## PS-4b — donor-blend bake pipeline (generalize the Melissa build)

Part-swap program, coordinator ruling (PLAN.md §7 Q1): REPORT Step 4
joins the program as PS-4b, after PS-1.

### What this is

The Melissa build proved one donor blend by hand. This PR turns it into
a **bake step**: `tools/body-morphs/bake_donor_blend.py` with three
subcommands — `check` (shared-topology + correspondence report, no
output), `bake` (one pair → blend GLB + JSON report), `batch` (a pairs
file → many bakes, one summary). It **imports** the Melissa recipe
from `blend_bodies.py` (position + normal delta, Laplacian smoothing,
nearest-vertex outfit transfer + 4 mm clearance) — the recipe is
reused, not copied. New vs `blend_bodies.py`:

- Auto-detects the body-mesh pair (`M_Body`/`M_Tights` combinations).
- **Append-aware targets**: `blend_bodies.py` overwrites
  `mesh['weights']` with `[weight]` (correct only for a first target);
  this script appends (weights + `targetNames` grow) and refuses a
  duplicate target name.
- JSON bake report per blend (topology stats, per-mesh transfer stats,
  flipped-triangle counts at 0.5 / 1.0).
- Batch mode; refusals recorded per pair in the summary.

### Proof: Sting havoc89 + Tensai 2012 → `Body_Tensai`

Both from the 59 DONE pool (Sting 7, PR #315; Locomotive 7, PR #302).
Base is the repo-fresh `sting_havoc89.glb` (blob-verified); donor is
the repo-identical Tensai 2012.

- M_Body ↔ M_Body, 12,755 verts; mean 26.2 mm / median 30.0 mm /
  max 109.4 mm; UVs 92.4% identical; 80.4% shared triangles.
- Same height (1.977 vs 1.975 m) — the delta is bulk, not height.
- Target on **6 meshes**: M_Body + M_Jacket, M_R_A_Acce, M_Shoes,
  M_Tights, M_U_Acce. 9 head-group meshes excluded (face stays Sting's).
- Flips: 4/23,166 @ 0.5 (0.017%), 67/23,166 @ 1.0 (0.29%).
- Static bake exact (max error 0.00e+00).
- **9 renders eye-checked, all PASS** (bind 0.0/0.5/1.0, posed
  0.0/1.0, posed2 0.0/1.0 with shoulder + spine twist, body-only 0.5,
  baked-static 0.5). Full log in `docs/2K26-DONOR-BLEND-BAKE.md` §3.

The blend GLB lands as a **proof artifact, unwired** — no
`model_sources.json` change, no preset. Wiring is the coordinator's
call (one preset entry in `wwe2k26-body-morphs.json`, §5 of the doc).

### Refusals proven (the bake refuses, it never invents correspondence)

- Sting vs Locomotive albert_1999: 12,755 vs 12,725 verts.
- Sting vs Giant Bernard: no `M_Body`/`M_Tights` (2K19 `.pac` family).
- Same-person era pairs are IDENTICAL bodies (0.0 mm) — useless as
  blends; a blend needs two different bodies on one topology.

### What this PR does NOT touch

- `BANNON_CUSTOMIZE.html` (PS-2 owns it) and
  `BANNON_BODY_MORPHS.html` (PS-2's Uint16 fix in flight) — untouched.
- No channel→region-name mapping assumed (PS-1's 10-channels-vs-12-
  regions mapping is an open hypothesis, not a file-stated fact).
- No `model_sources.json` / roster / engine changes. All files are new.

### Known limits (in the doc §4)

Shared topology required; 1.0 end is the extreme; body only (no
height/face change); head group never follows; clearance applies even
with a zero-delta donor; no region awareness (per-region sliders are
PS-4's job once PS-1's decode lands geometry).

### Environment note

System Python has NumPy 2.5.5 vs SciPy 1.11.4 (binary-incompatible —
`blend_bodies.py` cannot import). Run the bake in a venv
(`numpy==1.26.4`, `scipy==1.11.4`); documented in §1.4.

Do NOT merge — merge coordinator sequences merges.
"""


def api(method, path, payload=None, retries=3):
    url = API + path
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Authorization", "Bearer " + TOKEN)
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("User-Agent", "ps4b-donor-blend-lane")
    for attempt in range(retries):
        try:
            with urllib.request.urlopen(req, timeout=300) as r:
                return json.loads(r.read() or b"{}")
        except urllib.error.HTTPError as e:
            body = e.read().decode("utf-8", "replace")
            if e.code in (403, 500, 502, 503) and attempt < retries - 1:
                print(f"  HTTP {e.code} on {method} {path} "
                      f"(attempt {attempt + 1}); body: {body[:200]}")
                time.sleep(15 * (attempt + 1))
                continue
            raise RuntimeError(
                f"{method} {path} -> HTTP {e.code}: {body[:500]}")


def path_exists_on_ref(path, ref):
    """True if path exists on ref, False on 404 (other errors raise)."""
    try:
        api("GET", f"/repos/{REPO}/contents/{path}?ref={ref}")
        return True
    except RuntimeError as e:
        if "HTTP 404" in str(e):
            return False
        raise


def blob_sha_on_ref(path, ref):
    """Blob SHA of path on ref (contents API)."""
    info = api("GET", f"/repos/{REPO}/contents/{path}?ref={ref}")
    return info["sha"]


def gh_blob(payload_path):
    """Upload one blob via `gh api` (Go HTTP client).

    urllib FAILS on large POSTs through this VM's sandbox proxy.
    Small urllib calls (GETs, tree/commit/PR) work fine.
    """
    env = dict(os.environ)
    env["GH_TOKEN"] = TOKEN
    last_err = None
    for attempt in range(3):
        r = subprocess.run(
            ["gh", "api", f"/repos/{REPO}/git/blobs",
             "--method", "POST", "--input", payload_path],
            capture_output=True, text=True, env=env, timeout=600)
        if r.returncode == 0:
            return json.loads(r.stdout)["sha"]
        last_err = r.stderr[:500]
        print(f"    blob upload attempt {attempt + 1} failed: {last_err}")
        time.sleep(10 * (attempt + 1))
    raise RuntimeError(f"gh api blob upload failed 3x: {last_err}")


def upload_blobs(files):
    blobs_path = os.path.join(WORK, "push_blobs.jsonl")
    done = {}
    if os.path.exists(blobs_path):
        for line in open(blobs_path):
            rec = json.loads(line)
            done[rec["dest"]] = rec["sha"]
    n_new = 0
    for dest, local in files:
        if dest in done:
            print(f"  blob cached: {dest} {done[dest][:8]}")
            continue
        size = os.path.getsize(local)
        print(f"  blob {dest} ({size / 1048576:.1f} MB)...", flush=True)
        with open(local, "rb") as f:
            content = base64.b64encode(f.read()).decode()
        payload_path = os.path.join(WORK, ".blob_payload.json")
        with open(payload_path, "w") as f:
            json.dump({"content": content, "encoding": "base64"}, f)
        sha = gh_blob(payload_path)
        done[dest] = sha
        n_new += 1
        with open(blobs_path, "a") as f:
            f.write(json.dumps({"dest": dest, "sha": sha}) + "\n")
        print(f"    -> {sha[:8]}")
    if os.path.exists(os.path.join(WORK, ".blob_payload.json")):
        os.remove(os.path.join(WORK, ".blob_payload.json"))
    print(f"blobs: {len(done)} total ({n_new} new)")
    return done


def main():
    blobs_only = "--blobs-only" in sys.argv
    pr_only = "--pr-only" in sys.argv

    for dest, local in FILES:
        assert os.path.exists(local), f"missing local file: {local}"
    total = sum(os.path.getsize(p) for _, p in FILES)
    print(f"{len(FILES)} files to push, {total / 1e6:.1f} MB total")

    # Base verification at PUSH time (head moves every ~20 min).
    head = api("GET", f"/repos/{REPO}/branches/{BASE_BRANCH}")
    head_sha = head["commit"]["sha"]
    tree_sha = head["commit"]["commit"]["tree"]["sha"]
    print(f"base {BASE_BRANCH}: {head_sha}")

    # All our files are NEW — confirm none already exists on the base.
    # (Per-path contents checks: the recursive tree endpoint 500s on
    # this repo's tree size.)
    clashes = [d for d, _ in FILES if path_exists_on_ref(d, BASE_BRANCH)]
    if clashes:
        print(f"ABORTING — these paths already exist on the base: {clashes}")
        return 3
    print(f"base check: all {len(FILES)} paths are new on {head_sha[:8]}")

    blobs = upload_blobs(FILES)
    if blobs_only:
        print("blobs-only done.")
        return 0

    if pr_only:
        # Branch + commit already pushed; just create the PR.
        ref = api("GET", f"/repos/{REPO}/git/ref/heads/{BRANCH}")
        commit_sha = ref["object"]["sha"]
        print(f"pr-only: branch {BRANCH} at {commit_sha[:8]}")
    else:
        tree_entries = [{"path": dest, "mode": "100644", "type": "blob",
                         "sha": blobs[dest]} for dest, _ in FILES]
        tree = api("POST", f"/repos/{REPO}/git/trees",
                   {"base_tree": tree_sha, "tree": tree_entries})
        print(f"tree: {tree['sha'][:8]}")

        commit = api("POST", f"/repos/{REPO}/git/commits",
                     {"message": COMMIT_MSG, "tree": tree["sha"],
                      "parents": [head_sha]})
        commit_sha = commit["sha"]
        print(f"commit: {commit_sha[:8]}")

        try:
            api("GET", f"/repos/{REPO}/git/ref/heads/{BRANCH}")
            api("PATCH", f"/repos/{REPO}/git/refs/heads/{BRANCH}",
                {"sha": commit_sha, "force": False})
            print(f"ref updated: {BRANCH}")
        except RuntimeError as e:
            if "404" in str(e):
                api("POST", f"/repos/{REPO}/git/refs",
                    {"ref": f"refs/heads/{BRANCH}", "sha": commit_sha})
                print(f"ref created: {BRANCH}")
            else:
                raise

    # Verify on origin: every blob SHA present on the branch (per-path
    # contents checks — the recursive tree endpoint 500s on this repo).
    missing = []
    for d, _ in FILES:
        try:
            if blob_sha_on_ref(d, BRANCH) != blobs[d]:
                missing.append(d)
        except RuntimeError:
            missing.append(d)
    if missing:
        print(f"VERIFY FAILED — {len(missing)} blobs mismatch on origin: "
              f"{missing[:5]}")
        return 4
    print(f"verified on origin: {len(FILES)}/{len(FILES)} blob SHAs match")

    pr = api("POST", f"/repos/{REPO}/pulls",
             {"title": PR_TITLE, "head": BRANCH, "base": BASE_BRANCH,
              "body": PR_BODY})
    print(f"PR #{pr['number']}: {pr['html_url']}")
    print("Do NOT merge — merge coordinator sequences merges.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
