# Bannon — playability fixes: per-brick notes

Date: 2026-11-23. Folder: `~/workspace/bannon-fixes-2k26/playability/`
Status: **authored + headless-proven, workspace only — NOT live, NOT in the repo.**
The live build is still stale (5,614,597 B, 2026-11-22 16:49 GMT). Done means
visible at http://132.145.194.139/bannon/BANNON_v150.html — nothing here is done
until the deploy + phone check happen.

## Standing order applied (owner, 2026-11-23)

Do it just like 2K does it, straight from their code and files. Every brick's
header carries its grounding under that bar, and this file repeats it plainly:

**What we actually hold of 2K26:** 52,119 files mapped, ≤1.8% extracted,
~0.2% decoded (teardown status 2026-11-23). We hold decoded animation clips
(quaternion + translation tracks), motion-id → move-name tables
(`clips-manifest.json`, 234 rows), Sdb strings, and move definitions.
**We do NOT hold 2K26's executable gameplay source or a decompilation of its
grapple state machine, hit detection, input buffering, or locomotion state
machine.** Any brick below that says "2K26 does X" without citing a file we
hold would be inventing — none of them does. Where the 2K26 code for a
behaviour is not in hand, the brick says so and names the closest verified
code we do hold. The one place a real 2K26 file *does* ground a fix is
locomotion (J_Root root motion, cited below from the decoded clip file).

## Proof totals (all run with `node`, this folder, 2026-11-23)

| Test | Result |
|---|---|
| `test_playability_fixes.cjs` (main) | **111/111 PASS** |
| `test_grapple_lane1_ORIGINAL.cjs` (lane-1 repro, verbatim) | **31/31 PASS** (diagnosis still holds on the unfixed engine) |
| `test_grapple_lane1_FIXED.cjs` (flipped D1–D5) | **14/14 PASS** |
| `lift_harness_FIXED.cjs` (cases A–G + 1-FPS wall-clock) | **8/8 PASS** |
| `lift_harness_ORIGINAL.cjs` / `lift_harness2_ORIGINAL.cjs` (verbatim lane-3) | run, reproduce the bug (gate NEVER opens in B–G) |
| `splice_playability.py` | output `BANNON_v150.playability.html`, 6,549,088 B, sha256 `3db9c769…`, rerun is a no-op (same sha) — re-run 2026-11-23 after the v1.1.0/v1.1.1 edits + Brick 6 |
| `node --check` on all 6 fragments | clean |

Spliced engine: `BANNON_v150.playability.html` (+ `.src.html` twin) — the
anim-live engine (6,447,335 B, sha `ea566b3e…`) plus the 6 bricks, markers x1.
Workspace only; the merge job's input, not a deploy.

## Owner correction (2026-11-23 08:28–08:29 EST) — NO automatic delivery, EVER

The forklift hold is the point — carry the opponent around, maneuver them,
they fight/struggle out of it. The hold lasts until the PLAYER delivers via
ZONE or the opponent struggles out. **Do not add parts the owner didn't ask
for.** What changed in this pass (staging lane, 2026-11-23):
- **Grapple-deliver v1.1.0:** the player auto-advance + 3 s no-input
  auto-deliver + wall-clock force-open are STRIPPED. No update wrapper, no
  no-input clock. The AI path (poseGrab) still auto-delivers — the AI is not
  changed; only the player mirror is gone.
- **Touch-deliver v1.1.0/v1.1.1:** the 2.5 s ceiling stays — it only opens
  the BUTTON so it can be pressed, never delivers. The buffer is remembered
  + acknowledged, NEVER auto-fired. v1.1.1 also fixes a sawtooth the flipped
  tests exposed: the old rewrite re-pinned `_liftMinT` to 0.68 every frame
  once it hit 0, so the gate never stayed open; the clamp now holds it at 0.
- **Struggle-out (new Brick 6):** the hold's other half. The HELD fighter
  hits/kicks the CARRIER while struggling out (their hands are free); the
  carrier cannot strike during a carry (hands occupied). Lands WITH the
  grapple brick, not after it.
