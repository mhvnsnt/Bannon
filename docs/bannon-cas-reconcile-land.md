# BANNON CAS — RECONCILE + LAND record

Date: 2026-11-22 (work done 2026-11-22 late / 2026-11-23 early, EST)
Lane: CAS reconcile + land (subagent)
Status: **RECONCILED + STAGED, LAND BLOCKED ON GITHUB APPROVAL — no branch created, no PR opened yet.** See "Landing status" below.

## 1. The pick — ONE rule set, both engines

Two swap engines disagreed. Both now enforce the same rules (recorded in
both engines' headers; the roster/layer engine is `bannon-cas-swap/src/cas-swap.js`,
the stateless verdict engine is `bannon-cas-swap/bannon-cas-swap.js`).

### Rigged hair: REFUSE cross-model (the "unrigged fallback" is retired)
- **Rule:** Elias/Enzo `M_Hair` refuses onto any other model (`MISSING_JOINTS`,
  exact missing joints named). Only Finn/Cass hair (J_Head-only) transplants
  anywhere; rigged hair fits only its own model; bald/hide always works.
- **Why, in plain words:** the "unrigged" `elias-hair` / `enzo-hair` parts were
  the SAME `M_Hair` mesh — its skin weights still point at the strand joints
  (Elias 134 joints, Enzo 287, measured JOINTS_0/WEIGHTS_0). There was no safe
  fallback to fall back to: applying it would hang the hair frozen/detached
  with no error. Refusing is the safe choice. It is also the 2K26-faithful
  choice: 2K26 hair is rigged to its character's rig; it does not re-rig a
  strand rig onto a skeleton that lacks those joints. Each refusal names the
  missing joints and the safe alternatives (Finn/Cass hair, bald).
- **Change:** `elias-hair` / `enzo-hair` are now kind `rigged-mesh` with
  `requiresHairRigOf` in `src/inventory.js`, and the engine enforces the joint
  check for ANY `M_Hair` part from a hair-jointed donor (rule lives in the
  engine, not only in the part label). The stale refusal line claiming "the
  unrigged mesh part may still apply" is deleted.

### Clothing / accessories: SHARED-SLOT STRICT (transplant-ADD is retired)
- **Rule:** a mesh applies only onto a target that already has that exact mesh
  name in its GLB (case-sensitive). Otherwise refuse `MISSING_MESH`, naming
  the exact mesh. No transplant-ADD.
- **Why, in plain words:** these meshes are baked per model and there is no
  refit step in hand — grafting Elias tops onto Finn would clip/float and
  invent a fit that does not exist. Refusing is the safe choice. It is also
  the 2K26-faithful choice: 2K26 CAS clothing is slot-based; a part occupies
  a slot the character has. Shared meshes (`M_Shoes`, `M_Bottoms`
  Cass/Elias/Enzo, `M_Combinations`, wrists) still swap freely.
- **Case trap kept:** Cass `M_U_acce` vs Elias/Enzo `M_U_Acce` are different
  meshes, as are Finn/Cass `M_TransB_eyelash` vs Elias/Enzo
  `M_transB_eyelash` (same-case lash swaps only: 4 proven / 8 refused).
  Merging the lash names needs a vert/topology check, not yet done.

### Beard: geometry EXISTS (the "no beard mesh" claim is retired)
- Beard geometry IS present on all 4 fighters: `M_Combinations` (front-face
  chin-to-brow overlay; beard-zone verts Finn 460, Cass 334, Elias 1,360,
  Enzo 1,145; 100% rigid to `J_Head`, no beard joint) + beard painted into
  `head_color.dds` on `M_Head`. There is no mesh NAMED `M_Beard` — the old
  claim searched names only and was wrong in its conclusion. Do not repeat it.
- Beard parts (`finn/cass/elias/enzo-beard`) are registered on
  `M_Combinations` and swap shared-slot. One mesh, one application: the same
  mesh cannot be held as both clothing 'full' and beard (CONFLICT — remove
  one first). Beard STYLE is data via the hair-growth brick (10 styles).
- Still missing for beard: per-stage `head_color` variants (each fighter has
  only their own default painted beard) and the region mapping from 2K26 CAS
  facial-hair labels to zones inside `M_Combinations`.

### Swap logic uses the GLB matrix, not the CAS-parts table
- The parallel CAS-parts lane's `MODEL_SLOTS` was wrong in 4+ places and is
  corrected here to the exact GLB mesh lists: Finn has no `M_Tops` /
  `M_Bottoms` / `M_U_Acce` / `M_L_a_acce` / `M_R_wrist` (Finn has `M_Jacket`,
  `M_R_Wrist`/`M_L_Wrist`, kneepads, elbowpad); Cass has no `M_Tops` /
  `M_U_Acce` (Cass has `M_U_acce` / `M_R_wrist`); Enzo has no `M_Tops`.
  Counts now match the GLBs: Finn 17 / Cass 14 / Elias 19 / Enzo 20.
- 2K26 structure used throughout (verified): 200 CAS slots, 2000 image
  slots, 60 attire + 40 head/body layers, 2 attire slots per superstar.

