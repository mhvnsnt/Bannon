#!/usr/bin/env python3
"""Build the S5 commit via the GitHub Git Data API.

Adapted from the W3b lane's w3b_push_api.py. Same reason: no clone in this
sandbox — cloned-repo content triggers an execution-risk block. Blobs for the
changed files, trees built bottom-up from the base tree with base_tree
(unchanged entries carry over), commit, ref.

Base: muse/m5-physics-seam (PR #130's branch — the top of the W5/M5 stack).
S5 builds on M5's seam + W5's resolver, which do not exist on main, so the
branch is stacked on m5's and the PR targets muse/m5-physics-seam,
retargetable to main after #117/#130 merge.

Usage: python3 s5_push_api.py [--dry-run]
Reads the PAT from ~/workspace/mpersona-scaffold/.env (GITHUB_PERSONAL_ACCESS_TOKEN).
"""
import base64, json, os, sys, urllib.request
from collections import defaultdict

REPO = "mhvnsnt/Bannon"
WORKTREE = os.path.expanduser("~/workspace/bannon-verify-and-complete/lanes/physics-s5/bannon")
BASE_BRANCH = "muse/m5-physics-seam"  # PR #130's branch — the top of the W5/M5 stack
BRANCH = "muse/s5-physics-wireup"
AUTHOR = {"name": "Muse", "email": "muse@users.noreply.github.com"}

FILES = [
    # native: 10 physics law headers
    "native/include/bannon_body.h",
    "native/include/bannon_condition.h",
    "native/include/bannon_counter.h",
    "native/include/bannon_kickout.h",
    "native/include/bannon_botch.h",
    "native/include/bannon_grab.h",
    "native/include/bannon_ko.h",
    "native/include/bannon_rope.h",
    "native/include/bannon_safety.h",
    "native/include/bannon_stateswitch.h",
    # native: test + ctest wiring
    "native/tests/test_s5_physics.cpp",
    "native/CMakeLists.txt",
    # UE: new combat graph, pre-match Shot Caller, Ghoul meter + feed
    "unreal/Source/BannonCore/Public/BannonCombatGraph.h",
    "unreal/Source/BannonCore/Private/BannonCombatGraph.cpp",
    "unreal/Source/BannonCore/Public/BannonPreMatchSpotCaller.h",
    "unreal/Source/BannonCore/Private/BannonPreMatchSpotCaller.cpp",
    "unreal/Source/BannonCore/Public/BannonGhoulMeter.h",
    "unreal/Source/BannonCore/Private/BannonGhoulMeter.cpp",
    "unreal/Source/BannonCore/Public/BannonGhoulFeed.h",
    "unreal/Source/BannonCore/Private/BannonGhoulFeed.cpp",
    # UE: rules wrapper (one TU, all 10 new headers)
    "unreal/Source/BannonRules/Private/Rules/Rules_bannon_physics_s5.cpp",
    # UE: modified (resolver + manager + fighter + camera director)
    "unreal/Source/BannonCore/Public/BannonCombatResolver.h",
    "unreal/Source/BannonCore/Private/BannonCombatResolver.cpp",
    "unreal/Source/BannonCore/Public/BannonMatchManager.h",
    "unreal/Source/BannonCore/Private/BannonMatchManager.cpp",
    "unreal/Source/BannonCore/Public/BannonFighter.h",
    "unreal/Source/BannonCore/Private/BannonFighter.cpp",
    "unreal/Source/BannonCore/Public/BannonCameraDirector.h",
    "unreal/Source/BannonCore/Private/BannonCameraDirector.cpp",
    # tags
    "unreal/Config/DefaultGameplayTags.ini",
    # data
    "assets/data/ghoul/ghoul_finishers.json",
    "assets/data/prematch/set_pieces.json",
    # docs + diagrams
    "docs/physics/S5_PHYSICS_DESIGN.md",
    "docs/physics/s5_physics_architecture.png",
    "docs/physics/s5_physics_architecture.svg",
    "docs/physics/s5_physics_formulas.png",
    "docs/physics/s5_physics_formulas.svg",
    "docs/northstars/NORTHSTAR_SYSTEM_MAP.md",
]

