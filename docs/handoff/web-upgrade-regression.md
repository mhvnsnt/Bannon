# Regression investigation — sine wave struggle lift + real wrestling physics

**Branch:** `muse/web-upgrade-regression` (off `muse/web-upgrade` @ `6eec7cde`)
**Date:** 2026-11-19
**Investigator:** regression lane (subagent session 06d1159e)
**Status:** INVESTIGATION COMPLETE — NO ENGINE BREAK FOUND. No engine files changed on
this branch. This doc is the deliverable. **Do not merge as a fix — there is no fix
here, because the engine code was never broken.** Read the whole doc before deciding
what happens next.

---

## 1. What Mars reported

> The physics "was kind of halfway built in my game and it was usually really good
> like three or four months ago but then it got broken like the sine wave struggle
> lift and all that and different types of real wrestling physics."

Good in July–August 2026, broken sometime after, still broken now (2026-11-19).
Named systems: the sine wave struggle lift, the Apex Forklift (stage 2 hoist /
stage 3 carry), `BANNON_LIFT_CHECK`, `BANNON_REACH`'s mass scale, overexertion sag,
Dynamic Speed Scaling, stamina-scaled strike speed (`stamF`).

## 2. The first loss + restore (July 2026) — FOUND

The teeter was lost once before, and restored once before. Both events are in
history, with Mars's own words on the restore.

- **2026-07-07, `30979734e2`** ("v156 grapple: physics STRUGGLE-LIFT — teeter,
  near-drop-then-fight-back, spinal bend at the forklift apex", +29/−1 in both
  HTML files, parent `3bbd79c776`): introduced the struggle lift with a WEAK
  teeter — `S*wob*0.085`, one axis, no lateral sway, no stamina swell, no fail.
  The pre-Jul-7 parent had NO sine teeter (0 "teeter" matches) but did have the
  older GRAPPLE HEFT brick + LIFT STRUGGLE TREMBLE wrapper + "Active Hoist
  Struggle (Thrashing)".