- **Hands principle (owner's reasoning, governing):** a fighter can only
  strike with a hand that is FREE. Two-handed carry/hold → carrier's hands
  occupied → carrier cannot strike; held fighter's hands free → they
  hit/kick the carrier. A carry leaving one hand free could strike with
  that hand — edge case, possible later addition, do not build now.
- **Tests flipped:** A3 (updates alone never deliver; fresh press after the
  gate delivers; stale buffer cleared), A5 (no delivery at 1 FPS past the
  ceiling; gate open; fresh press delivers), A6 (no-input hold never
  auto-delivers; hold persists; ZONE delivers), D2/D3 (same, lane-1
  harness), plus new Section F (F1–F4 struggle-out). Main test 89/89 →
  111/111; flipped lane-1 13/13 → 14/14.

## Brick 1 — grapple-deliver (`_frag_BANNON_GRAPPLE_DELIVER.js`)

**Bugs (lane 1: D1, D3, D4):** ZONE's `fire()` calls `_releaseSlam()`, which is
a no-op unless a delivery is already in flight (`_slam` is only built inside
`grappleDeliver()`); the player has no auto-advance (AI-only in `poseGrab`
L11098–11142) and no escape hatch (the v128 watchdog never sees a grapple);
delivery was never wired to any animation.

**2K26 grounding:** 2K26's grapple state-machine code is **NOT IN HAND** (see
above). Grounded instead in the engine's own contract: `grappleDeliver`
(L10794) is the only place `_slam` is built (L10837); `_releaseSlam` (L10863)
is its consumer (`if(!s || !s.opp) return;`). The clip wire is the proven
anim-live chain (seam resolve → `buildThreeClip` → `ANIM_LIB MOD_<id>` →
`playAnimClip`, 27/27 headless). The AI auto-advance in `poseGrab` is the
AI's path only — it is NOT mirrored for the player (owner rule 2026-11-23:
no automatic delivery, ever).

**Brick (v1.1.0):** wraps `Fighter.prototype._releaseSlam` (the seam ZONE's
`fire()` actually reaches — `fire()` itself is closure-internal): with
`_slam` it runs the original mid-swing release; grappling stage ≥ 3 with no
`_slam` it calls `grappleDeliver('signature', 0)`; stage 2 it delivers only
if the lift reached or the wall-clock ceiling passed, otherwise announces
`ZONE: STILL LIFTING`. NO update wrapper (v1.0.0's auto-advance +
auto-deliver + force-open stripped — see Owner correction above). Wraps
`grappleDeliver`: original runs first (so `_slam`, damage and
`_releaseSlam` timing are unchanged), clears any stale `_deliverQueued`
buffer, then fires the clip fire-and-forget for mapped moves, with
`_deliverWin` from the fired clip's duration (0.45–2.2 s clamp, same as
`poseDeliver`). Label gate via a wrapper on `window._v77_zoneUpdate`:
`ZONE: DELIVER SLAM` only at stage ≥ 3, `ZONE: LIFTING…` at stage 2.
Forklift carry untouched (`craneLift` / `craneTwist`, `grappleVariant`,
`_releaseSlam` steering, carry-walk).

**Clip map — honest state:** `GRAPPLE_CLIP_MAP` lists decoded grappled-target
seam moves (POWERBOMB → `powerbomb-h-bomb-1`, CROSS_POWERBOMB →
`powerbomb-h-bomb-2`, BACKBREAKER → `chaos-theory-backbreaker`,
NORTHERN_LIGHTS_SUPLEX → `snap-snatch-northern-lights-bomb`), but EVERY entry
is gated at runtime on `seam.resolve(moveId, {needReceiver:true})` — decoded
**AND** FK-evidenced receiver. The seam's `FK_RECEIVERS` has exactly 2
entries (`coup-de-grace-2`, `rope-walking-coup-de-grace`, both hash
`44702D8ACFA6B6F9`), neither a grapple position — so **today no grapple
position maps to a paired clip**; every delivery records that refusal and
runs procedural. SPINEBUSTER is deliberately absent from the map: no 2K26
spinebuster move id exists in the seam (see Gating, below).

