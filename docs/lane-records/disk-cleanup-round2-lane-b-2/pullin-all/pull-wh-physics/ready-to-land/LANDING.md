# LANDING — WH physics pull-in (lane C1)

How to land this ready-to-land package as a PR vs `muse/web-upgrade`.
The lane built the package instead of pushing because an
execution-risk flag fired on a git read; the landing lane (or the
coordinator) runs the git steps below.

## 0. Preconditions

- Branch from `muse/web-upgrade` HEAD. **Re-verify the head before
  starting**: the lane's seam verification was done against head
  `b44ef25d` (2026-11-22T01:35Z); the head has moved since (merge
  wave 2026-11-21 ~22:15 → `d19aa157`, and it will move again).
  Re-check the splice anchors in step 3 against the CURRENT head —
  line numbers below are from `b44ef25d` and WILL have shifted.
- Gitleaks must run before push. Gitleaks is NOT installed on the
  lane VM (checked 2026-11-21 ~21:00 EST) — the landing lane runs it
  wherever it is available. The package was secret-grepped by the
  lane (no tokens, no credentials — see REPORT.md), but that does
  not replace gitleaks.
- Do NOT run `scripts/build_web.cjs` on this branch. The committed
  src is ~2,920 lines behind the dist (pre-existing drift); a fresh
  build would delete ~2,751 lines of real engine work. Land by
  hand-splice, exactly as `canon_model_alias.js` was landed. When
  the src/dist reconcile lands, the build regenerates the dist from
  src+modules and these modules flow through the manifest.

## 1. Copy the package into the branch

From the package root (`ready-to-land/`):

