# Bannon fix lane D — ROOT MOTION + FEET + MIXER LIFECYCLE: record

Date: 2026-11-23. Lane D (priority 4, part 2: audit F4 + F6).
Status: **authored + headless-proven, workspace only — NOT live, NOT in the repo.**
The live build is still stale (5,614,597 B, 2026-11-22 16:49 GMT). Done means
visible at http://132.145.194.139/bannon/BANNON_v150.html — nothing here is done
until the deploy + phone check happen.

Plain words: the game used to work out how far a move should travel and then
throw that answer away, so wrestlers played every move standing in one spot
while their feet cycled underneath them. When a strike ended, the body stayed
half-frozen in the strike's last pose. And the feet floated at different
heights because the game slid the whole body up and down instead of bending
the legs. This lane makes the travel actually move the wrestler, makes the
legs bend so the feet plant on the mat, and makes a finished move let go so
the body comes back to idle. All of it on real 2K26 clips — nothing faked.

## What was staged here

Folder: `~/workspace/bannon-playtest-fixes-staging/D-rootmotion/`

| File | What it is |
|---|---|
| `_frag_BANNON_ROOTMOTION_FIX.js` (v1.0.0) | The brick: root-motion apply, leg-bending foot plant, mixer stop/fade, source joint names |
| `splice_rootmotion.py` | Workspace splice: combined-proof engine (6,622,245 B, sha `0b8a058b…`) -> `BANNON_v150.rootmotion.html` (6,673,093 B, sha `04159c22…`) + `.src.html` twin |
| `test_rootmotion_fixes.cjs` | Headless tests, **74/74 PASS** (run: `node test_rootmotion_fixes.cjs`) |
| `make_repo_variant.py` | Derives the repo variants by exact-string replacement (fixes-lane pattern) |
| `repo/tools/bricks-2k26/fixes/rootmotion/` | Repo variants: fragment (verbatim) + `splice_rootmotion.py` + `test_rootmotion_fixes.cjs` + this record |
| `PATHS.manifest` | NUL-delimited list of exactly the files to push (repo-relative) |

## The defects, their cause in the code, and the fix

