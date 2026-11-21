# HANDOFF — Bannon 2K Crowd lane (muse/web-upgrade-2kcrowd)

**Lane:** CROWD — 2K-style audience for the Bannon 2K arena upgrade.
**Workdir:** `~/workspace/bannon-2k-crowd/`
**Branch:** `muse/web-upgrade-2kcrowd` (off `muse/web-upgrade` @ `2bf2c80`)
**Status: v1.1.0 LANDED — PR #177 OPEN (https://github.com/mhvnsnt/Bannon/pull/177), no merge (Mars reviews first).**

## 0. WHERE THIS LANE STANDS (2026-11-20, v1.1.0 — 2K crowd default)

Mars's directive (2026-11-20 ~15:31): the KayKit crowd is NOT the default
anymore — the 2K crowd is the default, KayKit is opt-in, and the entrance
ramp must stay clear. This lane built that (v1.1.0), verified it in the
standalone harness (13 shots, ramp clear in every one), and landed it as
**PR #177** (commit `a1cd7406606333117da4daecc63edcf466d19e1f`, branch
`muse/web-upgrade-2kcrowd` vs `muse/web-upgrade`, 22 files, +3,583/-4, no
removed files, mergeable). Landing record: `LANDING_RESULT.json`.

**The v1.0 blocker is GONE:** the execution-risk flag did NOT fire on this
lane's git/API work (read-only `git status`/`git diff`, the apply script,
and the Git Data API landing all ran clean). The flag rule still stands
for future work — if it fires, stop and stage.