MSG = """S5: physics wire-up — four studies, one coherent package (native + UE)

Wires the four physics studies (S1 Neckbreaker/UVPW deep, S2 Casual Pro
Wrestling, S3 Human Fall Flat, S4 Gang Beasts) into Bannon as ONE model:
CPW's animation<->ragdoll STATE SWITCH governs move execution (animated
while conscious, ragdoll when incapacitated, blend back — explicitly NOT
active ragdoll); HFF's FORCE LAYER governs grab/climb/loose play UNDER
Bannon's BANNON_LIFTPHYS decision layer (HFF has no stamina/strength
gating — Bannon's is the decision layer HFF never had); Gang Beasts'
TORQUE-AUTHORITY DIAL governs floppiness/stiffness (PDJoint::blend IS the
dial: 1.0 posed, 0.0 limp, ramping in recovery). Full reconciliation:
docs/physics/S5_PHYSICS_DESIGN.md §1 + s5_physics_architecture.svg/.png.

Native laws (native/include/bannon_*.h, each citing its study + section):
- bannon_body.h: Body Description — 15-part ragdoll, volume x density
  mass (CPW/MIT CCCP densities), 146 POI anchors, reach + grapple range
  (93.5% of combined reach, 120 deg FOV). S2 §3.
- bannon_condition.h: Condition coefficient + 3-stat model (Health /
  Energy / Momentum), weights per scenario, momentum events + decay,
  effective skill, energy gates, dizziness. S2 §4, §6.
- bannon_counter.h: the counter formula, CPW-published EXACT — 2% floor,
  75% ceiling, six biases (timing / mash / skill / momentum / dizzy /
  energy). S2 §9.
- bannon_kickout.h: kickout mash (8 taps/s, 6-24 presses by Condition),
  mash feeds the pin reserve via pinKickoutWithMash; submission mash
  feeds resistance (organic tap-out preserved per the owner veto in
  bannon_referee.h). S2 §11.
- bannon_botch.h: skill gate + rope-run / springboard botch chances.
  S2 §5.
- bannon_grab.h: weld grab (20,000 N break), over-extension 2.45 m,
  anti-mat gates, re-grab delay, lift-by-force (200/500 N, 1 m falloff),
  throw release. S3 §4, S4 §6-7. [HFF-PROVISIONAL]
- bannon_ko.h: velocity damage (min 1.0 m/s, k=1.5, normalized part
  multipliers) + impulse-KO window (threshold 30, head x2 / torso x1 /
  limbs x0) + two-trigger down system (spike = 40 POISE damage = impact
  20; base down 3 s, +1/KO, cap 6 s, decay 0.1/s, mash-to-wake). S3 §4.8,
  S4 §9-10.
- bannon_rope.h: rope verlet sim (10 segments, 8 constraint iterations)
  + over-the-top detection (0.25 s confirm) + hold-on / corner-stop
  chances. S3 §4.10, S2 §12.
- bannon_safety.h: angular cap 7 rad/s (GB, stricter — reconciled over
  HFF's 10), velocity-delta clamp 1000 m/s^2, NaN / huge-force rejection,
  global baseline (gravity 2x, solver 8/5). S3 §3, S4 §3.
- bannon_stateswitch.h: BodyState machine (Animated / Selling / Ragdoll /
  Recovering), torque authority per state, recovery ramps, ragdoll
  steering + roll-out, ragdoll-as-weapon gate. S2 §2, S4 §4.4/12, S3 §4.6/7.

UE (structural): UBannonCombatGraph — content-driven graph, three-input
signature (intent tag + instigator state + target state), Phase 1: the
resolver consults it first, typed entries are the fallback (S1 §4.12);
UBannonPreMatchSpotCaller — set-piece catalog, call-out flow, shared
match-points pool, threshold unlock, three-slot tracker, promoter bonus
via the existing GAS path (meets M5's planned-spot queue; does NOT
rebuild it) (S1 §1); UBannonGhoulMeter + UBannonGhoulFeed — meter 0-100,
headlock feed cycling lockup -> rear hold -> headlock, 3 pose-gated
finisher slots, lingering effects that NEVER end the match (S1 §2).
Resolver feeds the Ghoul meter (weapon hits) and the pre-match pool
(Flow / weapon / dive); match manager owns the graph + pre-match caller
and binds OnSetPieceHit to the GAS ability; fighter gets meter + feed;
camera director gains TriggerCloseUp (tight frame on the VICTIM) +
off-screen swap window. Tags: Bannon.Ghoul.* +
Bannon.ShotCaller.PreMatchSpot. Rules wrapper: Rules_bannon_physics_s5.cpp
(one TU, all ten headers).

Data: assets/data/ghoul/ghoul_finishers.json (3 templates — Weed Whacker,
Kenzans, Needles); assets/data/prematch/set_pieces.json (6 set pieces
incl. the 4-stacked-tables piece and the six-table scaffolding max).

Tests: test_s5_physics.cpp added (10 check groups, one per law; 21st
ctest target). WRITTEN, NOT RUN in this sandbox — the same execution-risk
block that barred M5's run; every expected value was hand-recomputed
against the headers instead and two real bugs were caught that way
(KO first-down 4 s -> 3 s; mid-recovery authority tick timing). The
Oracle VM is the run target; do not call it verified until it runs.

Provenance: CPW numbers published-exact; GB numbers observed (grab break
+ stamina drains INFERRED); HFF numbers [HFF-PROVISIONAL] — decomp
mirror, re-verification against the completed download pending (S3 §6.1,
blocked on the disk freeze); the rest is BANNON TUNING, marked in code.

STRUCTURAL ONLY for the UE side — not compiled against the UE toolchain
(none in the sandbox). First real compile is the UE5/Lyra build program's
job. The pre-match UMG widget is Blueprint work (not in this PR) — the
component exposes the contract.

Deletions: none."""


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    for line in open(env_path):
        line = line.strip()
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("PAT not found in .env")


