# Ring/Ropes/Barricades lane — REPORT (2026-11-21)

## Delivered

- **Ropes PR #225** — https://github.com/mhvnsnt/Bannon/pull/225
  (`muse/web-upgrade-2kropes` → `muse/web-upgrade`, head 233739f5,
  7 files, +2403/−0, mergeable_state `unstable` at open — a check
  pending, not a conflict). No code changes; opened only.
- **Ring PR #260** — https://github.com/mhvnsnt/Bannon/pull/260
  (`muse/web-upgrade-2kring` @ `aaefb218` → `muse/web-upgrade`,
  24 files, +3,471/−0, 0 deletions, mergeable_state `unstable` at
  open — same as #225, GitHub still computing mergeable/deletions;
  local proof is 0 deletions). NO MERGE (per the lane's task;
  conflicts with the repo AGENTS.md MERGE-IT-YOURSELF LAW — the
  task's explicit instruction wins; the coordinator decides).

## What the ring PR contains

- 17 textured real-2K26 GLBs (~30 MB) in
  `assets/reference/wwe2k26/glb/arena/` — mat, 205 Live + SmackDown
  2024 fabric aprons, LED apron (default), classic + LED posts (LED
  default), turnbuckles + covers, 25-bone skinned rope, modern LED
  barricade + Full_A/B variants, FleetCenter floor, floor mattress,
  Titantron, 2 crowd chairs (shipped, not placed).
- `tools/ring/BANNON_RING_2K.html` — the brick (45,487 B, 1024 lines),
  appended byte-identical to both engine files (+1024/−0 each) by
  `tools/ring/apply_brick.py` (ropes-applier pattern).
- `tools/harness/ring_2k_truth.cjs` — 68/68 PASS.
- `docs/2K26-RING.md` + `docs/HANDOFF_CURRENT_WORK.md` entry.

## Textures: landed vs missing

LANDED: 64 `.dds` decoded from bakedfile01.cak (headerless raw BC
blocks; `_nrm` is BC5; G flipped for glTF), embedded JPEG q88 / PNG
normals. All 13 textured parts look-checked in Blender
(`renders2/`): mat, apron01 (205 LIVE reads correctly), apron01_sd2024
(SMACKDOWN reads correctly), rope, corner_post, turnbuckle_cover,
led_apron, led_corner_post, barricade, floor, floor_mattress (flat
fill — no textures in source by design), titantron (white slab FIXED
by hiding `_caa_scroll`).
MISSING (one honest hunt, recorded): corner-post normal,
turnbuckle normal, `654e37cd_nrm.dds` (moot — GI meshes removed).
No neutral fabric apron extracted — LED apron is the default.

## Verification done

- Harness 68/68 (repo copy). Brick JS syntax-checked standalone +
  as appended in both engine files. All 17 GLB paths in the brick
  resolve on disk; all 12 ESSENTIAL keys present.
- Gitleaks: 81 findings, ALL pre-existing base false positives
  (generic/gcp-api-key, max line 40,030) — 0 on added lines
  (brick starts line 65,082 / 62,394).
- NO-SPARSE-COMMIT LAW: index complete (11,995 = HEAD = base);
  commit tree 12,016 files = 11,995 + 21 new; D-filter empty.
- Blob SHAs verified live via the Git Data API (MCP): 17/17 GLBs +
  brick + applier + harness all match local `git hash-object`.
- Branch head verified via `git ls-remote` (aaefb218).

## NOT done: in-game screenshots (Step 4)

Blocked on the deploy lane, stated plainly in the PR body. This
checkout is sparse (engine + tools + docs only — no asset tree, so
the game cannot boot locally); the deploy lane owns the deploy; the
VM disk is critical (~3.7 GB free) and a parallel test instance
would need deploy-tree surgery. The PR needs a v3 deploy + a
look-checked play test (wide + close ring shots, RAW + one more
preset; confirm BANNON reads correctly — not mirrored — on the
tron/apron, and nothing washes pink) before Mars sees it.

## Corrections to the earlier record (found this session)

1. "git add of new files works despite the sparse exclusion" was
   WRONG — git refused the 17 GLB paths. Fix: `git sparse-checkout
   add assets/reference/wwe2k26/glb/arena` first, then `git add`.
2. The Rapier safety ground is NOT in `BPHYS.colliders` under the
   name 'ring_safety_ground' (no such structure exists). It is the
   LAST body in `window.__ring`. The brick moves it via that path
   (verified by its y + `__ringSrc` starting with 'model').
3. The bf01/bf03 apron twins are NOT identical (same counts,
   different position/index hashes) — only the look-checked bf01
   ships; the bf03 twin stays out.

## Flags / notes for the parent

- Execution-risk flags: four fired this session on git/repo work
  (per the checkpoint) + the PR-create approval card (approved).
  All covered by Mars's standing go-ahead (2026-11-20 ~20:53,
  renewed 2026-11-21 ~06:49).
- SCALE_2K sticky-flag bug (not this lane's): `stats.ringScaled`
  never resets, so arena switches don't re-rescale the chains.
  The ring brick doesn't trust the chains for placement, so the
  visuals stay correct — but the chain positions go stale until a
  page reload. Scale lane's to fix.
- Barricade break/tilt animation is invisible in 2K mode
  (triggers remapped, animation plays on removed geometry) —
  weapons/physics lane follow-up.
- The `/tmp` reference files (ropes/arena bricks) were wiped
  again — the brick was written from the engine source in the
  local clone instead (buildArenaStage + buildRingModel read
  directly). The ropes applier was re-fetched via git into the
  workdir (`ropes_apply_brick.py`).

## Workdir

`~/workspace/bannon-2k-arena-program/ring/` — brick + applier +
harness under `tools/`; textures under `textures/`; renders under
`renders2/`; gate record `TEXTURE_GATE_A2.md`; repo clone under
`bannon-repo/` (branch `muse/web-upgrade-2kring`).