**Proof:** A1 ZONE-fire in carried state calls `grappleDeliver('signature', 0)`
and leaves `grab` for `deliver`; A2 ZONE during lift announces the real state
and delivers on the same press once the ceiling passes; A3 updates alone
NEVER deliver (gate opened, still stage 2; past the 2.5 s ceiling, still
nothing) and a fresh press after the gate delivers, clearing the stale
buffer; A6 no-input hold NEVER auto-delivers (hold persists 12.5 game-s),
ZONE delivers; A7 delivery fires from the carried state with the crane bend
intact; D1/D2 (main test + flipped lane-1 test) the wire plays attacker AND
receiver for `coup-de-grace-2` through the wrap.

## Brick 2 — touch-deliver (`_frag_BANNON_TOUCH_DELIVER.js`, installs FIRST)

**Bugs (lane 3 + lane 1 D2):** `stepLift` (L49816) rewrites `_liftMinT` every
frame while the lift is unreached, erasing the `Fighter.update` decrement
(L5055), so the stage-2 gate can never open on its own; no wall-clock ceiling
on the player path; a lift-time press hits a bare `return` — swallowed, no
buffer, no feedback.

**2K26 grounding:** 2K26's input-buffering / grapple-timeout code is
**NOT IN HAND**. Closest verified code we hold, all from the engine itself:
- Fix 1 (monotonic `_liftMinT`): the engine's own two lines (L5055 decrement
  vs L49816 rewrite). The brick applies the lane-3 one-line fix
  (`Math.min(a._liftMinT, …)`) as an update wrapper, recomputing the
  decrement with the update's own `speedF` (0.35 + 0.65·stamina/100 in grab
  stage 2) — exactly the one-line fix's semantics, as a wrapper, because
  `stepLift` lives inside the LIFTPHYS closure and is not a patchable
  prototype method.
- Fix 2 (2.5 s wall-clock ceiling): the engine's own precedent —
  `execGrappleMove`'s `LP.whenHoisted` (L49828) already polls on wall clock
  with a 12,000 ms "safety ceiling: never wedge a grapple". The player path
  is the only grapple path without one. 2.5 s is the lane-3 value, **not** a
  2K26 value, and the header says so.
- Fix 3 (buffer): the engine's own punch input buffer (L39678–39712:
  `_punchBuffer` + update-wrapper auto-fire at `attackPhase >= 0.50`) —
  the same buffer-then-fire-on-window-open shape, applied to the lift gate.
  Closest verified game code for input buffering in hand is that engine
  buffer; Tekken's decoded movesets carry per-move input windows in the
  move data (structural parallel, not a 2K26 claim). **Only the BUFFER
  half is borrowed — NOT the auto-fire half. A buffered press firing later
  with no new press would look exactly like auto-delivery, which the owner
  forbade (2026-11-23). The buffer is remembered + acknowledged, never
  auto-fired; a fresh press after the gate is what delivers.**

**Brick (v1.1.1):** update wrapper (monotonic clamp + `_liftWallT0` stamp
on stage-2 entry); `playerAttack` wrapper (stage-2 press inside the ceiling
→ buffer in `p._deliverQueued` + `LIFTING…` announce + armed flash, return
without calling the original; ceiling passed → force `_liftMinT = 0` and
fall through so the original delivers on the same press). **v1.1.1 sawtooth
fix:** the old clamp only ran while `preLift > 0`, so once `_liftMinT` hit
0 the L49816 rewrite re-pinned it to 0.68 on the next frame — the gate
sawtoothed 0 → 0.68 → 0 and never stayed open (the v1.0.0 auto-advance had
masked it). The clamp now runs on every stage-2 frame against the
recomputed decrement (0 when the timer already hit 0), guarded on
`_liftMinT != null`, so the timer stays at 0. The update wrapper also
clears `_deliverQueued` when the grapple leaves stage 2 (delivered,
stalled, botched, released, broke free). Deliberately unchanged: lift sim,
STALL → stage-1, `.touch` gate, button bindings, crane stick.