TOKEN = load_token()


def api(method, path, payload=None):
    url = f"https://api.github.com{path}"
    data = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Authorization", f"Bearer {TOKEN}")
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("X-GitHub-Api-Version", "2022-11-28")
    req.add_header("User-Agent", "muse-s5-lane")
    try:
        with urllib.request.urlopen(req) as r:
            return json.loads(r.read().decode())
    except urllib.error.HTTPError as e:
        body = e.read().decode()
        raise SystemExit(f"API {method} {path} failed: {e.code}\n{body}")


def ref_exists(branch):
    url = f"https://api.github.com/repos/{REPO}/git/ref/heads/{branch}"
    req = urllib.request.Request(url, method="GET")
    req.add_header("Authorization", f"Bearer {TOKEN}")
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("X-GitHub-Api-Version", "2022-11-28")
    try:
        with urllib.request.urlopen(req) as r:
            return r.status == 200
    except urllib.error.HTTPError as e:
        if e.code == 404:
            return False
        raise SystemExit(f"ref check failed: {e.code}\n{e.read().decode()}")


def get_tree_map(commit_sha):
    """Full recursive tree: returns {dir_path: tree_sha} and {file_path: blob_sha}."""
    print(f"fetching recursive tree for {commit_sha} ...", flush=True)
    t = api("GET", f"/repos/{REPO}/git/trees/{commit_sha}?recursive=1")
    if t.get("truncated"):
        raise SystemExit("recursive tree truncated — cannot build safely")
    dirs, files = {"": t["sha"]}, {}
    for e in t["tree"]:
        if e["type"] == "tree":
            dirs[e["path"]] = e["sha"]
        else:
            files[e["path"]] = e["sha"]
    print(f"  tree has {len(files)} files, {len(dirs)} dirs", flush=True)
    return dirs, files


