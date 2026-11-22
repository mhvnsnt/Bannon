# Lane report — pull lane F: move retargeting + real wrestling moves

**Date:** 2026-11-21 ~20:35 → 2026-11-22 ~03:45 EST
**Lane:** Phase 2 pull lane F, under the pull-in coordinator
**Workdir:** `~/workspace/bannon-pullin-all/pull-moves-retarget/`
**Package:** `~/workspace/bannon-pullin-all/pull-moves-retarget/package/`
(11 MB, ~106 files, mirrors repo paths for verbatim copy)
**Status:** COMPLETE — ready-to-land package. **No PR** (see below).

## What was pulled

| Source | Pulled | Verified live |
|---|---|---|
| `@three-ws/retarget` 0.1.2 (npm, Apache-2.0) | Vendored dist + hand-written `.d.ts` + NOTICE (integrity hashes recorded) | npm registry, 2026-11-21 |
| `mhvnsnt/wrestling-game` (main) | 6 move JSONs vendored; FBX files (43 MB) recorded, not vendored | GitHub API, 2026-11-21 |
| `mhvnsnt/wh-mocap-viewer` (main) | 8 paired clips + manifest + fk-export.mjs vendored | GitHub API, 2026-11-21 |
| `mhvnsnt/Brutal-Fist` canonical + v10 | 14 canonical engine files + 16 v10 files + auto-rig repair + pipeline doc | GitHub API, 2026-11-21; snapshots diffed (v10==v11==v12) |
| `mhvnsnt/Bannon` (own repo) | AnimIT decoded clips (PR #231, merged) are the runtime input — not re-vendored | PR #231 merged 2026-11-22T01:57:08Z |

No purchases. License facts only (Mars's 2026-11-21 order). No license
rules were written anywhere.

## What was built and wired

1. **Retarget core** (`tools/retarget/retarget-core.js`) — dependency-free
   UMD, canonical 52-bone skeleton, three.ws world-delta retarget math,
   name canonicalization (175 2K26 joints covered), 4 source adapters
   (WG/WH/AnimIT/Bannon keys), STUDIO baker, convention measurement,
   per-model retarget.
2. **Live brick** (`tools/bricks-2k26/BANNON_RETARGET.html`,
   `window.BANNON_RETARGET` v1.0.0, kill-switched) — fills the
   `BANNON_CLIPS2K26.toBannonClip` seam (`retarget-pending` → working
   AnimIT converter), per-model clip loading with caching, pair playback
   helper. Built by `build_brick.cjs`, sync-verified by `sync_check.cjs`.
3. **TS/ESM bridge** (`animation_bridge/bannon-retarget-bridge.ts`) —
   three.ws + Brutal-Fist engine, never-throws, kill-switched.
4. **20 baked clips** — 12 WG + 8 WH, ABSOLUTE convention, `.json` +
   `.jgz`, convention patch (margins 1.59–1.78), manifest with SHAs.
5. **Harness** (`tools/retarget/verify_retarget.cjs`) — **11/11 pass**.

## Verification (headlines; full output in VERIFICATION.md)

- Cross-skeleton: one Suplex on 3 rigs, same pose — **0.029° mean /
  0.417° max** bone-direction error.
- WH round-trip: **0.004° / 0.033°**.
- three.ws cross-check: **0.0000°** disagreement between the two
  formulations.
- AnimIT sample converts (22 mapped, prop hash dropped, frame-0 exact).
- All 20 baked clips validate; `.jgz` round-trips byte-identical.
- Brick smoke-tested in Node (API, retarget, `toBannonClip`, kill
  switch, CLIPS2K26 wire/unwire).
- All 31 TS files parse-clean; `.mjs` + `.py` syntax-checked.
- Re-bake is deterministic (0 SHA mismatches).

Two real bugs were caught and fixed by the harness: the retarget
composition order (local- → world-delta; was 26.7°/179.7° error) and
the WH hips basis (hips→chest → hips→spine; was 23° max error).

## Why no PR

An execution-risk flag stopped git/push steps (the local Bannon clone
was dirty and on another lane's branch). Per the task's fallback rule,
this lane built the complete ready-to-land package + report instead of
pushing past the flag. **No git commands were run in any repo clone; no
branch was created; nothing was pushed.** Landing instructions are in
`LANDING.md` (branch from `muse/web-upgrade`, head observed
`d9c00a1b` 2026-11-22 ~03:40 EST — re-check at landing time).

## Owed by the landing / follow-up lanes (not done here)

1. **First in-browser playtest on a real 2K26 GLB** — especially the
   AnimIT axis remap eye-check (`docs/RETARGET-PULL.md` limitation 4;
   fix is one constant if mirrored).
2. WG/WH pair played on two fighters in the match code (playback
   belongs to the match code; the brick returns playable clips).
3. Full `tsc` type-check of the TS bridge + engine files (parse-checked
   only; no `three` types in this lane).
4. Batch conversion of the 97 AnimIT clips (only the sample was
   converted here; the runtime converter is the delivery mechanism).
5. Real 2K26 rest quats from a GLB bind pose (upgrade hook for
   `animitToCanonical opts.rest`; frame-0 re-base is the current basis).
6. WG root motion from the FBX files (43 MB, not vendored) if the match
   code ever needs it — currently WG pairs are in-place.
7. The 10 No Mercy wrestlers from wrestling-game (models, out of this
   lane's moves scope).

## Docs in the package

- `docs/RETARGET-PULL.md` — what pulled, architecture, usage, limitations
- `LANDING.md` — exact landing steps + PR body + rollback
- `VERIFICATION.md` — harness output + what was/wasn't verified
- `REPORT.md` — this file
- `animation_bridge/engine/README.md` — engine provenance table
- `animation_bridge/vendor/three-ws-NOTICE.md` — three.ws provenance
- `assets/moves/retarget-manifest.json` — bake provenance + SHAs
