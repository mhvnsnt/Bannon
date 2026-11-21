# WORKLOG — 2K crowd default lane (2026-11-20)

Workdir: `~/workspace/bannon-2k-crowd/` (resumed from the prior CROWD lane's
handoff — the v1.0.0 brick, harness, and evidence were already built; this
lane did NOT redo them).

## What was done

1. **Read the prior lane's work** (`HANDOFF.md`, brick v1.0.0, harness,
   playability PR #171's crowd-mode hook, engine crowd/ramp geometry in
   `BANNON_v150.html`).
2. **Found the ramp is at -Z, not +Z** (verified from `buildArenaStage`:
   `stageZ = -(HZ + 8.5)`; camera at +Z). Three bugs followed from the wrong
   assumption: the old crowd's corridor guarded +Z, the KayKit front row put
   two figures ON the ramp (a Skeleton_Rogue at x≈-0.94, z=-6 and a
   Skeleton_Minion at x≈0.55, z≈-6.2 — confirmed by re-running the slot
   generator in Node), and the v1.0 brick's bowl rotation (+90°) faced the
   stage gap at +Z.
3. **Brick v1.1.0** (`brick/BANNON_CROWD_2K.html`, 54,475 B, `node --check`
   clean):
   - 2K crowd is the DEFAULT in every arena (mode-based `detect2K()`; the
     arena-name gate is gone). KayKit is opt-in via crowd mode
     (`localStorage bannon_crowd_mode`, mirrored to `window.BANNON_CROWD_MODE`).
   - Layout fix: default rotY -90° (gap faces -Z); floor-seat corridor
     follows the stage direction (default -Z; arena lane -X); KayKit slots
     on the ramp moved out to x=±2.6 (brick-side, version-agnostic).
   - PR #171 alias: `window.BANNON_2K_CROWD.init(arenaGroup)` (the hook
     expects this name + method; the v1.0 brick exposed neither).
   - Arena-transform adoption: the ARENA lane never implemented
     `getBowlTransform`/`bowlObject`, so the brick now also finds the arena
     group by name (`BANNON_2K_<PRESET>`) and adopts its world matrix.
   - Crowd picker UI (play-menu tile + pause-menu button + overlay, same
     pattern as the UI themes picker; never during a live match).
4. **Harness updated** (`harness/standalone_template.html`,
   `harness/capture_standalone.cjs`): ramp at -Z + stage deck + tron,
   bowl rotation -90°, old-crowd corridor -Z, new `entrance` + `ramp`
   cameras, crowd-mode URL param, deterministic ramp checks
   (`__rampCheck` / `__oldRampCheck`), 13 shots (was 8).
5. **Unit tests in Node** (slot patch: 2 on ramp before → 0 after; rotation
   math: -90° → -Z, +90° → +Z, 0 → -X; corridor math both directions) — all
   pass.
6. **Standalone harness run** (v1.1.0 brick, real 2K19 bowl GLBs, Three
   r128, SwiftShader): 13 shots + `evidence/metrics.json`. Key numbers in
   `CROWD_SOURCE.md`. Ramp check: 0 fans on the ramp in every after shot
   (both the stageDir-based check AND the independent true--Z check).
7. **STAGEDIR BUG — caught by the harness, fixed before landing:** the
   first v1.1.0 harness run reported `rampOn=70` on the WrestleMania shot
   (and `stageDir` (-0.38, -0.92) instead of (0, -1)). Root cause:
   `updateStageDir` used `Quaternion.setFromRotationMatrix` on the bowl
   matrix, which carries a uniform scale (0.65/0.50) — the extraction
   assumes an orthonormal matrix, so it returned a corrupted rotation
   (-67° instead of -90° for the 0.50 scale), tilting the floor corridor
   22° off the real ramp. Worse, the ramp check used the same wrong
   direction, so RAW's `rampOn=0` was self-consistent but wrong. Fix:
   `Matrix4.decompose()` to strip the scale before extracting the
   rotation (verified in Node against the real three r128: (0, -1) at
   all scales). The harness check now ALSO counts against the true -Z
   direction (`onRampTrueZ`) as an independent ground truth, and the
   full harness was re-run after the fix. The brick was stripped and
   re-applied in the clone (corridor fix untouched).
8. **HEIGHT-GATE FIX — caught by the same re-run:** after the stageDir fix,
   the WM shot still reported `rampOn=72`. Root cause was NOT the corridor
   but the CHECK: it was 2D (x,z only), and the WM bowl is a real stadium
   whose upper deck wraps all the way around (stageGap 0.0), so upper-deck
   fans sit above the stage side at 7–14 m up, 25–45 m out. They do not
   block the ground-level ramp. Verified by a Node simulation of the seat
   generation (0 lower-tier fans in the corridor; all 633 generated
   corridor-zone seats are upper-tier at y 7.1–13.9 m). Fix: the check
   counts only fans with seat y < 3 m, and reports the high ones separately
   (`onRampHigh` / `rampHigh`). Re-ran the WM shot: `rampOn=0`,
   `rampTrueZ=0`, `rampHigh=72`. The in-Bannon capture script got the same
   height gate.
7. **In-Bannon capture script updated** (`tools/crowd_2k_capture.cjs`):
   BEFORE = KayKit mode, AFTER = 2K default, bowl rotation -90°, entrance +
   ramp shots, ramp check (2K fans + old instances + KayKit slots).
8. **Apply script extended** (`brick/apply_brick.cjs`): brick append + the
   1-line corridor fix (verified byte-identical in both files first).
   Applied in the clone: both HTML files, brick byte-identical, corridor
   fixed in both.
9. **Landed via the Git Data API** (NO-SPARSE-COMMIT LAW: the clone is
   sparse/partial, so no commit from it). Branch `muse/web-upgrade-2kcrowd`,
   PR vs `muse/web-upgrade` — see the PR body for the link. gitleaks clean.

## Files in the PR

- `BANNON_v150.html`, `BANNON_v150.src.html` — brick v1.1.0 + corridor fix.
- `tools/harness/crowd_2k_capture.cjs` — in-Bannon verification.
- `tools/harness/crowd-2k/` — standalone harness (template + capture +
  README; bowl GLBs NOT copied — they live at
  `assets/reference/wwe2k19/glb/arenas/`).
- `docs/crowd/CROWD_SOURCE.md` — source evaluation + measured numbers.
- `docs/crowd/WORKLOG.md` — this file.
- `docs/crowd/evidence/` — harness screenshots + `metrics.json`.

## Tools / settings

- Node (syntax checks, unit tests, apply script, harness runner).
- Playwright-core + Chromium 1255 (headless, SwiftShader) for the harness.
- `gh api` (Git Data API) for the landing; gitleaks before push.

## Open items (not this lane's scope)

- The ARENA lane should consider rotating its bowl -90° so the 2K entrance
  faces -Z like Bannon's own stage (it attaches the bowl at rotation 0,
  opening at -X). The crowd works around it; the arena lane owns the fix.
- Real 2K26 crowd geometry is a follow-up for when the CAKs are extracted
  (disk-blocked now).
- In-Bannon capture (`tools/harness/crowd_2k_capture.cjs`) runs after the
  PR lands (coordinator-only step).