## 2. Test results (final run, workspace copies + staged copies agree)

| Suite | Result | Note |
|---|---|---|
| CAS swap src (`node --test bannon-cas-swap/test/cas-swap.test.cjs`) | **29 pass, 0 fail** | was 27; +1 beard-swap test, +1 same-mesh-guard test; hair test rewritten to the refuse rule |
| Lane-3 harness (`bannon-cas-swap/bannon-cas-swap.test.cjs`) | **161 pass, 0 fail** | was 158 with 1 stale failure. The stale check asserted the old linear hair-growth rates (1.0/1.2 mm/day); the hair-growth brick correctly uses the RDR2 decelerating curve now, and the check asserts that instead (RDR2 days 2,2,4,8,12,20,20, no linear rate). Harness grew by 3 checks: 11 transplant expectations converted to refusals, +1 beard-carrier check (net +3: old §2 had 22 proven entries, new has 13 proven + 11 refused) |
| CAS parts (`bannon-cas-parts/bannon-cas-parts.test.cjs`) | **44 pass, 0 fail** | was 31; +6 MODEL_SLOTS correction checks (mine) + 7 beard-variant picker checks (concurrent lane, see §5) |
| Hair growth (`bannon-hair-growth-bricks/bannon-hair-growth.test.cjs`) | **30 pass, 0 fail** | task brief said 21 — stale; the file has 30 `t()` calls at landing time (28 + 2 concurrent-lane §2d bald-start-audit tests, see §5) |
| Hair physics (`bannon-hair-growth-bricks/bannon-hair-physics.test.cjs`) | **9 pass, 0 fail** | not one of the four named suites; run for completeness |
| CAW infinite (`bannon-caw-infinite/bannon-caw-infinite.test.cjs`) | **44 pass, 0 fail** | landed as-is |
| CAS picker wiring (`bannon-cas-picker-wiring/bannon-cas-picker-wiring.test.cjs`) | **21 pass, 0 fail** | new brick (see §3) |
| Coordinator lane D cross-check (`bannon-cas-swap/reconcile-check.cjs`) | **37 pass, 0 fail** | THEIR file, not mine, not landed; run via symlinked requires (their file is written for a different repo layout). Independently asserts both engines agree on every disputed case, including the 132-vs-134 joint-counting convention |

All `node --check` clean on every landed JS file (9 files checked).