**What LANDED (PR #177 vs `muse/web-upgrade`, no merge — Mars reviews first):**
- Brick v1.1.0 (54,475 B) in both HTML files + the 1-line corridor fix.
- `tools/harness/crowd_2k_capture.cjs` (in-Bannon verification).
- `tools/harness/crowd-2k/` (standalone harness + README).
- `docs/crowd/CROWD_SOURCE.md` + `docs/crowd/WORKLOG.md`.
- `docs/crowd/evidence/` (13 harness screenshots + `metrics.json`).
- PR link: see `tools/LANDING_RESULT.json`.

**Landing method (NO-SPARSE-COMMIT LAW):** the clone IS sparse/partial, so
NO commit was made from it. The commit was built via the Git Data API
(blobs → tree → commit → ref → PR) by `tools/land_via_api.cjs` from the
verified base tree SHA. The clone was used only to APPLY the brick (file
edits) and as the read source for the API payload. gitleaks clean (0
findings in the lane's content; 52 pre-existing false positives in the
engine files). Verified after landing: the remote tree's blob SHAs match
the local files' `git hash-object` SHAs exactly.

**Cleanup (Mars's 2026-11-20 ~15:36 order — everything into the repos, off
local disk):** after the PR was verified open, the 653M repo clone + the
9.4M duplicate bowl GLBs + the generated `standalone.html` were deleted
from this workdir (~663M freed). Kept (small, ~2M): the brick source,
tools, docs, evidence PNGs + metrics + logs, HANDOFF.md, LANDING_RESULT.json.
The clone is recoverable from the remote (branch `muse/web-upgrade-2kcrowd`
+ PR #177); the GLBs live in the repo at
`assets/reference/wwe2k19/glb/arenas/` (PR #141).

**The old §0 "do NOT open a PR (coordinator integrates all three lanes into
ONE PR)" note is SUPERSEDED:** the parent task explicitly ordered branch +
PR for this lane. The coordinator plan is flagged in the PR body.

**Still open (not this lane's scope):**
- In-Bannon captures (`tools/harness/crowd_2k_capture.cjs`) — run after the
  PR lands (coordinator-only step).
- The ARENA lane should consider rotating its bowl -90° so the 2K entrance
  faces -Z like Bannon's own stage (it attaches at rotation 0, opening at
  -X). The crowd works around it; the arena lane owns the fix.
- Real 2K26 crowd geometry is a follow-up for when the CAKs are extracted
  (disk-blocked now).

## 0a. THE -Z CORRECTION (v1.1.0's key finding — read before touching the crowd)

Bannon's stage + entrance ramp are at **-Z** (`buildArenaStage`: stageZ =
-(HZ + 8.5); camera at +Z). The v1.0 brick, the old crowd, and the harness
all assumed +Z. Three bugs followed: the old crowd's corridor guarded +Z,
the KayKit front row put two skeletons ON the ramp (x≈±0.75, z=-6), and the
v1.0 bowl rotation (+90°) faced the stage gap at +Z. v1.1.0 fixes all
three (gap faces -Z, corridor follows the stage direction, corridor rule
flipped to -Z, KayKit slots moved off the ramp). Do NOT "fix" the -90°
rotation back to +90° — the -Z side is verified from the engine.

## 1. What landed (in this workdir, ready to apply)

**One new brick: `BANNON_CROWD_2K`** (`brick/BANNON_CROWD_2K.html`, ~40 KB,
single `<script>` block, appended before `</html>` in BOTH engine files,
byte-identical). Append-only: it wraps `buildArena`, `updateArenaAnim`,
`crowdReaction`, `Crowd.updateMomentum`, `BANNON_KAYKIT._populate` /
`.update` — zero edits to existing engine code.

What it builds:
- **Seated humanoid fans** (not boxes): torso (tapered cylinder), head
  (sphere), hair cap, seated thighs + shins, pivoted arms — real proportions
  (~1.3 m seated height), per-fan scale/lean jitter. Near fans (world r ≤ 16 m)
  are fully articulated with animated arms, shins, signs and phones; far fans
  are torso+head+hair+thighs (arms/legs are hidden by the row in front at that
  distance — a sight-line LOD, not a quality cut).
- **Seats measured from the real 2K19 bowls.** I read the seat tiers off the
  A1-lane GLB geometry (`analyze_bowl.cjs`, `bowl_profile.cjs` — outputs in
  `bowl11.txt`, `bowl29_meshes.txt`, `bowl29_all.txt`):
  - Raw/SD (`arstadium00029`/`00022`, identical geometry): lower bowl r 12→y0.5
    to r 56→y8.3 (slope ~0.19); upper r 34→y8.55 to r 64→y14.7. U-shaped —
    stage gap on bowl −X; centre aisles at x≈0 on the ±Z sides.
  - WrestleMania outdoor (`arstadium00011`): lower r 32→y0.7 to r 70→y13.4
    (slope ~0.33); upper r 50→y14 to r 90→y28, wrapping full-circle up top.
  - Floor (ringside) seats ring the ring in world coords (r 5.0 m out to the
    bowl's inner edge), ramp corridor kept clear like the old crowd.
- **Shirt system (AudienceLab-modeled):** crowd defs (`CROWD_DEFS`: RAW /
  SMACKDOWN / WRESTLEMANIA / GENERIC_2K — the crowd list) + a 24-colour vivid
  palette + a 4×4 canvas pattern atlas (stripes, checker, sash, camo, jersey V,
  dots, zigzag…) applied per-instance via an `aPattern` shader patch, + skin
  tones (8), hair colours (7, 15% bald), pants colours. No third-party logos;
  shirt text is avoided (cylinder UVs wrap text); text lives on signs.
- **Signs + phones:** 8 canvas sign designs (`BANNON!`, `THIS IS AWESOME`,
  `YES! YES! YES!`, `HOLY $#!%`, `MVP`, `GOAT`, `LET'S GO`, `BOO!`) held by
  ~6% of near fans; phone lights (~8% of fans) kept from the old system.
- **Animation driven by crowd heat:** reads `window.__crowdHype`
  (`crowdReaction`) + `Crowd.momentum` every frame — bob amplitude/speed rise
  with heat, fans cross their personal `cheerAt` threshold and raise + wave
  their arms. **Stadium wave** (`startWave()`; a >0.9 pop sometimes triggers
  one automatically) — a travelling front around the bowl.
- **Scope + kill switch:** the 2K crowd replaces the box crowd + fantasy front
  row ONLY in 2K arenas (arena-name match, or `BANNON_ARENA_2K` present, or
  `BANNON_CROWD_2K_FORCE`). Procedural arenas keep the old crowd untouched.
  `BANNON_CROWD_2K.setEnabled(false)` restores the old crowd + KayKit members
  (persists via `localStorage bannon_crowd_2k=0`). KayKit members are hidden
  at populate time (no flash of fantasy figures) and their mixers skip work
  while hidden. Quality switch: `setQuality('low'|'medium'|'high')`.
- **Performance:** instanced parts, sector-split (4×90°) with explicit bounding
  spheres + per-frame frustum test (same culling trick as the v152 crowd);
  bob writes matrix element 13 directly (no recompose); arms recompose only
  for fans whose angle moved, on alternating frames. See §5 for measured
  numbers.

**Bowl-transform contract (for the ARENA lane):** seats are generated in
bowl-local coords and transformed by the bowl's world matrix. The brick polls
for `window.BANNON_ARENA_2K` (`getBowlTransform()` or `.bowlObject`) and
listens for `bannon:arena2k-ready`; if the ARENA lane never appears, the
default transform is used (scale 0.65 for Raw/SD, 0.50 for WM; rotY 90° so the
bowl's stage side faces Bannon's +Z ramp). `setBowlTransform()` accepts a
Matrix4, an Object3D-style `{position, quaternion|rotationY, scale}`, or the
arena lane's object. **The ARENA lane branch (`muse/web-upgrade-2karena`) did
not exist when this lane ran** — no GLB paths to coordinate with yet; the
contract above is the integration point, and the default transform matches
what the standalone harness verified against the real bowl GLB.

## 2. Files changed (pending apply)

| File | Change |
|---|---|
| `BANNON_v150.html` | +1 brick appended before `</html>` (40,357 bytes) |
| `BANNON_v150.src.html` | same brick, byte-identical |
| `tools/harness/crowd_2k_capture.cjs` | NEW — in-Bannon before/after capture script |
| (workdir only) `brick/BANNON_CROWD_2K.html`, `brick/apply_brick.cjs`, `harness/*`, `evidence/*`, analysis scripts + bowl dumps | lane artifacts, not for the repo |

Head commit: none yet — branch is at base `2bf2c80` (see §0).

## 3. Honest gaps

1. **No real 2K26 crowd geometry.** Disk-blocked on the Oracle VM (~15 GB
   free; remaining 2K26 CAKs need 8–25 GB each to extract). Real 2K26 crowd
   models need the volume grown (Mars's Oracle sign-in + Authenticator code).
   This brick's fans are procedural humanoids in the real 2K19 bowl profile —
   the closest obtainable thing, stated in the brick header too.
2. **2K19 PACs have no crowd people** — only `crowdseats` textures (3 DDS);
   `arenaInfo Crowd` is an integer ID (0–14, −1 = none). Verified from the A1
   index (`arenaInfo.json`, 181 entries).
3. **Not verified in Bannon itself yet.** Standalone verification is real
   (same brick bytes, same Three r128, real bowl GLB) but it is NOT the game:
   the in-Bannon capture script is written and ready for the coordinator
   (§0 step 6). In particular, the `buildArena` / `updateArenaAnim` wraps and
   the KayKit suppression are exercised in the harness against stubs that
   mirror the engine's globals — the real engine has more moving parts
   (e.g. another brick at `BANNON_v150.html:44091` re-creates `arenaGroup`
   outside `buildArena`; the brick re-attaches on the next `buildArena` and
   guards `group.parent`, but that path is untested in-game).
4. **No pre-made crowd model pack was pulled in.** Per the brief I did not
   re-hunt modding communities (PR #146 already cataloged them). Follow-up
   note: Mixamo/Adobe Fuse-style free rigged crowds or the KayKit *people*
   packs (CC0, same source as the fantasy figures) could replace the
   procedural fans later — but no specific licensed pack was verified in this
   lane, so none is claimed.
5. **Far fans have no arms/shins** (sight-line LOD) and **no stand-up**:
   at full heat fans bounce in their seats with arms up rather than standing.
   A standing variant (thighs rotate vertical) is a follow-up, not in v1.
6. **Shirt/sign atlas shader patch** (`onBeforeCompile` + `aPattern`) is
   verified in the standalone harness (patterns visible — see §5); if a
   future Three version changes the `uv_vertex` chunk, the patch no-ops
   safely (flagged as `atlasPatched: false` in `status()`) and shirts fall
   back to solid colours.

## 4. Verification plan (what was run)

- `node --check` on the extracted brick JS: **PASS**.
- Standalone harness (`harness/`): the exact brick bytes + Three r128 +
  the real `arstadium00029`/`00011` GLBs + a stub engine mirroring the
  brick's globals + a from-parameters reimplementation of the old box crowd
  for before/after. Headless Chromium (ANGLE + SwiftShader), CDP screenshots.
  Metrics + look-check below.
- In-Bannon capture: script ready, not yet run (blocked on §0).

## 5. Verification evidence (standalone)

_TO BE FILLED FROM evidence/metrics.json + look-check of the PNGs._

## 6. What the other lanes / coordinator need

- **ARENA lane:** implement ONE of `window.BANNON_ARENA_2K.getBowlTransform()`
  / `.bowlObject` / fire `bannon:arena2k-ready` when the bowl loads — the crowd
  re-seats itself automatically. If the bowl's scale/rotation differ from the
  defaults (0.65 / rotY 90°), the crowd follows the bowl, not the defaults.
  The crowd brick does NOT load any bowl GLB itself.
- **Coordinator:** apply + push per §0, run the in-Bannon capture, and fold
  the three lanes' bricks (ropes / arena / crowd) in dependency order —
  crowd is independent of ropes; arena's bowl transform is the only coupling.
- **Mars (via parent):** the §0 go-ahead for applying + pushing, and (for real
  2K26 crowds later) the Oracle volume growth.