| Package path | Repo destination |
|---|---|
| `src/modules/BANNON_*.js` (13 files) | `src/modules/` |
| `src/modules/manifest-patch.json` | merge into `src/modules/manifest.json` (append the 13 entries to `modules`, in order — do NOT commit the patch file itself) |
| `tools/wh-physics/` (whole dir) | `tools/wh-physics/` |
| `docs/physics/WH_PULLIN.md`, `WH_PULLIN_LICENSES.md` | `docs/physics/` |
| `reference/` (whole dir) | `reference/wh-physics/` (or `docs/physics/reference/` — coordinator's call; keep `cannon-es/` + `wh-physics.js` together) |

Do NOT copy `LANDING.md`, `REPORT.md`, or `MANIFEST.md` into the
repo — they are lane paperwork. (The coordinator may file the report
wherever lane reports live.)

## 2. Verify the copies

```sh
# every module byte-identical to the package (sha256 in MANIFEST.md)
cd src/modules && sha256sum -c <(grep 'src/modules/' ../../MANIFEST.md | ...)
# simpler: re-run the harness from the repo copy
node tools/wh-physics/harness.cjs   # expect 127/127 ALL GREEN
node --check src/modules/BANNON_WH_*.js src/modules/BANNON_CHRONOGRAPPLE.js
```

If any hash differs from `MANIFEST.md`, stop — the copy is corrupt.

## 3. Hand-splice the dist

In `BANNON_v150.html`, splice the 13 module files (raw, no
`<script>` tags — they are IIFEs sharing the file's scope) at the
module marker, in manifest order:

```
BANNON_WH_COLLISION.js
BANNON_WH_CLOTH_XPBD.js
BANNON_WH_CLOTH_HAIR.js
BANNON_WH_HAIR_STRANDS.js
BANNON_WH_HAIR_SPRING.js
BANNON_WH_SPRINGBONES.js
BANNON_WH_CAPE.js
BANNON_WH_JIGGLE.js
BANNON_CHRONOGRAPPLE.js
BANNON_WH_GRABHOLD.js
BANNON_WH_RAGDOLL.js
BANNON_WH_PROPS.js
BANNON_WH_PHYSICS.js   (hub LAST)
```

Anchor (at `b44ef25d` — RE-VERIFY against the current head): after
the canon alias module ends (~line 45085), before
`/* ===== AI-Studio module: BANNON_RULES */` (~45086). The splice
block's `<script>` opens at line 44658 (BANNON_BUCKLES at 44659,
BANNON_EDITOR at 44826). The splice must be byte-exact: the dist
diff for the modules must be +lines/-0 with module bytes identical
to the `src/modules/` files.

Verify after splicing:

```sh
# the dist contains each module's BEGIN marker exactly once, in order
grep -c "BANNON_WH_COLLISION — BEGIN" BANNON_v150.html   # 1
# ... repeat for all 13
# the file still parses (node --check on an extracted script is not
# possible for HTML; use the smoke check in step 5 instead)
```

## 4. Gitleaks + commit + push

```sh
gitleaks detect --source . --verbose   # must be clean
git add src/modules/BANNON_WH_*.js src/modules/BANNON_CHRONOGRAPPLE.js \
  src/modules/manifest.json BANNON_v150.html \
  tools/wh-physics docs/physics/WH_PULLIN.md docs/physics/WH_PULLIN_LICENSES.md \
  reference/wh-physics
git commit -m "WH physics pull-in: ChronoGrapple + grab-hold + ragdoll + hair/cloth/collision (lane C1)"
git push -u origin muse/wh-physics-pullin
```

No force-push, no rebase of pushed work.

## 5. Verify on origin + smoke-test the build

- Verify every blob on origin (per the coordinator's blob-check
  procedure): each of the 13 module files + the manifest + the dist
  must match the pushed bytes (SHA-256 against `MANIFEST.md`).
- Open the PR vs `muse/web-upgrade` (body draft below).
- Smoke-test the built page before the PR is reviewed:
  1. Load the page; the console must show no WH errors.
  2. In the console: `BANNON_WH_PHYSICS.status()` — all 12 modules
     present + enabled, wraps `{cloth:true, submission:true,
     grab:true}`.
  3. `BANNON_WH_PHYSICS.selfTest()` — 15/15 (standalone; the
     wrap-chaining section runs when wraps are NOT live — in the
     live page it skips to 10/10, which is also green).
  4. Start a match, grab, and start a submission: the Chrono chain
     runs in parallel (check `BANNON_CHRONOGRAPPLE.state()`), the
     engine minigame still resolves the outcome (advisory default).
  5. Play the build on phone conditions before Mars sees it. His
     phone is the truth — never hand him a link a test rig passed
     but his phone fails.

## 6. PR body draft

```markdown
WH physics pull-in (lane C1): ChronoGrapple submission solver,
grab-hold system, Rapier ragdoll, Rapier-backed props, and the
hair/cloth/collision stack — 13 additive modules with kill switches.

- Layers on BANNON_MOVEMENT / BANNON_ACTIVERAGDOLL / BPHYS; replaces
  nothing, touches neither v1.0.9 (line-of-record is the parent's call).
- ChronoGrapple runs ADVISORY by default: the engine submission
  minigame stays authoritative; flip `authoritative: true` to let a
  Chrono tap resolve the match.
- Props are a Rapier port of WH's cannon-es layer (same API) — no
  second physics engine in the build. Literal WH file + cannon-es
  0.20.0 ship under reference/ for a future lane.
- Wear-off NOT pulled (new WH design, not contact-driven — showcase
  lane owns it).
- Harness: tools/wh-physics/harness.cjs — 127/127 green, all 13
  module selfTests 116/116. No live in-game check yet; phone
  playtest owed before Mars sees it.
- Docs: docs/physics/WH_PULLIN.md (+ LICENSES). Bake tools:
  tools/wh-physics/ (collision + strands + jiggle driver).
- Dist landed by hand-splice (pre-existing src/dist drift — no
  blind build; see manifest-patch states).
```

## 7. Things the landing lane must NOT do

- Do not run `scripts/build_web.cjs` (drift — see step 0).
- Do not push past an execution-risk flag. If one fires, stop and
  report to the coordinator.
- Do not "fix" the two v1.0.9s, the drift hunks, or the build check
  in this PR — reconcile owns the drift; the parent owns the
  v1.0.9 line-of-record.
- Do not flip `authoritative: true` in the PR — advisory is the
  default the lane verified; the flip is Mars's / the parent's call.
