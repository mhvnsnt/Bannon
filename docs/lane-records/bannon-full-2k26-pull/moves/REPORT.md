# Lane (c) MOVESETS + ANIMATIONS — Lane Report

Full WWE 2K26 pull program, coordinator workdir `~/workspace/bannon-full-2k26-pull/`.
Workdir: `~/workspace/bannon-full-2k26-pull/moves/`.
Report date: 2026-11-22 (all times UTC unless noted).

## 1. Movesets — DONE + MERGED

**PR #329 MERGED 2026-11-22T13:29:19Z** (merge commit `31aded41`,
head commit `0434f03b`). Branch `muse/full-2k26-movesets-673`, 689 files,
+3,020,305/−3, base `muse/web-upgrade` @ `3571a54f`. Verified on the
branch after merge (head = 31aded41; `index.json` + `moveset2k26.ts`
present with matching SHAs).

- All 673 wrestlers × 358 slots (`assets/moves/moveset-2k26/`, 70 MB):
  156,905 assigned moves, decoded from CharMoveSetDataTable.jsfb +
  CAMMoveData.jsfb. The 109-slot system (`moveset2k.ts`) is untouched;
  the 358 slots are never renumbered.
- `src/data/moveset2k26.ts` (data layer + `deriveCuratedMoveset()` bridge)
  + `src/components/MovesetBrowser.tsx` ("2K26 full movesets" panel).
- **MoveSetPatch.jsfb DECODED + folded in** (536 B, 9 conditional records):
  38 slot changes across 38 files (Nakamura slot 15, Reigns slot 258,
  Big Boot unification slot 33 ×3, announce-table slot 181 ×33);
  3 slot-34 records did not apply (condition failed). Full record in
  `moveset-patch.json`; decoder in `tools/moves/decode_moveset_patch.py`.
- Verification: data-layer tsc 5.5.4 strict 0 errors (against live head
  deps); patched browser zero NEW errors vs baseline; all 9 patch anchors
  matched exactly once; slot counts asserted; Gitleaks 8.21.2 clean.
  CI failures on the PR were the identical chronic repo-wide set as
  PRs #326/#327 (merged the same hour).

## 2. Full AnimIT decode — DONE (5,263 skeleton clips)

All 11 `.clips` banks in hand decoded with the vendored AnimIT K26Decode
(.NET 8, user-local runtime at `~/workspace/.dotnet-extract/` after a
VM restart wiped the apt install). Driver `decode_all.py` (resumable per
bank) + Node classifier/rounder `process_bank.js`. Finished 13:34 UTC.

| | Count |
|---|---|
| Entries decoded | 5,277 |
| Skeleton clips (landable) | 5,263 (3.41 GB staged, mean 649 KB, max 3.8 MB) |
| Non-skeleton (0 named joints — facial/camera/object) | 5 |
| Partial (exactly 1 named joint — prop/IK-driven) | 9 |
| Duplicates / failures | 0 / 0 |
| Motions covered | 1,436 |

Per-bank: 1008407: 1 skel; 00023: 5; 00028: 517; 00760: 340; 01000: 340;
04020: 32; 04650: 209; 11700: 46; 11750: 122; 15400: 46; 18150: 130;
50000: 1,285; 50375: 2,190. All banks `ok:true`,
`exactBitConsumption:true`. The 97 PR #231 hashes reproduce exactly.

The 14 unlanded clips: 5 non-skeleton (three 1008407 ambient door-slam,
motion 65535; one spear reversal, motion 938; one motion 100) + 9
partials (1 named track each — `Drag to Table Lean`, `Power of the
Punch` ×3, the 15424–15426 set). Details in `staging/decode-report-full.json`.

**On the coordinator's figures (8,321 mapped / 1,952 convertible) —
RESOLVED by lane (h):** 8,321 is the library MOVE count, NOT clips, and
1,952 is the count of moves with a VPW2/KoC2 *preview* equivalent, NOT
AnimIT-mapped clips. Both old framings are corrected in lane (h)'s
`docs/moves/ANIMIT_MAPPING_COVERAGE.md` §0. The real clip universe:
11,372 distinct clips parsed/decoded in hand; full bank estimated
~74k–84k. Lane (h)'s `animit-clip-map.json` (PR #340, open) marks
`convertible=yes` on exactly 5,263 clips — **the hash set matches this
lane's skeleton set exactly (symmetric difference 0)**, and its 9
`partial` rows match this lane's 9 partials exactly. The conversion
input is validated both ways. Lane (h) owns the coverage analysis +
the ~6,369 breakdown (reframed: its `convertible=no` set is 6,100 =
5,890 bank-not-extracted + 131 facial + 79 camera).

## 3. Clips PR — PREPPED, HELD on the combat-lane gate

Manifest `manifest-clips.json`: **12 commits, 5,171 files, 3.35 GB**
(11 per-bank commits + 1 manifest/report/docs/driver commit) on branch
`muse/full-2k26-clips-bank`. Updated `clips-manifest.json` (5,263
entries), `decode-report.json`, `docs/2K26-CLIPS-ANIMIT.md` (full-bank
section + proof), decode driver landed under
`tools/2k26-clips-animit/`. Gitleaks clean (manifest/report/docs/driver
+ 20-clip sample). Push script `push_multi.py` (threaded blobs,
rate-limit aware, per-commit checkpointing) tested in design; the
moveset push proved the single-commit variant.

