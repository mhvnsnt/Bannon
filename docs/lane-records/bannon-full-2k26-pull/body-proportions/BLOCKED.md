# BLOCKED.md — lane (j) BODY-PROPORTIONS

Updated 2026-11-22 ~18:35 UTC (13:35 EST). Workdir: `~/workspace/bannon-full-2k26-pull/body-proportions/`.

## Status: LANDED + MERGED — PR #400 (2026-11-22 23:15 UTC)
- **PR #400** "Body proportions: continuous pose drive (2K26-grounded fix, supersedes #333)"
  — MERGED 2026-11-22T23:15:22Z. Merge commit `76388e55c5ead0dd2bd5dbf55e10cb0845766f9d`
  (parents cd5e8fde + 0e4c43cd). Commit `0e4c43cd75a3158f415866125cd17ec22f6a604b` on
  branch `muse/body-proportions-fix`. 2 files, +200/−26.
- Blobs verified on origin AND on the merged branch: dist
  `b1af154b859f3f17fe628690f490577f2a9dda84`, src
  `8073a25c0a0fe57b7a644b8884612db1d01b1a20`. Live branch file contains
  _aimLocalPT/_rescaleModel/_isHelper (7 matches).
- Patch base: engine blobs at head 957c28e9 (dist 9332d748…, src a9c0cd80…); commit
  built on the CURRENT head tree cd5e8fde (blobs verified unchanged — the branch moved
  5× during the push window: 09f1ebbde → 9f27395b → 90d82615 → 957c28e9 → cd5e8fde).
- The fix (3 changes + 1 drive-by, spliced identically into BOTH engine files, 113 lines each):
  - (A) `_aimLocalPT` parallel-transport aim (fixed rest frame; default ON;
    `window.PT_LIMB_AIM=false` restores old). Shipped-code max jump 0.25° (limb cone)
    vs 120° old. Drive-by: `_aimLocal` rest-frame fallback fixed (blind (1,0,0) was
    degenerate for rest fwd near ±X; non-degenerate output byte-identical).
  - (B) `_cj` model-length correction re-applied LAST in applyShape
    (`window.MODEL_SEG_LAST=false` skips 2nd pass). Unit-verified: all 14 ratios
    exactly 1.000 after 2nd pass (was shR=1.277, haL=0.676 in-game).
  - (C) 2K26 `H_*` helper bones excluded from the soft-bone spring
    (`window.GLB_SOFT_HELPERS=true` restores old). Exact check: 11 → 0 matches.
- HONEST GAP (in PR body): in-game fight-frame before/after dynamic numbers +
  side-by-side renders UNOBTAINED — 9 sampler attempts killed by the environment
  (restarts, chromium-1255 deleted, 1187 CDP stall). After-run owed post-merge on a
  stable host (Oracle VM / deploy playtest). Sampler intact in harness/sampler.cjs.
- Housekeeping done 23:18 UTC: workdir 109M → 4.7M (engine copies, Liv/Goldust .mcds,
  local-deploy deleted; all recoverable from PR #400 / GitHub).

## MIRRORED REST FRAMES — determination (steer 2026-11-22 ~14:16 EST, answered ~14:30 EST)
Steer: ~/workspace/bannon-full-2k26-pull/STEER-MIRRORED-REST-FRAMES.md. Goldust kit read
(verify_retarget.py, compare_rests.py, ref_rest_world.json — fixed-rig world rest matrices).
- **My test GLBs are FIXED-RIG, not raw-converter.** Sting + Locomotive rest joint world
  positions (evidence/glb_sting.txt, glb_locomotive.txt) match the fixed rig EXACTLY:
  J_Chest y=1.421, J_Head y=1.776, J_Foot_L y=0.099 — the steer's fixed numbers. The
  raw-converter pattern (chest 0.753, head 0.398, feet 2.073) is NOT present. Both GLBs
  have identical rest positions (canonical universal rig). The mirror does NOT
  contaminate my before/after numbers, and the before/after comparison holds the GLBs
  constant anyway.
- **The fix targets the FIXED universal rig** (2K26's canonical 175-joint skeleton as
  re-rigged by the tilt-fix/perfect-rigs work). All verification runs on fixed-rig GLBs.
- **(A)/(B)/(C) are rest-frame-agnostic BY CONSTRUCTION — no conjugation needed in the fix:**
  - (A) `mp.localFwd` is derived from the bound GLB's OWN rest pose (head7 src line 19138:
    the bone's first bone-child's local position, normalized) and the aim rotates FROM the
    bone's own restQuat TO the target. No externally-authored rotation is applied, so the
    aim is self-consistent in ANY rest frame (fixed or mirrored). Caveat: not yet run
    in-game on a raw-converter GLB — the frame-agnosticism is by construction, not measured.
  - (B) `_modelSeg` lengths are scalars measured from the bound GLB's own rest pose —
    mirror-invariant. (C) is name-based. Both unaffected.