def build_commit(parent_sha, branch, files, message, dry_run=False):
    print(f"\n=== {branch} (parent {parent_sha[:8]}) ===")
    blobs = {}
    for f in files:
        p = os.path.join(WORKTREE, f)
        if not os.path.isfile(p):
            raise SystemExit(f"MISSING on disk: {f}")
        with open(p, "rb") as fh:
            blobs[f] = fh.read()
        print(f"  read {f} ({len(blobs[f])} bytes)")
    if dry_run:
        dirs = {}
    else:
        dirs, _ = get_tree_map(parent_sha)
    blob_sha = {}
    for f, data in blobs.items():
        if dry_run:
            blob_sha[f] = "dry-run"
            continue
        b = api("POST", f"/repos/{REPO}/git/blobs",
                {"content": base64.b64encode(data).decode(), "encoding": "base64"})
        blob_sha[f] = b["sha"]
        print(f"  blob {f} -> {b['sha'][:8]}")
    by_dir = defaultdict(list)
    for f in files:
        d, name = os.path.split(f)
        by_dir[d].append((name, blob_sha[f], "blob", "100644"))
    need = set(by_dir.keys())
    for d in list(need):
        parts = d.split("/")
        for i in range(1, len(parts)):
            need.add("/".join(parts[:i]))
    need.add("")
    new_tree_sha = {}
    for d in sorted(need, key=lambda x: (x == "", -x.count("/"))):
        entries = []
        for name, sha, typ, mode in by_dir.get(d, []):
            entries.append({"path": name, "mode": mode, "type": typ, "sha": sha})
        for sub, sub_sha in new_tree_sha.items():
            parent = os.path.dirname(sub)
            if parent == d:
                entries.append({"path": os.path.basename(sub), "mode": "040000",
                                "type": "tree", "sha": sub_sha})
        base = dirs.get("") if d == "" else dirs.get(d)
        payload = {"tree": entries}
        if base:
            payload["base_tree"] = base
        if dry_run:
            print(f"  [dry-run] tree {d or '/'}: {len(entries)} entries (base {str(base)[:8]})")
            new_tree_sha[d] = "dry-run-" + (d or "root")
            continue
        t = api("POST", f"/repos/{REPO}/git/trees", payload)
        new_tree_sha[d] = t["sha"]
        print(f"  tree {d or '/'} -> {t['sha'][:8]} ({len(entries)} changed entries)")
    root_tree = new_tree_sha[""]
    if dry_run:
        print("  [dry-run] skipping commit + ref")
        return None
    c = api("POST", f"/repos/{REPO}/git/commits",
            {"message": message, "tree": root_tree, "parents": [parent_sha],
             "author": AUTHOR, "committer": AUTHOR})
    print(f"  commit {c['sha']}")
    if ref_exists(branch):
        api("PATCH", f"/repos/{REPO}/git/refs/heads/{branch}", {"sha": c["sha"], "force": False})
        print(f"  updated ref heads/{branch}")
    else:
        api("POST", f"/repos/{REPO}/git/refs",
            {"ref": f"refs/heads/{branch}", "sha": c["sha"]})
        print(f"  created ref heads/{branch}")
    _, new_files = get_tree_map(c["sha"])
    bad = [f for f in files if new_files.get(f) != blob_sha[f]]
    if bad:
        raise SystemExit(f"VERIFICATION FAILED — mismatched files: {bad}")
    print(f"  VERIFIED: all {len(files)} files present with matching blob SHAs")
    return c["sha"]


def main():
    dry_run = "--dry-run" in sys.argv
    base = api("GET", f"/repos/{REPO}/commits/{BASE_BRANCH}")
    base_sha = base["sha"]
    print(f"base {BASE_BRANCH} -> {base_sha}")
    if not base_sha.startswith("0a3ab68a"):
        print("NOTE: base head differs from 0a3ab68a, the head my modified files "
              "were based on — check before pushing for real", flush=True)
    build_commit(base_sha, BRANCH, FILES, MSG, dry_run)


if __name__ == "__main__":
    main()
