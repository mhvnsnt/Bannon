# HANDOFF — Lane C (Playable Proof): moveset creator practice play, v13

**Status: DONE. Live and verified 27/27. No GitHub push made — this handoff + the diffs below are the landing package for the round-2 coordinator.**

## What this is

Practice play in the moveset creator now plays retargeted WWE 2K26 clips on real rigged bodies, with correct contact. The player accepts lane B's retargeted clips as exported (colon-form `mixamorig:` track names per the written `PREVIEW_CLIPS.md` contract), stages both bodies at clip home for the preview, and restores the practice face-off when the preview ends. A late-loading opponent GLB can no longer re-face the attacker mid-preview (a race that mirrored the clip's root travel — found and fixed in v13).

Live: **http://132.145.194.139/moveset/** — `app.js?v=13`.

## Files to land (repo: mhvnsnt/Bannon, branch muse/wrestling-arcade)

| Repo path | Change | Diff in this workdir |
|---|---|---|
| `moveset-creator/app/app.js` | v10 → v13 (95 diff lines) | `diffs/app-v10-to-v13.diff` |
| `moveset-creator/app/index.html` | `app.js?v=10` → `app.js?v=13` (1 line) | `diffs/index-v10-to-v13.diff` |
| `moveset-creator/app/PREVIEW_CLIPS.md` | both-forms note (v12 text; unchanged in v13) | `diffs/preview-clips-v10-to-v13.diff` |

Full v13 files as deployed: `deploy/app.js`, `deploy/index.html`, `deploy/PREVIEW_CLIPS.md`.