**Proof:** A3 buffered press is stored + feedback announced, updates alone
NEVER deliver (gate opened, still stage 2; past the 2.5 s ceiling, still
nothing), a fresh press after the gate delivers, stale buffer cleared; A4
`_liftMinT` never increases and hits 0 within `liftDur` despite a stuck
lift, STAYS at 0 across 200 frames (no sawtooth), while the unfixed baseline
pins it at 0.68 forever; A5 at simulated 1 FPS the press is buffered, no
delivery on updates alone even past the ceiling, the gate IS open
(`_liftMinT = 0`), and a fresh press delivers; lift harness FIXED: gate
opens at 0.54 sim-s in ALL cases A–G (was NEVER in B–G) + wall-clock case
opens by the ceiling at 1 FPS.

## Brick 3 — strike-window (`_frag_BANNON_STRIKE_WINDOW.js`)

**Bug (lane 2, Drop 1):** `poseAttack` registers the single hit only inside
the containment window `p >= 0.42 && p <= 0.58` (L6315–6325); multi-hit
contacts inside `p >= _h.t && p <= _h.t + 0.10`. At the owner's frame rate
(substep sdt = 0.090) the phase steps clean over the window.

**2K26 grounding:** 2K26's hit-detection code is **NOT IN HAND**. The brief's
suggestion ("hit detection as a swept/interval crossing") is a design shape,
not a cited 2K26 behaviour, and the brick header says so. Grounded in: (a)
the engine's own measured phase math (lane 2: 35/72 land at sdt 0.090 —
re-measured here as **36/75** baseline); (b) Tekken, the closest verified
fighting-game code we hold with real per-move hit data — the `.tkmvst`
extractions (King, 2,787 moves) carry hit frames as *points* in the move
timeline, which is what crossing detects. The repair changes WHEN a contact
is observed, not what a contact is.

**Brick:** wraps `Fighter.prototype.poseAttack` (outermost wrapper, so it
reads the phase before the whole wrapper chain runs and after it returns —
no source patching, no eval). Records `prevPhase`; after the original runs,
fires any contact whose point was crossed this frame and the original did
not already fire (same flags `hitLanded` / `_hitFlags`, same `registerHit`
call, same `_sub` construction and clinch handoff, same `physStrike` call).
One fire per contact, exactly as today at 60 FPS. Range/facing gates inside
`registerHit` untouched.

**Proof:** real base `poseAttack` extracted from the engine, driven at
sdt = 0.090 for all 25 STRIKE_MAP moves (speeds parsed from the engine's own
moveset table) × vary 0.88/1.0/1.14 — baseline **36/75**, fixed **75/75**,
one fire per contact, multi-hit two-contact move fires both exactly once.

## Brick 4 — strike clips, ANIM_LIVE v1.1 (`_frag_BANNON_ANIM_LIVE_STRIKE_CLIPS.js`)

**Bug (lane 2, Drop 2):** no decoded 2K26 clip ever plays for a button strike;
`registerAll()` / `fire()` have zero callers in the engine (never called at
match load).

**2K26 grounding — CITED from a real 2K26 file we hold:**
`clips-manifest.json` (234 rows: motion_id → move_name → clip_hash →
frames/fps/source bank). Every hash below was read out of it on 2026-11-23:
chop 4662 → `17926A6CD2694320` (138f, 2.3 s, MotionArea_04650_05000.clips,
bakedfile03 — the only 2K26 clip proven live in a match); clotheslines 11704
→ `650300B75FD7102D` (189f, 73 tracks), 18152 → `DDA853BB4CF3A88D` (302f,
73 tracks), 11706 → `BD06C923BF4124D3` (298f, 73 tracks); running forearm 54
→ `FB73B9FF458A72A1` (138f, 64 tracks); corner elbows 132 →
`3E067FB6643DD2C2` (228f, 73 tracks), 133 → `ADC23899BFF5A95B` (226f,
64 tracks); grounded kick 130 → `3AF6984C790147DF` (160f, 64 tracks).
Pick rule: shortest full-skeleton (64/73-track) variant per motion.