Environment notes (all pre-existing, not caused by this lane):
- `/tmp` is a 512 MB tmpfs and is 100% full (other lanes' scratch, e.g. `bankcheck-*.json`).
  The CAS-swap persistence tests write to `os.tmpdir()`, so they fail with
  `ENOSPC` when run normally. Re-running with `TMPDIR` pointed at a clean
  workspace scratch dir gives 29/29. Do not delete other lanes' `/tmp` files.
- The hair-growth suite showed one transient assertion failure and varying
  counts (26 → 28 → 30) while the box was loaded and `/tmp` was full; the
  count growth is a concurrent lane adding tests (see §5), and the suite
  passed 5 consecutive clean runs at the then-current count. Final: 30/30.
- The hair-physics suite failed once on the 10 m/s wind assertion
  (got 1.05 deg, wanted > 5 deg) under the same loaded conditions, then
  passed 9/9 twice. Not touched by this lane; left as-is, no physics tuned
  to satisfy a test.

## 3. CAS picker wiring (new brick — no coherent wiring file existed)
- No CAS picker wiring file existed in the workspace (searched `*picker*`,
  `*wiring*`, `*choosable*` — only unrelated arena/show/weapon pickers).
  Wrote one small brick instead, per the task:
  `tools/bricks-2k26/bannon-cas-picker-wiring.js` + test (21 checks).
- It requires nothing itself (deps injected), so it lands anywhere. It
  registers the CAS picker + hair/beard growth + infinite slots into the
  choosable system for the four screens (Create-A-Superstar,
  Create-A-Wrestler, barber, attire slots). A screen whose bricks are not
  supplied registers MISSING with the supply named; a part not in hand
  refuses MISSING with its supply (e.g. SF Ryu Top → Street Fighter Elite
  Pack DLC). `node --check` clean; headless-tested in the workspace AND
  from the staged repo layout (test require paths rewritten to
  `../../bannon-cas-swap/...` etc. for the landed copy; staged run 21/21).

## 4. Landing status — BLOCKED ON GITHUB APPROVAL (nothing pushed yet)

- Intended branch: `muse/cas-swap-reconciled` (base `muse/web-upgrade`,
  NEVER main, no force). Branch-existence check was requested via the
  GitHub connector (`list_branches`) — the call needs fresh approval and
  is still pending: approval_id
  `connector-attempt-d16cf5633b34e02700bdb644b6f96354bca2d323f6f1ffca026be170de9d167f`
  ("Muse wants to list the branches in mhvnsnt/Bannon"). The call timed
  out after 180 s waiting on that card. **No branch was created, no PR
  opened, no files pushed.** PR number: none yet.
- Everything is staged and ready to go the moment approval lands:
  staging dir `~/workspace/.cas-land-staging/` mirrors the repo layout
  (verified identical to workspace, excluding the coordinator lane's
  `reconcile-check.cjs`, which is not landed), 21 files, 712,984 bytes
  total, all UTF-8, no binaries, no symlinks. Paths manifest:
  `~/workspace/.cas-land-paths` (NUL-delimited, 21 paths).
- To finish after approval (exact commands for the parent / next run):
  1. `github call-tool --name list_branches --arguments-json '{"owner":"mhvnsnt","repo":"Bannon"}'`
     — confirm `muse/cas-swap-reconciled` does not exist; if it does, use
     `muse/cas-swap-reconciled-2`.
  2. `github call-tool --name list_commits` on `muse/web-upgrade` for the head SHA.
  3. `github push-files --owner mhvnsnt --repo Bannon --branch muse/cas-swap-reconciled --message "CAS swap reconciled: one rule set (rigged hair refuses, shared-slot strict clothing, beard carrier M_Combinations) + CAS parts MODEL_SLOTS correction + picker wiring" --source-dir /home/hatch/workspace/.cas-land-staging --paths-file /home/hatch/workspace/.cas-land-paths`
     — first re-check the 21 target paths on `muse/web-upgrade` with
     `get_file_contents` for divergence (new files expected; if any path
     already exists remotely, compare before overwriting).
  4. `github call-tool --name create_pull_request` with base
     `muse/web-upgrade`, head `muse/cas-swap-reconciled`. Do NOT merge.
  5. Verify with `get_file_contents` and record the PR number here.
- Files to land (21, text only — no GLBs/DDS):
  - `bannon-cas-swap/BANNON_CAS_SWAP.md`, `bannon-cas-swap.js`,
    `bannon-cas-swap.test.cjs`, `src/cas-swap.js`, `src/inventory.js`,
    `src/persistence.js`, `src/hair-joints.json`, `test/cas-swap.test.cjs`
  - `bannon-cas-parts/bannon-cas-parts.js`, `bannon-cas-parts.test.cjs`
  - `bannon-hair-growth-bricks/bannon-hair-growth-bricks.md`,
    `bannon-hair-growth.js`, `bannon-hair-growth.test.cjs`,
    `bannon-hair-physics-mapping.json`, `bannon-hair-physics.js`,
    `bannon-hair-physics.test.cjs`
  - `bannon-caw-infinite/bannon-caw-infinite.js`, `.md`, `.test.cjs`
  - `tools/bricks-2k26/bannon-cas-picker-wiring.js`,
    `tools/bricks-2k26/bannon-cas-picker-wiring.test.cjs`
- NOT landed, per the task: PR #409 / #411 / #412, web-upgrade→main,
  append scripts, live build — untouched. No binaries pushed.
- Appearance-variants record: `~/workspace/bannon-cas-appearance-variants-all.md`
  does NOT exist — skipped, not invented. (A directory
  `bannon-cas-appearance-variants/` with a `.js` + test exists, but the
  named record file does not; it was not in the landing list, so it was
  not landed.)

## 5. Concurrent lanes (read before merging — files moved during this run)
- A coordinator lane ("lane D") is working the same files at the same time.
  It added `bannon-cas-swap/reconcile-check.cjs` (37-check cross-engine
  agreement proof, written for a different repo layout
  `tools/wwe2k26/bricks/`; NOT landed by this lane) and, with another lane,
  added tests to `bannon-cas-parts.test.cjs` (+7 beard-variant picker
  checks) and `bannon-hair-growth.test.cjs` (+2 §2d bald-start-audit tests)
  while this lane ran. Their additions pass and are consistent with the
  reconciliation; the staged copies include them (staging was re-synced
  and re-verified after they landed in the workspace).
- Because of that, re-run all suites at merge time — counts may have moved
  again by then. The final counts above are as of staging time.
- The two engines' headers record the same reconciled rules; the
  coordinator's cross-check (37/37) proves they agree case-by-case.

## 6. What is still blocked / open (plain words)
- **The landing itself:** the GitHub branch list check is waiting on an
  approval card (see §4). Until someone approves it, no branch and no PR
  exist. Everything else is done and staged.
- **True "any clothing on anyone":** still needs either the real 2K26 CAS
  part assets extracted, or a refit step that adapts a source mesh to a
  different body. Neither exists; the strict rule refuses instead of
  inventing a fit.
- **Beard:** per-stage `head_color` variants (each fighter has only their
  own default painted beard) and the region mapping from 2K26 CAS
  facial-hair labels to zones inside `M_Combinations` are still missing.
- **Eyelash case split:** Finn/Cass `M_TransB_eyelash` vs Elias/Enzo
  `M_transB_eyelash` are treated as different meshes; merging them needs
  a vert/topology check.
- **No render/fit proof:** a swap passing here means "geometry exists and
  layers are legal", not "it looks right on that body". No Blender/phone
  render of any swapped character exists yet.
- **No UI / engine integration:** the picker wiring is headless only; no
  Edit Character screen, no live build change.