- **No re-runs needed:** no probe of mine applied an external pose directly to a
  raw-converter GLB. Sims used synthetic frames; sampler/gate use fixed-rig GLBs.
- **FLAG for the coordinator (not this lane's fix): the engine's CLIP block applies
  `rest*clip` directly** (head7 src ~21622-21658: clip rotations authored for the fixed/2K26
  rig frame, multiplied onto the bone's restQuat). On a raw-converter GLB with mirrored
  rest frames that is exactly the mangling the Goldust lane proved (tentacle arms, tangled
  legs). **Raw-converter GLBs must be RE-RIGGED onto the fixed rig (the tilt-fix path)
  before in-game use with clips** — or the clip block must conjugate per joint
  (T_g = B_g^-1 . B_r . T_r . B_r^-1 . B_g, Goldust kit). That is working-game
  coordinator clip-playback work, not this lane. The conjugation retarget is the correct
  path for RENDER-time pose application (Blender); re-rig is the correct path for in-game
  models (it is what makes the tilt-fix 44 work).

## Verification in progress
- BEFORE sampler attempt 1 (launched ~18:35 UTC, pid 45873): died at ~1645s in a runtime
  restart (setsid nohup does not survive restarts) — log preserved as
  `dynamic-before-attempt1.log`. Attempt 1 reached bind poll 30 before dying.
- BEFORE sampler attempt 2 (launched ~19:08 UTC, pid 3071): FIGHT RUNNING at 1215.8s,
  then died silently in a SECOND runtime restart ~19:30 (server dead too) — log preserved
  as `dynamic-before-attempt2.log`. Attempt 2 got further than attempt 1 (fight vs bind).
- BEFORE sampler attempt 3, take 1 (launched ~19:47 UTC): the exec METADATA registration
  timed out at dispatch; the sampler logged "page loaded" at 15.8s then died with its
  Chromium — the timed-out exec's session teardown kills the whole cgroup, and setsid does
  NOT protect against that (setsid changes the session, not the cgroup). LESSON: a
  background launch only survives if its exec call RETURNS (output_drain_timeout with a
  child report is fine); a metadata-timeout launch is dead even if it briefly runs.
- BEFORE sampler attempt 3, take 2 (launched ~19:52 UTC, pid 24858): exec returned, but
  died at 0.5s — chromium-1255 binary GONE from ~/.cache/ms-playwright (restart/cleanup
  deleted it; the running 1255 Chromium survived via open FDs). chromium-1187 present
  and COMPLETE — and it is the NATIVE match for playwright-core 1.55.0 in .pw-tmp
  (Chromium 140.0.7339.16). All later launches use
  BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1187/chrome-linux/chrome.
- BEFORE sampler attempt 3, take 3 (~20:00): 1187 launched fine, but page.goto died
  ERR_CONNECTION_REFUSED — the python http.server was dead AGAIN (another restart/reap
  killed it + the crowd-arena lane's node). FIX: sampler.cjs now runs its OWN in-process
  static server (no cross-process dependency).
- BEFORE sampler attempts 4–6 (~20:03–20:35): all died ERR_HTTP_RESPONSE_CODE_FAILURE.
  Root cause found by instrumenting the server (attempt 6 log): `SRV 500 ... URL is not
  a constructor` — sampler.cjs already defines `const URL = 'http://127.0.0.1:8000/...'`
  (the page URL), which SHADOWS the global URL constructor in my handler's
  `new URL(req.url,...)`. Fixed: pathname via `req.url.split('?')[0]` (no URL constructor).
  Standalone replica + Playwright goto test had passed because they lacked the shadowing.
- BEFORE sampler attempt 7 (launched ~20:40 UTC, pid 44216): PAST page load at 17.6s,
  0 SRV 500/404s — then died SILENTLY in the boot phase in a runtime restart ~21:05
  (other lanes' fresh spawns at 21:06 confirm the restart; log preserved as
  dynamic-before-attempt7.log).
- BEFORE sampler attempt 8 (launched ~21:06 UTC, pid 4544): page loaded 24.9s, then died
  SILENTLY in the boot phase ~21:16 (log preserved as dynamic-before-attempt8.log).
- BEFORE sampler attempt 9 (launched ~21:17 UTC, pid 11044): FAST boot (MENU 180.7s),
  play#1 at 189.2s — then ALL bind-poll evaluates timed out (p1=undefined, 30s spacing)
  from poll 15 to poll 285; renderer IDLE (0.6% CPU) while evaluates timed out; aborted
  "MODELS NEVER BOUND" at 846.9s. GLB targets resolve fine; 404s were only optional
  moves/show assets (benign). Suspect: chromium-1187 old-headless (`--headless=old` in
  renderer cmdline) + SwiftShader deadlocking CDP during GLB parse, OR a renderer stall
  the idle CPU can't explain. Attempts 1–2 (python server + chromium-1255) had WORKING
  evaluates; attempts 7–9 (node server + 1187) do not. 9 full-sampler attempts failed
  (4 restart kills + 5 infra/flow failures) — PIVOTING to short-form verification (below).
- PIVOT (2026-11-22 ~21:35 UTC): the 22-min fight-based sampler cannot survive this
  environment (restarts every ~10–90 min + the 1187 evaluate stall). Verification now:
  (A) harness/probe_aim.cjs — in-page, REAL engine _aimLocal/_aimLocalPT on identical
  sweeps, boot-only (~10 min, no bind/fight); (B) harness/verify_rescale.cjs — unit,
  PASS (all 14 ratios exactly 1.000 after 2nd pass, max dev 4.4e-16; whip direction
  preserved 0.0425 -> 0.0437; corruption reproduced: shR=1.277, elR=0.947 without it);
  (C) node regex check — PASS (OLD regex: 11 matches = exactly the H_Pec/H_Gut helpers
  in both GLBs; NEW condition: 0 matches; exclusion removes exactly the helper set).
  (B)+(C) need no browser. The full-sampler in-game before/after dynamic numbers remain
  UNOBTAINED — reported honestly as a gap, with the sim + unit + in-page numbers as the
  verification basis. If a stable window opens, re-run sampler.cjs (it is intact).
- AFTER sampler: deploy `fixed_BANNON_v150.html` to local-deploy, re-run sampler.
- AFTER static gate: `harness/gate_current.cjs` (before = deform lane's gate_postfix2.log).

## Currently blocked: NOTHING hard. Two soft constraints.
1. **GitHub secondary rate limit (shared PAT)** — the merge sweep + model-audit lanes hit
   403 secondary-limit errors ~11:20–11:23 EST. Cleared ~12:45 EST (core 3,837/5,000 then;
   2,392/5,000 at my 17:5x check). Batch API calls; check `gh api rate_limit` before pushing.
2. **Disk over quota** — workspace ~145–148G logical vs ~143G quota. Keep staging tiny;
   clear local-deploy + evidence after landing. Liv/Goldust .mcds (13.8 MB) in evidence/ —
   delete after numbers documented. /tmp is NOT safe staging (wiped mid-task ~17:0x).

## NOT blocked — notes for the coordinator
- Parallel lane `bannon-working-game/defects-dynamic/` is ALSO splicing both engine files
  right now (their fix.BANNON_v150.html, +5,867 B vs their base2). Diff check: their
  changes touch `_pts`/`_softTex`/`armBellClear`/`clearAll`/`removeRunInBody`/
  `separateBodies`/`smokePuff` — NONE of my regions (_aimLocal/_modelSeg/softBones/
  applyShape/updateFighterModel). No splice collision, but whoever pushes second must
  rebase onto the first merge (push-time SHA check will catch it). Their base2 dist is
  882 B smaller than my head7 dist (same src size) — bases differ slightly; re-verify
  at push time regardless.
- Match-start gate waits on the MENU pair instead of the MATCH_SETUP pair (working-game
  coordinator's area, not this lane's) — harness works around it via fighters-clear +
  retry-click; see harness/sampler.cjs comments.
- fitScale normalizes ALL characters to ~1.78m (destroys per-character height differences
  2K26 preserves via per-character scale) — follow-up, needs roster heights + working-game
  coordination; uniform so it does NOT cause hunch/squat/balloon.

## 2K26 mechanism (PROVEN from its files — see evidence/)
- Universal canonical skeleton: 5'3" Liv Morgan vs 6'6" Goldust .mcds — core skeleton
  byte-identical (J_Hips [0,-108.703,0] etc.); only face/fingers/shoulders/helpers differ.
  Height differences come from a per-character runtime scale (exact source table unlabeled).
- AnimIT clips are ROTATION-ONLY (no scale tracks; zero H_ helper tracks) — bone lengths
  never change under movement in 2K26. Our fix enforces the same invariants.
- Body morphs are VERTEX deltas (12 regions, girth/shape only, no height/limb-length).

## Resolved (was blocked, now unblocked)
- **Local deploy match never started (RESOLVED ~16:5x).** Root cause: the
  BANNON_PLAYABILITY match-start gate wraps startFight and waits on the CURRENT fighters
  (the menu preview pair BANNON/VIPER), whose GLBs load from raw.githubusercontent.com —
  tunnel-blocked in this sandbox — so the gate parks on the load-failure UI awaiting a
  human click; the showcase then tears down ('left-match'). Fix (harness-only): clear
  `fighters` before play() so the gate takes its real no-fighters path and builds the
  TOXIN/LOCOMOTIVE pair from MATCH_SETUP; after the gate's 120s timeout parks on the
  failure UI, click #bannonLoadRetry once models bind (sampler.cjs flow).
- **Playwright module missing (RESOLVED).** bannon-customization/node_modules lost the
  `playwright` package (disk cleanup); use NODE_PATH=/home/hatch/workspace/.pw-tmp/node_modules.
- **WebGL context failure (RESOLVED).** Probe used --disable-gpu/--use-gl=swiftshader;
  the gate's proven flags are --use-gl=angle --use-angle=swiftshader (+ --no-sandbox,
  --disable-dev-shm-usage). Also use waitUntil:'commit', not 'load' (blocked CDN
  subresources keep 'load' pending past 120s).
- **Oracle deploy unreachable from Playwright (WORKED AROUND).** ERR_EMPTY_RESPONSE via
  sandbox proxy (curl works). Local deploy is the only harness route.
- **Height-diverse .mcd test (RESOLVED without SSH).** Liv Morgan + Goldust baseModel.mcds
  from archive.org replace the planned Oracle SSH call — no approval card needed.
- **Local http.server died (RESOLVED ~18:2x).** The nohup server from ~14:43 was dead by
  17:55 (killed the first sampler attempt in 9.1s). Restarted; verify with curl before
  every harness run.

## Verification status (mechanisms)
- _aimLocal roll discontinuity: PROVEN by simulation (harness/aimlocal_sim.cjs): smooth
  0.5 deg/step sweeps produce 29–159 deg output jumps, 8–16 per revolution; a plain
  0–90 deg arm raise flips 179.82 deg. This is the dynamic ballooning mechanism (A).
- _cj length corruption after #333: PROVEN (deform lane gate_postfix2.log: FIGHT30 TOXIN
  haL=0.676). Mechanism (B).
- Soft-bone spring on 2K26 H_Pec helpers: PROVEN (11 H_Pec/H_Gut bones match the soft
  regex; H_Pec_L_3/R_3 carry max skin weight 0.42 over ~850 verts each; DIRECTOR.soft
  defaults 1.0; spring clamps ±0.5 rad). AnimIT clips carry ZERO H_ tracks — 2K26 does
  not spring-drive these; they are RBF volume helpers. Mechanism (C).
- AnimIT clips carry NO scale tracks (only t + q per bone; all quats unit) — the
  clip-scale ballooning hypothesis is DEAD. Converted GLBs have 0 morph targets —
  the morph-block hypothesis is DEAD for these models. GLB bone scales all unit —
  the non-uniform-scale hypothesis is DEAD.
- Parallel-transport aim: VERIFIED continuous in simulation (harness/aimlocal_pt_sim.cjs):
  cone max single-step jump 0.529 deg (vs 150.76/159.42/150.76 old), 0 jumps >5 deg;
  straight sweep 2.904 deg max (vs 179.82 old; residual is the rare reseed branch,
  engine slerp damps to ~1.2 deg); closed-loop roll drift 10.99 deg/revolution
  (oscillatory limb motion cancels to ~0; arm leash bounds it).