**Honest limit, verified 2026-11-23:** NONE of these 8 clip JSONs is present
in this sandbox (landing dir holds only the 136 mod-pack clips; sim repo
assets hold 233 files but not these hashes). Lane 2 probed them 200 on the
live server. So `registerStrikeClips()` fetches at runtime through the clips
brick's `loadClipAnim` and **refuses on fetch-failed** — in-sandbox that
means all 8 refuse, zero fake entries. The build path is proven on a real
in-hand 2K26 clip record (powerbomb `1145318C3C435AC2`: 407 frames, 135
tracks, 6.78 s) through the identical `buildThreeClip` code. Live-server
fetch is the remaining live proof.

**Brick:** `registerStrikeClips()` (same `buildThreeClip` path, `STRIKE_`
keys in ANIM_LIB, attacker-only — solo strikes, no receiver needed or
evidenced); `strikeClipForMove()` by exact `playerAttack` move names
(corner chop → 4662, three *LARIAT names → 11704, over-the-rope forearm →
54, back elbow → 133, grounded head kick → 130); `startAttack` wrapper that
calls the ORIGINAL first (state='attack' and hit registration still run —
different from the MOD_ path, which replaces the move) and plays the
registered clip on top via `playOn`. Match-load hook wraps
`window.startFight` to call `registerAll()` + `registerStrikeClips()`.
Unwired, recorded: motion 132 has no front-elbow corner move to attach to
(CORNER_S jab is the chop); RUNNING SHOULDER TACKLE is a tackle, not a
lariat. The 25 plain button strikes have NO entry — procedural pose +
strike-window brick until their clips are extracted. Never a chop standing
in for a jab. `playAnimClip` needs a bound model (`this.model`); on a
procedural-only body it is a silent no-op and the hit still lands
procedurally.

**Proof:** C1 table matches the manifest on all 8 rows; C2 dispatch correct
on all names including the two deliberate non-mappings; C3 registration
attempts 8, registers 0 in-sandbox, 8 refusals recorded, ZERO fake
`STRIKE_` entries; C4 `buildThreeClip` on the real powerbomb record OK;
C5 match-load hook runs the original `startFight` and registers the 27
decoded mod moves; C6 plain jab sets `state='attack'` and plays no clip.

## Brick 5 — locomotion skeleton (`_frag_BANNON_LOCOMOTION.js`)

**Bug (lane 4):** no walk cycle exists — position is a scalar integrator
(`move2D`, flat 1.35 m/s), pose while moving is the frozen guard stance,
feet are driven by a free-running oscillator, not by a clip or ground contact.