### F6a — Root motion computed and thrown away (audit C6, D3, D6)
- **Seen:** a travelling clip plays in place while its feet cycle — feet slide, the fighter never moves.
- **Cause in the code:** `toBannonClipFixed` computes a `rootMotion` array (Bannon space, metres, frame-0 relative) and returns it — and nothing ever reads it. The anim-live shim explicitly skips the `J_Root` position track ("root motion = group") and then never moves the group. No code path writes `this.x` / `this.z` from a clip; translation comes only from knockback, AI `move2D`, the attack lunge, and `ADVANCE`.
- **Fix:** the brick wraps `Fighter.playAnimClip` (attaches the clip's J_Root track, resolved from the raw record via the clips brick, cached by hash) and wraps `Fighter.update` (advances the clip phase and applies the J_Root delta to `this.x` / `this.z` each frame, rotated by facing). Per-frame delta clamped to 0.06 m so bad data can never teleport a fighter. Root motion stops dead at the clip's end.
- **Real code it uses:** the J_Root track of real decoded 2K26 clips, converted exactly the way `toBannonClipFixed` converts it (same lines, reproduced per-frame-identically — test A4: max diff 0.0). The brick's `rootMotionFromRecord()` needs no skeleton ref: the J_Root hash (`1F4DA262FC146772`) and J_Hips hash (`F4043B2D54A71FC8`) are constants from `clip-joint-hashes.json`, and the FK skeleton is only needed for the pose, not for root motion. (`skeleton_ref_26.json` is NOT deployed in the repo — the clips brick never fetches it — so a resolver that required it would fail closed at runtime. This brick does not require it.)
- **Numbers (real clips):** powerbomb 1145318C3C435AC2 (motion 55252, 407f) travels **0.3787 m**; spinebuster-4 attacker 5A7CD27FB559D1AE (motion 50179, 313f) travels **0.4407 m**; quick jab 78A4A478D2DD68C5 (motion 40034, 63f) travels **0.2666 m**. A full clip moves the fighter by exactly that distance (tests B1–B3); facing π/2 rotates the travel (B2); a 1 m jump in one frame is clamped to 0.06 m (B7).

### F6b — Per-role root-vs-hips (audit F6, C6, C10)
- **Seen:** a lying receiver's height rides on the clip's `J_Hips` track while the group stays at spawn — 'hips' looked better for a receiver precisely because root travel was missing.
- **Cause in the code:** `vectorMode: 'root'` vs `'hips'` is moot in the shipped code — neither is applied.
- **Fix:** the brick decides per role at attach time and actually applies one. Default, from the file evidence: **attacker travels on J_Root; receiver does NOT travel on its own J_Root and is anchored by J_Hips height.** The receiver clip's own root travel exists (spinebuster receiver: 0.3402 m) and is deliberately NOT applied — the receiver's world position comes from the pair slot + the attacker's travel, which is the seam's `FK_RECEIVERS` job, not this brick's. The receiver's height rides the clip's J_Hips track (already played by the mixer) and is recorded as `_rmHipsY` for probes.
- **Numbers:** spinebuster receiver J_Hips Y runs 0.065 → **0.9658 m** (the lift, ~1 m up); receiver x/z stay exactly 0 through the whole clip (tests B4a–c).
- **[INFERRED] — not settled:** the per-role choice and the facing rotation are Bannon-side decisions on the clip files, NOT measured 2K26 code (2K26's own gameplay code is not in hand anywhere public — lane G, see below). Both are flagged `settlement:'render-check-owed'` in `status()`, recorded per-play on the fighter (`_rmRole` / `_rmMode`), and flippable at runtime with `BANNON_ROOTMOTION.setRoleMode()` — no code change. The in-engine render check (spinebuster-4 attacker AND receiver, CDG2) settles them; until then they are labelled, not picked silently.

### F6c — Feet float at unequal heights (audit D6, C6)
- **Seen (measured, not guessed):** VIPER idle — right foot 0.209 m, right toe 0.097 m, left foot 0.301 m, left toe 0.194 m. Lowest toe ~10 cm up, left foot ~30 cm up, one foot visibly higher than the other.
- **Cause in the code:** two whole-container slides in `updateFighterModel` — the native-pose grounding block (lowest foot bone → floor + sole) and the 2K rig-adapter ground-contact block — shift the WHOLE container so the lowest foot sits at floor + sole, moving the entire body up/down instead of bending the legs. The crouched procedural stance (`STANCE_DROP` 0.085) with straight aim-retargeted legs gets its height corrected by sliding the whole model.
- **Fix:** the splice replaces BOTH slide lines with guarded calls to `settleModel()` (original line kept as the fallback when the brick is absent). `computeFootPlant()` measures BOTH toes, settles the body by the SMALLER toe error only (down ≤ 0.15 m, up ≤ 0.03 m for a small sink — never a lift to chase a floating foot), and bends each leg for its own residual: the residual becomes a knee-flexion change by the two-bone law of cosines (`kneeBendForDrop`, the same math as the engine's `_twoBoneIK`), applied through the procedural leg joints (pelvis target + foot targets, which the aim retarget carries to the GLB while it runs) and, in calm/native-pose states where the retarget does NOT run, as a bounded direct knee-bone rotation (≤ 25°). Leg reach is checked against live thigh+shin lengths: a leg that cannot reach even straight forces extra pelvis drop instead of a stretch. The every-frame post-pass on `updateFighterModel` bends legs only — it NEVER touches the container; the container settles only at the splice sites, and only while calm.
- **Numbers:** audit idle numbers (left toe 0.194, right toe 0.097) → settle is a 3 mm rise, left-leg residual 0.097 m, both feet within 2 cm after the bend (C1); both feet 0.25 m up → settle capped at 0.15 m, within 2 cm (C2); sunk foot → rise capped at 0.03 m (C3); short leg → extra pelvis drop 0.084 m instead of a stretch (C5); runtime: pelvis target drops by the settle, high foot target pulled down by its residual, container untouched by the post-pass (C6); splice-site settle drops the container by the capped 0.15 m (C7).
- **Correction found while testing (honest):** the fixes record's shorthand "J_Hips stays constant" is first-vs-last only. Re-measured here: J_Hips returns to its rest offset at first AND last frames (6.4844 cm powerbomb, 6.5 cm spinebuster) but varies mid-clip — powerbomb range −3.76..32.58 cm (6.48 → 27.3 → 6.48), spinebuster attacker −1.45..108.70 cm (6.5 → 36.28 → 6.5), receiver 6.5 → 108.7 → 96.58 cm. That variation IS the height/bob (and the lift) the receiver anchor reads. The brick header and this record state it correctly; the shorthand in `bannon-fixes-2k26/RECORD.md` was first-vs-last only.

### F4a — Mixer clips freeze at their last frame (audit C4, D1, D2, D14)
- **Seen:** after a strike the body stays half-frozen in the strike's last frame instead of returning to idle.
- **Cause in the code:** `playAnimClip` plays with `LoopOnce` + `clampWhenFinished = true`, and NOTHING ever stops or fades the action out when the state returns to idle — the only fade-out is when a different clip plays, which requires `useAnimBridge` (off by default) or another FBX move. The update wrapper runs the mixer AFTER the procedural update, so the mixer overwrites the procedural retarget for every bone the clip mentions, every frame, forever.
- **Fix:** the brick wraps `Fighter.update` (after the mixer update) and `Fighter.setState`: a finished `LoopOnce` action (time ≥ clip duration) is faded out (0.18 s) and stopped when the state returns to idle/walk/run, crossfading into the locomotion clip when `ANIM_LIB` has one — otherwise the action is stopped and the procedural guard resumes. Root motion ends with the clip. Each action is released exactly once.
- **Numbers:** finished strike released on return to idle (fadeOut 0.18, crossfade to IDLE loop, action stopped + disabled after the fade); **0 actions still enabled at weight 1.0 after the state change** (D1); same with no loco clip present — still stopped, current cleared, no crash (D2); looped idle never released (D3); unfinished strike not released (D4); never released mid-attack (D1a); released exactly once (D5).
- **Real code it uses:** stock three.js `AnimationMixer` fadeOut/stop/crossfade — already-done library behaviour, not invented here.

### F4b — Imported FBX tracks bind to nothing on 2K GLBs (audit C4)
- **Seen:** imported FBX clips play nothing on a 2K model.
- **Cause in the code:** `importFBX` / `importGLTF` rename every track to `rig_<bannon-joint>` — those names match NO bone in a skinned 2K GLB (bones are `J_*`); they only match auto-rigged models. Three.js `PropertyBinding` silently drops unresolvable tracks.
- **Fix:** the splice replaces the one rename line in BOTH import functions (identical line, x2) with a guarded call to `keepSourceNames(boneNames)`: a SKINNED import (boneNames non-empty — real `J_*` 2K bones or Mixamo names) keeps its source joint names so `PropertyBinding` resolves them; `rig_*` renaming happens ONLY for unrigged auto-rig imports (boneNames empty). The full helper `renameTracks(clip, boneNames)` is tested.
- **Numbers:** skinned 2K import keeps `J_*` (renamed 0, mode `keep-2k`); Mixamo import keeps Mixamo names (mode `keep-mixamo`); unrigged import renames 3/3 to `rig_shL` / `rig_pelvis` / `rig_ftR` (E1–E4).

### What this brick deliberately does NOT do (reconciled, not re-authored)
- **Locomotion drive (IDLE/WALK/RUN):** owned by `BANNON_LOCOMOTION` (playability brick 5, skeleton). This brick YIELDS to it: while the skeleton's drive is engaged (`fighter._locoTrack` set) this brick skips its own root-motion attach for loco categories, so a travelling walk is never applied twice (test B6). The skeleton's math is reused (same facing rotation formula), not rewritten.
- **The retarget / pose path:** `toBannonClipFixed` and the anim-live shim are the base (Bucket C). This brick consumes `rootMotion` from the raw record; it does not touch the pose.
- **Clip authority duration (120 ms) and the Mixamo↔`J_` map:** F5 lane's slice (audit F5), not this one.

## Sourcing routes (owner redirect 2026-11-23 09:21 — per item)

Sourcing lane G's manifest: `~/workspace/bannon-playtest-fixes-staging/G-sourcing/SOURCING_MANIFEST.md` (42 staged files, verified parsing). Routes taken by THIS lane:

| Item | Route | Source / why |
|---|---|---|
| Root-motion math + J_Root/J_Hips evidence | ALREADY-DONE | Decoded clips in hand: powerbomb 1145318C3C435AC2 + spinebuster-4 pair (lane G staged). Conversion copied from `toBannonClipFixed` (already-done). |
| Spinebuster-4 attacker+receiver proof pair | ALREADY-DONE | Lane G staged: attacker `5A7CD27FB559D1AE` + receiver `A552E676C224761D`, motion 50179, 313f, FK-evidenced receiver (hips <30 cm 58.8%, spine horiz. 61.7%, impact f126, slot (+0.184, +0.279) m). First real 2K26 spinebuster in hand. Used as this lane's grapple proof case. |
| Plain strike proof (jab) | ALREADY-DONE | Quick Jab `78A4A478D2DD68C5`, motion 40034, 63f / 1.05 s, 73 tracks — short, ready as-is. |
| Mixer fade/stop/crossfade | ALREADY-DONE | Stock three.js `AnimationMixer` behaviour (library, not built). |
| Two-bone leg math | ALREADY-DONE | Engine's own `Fighter._twoBoneIK` + `solveFootIK`/`setLeg` — reused, not re-invented. |
| Walk/run/idle clips (2K26, named + verified) | FROM-SCRATCH (still gated) | No named walk/run/standing-idle exists in the 8,167-motion join; 0x1F79 confirmed NOT a walk. Nothing to fetch — the clips are not identified yet. This brick keeps refusing gracefully with no resident loco clip, exactly like the locomotion skeleton. |
| Unnamed loop-scan candidates (cheapest unlock) | FOLLOW-UP, not wired | 9 already-decoded candidates, motions 10676, 26064, 26042, 26043, 26130, 26133 — unlock is a render/eye-check, not a decode. An unnamed candidate is NEVER wired as a walk by this brick. |
| VPW2 retargeted walk/idle/run | ALREADY-DONE fallback, NOT wired | VPW2_1E9A walk (49f), VPW2_1A92 idle (10f), VPW2_1AE1 run (27f); VPW2 IK retarget built, headless-proven 53/53. Phase-2 route, position-only with no root motion at conversion — NOT the 2K26 base layer. Recorded here only; wiring one in would be a silent substitution. |
| 2K19 IDLE / BOX_IDLE | ALREADY-DONE fallback, NOT wired | Real clips (IDLE 4 s / 24 keys, BOX_IDLE 6.3 s) but stylised stopgaps, never the 2K26 base walk/run. Recorded only. |
| 2K26 gameplay code (grapple state machine, hit detection, locomotion state machine, camera/bloom) | FROM-SCRATCH | Nothing public exists (lane G web search 2026-11-23). The apply step is Bannon-side engineering on the clip files. All such behaviour in this brick is labelled [INFERRED]. |
| Long strikes (cross/hook/uppercut/kick) | ALREADY-DONE clips, wiring owed | Right Cross `4737C7AEEEB58580` (241f / 4.02 s), Boxing Hook 1 `F8E5900799971CA1` (183f / 3.05 s, root travel 1.40 m — render before wiring as a plain button hook), European Uppercut 6 `CFBABD152FBEA651` (291f / 4.85 s), Roundhouse Kick 12 `3C1904FF764EAE3A` (211f / 3.52 s) — 3–6.6 s full sequences; contact window is lane B's decision. This brick applies their root motion once wired; it does not choose their contact windows. |
| Repeating Low Kick | ALREADY-DONE clip, wiring question owed | Motion 50449 `9BAA413880789C42`, 396f / 6.60 s, **26 tracks** — "Repeating", multiple kicks, not a single low kick. 26-track wiring question owed (same as Chokeslam 1). |

## Test results

`node test_rootmotion_fixes.cjs` — **74/74 PASS** (exit 0). Counts by section:
A. Root motion from real clips (cross-checked vs `toBannonClipFixed`) — 12/12, incl. per-frame max diff 0.0.
B. Apply step (fighter moves by the clip's travel) — 17/17 (powerbomb 0.3787 m, spinebuster 0.4407 m, receiver unmoved + hips 0.9658 m, facing rotation, clamp, cache, playAnimClip path).
C. Feet (plan math + runtime apply) — 13/13.
D. Mixer lifecycle — 9/9 (incl. 0 once-actions enabled at weight 1.0 after the state change).
E. Track names — 4/4. F. Splice — 7/7. G. Refusals + status — 4/4.
Plus 2 load checks (fragment + `toBannonClipFixed` extractable) = 74.
Two real bugs were found and fixed by the tests (not papered over): `rootMotionAt` wrapped phase 1.0 back to the first frame (a full clip would have jumped the fighter backwards, clamped to a 0.06 m error on the spinebuster), and the receiver's phase never advanced so `_rmHipsY` never moved.

Splice: `python3 splice_rootmotion.py` — base 6,622,245 B sha `0b8a058b…` → out 6,673,093 B sha `04159c22…`; markers + edits verified; rerun reproduces the identical sha (deterministic).

Repo variants: `python3 make_repo_variant.py` — fragment + RECORD.md copied verbatim; splice + test derived by exact-string replacement. Repo test verified in a scratch checkout (engine + clip payload + joint hashes + skeleton ref): same checks, fail-closed when a proof clip or the skeleton ref is missing.

## What is still gated / refused (and the route)

1. **In-engine render check (root/hips + facing)** — the per-role choice and facing convention are [INFERRED] until a render check settles them: spinebuster-4 attacker + receiver visibly moving in-engine (attacker travels on J_Root, receiver rises on J_Hips without sliding), and CDG2. Flip via `setRoleMode()` at runtime. Route: render check, not more code.
2. **Named, verified 2K26 walk/run/idle** — from-scratch (see sourcing table). Cheapest unlock: render/eye-check the 9 unnamed loop-scan candidates (motions 10676, 26064, 26042, 26043, 26130, 26133). Until one lands, this brick refuses and the procedural guard stands.
3. **Clip payload on the server** — the proof clips (spinebuster pair, jab) + `skeleton_ref_26.json` ride the deploy (audit F2). The repo test fails closed when they are missing from a checkout. The merge job must verify the clip files are reachable on the server (HTTP 200) before it pushes.
4. **Contact windows for the long strikes + Low Kick wiring question** — lane B's decision (see sourcing table). This brick does not choose them.
5. **Live proof (the owner's bar)** — headless proof is not done. Still owed: live match on the phone build — spinebuster-4 grab → hoist → forklift carry → ZONE deliver, attacker AND receiver visibly moving, feet on the mat during travel, body back in idle after the move (no frozen half-pose); a walk cycle once a loco clip lands.

## Landing

Push order (fixes-lane pattern): this lane's files land in the FIXES bucket area as `tools/bricks-2k26/fixes/rootmotion/` (see `PATHS.manifest`), spliced AFTER `splice_playability.py` and `splice_performance_fixes.py` (the splice script's marker guard enforces the order). No pushes, merges, or live-server touches were made by this lane — workspace only.