**Base (verified via the GitHub API on origin, never the local clone):** `moveset-creator/app/app.js` on `muse/wrestling-arcade`, blob `698a13cdc294` — byte-identical to the live v10 switcher (PR #359 merged it 2026-11-23T02:54:15Z). Apply the diff onto that exact base.

**Hashes:**
- v10 (base): md5 `ce047da8a0d8340f504da4f319068d34`, 174,258 B
- v13 (live): md5 `bb0f0bf68b2b38629cd6ec1a92be0797`, 178,525 B — verified on disk AND in served bytes on the VM (2026-11-24 ~01:23 UTC)
- v11 (superseded, had the colon bug below) and v12 (superseded by v13) are kept in this workdir as `app-v11.js` / `app-v12.js` for reference only — do NOT land them.

## What changed (v10 → v13, 6 hunks in app.js)

1. **Track-name sanitize (v11)** — `sanitizeTrackName()` mirrors GLTFLoader's name sanitization (whitespace→`_`, strip `[].: /`). `samplePreview` resolves each track name through it, so clips in BOTH forms play: the 4,831 live no-colon clips (exact match first, no cost) and lane-B colon-form exports. No re-export of the live bank needed.
2. **Practice clip-home staging (v12)** — on preview start in practice, the attacker moves to clip home `(0.5, 1.0)` rot 0 (the receiver callback already staged the receiver at `(-0.5, -1.0)`). The receiver's Hips track bakes in the clip-home geometry, so without this the receiver landed ~1.1 m off-contact.
3. **Constants restore on stop (v13)** — `stopPreview()` restores practice spots from constants (attacker `(1,0)`, opponent `(-1,0)`, facing each other), not the v11/v12 `practiceHome` snapshot — a snapshot taken while the opponent GLB was still loading would restore the load spot, not the practice spot. `practiceHome` removed entirely.
4. **Base-pose lookup fix (v12)** — `samplePreview` uses the resolved bone name (`bname`) for the `base[]` lookups too. v11 used the raw track name there, so colon clips threw `base[boneName] is undefined` on the first track every frame and no bone moved (157 exceptions in the v11 verify run).
5. **Flag-order fix + stop-on-enter (v11)** — `practiceStaged = on` is set BEFORE `ensureOpponentModel` (its callback runs synchronously for an already-loaded opponent and checks the flag; v10 set it after, so entering practice after any two-performer preview left the opponent invisible — baseline face-off showed one body). Entering practice stops any playing preview first.
6. **Late-load race guard (v13)** — the opponent-load callback in `setPracticeStaging` never re-faces the attacker while a preview plays, and moves the opponent to its practice spot only when the playing preview has no receiver to disturb. Without this, a GLB arriving mid-preview re-faced the attacker (yaw 0→π) and mirrored the clip's root travel for the rest of the play.

## Verification (all live, CDP harness on the Oracle VM, eye-checked shots)

- **verify-v13.js: 27 PASS, 0 FAIL, 0 JS exceptions** (run 2026-11-24 ~01:38 UTC; log `verify-v13.log`; shots `shots-v13/`, 9 PNGs):
  - Non-practice regression intact: German Suplex 7 contact 0.7 m, grounded.
  - Face-off shows BOTH bodies at (±1, 0) after a preview.
  - Practice Vader Bomb (6.53 s, two performers): stages exactly at clip home (attacker (0.5,1), receiver (-0.5,-1), yaw -1.1071), both poses advance, grounded, stop restores practice spots, opponent stays visible.
  - Colon-form clip (injected via `previewCache`) drives bones and advances.
  - UI tap on a 2k26 trial row (`2k26_2k26_elbow_smash_7`, abdullah-the-butcher) starts its preview with clip-home staging.
  - Phone pass at 390×844 works.
  - **Race test (section 7):** fresh renderer (new target — the old tab's memory cache served the GLB instantly even with the disk cache cleared), cache disabled, wire throttled to 200 KB/s so the 1 MB opponent GLB arrives ~5 s in, mid-preview. Race genuinely fired: `oppLoaded=false`/`oppLoading=true` at preview start; opponent arrived mid-play (visible, lands at practice spot (-1,0)); attacker quaternion stays `[0,0,0,1]` through every live sample (never re-faced); root travel follows the file (+x, hips x 2.22 at 9.5 s — not mirrored); practice spots restored after clip end.
- **race-v13.js (standalone, fresh Chrome profile, same throttle): 6 PASS, 0 FAIL** — same race result independently (log `race-v13.log`).
- **Lane B's first retargeted clip plays:** motion 4022 "Suplex 8" (`5C4DB7777A3038D2.json`, attacker-only, 10.0 s, 70 tracks) injected via `previewCache` in practice play — drives bones, hips travel, spine moves independently, grounded throughout, ends itself (loop:false), restores the practice spot, 0 exceptions. Dense trajectory fit (23 samples, `dense-series.json`): identity rotation, scale 1.230 (the model's fitObject scale), lag 0.45 s (headless render lag), RMS error 0.011 m. **The retargeted Hips-p frame is correct as authored; no player-side frame fix is needed.**
- Harness notes: headless Chrome on the VM renders at ~3 fps (SwiftShader); probe elapsed-vs-pose pairing has up to ~0.45 s lag. Harnesses run ON the VM (local Chrome cannot reach the Oracle IP). `bannonModel` is a bare global, not a `window` property.

## Integration points for lane B (retargeted clips)

- Player accepts colon-form AND sanitized track names — export either way.
- Clips must use clip-home staging geometry: `HOME_ATT=(0.5,0,1.0)`, `HOME_RECV=(-0.5,0,-1.0)`, `RECV_YAW=atan2(1,2)-π/2` (≈ -1.1071). The receiver's Hips track must bake in that geometry (as `assemble_preview.py` does).
- `J_*` extra tracks are harmlessly skipped (no matching bone).
- Attacker-only clips play solo with the opponent idle at its practice spot.
- Clip files go in `data/previews/<moveId>.json` (data-only deploy path, already proven by the preview-clips deploy); the library moveId mapping for retargeted clips is lane B / coordinator work — lane C did not invent one.

## Blocked / pending (not lane C's to close)

- Lane B has no `HANDOFF.md` yet (as of 2026-11-24 ~01:40 UTC). Only 2 retargeted clips exist, both motion 4022 attacker-only with no library moveId and unverified pairing (`role_from_name: false` on both). Second clip `A7904B6E8756D5A1.json` is untested. Full two-performer retargeted proof awaits lane B's receiver clip + library-id mapping.
- **VM disk critically full: 291 MB free** (was 882 MB at 01:08 UTC — other lanes' activity). Lane-C `/tmp` artifacts were cleaned after every run. The +200 GB expansion is still parked on Mars's Oracle console sign-in.
- **MIRROR (standing dependency): renders are currently L/R-mirrored vs the real games. Mars's L/R mirror ruling + proof sign-off are still pending. Lane C flipped NOTHING.** This evidence goes to the coordinator, NOT to Mars; the hold on new move showcases stands until he rules.

## Workdir contents (~/workspace/arcade-fight-move-2k26/lane-proof/)

- `HANDOFF.md` (this file), `LOG.md` (full lane log), `deploy/` (v13 files as deployed), `diffs/` (v10→v13 unified diffs)
- `app-v10-live.js` (verified v10 base), `app-v11.js` (superseded), `app-v12.js` (superseded), `app-v13.js` (current), `index-live.html`, `index-v11/v12/v13.html`, `PREVIEW_CLIPS-v10-live/v11/v12.md`
- Harnesses: `baseline-vm.js`, `motion-probe-vm.js`, `verify-vm.js` (v11 run: 15/18), `verify-v12.js` (22/22), `verify-v13.js` (27/27), `debug-vm.js`, `wire-test-vm.js`, `dense-vm.js`, `race-v13.js` (6/6), `dense-series.json`, `verify-v13.log`, `race-v13.log`
- Shots: `shots-baseline/` (6), `shots-v12/` (8), `shots-animit/` (3), `shots-v13/` (9)