**HELD per Mars's sequencing order (~08:50):** the working-game combat
lane's 97-clip batch must prove the pipeline plays in-browser first.
Combat lane state ~14:10 UTC: 150 baked clips verified 150/150 offline
(Node FK, worst key error 0.06 cm) + 25/25 Python cross-check; engine
brick staged; Playwright playtest harness (`playtest_k26.cjs`) written
14:09 and running on the Oracle VM — but no PR yet and no playtest
evidence recorded. Gate NOT met as of this report. Lane (h)'s mapping
table (PR #340, open) is this lane's conversion input for the bake
step; the JSON landing itself does not depend on it. When the gate
clears, this lane pushes (starting with the 1,952 equivalence-mapped
set if lane (h)'s table isn't merged, extending as it lands — no
stalling).

## 4. Proof clips play — DONE (FK + renders)

Game path: `animitToCanonical` → `toStudioClip` →
`retargetStudioClipForModel` (merged retargeter, PR #307) onto a real
2K26 GLB. Four clips: Powerbomb Shoulder Breaker (50013), Suplex Cutter
(50209), Double Palm Strike (4793), German Suplex 7 (15409).

- **FK (`proof_fk.js`, `proof-report-benoit.json`):** 0 joints LOST,
  0 DEGRADED on all 4 clips — every joint the source drives moves on
  the model (fingers, wrists, clavicles, spine segments included).
  Bone rigidity 0% deviation. All 52 canonical bones resolve (22 on
  the sparse 26-track powerbomb clip). The only joints the canonical
  map drops are non-body (`vector`, `J_Root`, `J_Dock`, `J_Opponent`,
  `J_anim_origin`).
- **Renders (`proof/renders-benoit/`, 20 frames):** posed on the
  bone-twist lane's FIXED upright rig (Chris Benoit, PR #330) with the
  idle lane's proven direct method. All four clips eye-checked at
  25%/50% and PASS with correct, coherent human poses, no stretching
  or detachment: German Suplex f1+f2 (arched back, wrap arms, bent
  knees — the bridge); Powerbomb f1+f2 (lift/carry, mid-air);
  Suplex Cutter f2 (wrap-up, articulated fingers on the shoulder);
  Double Palm Strike f2 (forward lunge, extended open hand).
- **Axis remap verified correct:** K26 −Y is up (manifest conventions
  + rest data); the suplex hips drop 91 cm and the powerbomb root rises
  180 cm in the retargeted clips — physically correct.
- **Known pitfall (recorded):** the FIRST render batch used the old
  inverted AJ Styles GLB (head below hips in world space) and exploded
  — the retargeter math was correct (FK sane), but Blender's
  head/tail/roll import is lossy on inverted skeletons. Render proofs
  MUST use fixed-rig GLBs. The bone-twist lane independently proved
  clip playback 56/56 joints on the fixed rigs.

## 5. What's blocked / owed

- **Clips landing:** gated on the combat lane's in-browser playtest
  (see §3). Lane (h)'s mapping table is PR #340 (open, unmerged as of
  this report) — the bake step consumes it once merged.
- **Beyond the 11 banks:** extraction-gated (VM pull + disk headroom)
  — 350/393 MotionArea files + 40/41 animbank files unextracted.
  NOTE (lane (h)): Tier 4 / DODI does NOT gate clips — all 393 MA
  files are in bf01/bf03. Reversals identity (2,211 clips) + TBD
  motions (1,375) need SDB-outer decrypt or content matching —
  decode work, not a pull.
- **Staging cleanup owed after landing:** `staging/rounded/` (3.4 GB)
  + decode workdirs; disk headroom was ~8.8 GB at 06:05.
- **Idle clip:** none in the converted set — 0 idle-like clips among
  the 5,263 (checked ~14:55 UTC). The only "idle" motions in the names
  map are top-rope/cell-specific (23101, 45200, 60560), not in hand.
  The idle lane's Entrance 8407 f=1355 stand-in stands until more
  banks are extracted.

## 6. Noted for the coordinator (outside lane (c) scope)

- Mars ~09:23 (via MEMORY.md): 2000s Matt Hardy for Mokk Gnarly +
  2000s Jeff Hardy for Jett Gnarly from the 2K26 Persona stuff, models
  for everyone still missing one (incl. the 25 one-scene Book 5 Archive
  purge victims). Persona workstream owned by the full-pull lane;
  gap-closing lane owns the rest. Not lane (c)'s scope — no action.
- Mars ~09:24 (via MEMORY.md): the body-shape deform fix must use
  2K26's own commercial code (how 2K26 handles per-character
  proportions/pose driving); the measured-lengths fix (#333) is the
  merged interim. Full-pull lane owns. Not lane (c)'s scope.

## Files

- Workdir: `~/workspace/bannon-full-2k26-pull/moves/` (`BLOCKED.md`,
  `PLAN.md`, `decode_all.py`, `process_bank.js`, `decode_patch.py`,
  `push_data_api.py`, `push_multi.py`, `proof_fk.js`,
  `proof_poses.js`, `proof_render.py`, `manifest-clips.json`,
  `pr-body-clips.md`, `staging/`, `proof/`).
- Merged: PR #329 (movesets, merge `31aded41`).
- Prepped, unpushed: `muse/full-2k26-clips-bank` (12 commits).