**2K26 grounding — CITED from a real 2K26 file we hold:** decoded clip
`1145318C3C435AC2.json` (Powerbomb H-Bomb 1, motion 55252, 407 frames @ 60),
joint names from `clip-joint-hashes.json` (175 entries): bone hash
`1F4DA262FC146772` IS `J_Root`, and its translation track is 406/407 frames
nonzero, first `[0,0,0]` cm, last `[-27.2969, 0, 26.25]` cm — the root
TRAVELS ~38 cm across the clip while `J_Hips` translation stays constant at
`[0, 6.4844, 0]` cm (pelvis height offset only). That is direct file evidence
that 2K26 stores displacement on the `J_Root` translation track and
height/bob on the pelvis track. This brick's root-motion extraction copies
that file structure, and the anim-live conversion already treats `J_Root`
the same way (`buildThreeClip` skips `J_Root` position: "root motion =
group").

**NOT IN HAND, stated plainly:** no verified 2K26 walk/run/idle clip exists
(motion-id → move-name join unresolved; 959 decoded MotionArea clips by
motion_id only). `F3C1559342931F79` / motion 26008 is NOT a walk (311 frames
= 5.18 s, translation ranges to ~183 units) and is excluded by hash. The
GEN_ MoMask clips are 17-bone generated stand-ins, not 2K26, and are never
used. VPW2 clips are position-poses only with NO rotations and NO root
motion (OM-x/z dropped at conversion) — unusable until the IK retarget +
root-motion re-conversion lands. 2K26's locomotion state-machine code is not
in hand. STATE_CLIP's `CAT` catalogue (L65841–65843) is closure-internal with
no setter (`BANNON_STATECLIP` exposes `catalogue()`/`clipFor()`/`warm()`/
`stats()` only) — its replacement is a splice-time text edit, and
`CATALOGUE_2K26` stays EMPTY until the scan identifies real clips.

**Brick (skeleton, on purpose):** `scanLoopCandidates()` — the runnable
clip-identification step (duration 0.8–2.0 s, first≈last closure ≤ 45° per
STATE_CLIP's own `loops()` gate, net `J_Root` travel 0.5–3.0 m/s), returning
candidates + rejected-with-reasons; `rootTrackOf()` / `rootTravel()` /
`applyRootMotion()` — the `J_Root` math; `select()` / `stamp()` — pick
WALK/RUN/IDLE by state + running flag, or REFUSE with a recorded reason and
a procedural-guard fallback; `registerLocoClips()` — validates each hash
(not excluded, fetchable, duration 0.8–2.0 s, closure ≤ 45°) before
registering anything, and refuses with no hashes. `install()` loads the API
only — it does NOT wrap `move2D` and does NOT touch `poseGuard` /
`solveFootIK` while the registry is empty; the drive engages only through
`_engage()`, called by `registerLocoClips()` on success. Layer gating is
specified in the brick (`LAYER_GATING`: `solveFootIK` takes foot targets
from the clip, hand-clamp stands down during stride, stance-drop stays as
the on-top weight layer, footfall from clip plant→swing transitions) and
NOT implemented — there is no resident clip for it to gate yet.

**Proof:** E1 `J_Root` travel from the real clip = 0.3787 m; `applyRootMotion`
moves the group exactly `(-0.272969, -0.2625)` m per cycle (no skate);
closure measured 9.7° on the real clip; scan REJECTS the powerbomb (6.78 s),
REJECTS `F3C1559342931F79` by hash, REJECTS `GEN_` by name; E3
`select()`/`stamp()`/`registerLocoClips({})` all refuse honestly;
`registerLocoClips({walk:'1145318C3C435AC2'})` refuses on the duration gate;
E4 `move2D` is NOT wrapped while refused.

## Brick 6 — struggle-out (`_frag_BANNON_STRUGGLE_OUT.js`, lands WITH Brick 1)

**Owner's design (2026-11-23 08:28–08:29 EST):** the forklift hold is for
maneuvering, and the counterplay is the struggle — the held fighter hits and
kicks the CARRIER while trying to get out of the move. The carrier's options
while carrying stay: move/maneuver, and deliver via ZONE. Nothing else.
Carrier strikes during a carry are NOT in scope (they would need extra
inputs, because pressing any face button delivers a move) — possible later
addition only, do not build now, do not wire face buttons to strikes during
a carry.

**Hands principle (owner's reasoning, governing for ALL "strikes during a
move" work):** a fighter can only strike with a hand that is FREE. During a
two-handed carry/hold, the carrier's hands are occupied, so the carrier
cannot strike — the held fighter's hands are free, so they hit/kick the
carrier while struggling out. If a carry or move leaves one hand free, that
free hand could strike — edge case, possible later addition, do not build
now. Hands-occupied = no strike, free hand = can strike.

**Engine evidence (read in the real engine, 2026-11-23):** the victim mash
ALREADY exists in `playerAttack` (~L15019–15045): while held
(`state === 'grabbed'`), every strike input mashes elbows/knees and feeds
`_gripStrain` on the attacker (bump 0.85 + rand·0.4, ~9 mashes/s cap via
`_struggleCD` = now + 110 ms, gate stamina > 2.6, victim stamina cost 1.3
per mash), plus a small flinch on the holder (`by.hitKick`) + spark. It
deals NO HP damage to the carrier. The strain-break ALREADY exists in two
places: `stepGrapple` (~L15895–15905) — strain accrues at
`(0.6 + fresher·2.2) · (1.2 − aStam)`/s, holder drains 8 stamina/s, break
at `_gripStrain > GRIP_HOLD` (default 7) → `_breakGrip` (carrier idle,
stamina −8, poise −0.3; victim idle, stamina −4) — and the universal break
in the poseGrabbed wrapper (~L31979–31980, same threshold, same release
values except no poise change). The gap: passive accrual exists ONLY inside
`stepGrapple` (Rapier link), so in a non-Rapier session strain grows ONLY
via the victim's mash — and the AI victim never mashes (`playerAttack` is
the player's funnel), so **an AI victim can NEVER break out in a
non-Rapier session**. Lift sim reads `_gripStrain` as resistance
(~L49716–49729); APEX STALL (v71) already drains attacker stamina on the
hold, so this brick does not double-drain.

**Brick:** update wrapper (spliced LAST) — passive `_gripStrain` accrual
mirroring stepGrapple's rate formula, skipped when a Rapier link is active
(`carrier._grapLink` set — no double-applying); AI-victim struggle attempts
at a Bannon-decided 400 ms base cadence, rate scaled by victim
stamina/poise drive = clamp(0.6·stam/100 + 0.4·poise/100, 0.2, 1.0) — fresh
AI victim breaks out in ~2.8 s, gassed victim barely escapes; break check
mirroring poseGrabbed's exact field set, idempotent, no screen text per the
engine's removal. `playerAttack` wrapper (outermost, after touch) — victim
case only: calls the original engine mash first, then if the carrier's
`_gripStrain` rose, routes the struggle hit through the engine's own
`registerHit` (alternating STRUGGLE ELBOW power 18 / STRUGGLE KNEE power 22,
MID height) — never hand-rolled HP damage; if `registerHit` is absent the
hit is refused (recorded), strain/break still work. Carrier case passes
through untouched (hands occupied — no strike, face buttons still deliver).
Constants exported for tests: GRIP_HOLD_DEFAULT 7, GRIP_DRAIN_DEFAULT 8,
MASH_CD_MS 110, MASH_GATE 2.6, MASH_COST 1.3, AI_STRUGGLE_BASE_MS 400. The
AI cadence is a Bannon design decision (no engine precedent — the engine's
AI never mashed); the mash shape, strain rate and break values follow the
engine's own code.

**Proof (main test, Section F):** F1 victim mash feeds strain (engine bump
0.85–1.25) + a REAL registerHit elbow/knee, no delivery; F2 passive accrual
breaks the hold with no Rapier link (strain 6.9 → break at frame 51, gassed
victim stamina 2, carrier −8 / victim −4 stamina, release not delivery);
F3 AI victim breaks out on its own (~2.48 s, 7 victim struggle hits on the
carrier, release not delivery); F4 face-button press during a carry does
NOT strike (0 registerHits — hands occupied) and delivers a move instead
(jab → 'toss' via the kind-based dispatch).

## Correction to the brief (flagged, not papered over)

The brief's proof line said `fire('kyle-fletcher-scoop-slam')` plays attacker
AND receiver. **That is wrong on the seam data as it stands.** The seam's
`FK_RECEIVERS` has exactly 2 entries (`coup-de-grace-2`,
`rope-walking-coup-de-grace`, both hash `44702D8ACFA6B6F9`);
`kyle-fletcher-scoop-slam` (decoded, clip `FBE583E116C07231`) has NO
FK-evidenced receiver, so `fire()` plays the attacker only and records the
missing-receiver refusal (test D3 asserts exactly that). Playing a receiver
without FK evidence would be faking a paired move. The wire itself is proven
on `coup-de-grace-2` (attacker AND receiver, D2/D3). FK-evidencing the
scoop-slam receiver is a decode task, listed under Gating.

## Gating items (work that must land before the "real clip" half is true)

1. **2K26 spinebuster decode + receiver** (lane 1, Fix 4): find the
   spinebuster in the remaining 2K26 banks (29 of 78 not yet wired), add it
   to the seam `MOVES` with `status:'decoded'`, primary hash +
   `decoded_clip_hashes`, FK-evidence its receiver the way CDG2's was done.
   Until then, spinebuster delivery works through bricks 1–2 with the
   procedural/AKI fallback — and every record here says so honestly.
2. **Plain jab/cross/kick 2K26 extraction** (lane 2 follow-up): no decoded
   2K26 clip exists for ANY of the 25 everyday button strikes (5,890 banks
   unextracted). Until the batch lands, the 25 keep procedural pose + the
   strike-window brick.
3. **2K26 walk/run/idle identification** (lane 4, step 1): resolve the
   motion-id → move-name join for the MotionArea banks, or run
   `scanLoopCandidates()` over the 959 decoded clips; land the three clip
   JSONs in `assets/moves/2k26/clips-animit/` + manifest refresh. The
   locomotion brick stays a refusing skeleton until then.
4. **Scoop-slam (+ other grappled-target) receiver FK-evidence:** the
   grapple clip map stays empty until a grapple-position move gets an
   FK-evidenced receiver.
5. **Deploy files:** the spliced engine + the **137 mod clip JSONs**
   (`/bannon/assets/moves/2k26/clips-animit/`, 404 on live today — lane 2
   probe) + the 8 stock strike clip JSONs (200 on live, not in this
   sandbox). The live build is stale; none of this is live until the
   deploy blocker in `bannon-animations-live/RECORD.md` is cleared.
6. **Performance / FPS** (separate lane): the fixes are frame-rate
   independent by design (buffering, wall-clock ceiling, crossing
   detection), but the *feel* still needs the performance fix.

## Live phone proof (still owed — DONE only when seen at the live link)

- Spine buster: GRAB → position → hoist → carry with the forklift stick
  (walk + pitch/twist) → press ZONE ("DELIVER SLAM") → the spinebuster
  lands, opponent goes down, attacker recovers to idle; repeat with a face
  button pressed *during* the lift (buffered, then a fresh press delivers)
  and with no further input (the hold must NEVER deliver on its own — it
  persists until ZONE or a struggle-out). Every tap produces immediate
  visible feedback.
- Struggle-out: while carried, the held fighter mashes strike inputs →
  hits/kicks land on the carrier (HP moves, announce + hit-stop visible)
  and the hold breaks; the carrier cannot strike during a carry (hands
  occupied — a face-button press delivers a move, never a strike); an AI
  victim breaks out on its own.
- Jab / cross / kick each land damage (HP moves, announce + hit-stop +
  reaction visible) at the owner's frame rate, not just at 60 FPS. Corner
  chop plays the 2K26 chop; running lariat plays a 2K26 clothesline.
- Walk/run/idle read as real 2K26 gait with weight and stepping, not a slide
  (only after gating item 3 lands).
- Record video; the owner must be able to see it at the live link.

## Files in this folder

| File | What it is |
|---|---|
| `_frag_BANNON_TOUCH_DELIVER.js` | Brick 2 (input/lock half) — v1.1.1: gate-open is input responsiveness, never delivery; sawtooth fix |
| `_frag_BANNON_GRAPPLE_DELIVER.js` | Brick 1 (ZONE + clip wire) — v1.1.0: NO auto-advance, NO auto-deliver (owner rule) |
| `_frag_BANNON_STRIKE_WINDOW.js` | Brick 3 (crossing detection) |
| `_frag_BANNON_ANIM_LIVE_STRIKE_CLIPS.js` | Brick 4 (ANIM_LIVE v1.1) |
| `_frag_BANNON_LOCOMOTION.js` | Brick 5 (locomotion skeleton) |
| `_frag_BANNON_STRUGGLE_OUT.js` | Brick 6 (struggle-out — lands WITH Brick 1) |
| `splice_playability.py` | Splices the 6 bricks into the anim-live engine → `BANNON_v150.playability.html` (6,549,088 B, sha256 `3db9c769…`) |
| `BANNON_v150.playability.html` / `.src.html` | Spliced engine (workspace only) — stale until re-run |
| `test_playability_fixes.cjs` | Main headless test — 111/111 PASS |
| `test_grapple_lane1_ORIGINAL.cjs` | Lane-1 repro, verbatim — 31/31 PASS |
| `test_grapple_lane1_FIXED.cjs` | Lane-1 checks flipped to fix assertions — 14/14 PASS |
| `lift_model_real.js` | Real LIFTPHYS model (verbatim lane-3 copy) |
| `lift_harness_ORIGINAL.cjs` / `lift_harness2_ORIGINAL.cjs` | Lane-3 harnesses, verbatim — reproduce the bug |
| `lift_harness_FIXED.cjs` | Fixed harness — 8/8 PASS |
| `PLAYABILITY_NOTES.md` | This file |