- **2026-07-27, `9816821cf9`** ("Moveset system, three-path pins, reach filter,
  teeter restored, local THREE"): "TEETER RESTORED TO FULL" — AMP ×2.5–3.2,
  lateral sway 0.5–0.7 of forward amplitude, GAS ×1.6–1.9 as stamina empties,
  camera shake past |wob|>0.7, collapse-on-fail via `BANNON_REACH.liftCheck`.
  The code comment quotes Mars: "the sine wave struggle lift teeter needs to be
  restored to full holiness[,] it was a trail that was broken when it got
  dampened without me asking... sometimes they would still struggle back down or
  side to side or make u lean back or forward it was great."

So the pattern Mars describes — good, then broken — already happened once in
July. The question was whether it happened again after August.

## 3. The post-August break: NOT in the engine file (proven by exhaustive diff)

Every line of `BANNON_v150.html` that changed between the known-good August
engine and the current base was reviewed. There is no post-August breaking
commit in the engine file.

### Snapshots compared (fetched via GitHub API, byte counts)

| Snapshot | Commit | Size (B) |
|---|---|---|
| Jul 7 parent | `3bbd79c776` | 2,193,848 |
| Jul 7 teeter intro | `30979734e2` | 2,196,126 |
| Jul 27 restore | `9816821cf9` | 3,364,380 |
| Aug 4 known-good | `f51701206e` | 4,034,753 |
| Sep 5 retarget | `c609156b95` | 4,113,627 |
| Oct 23 post-restore | `423aafcba5` | 4,115,550 |
| Nov 19 base | `6eec7cde` | 4,319,578 |

### The core proof

- **Base `poseGrab` is byte-identical Aug 4 → Sep 5 → Oct 23** (448 lines each;
  `diff` exit 0 for both steps). The ONLY changes to it are the Nov 19 LIFTPHYS
  additions: the `_teeterClock` line, the `_physLift` gate on the collapse
  fallback, and the PHYSICS TEETER block (which layers ON TOP of the sine
  teeter, per the pattern this task prescribed).
- **All 5 `poseGrab` definitions call through** to the inner one; none skip the
  base. Wrappers: (1) base with teeter + PD coupling + forklift; (2) GRAPPLE
  HEFT brick (stage-3 lean/sink/tremble); (3) follow-through (stage-4 lean);
  (4) carry commitment (stage-3 arch/knee sink); (5) LIFT STRUGGLE TREMBLE
  (stage-2 tremble + slump). The wrapper region had NO diff hunks Aug→Oct.
- **First `poseGrabbed` (victim pose) is byte-identical Aug 4 → Nov 19**
  (3,376 chars).
- **`Fighter.prototype.update` with Dynamic Speed Scaling is identical**
  Aug 4 vs Nov 19 (`speedF`: 0.35+0.65×stamRatio in grab stage 2;
  0.50+0.50 in deliver; `stateTime += dt*speedF`). Stamina drains identical
  (plus LIFTPHYS drains in Nov 19). Spring3 joint class, `strikeMass()`,
  `BANNON_REACH.liftCheck` — no diff hunks in their regions in any window.
- **Diff volumes, all hunks reviewed:** Aug 4→Sep 5: 1,288 lines (25 removed /
  1,207 added); Sep 5→Oct 23: 241 lines (91 removed / 102 added);
  Oct 23→Nov 19: 2,730 lines (66 removed / 2,544 added). Every hunk was read.
  The Oct→Nov hunks are: presentation-standard changes, LIFTPHYS module +
  teeter wiring, clip-rate delivery, model URL renames + the `'Chest'` bone
  alias, zone/entrance fixes, FBX + AKI move-table entries, and the
  `BANNON_PRESENT` announce migration. None of them touch the sine teeter, the
  lift physics, DSS, stamina, springs, or the retarget in a breaking way.
- **Marker census** (`_teeterClock` = 0 in every snapshot except Nov 19, where
  it is NEW from LIFTPHYS, 4 occurrences; `teeter`: Jul 7: 2, Jul 27: 8,
  Aug 4: 9, Sep 5: 9, Oct 23: 9, Nov 19: 24; `poseGrab`: 36→44→44→45→45→45;
  `stamF`: 19 everywhere; `overexert`: 7→9, stable after Jul 27;
  `BANNON_LIFT_CHECK`: 0 (Jul 7) → 2 → 3 (Nov 19); `Dynamic Speed`: 1
  everywhere).
- **Commit volume on `BANNON_v150.html`:** Jul 267, Aug 48, Sep 17, Oct 6,
  Nov 15. Quiet gaps: Aug 5–Sep 2, Sep 6–Oct 4, Oct 24–Nov 18.

### Hypotheses ruled out (with evidence)

- **Mocap early-return in poseGrab:** returns early only if
  `GRAPPLE_POSITIONS[grapplePos].mocap` is bound AND the clip is resident.
  `.mocap` is assigned ONLY by a manual editor bind UI and (Nov 19) AKI
  `G.SPINEBUSTER.mocap = { DELIVER: ... }` (DELIVER only). No SNATCH/LIFT/CARRY
  bindings exist in normal play — the early return never fires.
- **Sep 3–5 clip-authority change (CLIP_AUTHORITY):** generalized the retarget
  skip from arms-only to all clip-owned bones. Read both clip blocks in full
  (Aug 4 vs Nov 19): they are identical except the Sep 5 ABSOLUTE-convention
  branch. The clip block overwrites clip-owned bones outright either way, so
  the skip is a visual no-op exactly as its comment claims. `__driven` is
  cleared every frame (`for(var _dk in _driven) delete _driven[_dk]`) and is
  stamped only when a clip actually drives a bone — no stale-stamp freeze is
  possible. During a lift with no bound clip, no clip drives any bone, no
  stamps exist, nothing is skipped.
- **BANNON_STATECLIP (Sep 4–5, new):** `stamp()` gates on `REST[f.state]`
  (idle/''/undefined only) and wraps `poseGuard`, not `poseGrab`; does not
  touch grab states.
- **Stamina scale change:** `maxStamina = profile.stamina * 2` (typically 400;
  BANNON 200→400) in ALL snapshots since Jul 7. The `/100` divisions in DSS and
  the tremble wrapper saturate above 100 stamina — a pre-existing wart since
  before August, NOT the post-August break. (It does mean DSS only engages
  below ~25% tank and the tremble's fatigue term is dead above ~25% — worth a
  follow-up fix on its own merits, but it is NOT what changed after August.)
- **Oct 12 mass deletion (`d971e337`, 9,005 files) / Oct 14 restore
  (`77c82ed64a`):** HTML files survived intact (proven by byte-identical
  poseGrab across the window). Oct 5–23 diff is only model URL renames
  (`_repaired`/`_v2`), KayKit crowd, and model-library entries.
- **index.html:** its `poseGrab` is byte-identical to the known-good Aug 4 v150
  `poseGrab` (diff exit 0). index.html at base is the August engine + October
  model URLs (v116 badge, "File: BANNON_v116_FIXED__6_.html"), has the Jul 27
  teeter restore, but NO STATECLIP, NO CLIP_AUTHORITY, NO LIFTPHYS. Last
  index.html commit 2026-10-14 (`85441aa4c5`). Note: a 2026-07-07 commit
  message calls index.html "the PLAYED game."
- **`.src.html` divergence:** `BANNON_v150.src.html` was created 2026-09-02
  (`58ed2fd1ad`, "source/delivery split — first module out, output
  byte-identical"), then untouched until Nov 19; it is missing ~2,800 lines of
  Sep–Oct v150 work (STATECLIP, clip authority/conventions, FOOTIK
  instrumentation, perf tier, KayKit, model renames) but HAS the Nov 19
  patches. It is NOT a mirror at base (4,152,991 vs 4,319,578 bytes). It HAS
  the teeter code (Sep 2 is after the Jul 27 restore), so this divergence is a
  hygiene defect, not the physics break — but the mirror rule needs enforcing.

## 4. The running game: the teeter IS visible in the Nov 19 harness evidence

The LIFTPHYS evidence (`docs/evidence/struggle_botch_lifts_2026-11-19/`,
Grok Bot PR #99, merged 2026-11-19 14:16) proves the lift model works live:

| scenario | lifter vs held | outcome | reach (s) | maxL | maxTeeter |
|---|---|---|---|---|---|
| clean | 110 vs 80 kg | clean | 1.008 | 0.496 | 0.077 |
| struggle | 100 vs 115 kg | struggle | 1.817 | 0.853 | 0.108 |
| botch | 100 vs 100 kg, gassed | dropped | — | 1.153 | 0.054 |
| crash | 120 vs 118 kg, resisted | both go down | 1.85 | 0.878 | 1.004 |
| carry1→carry2 | 105 vs 112 kg, repeated | struggle | 1.358→2.40 | 0.751→0.938 | 0.094→0.135 |

Eyes on the recorded frames (this investigation viewed `struggle_strip.jpg`,
`clean_strip.jpg`, `crash_strip.jpg` from the repo):

- **Struggle carry frames #9 / #10 / #12** (all h=1.00, stage 3, 100 vs
  115 kg): the lifter's lean ALTERNATES — #9 leaning one way, #10 upright,
  #12 leaning the other way — with head travel on the order of the sine
  teeter's expected amplitude (~13 cm chest/head rock at S≈0.31), far larger
  than the LIFTPHYS physics lean alone (~3 cm at teeter 0.10). This is the
  sine teeter's signature, visible in the current engine under harness
  conditions (STICK_UP cyborg model, Fallaway Slam, real keys).
- **Crash strip:** the physics lean is clearly visible at teeter 0.52 (frame
  #14), then release/ragdoll and "BOTCH! THEY BOTH GO DOWN".
- **Caveat:** the evidence README itself notes the struggle "reads mostly as a
  slow grind" and the physics lean is small at struggle levels. The sine
  teeter is NOT measured anywhere in `lift_truth.json` (series entries carry
  only the LIFTPHYS sim state) — its presence in the frames is a visual
  judgement from 3 stills, not an instrumented measurement. A fresh harness
  run that logs the sine teeter value per frame is still needed (blocked —
  see §7).

## 5. What DID change in Mars's play experience (Sep–Nov)

If the engine code is intact and the harness shows the teeter working, the
break Mars perceives must be in what changed AROUND the code:

1. **The models changed (Oct 5, `ae9cf1aea8`).** 46 model URLs were swapped
   from unrepaired originals to repaired 58-joint GLBs. Before Oct 5 the game
   loaded unrepaired originals "incl. zero-joint kits while 55 repaired models
   sat unused" — BANNON himself was a 15-part, zero-joint kit. Defaults
   changed: STICK_UP `assets/models/STICKUP.glb` → `STICKUP_HQ.glb` →
   (Nov 19) `assets/characters/cyborg_stick_up/cyborg_stick_up_attire02.glb`
   (58-joint Mixamo, canonical); BANNON `assets/models/BANNON_rigged.glb` →
   `assets/models/BANNON_muscular_skinned.glb`. The teeter reaches the screen
   ONLY through the name-based retarget (`BONE_MAP_EXACT` + `BONE_MAP` +
  `BONE_MAP_OVERRIDES`); a rig that maps differently transmits the physics
   differently. The Oct 5 promotion is the single biggest change to what Mars
   SEES in the window, and the leading hypothesis for the perceived break.
   It can only be settled by running the game with August vs October models
   side by side (blocked — see §7).
2. **The PWA Mars plays on his phone is stale.** `pages.yml` deploys main's
   `BANNON_v150.html` as the hosted PWA. The last SUCCESSFUL Pages deploy was
   **2026-10-14T19:27Z, head `9df376ec`**; every deploy since has FAILED
   (billing-blocked Actions). The PWA therefore serves the Oct 14 engine —
   which still has the intact teeter code (poseGrab byte-identical Aug→Oct),
   so staleness alone does not explain a physics break, but it does mean Mars
   has NOT seen any November work (LIFTPHYS, presentation standard, new
   models) on his phone. Models on the PWA load from CDN at main HEAD while
   the engine is Oct 14 — a standing version skew worth fixing by restoring
   the deploy pipeline.
3. **The `.src.html` is not a mirror** (§3) — a hygiene defect, not the break.

## 6. Wiring statement — what the restored code connects to in the live match flow

No code was restored on this branch, because no code was missing. What follows
is the wiring of the sine struggle lift AS IT STANDS in the current engine,
verified by code inspection of the base snapshots and by the Nov 19 harness
evidence. This is the wiring any future fix must preserve.

1. **Input → grapple:** G lockup, then W+J (Fallaway Slam position) sets
   `Fighter.state='grab'`, `grappleStage=2`, `grapplePos` from
   `GRAPPLE_POSITIONS`.
2. **LIFTPHYS engages** (`BANNON_LIFTPHYS`, ~lines 46889–47194 in the Nov 19
   base; Grok Bot PR #99): the `Fighter.prototype.update` hook starts the sim
   at stage 2 (`engage`), `stepLift` runs the Hill hoist rate + PD balance
   pendulum, advances `_teeterClock` in real time (so the sine teeter keeps
   oscillating even while the hoist grinds — `stepLift` overwrites
   `a.stateTime = s.h * s.liftDur` every frame, which would freeze a
   `stateTime`-driven teeter), drains stamina (`LP.drainPerSec = 16`), and
   blocks stage 2→3 until `s.reached` (via the `grappleAdvance` hook).
3. **Pose:** `Fighter.prototype.updateProcedural` dispatches `state='grab'` →
   `poseGrab(dt)` → the base poseGrab computes the sine teeter from
   `_teeterClock`:
   `wob = 0.55·sin(2π·0.9·tt) + 0.45·sin(2π·1.16·tt + 1.9) + 0.18·sin(2π·2.2·tt + 0.7)`,
   `teeter = K·wob·0.085` with `K = S·AMP·GAS` (S from the mass margin +
   stamina, AMP ×2.5–3.2 from the Jul 27 restore, GAS ×1.6–1.9 as stamina
   empties), applied to chest/head/pelvis/knee joint targets, plus the
   LIFTPHYS PHYSICS TEETER block layered on top (~line 10381). The four
   wrapper bricks then layer GRAPPLE HEFT lean/sink/tremble, follow-through
   lean, carry arch/knee sink, and LIFT STRUGGLE TREMBLE.
4. **Springs:** Spring3 joints (fatigue-scaled frequency) move `J.pos` toward
   `J.tgt` every frame.
5. **Retarget → screen:** the model-bind retarget maps `J.pos` onto GLB bones
   via name-based `BONE_MAP_EXACT`/`BONE_MAP`; the clip block applies clip
   poses (none during an unbound lift); CLIP_AUTHORITY skips only clip-owned
   bones. The mesh follows the skeleton — the lean is visible (§4).
6. **Failure:** `BANNON_REACH.liftCheck` / LIFTPHYS botch → drop (gassed) or
   crash (resisted past the feet), both men released/ragdolled, announced via
   `announce()` → `BANNON_PRESENT` ("BOTCH! HE DROPS HIM" / "BOTCH! THEY BOTH
   GO DOWN").
7. **Victim:** `poseGrabbed` + GRAPPLE HEFT + panic system pose the held man
   (leg cycling, thrash); first `poseGrabbed` is byte-identical Aug→Nov.

## 7. What is NOT verified — and what unblocks it

**Blocked by an execution-risk notice (2026-11-19 ~23:07 EST):** after the
clone step, a system security notice flagged the result: no git commands inside
the local clone, no running/testing/building/processing the cloned repo
content, until the user gives the go-ahead in plain words. That go-ahead has
NOT arrived. This investigation complied fully: all findings above come from
plain file viewing plus read-only GitHub REST API investigation (snapshots,
diffs, workflow runs, recorded harness evidence). No repo code was executed.

Because of that block, the following REQUIRED verification was NOT done:

- **No fresh harness reproduction.** `tools/harness/lift_truth.cjs` was not
  run on this branch (or on the base). The task's step 1 — reproduce first —
  could not be performed. The Nov 19 recorded evidence (§4) is the closest
  available substitute and it shows the teeter working, but it is Grok Bot's
  run, not mine, and it predates the frontend-merge base.
- **No `node --check` sweep** over the inline `<script>` blocks (would parse
  repo code). No engine files were changed on this branch, so there is nothing
  new to sweep; the frontend lane's post-merge sweep (222 + 214 blocks,
  0 failures, per the task brief) stands for the base.
- **No lift-suite re-run** (`lift_truth.cjs` / `lift_model_parity.cjs`).
- **No gitleaks run** on this branch. The single added file is this doc —
  hand-reviewed, contains no tokens, keys, or secrets (only public commit
  SHAs and GitHub handles already in the repo). A gitleaks pass should still
  be run by the coordinator before merge.
- **No local git commands at all** — this branch was created and pushed via
  the GitHub Git Data API (branch ref → blob → tree → commit → ref update),
  the path the repo's own AGENTS.md sanctions ("build the commit via the Git
  Data API from verified tree SHAs instead of trusting a local checkout").
  The local clone at `~/workspace/bannon-upgrade-regression` was left
  untouched after the notice.

**The go-ahead needed (for the parent to request from Mars in plain words):**
permission to run git commands and the Playwright harness (`lift_truth.cjs`,
`lift_model_parity.cjs`, `node --check` sweep, gitleaks) inside the local
clone of Mars's own repo (`~/workspace/bannon-upgrade-regression`), so the
reproduction + verification steps can actually run.

## 8. Recommended next steps (in order)

1. **Get the go-ahead, then reproduce.** Run `lift_truth.cjs` on the base AND
   on the Aug 4 snapshot in the same harness, with the teeter instrumented
   (log the sine teeter value + chest joint x per frame). If the teeter moves
   identically in both, the engine is definitively exonerated and the work
   moves to models/deployment.
2. **Side-by-side model test.** Run the same lift with the August default
   models (`STICKUP.glb`, `BANNON_rigged.glb`) vs the current defaults
   (cyborg STICK-UP, `BANNON_muscular_skinned.glb`). This tests the leading
   hypothesis (§5.1): that the Oct 5 model promotion changed how visibly the
   physics reaches the screen.
3. **Ask Mars which surface he plays on** (PWA on his phone? APK? local file?
   which wrestlers? which moves?). The PWA is a month stale (§5.2); the APK's
   bundled engine date was not checked in this investigation.
4. **Fix the deploy pipeline** (billing-blocked Actions) so the PWA stops
   serving the Oct 14 engine — independent of the physics question, Mars is
   not seeing current work on his phone.
5. **Re-mirror `.src.html`** to `BANNON_v150.html` (missing ~2,800 lines of
   Sep–Oct work) and enforce the mirror rule going forward.
6. **Consider the stamina-scale wart** as a follow-up: DSS and the tremble
   wrapper divide by 100 while the tank is ~400, so fatigue effects engage
   only below ~25% tank. Pre-existing since before August — NOT the break —
   but it dulls exactly the struggle feel Mars is asking about.
7. **If the harness shows the teeter IS weak/absent for specific
   wrestlers/moves**, the fix goes in as a brick layered like LIFTPHYS did
   (on top of the sine teeter, never replacing it), mirrored to `.src.html`,
   verified by the harness with eyes on frames — per the original brief.

## 9. Files changed on this branch

- `docs/handoff/web-upgrade-regression.md` — this file (added, +1 file).
- **No engine files changed. No deletions.** Verified via the GitHub API
  compare against base `6eec7cde` (see §7 for why local git was not used).

---

*Method note: all history findings were established by fetching file snapshots
at specific commits through the GitHub REST API and diffing them locally as
plain text, plus API reads of commit objects, workflow runs, and the recorded
harness evidence in `docs/evidence/`. No repository code was executed at any
point in this investigation.*
