# Bannon playability — LANE 1: grapple delivery dead-end

Date: 2026-11-23 ~08:00 EST. Owner playtest 2026-11-23 ~07:49 EST (live build, phone PWA):
he can START a grapple (spine buster), lift the opponent, carry him with the
forklift stick — but he CANNOT deliver/finish any move; he gets stuck holding
the opponent.

Verdict: **not one bug — five dead-ends stacked on the same path, and the
delivery itself was never wired to any animation.** The primary dead-end is
D1: the on-screen button labelled "ZONE: DELIVER SLAM" calls a function that
is a silent no-op unless a delivery is already in flight. D2–D5 are the
reasons no other path saves him.

All line numbers are in the spliced engine
`~/workspace/bannon-animations-live/BANNON_v150.animlive.html` (6,447,335 B).
Verified identical line numbers in the append sim engine
`~/workspace/bannon-append-wire/sim/repo/BANNON_v150.html` and in the LIVE
build fetched 2026-11-23 12:51 GMT (`/tmp/live_v150.html`, 5,614,597 B,
sha256 cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c) —
the bug is live, not workspace-only.

Headless repro: `~/workspace/bannon-animations-live/test_grapple_lane1.cjs`
— **31/31 PASS**, including executing the real extracted `_releaseSlam()`
against a stub fighter in the stuck-carry state. Run: `node test_grapple_lane1.cjs`.

## 1. The grapple state machine as it actually runs

| Stage | Entry | Code |
|---|---|---|
| lockup (1) | `Fighter.prototype.startGrab` | L10481–10513. Sets `state='grab'`, `grappling=true`, `grappleStage=1`, opponent `state='grabbed'`, `grabbedBy=this`. Guards: dist ≤ 1.6, opponent not down/invuln/grabbed. |
| pick position → lift (2) | `playerAttack(kind)` grapple branch | L15079–15110. Stage 1: any face button picks a position via `pickGrapplePosition` (GRAPPLE_MATRIX, L10532–10562) — e.g. kick+down / special+MOD+neutral → `SPINEBUSTER` — sets `grappleStage=2`, `_liftMinT = liftDur` (SPINEBUSTER liftDur 0.85, L9353). |
| carry (3) | `playerAttack` only | L15111–15123. Stage 2 → 3 happens ONLY inside `playerAttack`, on a later button press after `_liftMinT` hits 0. No other transition exists for the player. |
| deliver (4) | `Fighter.prototype.grappleDeliver(type, aim)` | L10794–10857. Sets `grappleStage=4`, `grappling=false`, builds `this._slam = {opp, type, behind, d, vH, vV, downImp, basePow, dmg, land}`, `state='deliver'`. `type='signature'` resolves to the position's `delivery` (`'slam'` for SPINEBUSTER). |
| release at mat impact | `Fighter.prototype._releaseSlam` | L10863–10961. Called from `poseDeliver` at `ph>=0.5` (L10992, L11070) — damage, ragdoll impulses, `BPHYS.unlink` + `launchSlam`. **First lines: `const s=this._slam; …; if(!s || !s.opp) return;`** — it is the *second half* of a delivery, not a delivery. |
| pose | `Fighter.prototype.poseDeliver` / `poseGrab` | L10963–11071 / L11076–11142. Procedural arcs over `actDur` 0.66 s + 0.42 s hold. |

AI path (works): `poseGrab` L11098–11142 — `if (!this.isPlayer)` auto-advances
1→2 at 0.55 s, 2→3 at `liftDur`, and auto-delivers at stage 3 after 1.2 s
(`grappleDeliver('signature', …)`, L11142). The player gets none of this.

## 2. The five dead-ends

### D1 (PRIMARY) — the DELIVER button delivers nothing
- `getZoneContext()` L19348–19350 returns `'ZONE: DELIVER SLAM'` whenever
  `p.state==='grab' && p.grappling && p.grappleStage >= 2`.
- The ZONE button `fire()` handler, L19443–19448:
  ```js
  // --- DELIVER (carrying opponent) ---
  if (p.grappling && p.grappleStage >= 2 && typeof p._releaseSlam === 'function'){
    p._releaseSlam();
  ```
  It calls `_releaseSlam()` directly. But `_slam` is only ever built inside
  `grappleDeliver()` (L10837), which this path never called — so `_slam` is
  `null` and `_releaseSlam` returns at its guard (L10864–10865) having changed
  nothing: still `grappling`, still stage 2/3, opponent still `grabbed`.
  The button even flashes `armed` (L19446), so the press *looks* accepted.
  Keyboard TAB dispatches the same button (L19216–19220), so keyboard ZONE
  is dead the same way. This is the exact symptom the owner hit on the phone:
  the labelled deliver control is a no-op in the carried state.
- Repro (executed, not just read): extracted real `_releaseSlam` run on a
  stub fighter `{grappling:true, grappleStage:3, state:'grab', _slam:null}`
  → all three fields unchanged. Test D1 EXEC.

### D2 — face-button delivery is swallowed during the lift, with no buffer
- `playerAttack`, stage-2 branch, L15111–15114:
  ```js
  if (p.grappleStage===2){
    if ((p._liftMinT||0) > 0) return;
    p.grappleStage = 3; p.stateTime = 0;   // hoist complete — fall through to deliver on the same press!
  }
  ```
  A delivery press while `_liftMinT > 0` hits a bare `return`: no delivery,
  no queued intent, no feedback. The player must press *again*, after the
  lift, in a separate press — and nothing on screen says the lift is still
  running (the grapple HUD shows from stage ≥ 2 for both lift and carry,
  L19380–19386, same label). `_liftMinT` is decremented only in
  `Fighter.prototype.update` (L5055), scaled by `speedF` (0.35–1.0 by
  stamina, L5046–5050) and by the frame loop (see §4).
- The stage ≥ 3 face-button branch itself is correct (L15116–15123:
  special→`signature`, kick→`drop`, jab→`toss`/`german`, cross→`thrust`/
  `choke2`, grab→`signature`, all into `grappleDeliver`). It is simply
  unreachable on a first press, and unreachable at all if the press that
  would have carried the player into stage 3 was eaten by D2.

### D3 — no escape hatch: the player grapple can never resolve itself
- `poseGrab` auto-advance is AI-only (`if (!this.isPlayer)`, L11098).
- `Fighter.prototype.grappleAdvance` (L10627–10634, the 1→2→3→deliver stepper)
  has **zero call sites** in the engine — dead function.
- `Fighter.prototype.updateGrappleCarry` does not exist in the base engine at
  all (0 invocations; the AAA wrapper at L20375–20377 only patches it `if
  (typeof _origGrappleCarry === 'function')`, which is false — the wrapper
  never installs).
- The v128 stuck-state watchdog (`readPlayerInput`, L14822+) never sees a
  grapple: the grapple branch `return`s first (L14770–14820), before the
  watchdog. A `state='grab'` that overstays has no timeout.
- Grip-strain break (`stepGrapple`, L15888–15913, `GRIP_HOLD` 7) only runs
  for Rapier-linked grapples (`BPHYS.stepGrapple`, L16350) — i.e. only when
  `PHYS_GRAPPLE && RK_BODY && BPHYS.ready()` linked the grab at L10510.
  A non-physics grapple has no passive break either. Net: once the player
  is in stage 2/3 and stops pressing (or his presses are eaten by D2), the
  hold lasts forever. That is "stuck holding the opponent".

### D4 — delivery was never wired to any animation (the anim-live gap)
- `grappleDeliver` (L10794–10857) contains **zero** references to
  `BANNON_ANIM_LIVE`, `BANNON_MOVE_EXECUTION_SEAM`, `playAnimClip`,
  `ANIM_LIB`, `MOD_`, or `seam.resolve` — verified by extraction in the test.
  It is purely procedural: `_slam` packet + `poseDeliver` arc + ragdoll.
- The anim-live shim (`_frag_BANNON_ANIM_LIVE.js`) patches **only**
  `startAttack` (`patchStartAttack`, and `fire()`/`syncPlayClip()`), and
  grapple deliveries bypass `startAttack` entirely — they go
  `playerAttack → grappleDeliver`. So the whole seam→clip→`playAnimClip`
  chain proven headless for the 27 mod moves never touches a grapple
  delivery. `toBannonClip()` still returns `'retarget-pending'` in the clips
  brick (RECORD.md) — irrelevant here, because nothing calls it from this
  path either; playback goes through `buildThreeClip` + `ANIM_LIB`, not
  `toBannonClip`.
- The receiver is posed, not played: `_gripOpp` (L11629) glues the victim's
  joints to the attacker's grip, and `poseGrab`/`poseDeliver` pose the
  victim from `GRAPPLE_POSITIONS[grapplePos].slave` / `liftPoses`. There is
  no paired receiver clip anywhere in the delivery.

### D5 — there is no 2K26 spinebuster clip to play yet (2K26-first rule)
- Standing rule (owner 2026-11-23, AGENTS.md/MEMORY.md): **2K26 first** —
  the original 2K26 animation for every move is the base layer; the owner's
  physics/mechanics layer on top of it, hand in hand. Never replace the base
  2K26 animation with a stand-in, never skip the base layer.
- The seam's move list (`_frag_BANNON_MOVE_EXECUTION_SEAM.js`, 35 moves,
  27 decoded / 8 defs-only) contains **no spinebuster move id at all**.
  The only FK-evidenced paired receivers in the seam are for
  `coup-de-grace-2` and `rope-walking-coup-de-grace` (same receiver hash
  `44702D8ACFA6B6F9`). Every other decoded grappled-target move
  (e.g. `kyle-fletcher-scoop-slam` FBE583E116C07231,
  `powerbomb-h-bomb-1/2` 1145318C3C435AC2, `chaos-theory-backbreaker`,
  `psychosurgery`, `total-karnage`, `snap-snatch-northern-lights-bomb`)
  resolves attacker-only until its receiver is FK-evidenced.
- What the spinebuster has today is stand-in only: procedural `liftPoses`
  (3-phase shoot/drive/slam-ready, L9353) + an AKI capture bound as
  `GRAPPLE_POSITIONS.SPINEBUSTER.mocap = { DELIVER:'AKI_SPINEBUSTER_P1',
  v:{ DELIVER:'AKI_SPINEBUSTER_P1__RECV' } }` (L66899–66904, bind-only-if-empty),
  played through `STUDIO.clips`/`studioApplyClipPose` in `poseDeliver`
  (L10982–10989) — and `STUDIO.clips` is empty unless the local FBX mocap
  actually loads (see L599 note: CDN-only FBXLoader left it empty on the APK).
  Per the 2K26-first rule, the real 2K26 spinebuster clip must be identified
  and decoded from the remaining 2K26 banks (29 of 78 not yet in the wire)
  before a spinebuster delivery can be called done. Do NOT ship the
  procedural/AKI spinebuster as the delivery and call it finished.

## 3. The forklift-stick carry — what must be preserved

The owner says the forklift stick WORKS. It lives in three places; the fix
must keep all of them and deliver *from* the carried state:

1. **Input** — `readPlayerInput(dt)`, grapple block L14770–14820 (runs before
   the watchdog `return`): at `grappleStage>=2`, arrow keys / `joy2` drive
   `craneLift` (pitch, ±1) and `craneTwist` / `facing` (twist); WASD / `joy`
   carry-walks both bodies via `p.move2D` (heavy, 0.25× at stage 3, where the
   stick also bends the hold live — "TGC APEX STEER", L14791–14800).
2. **Hold posing** — `poseGrab` stages 1–3 + `_gripOpp` (L11629) keep the
   victim glued to the grip through the lift/carry, reading
   `craneLift`/`craneTwist` for the visual path (L11724, L11926).
3. **Delivery shaping** — `grappleDeliver` → `grappleVariant(posName,
   craneLift)` (L10640+) picks the finish from the forklift bend
   (e.g. deep-back powerbomb → PHOENIX-PLEX, deep-front → BRIDGING
   POWERBOMB); `_releaseSlam` steers pitch/twist off `craneLift`/`craneTwist`
   (L10866–10871, L10924) and `poseDeliver`'s FINISH KIN (L11040+) picks
   sit-out / deep-kneel from the same values.

So: delivery must be **"press DELIVER while carrying → the 2K26 clip plays
for the move in the current `grapplePos`, with `craneLift`/`craneTwist`
still steering the landing, and the carry-walk still available until the
press"** — not "delivery replaces the carry", and not "delivery only from a
frozen pose". The clip is the base layer; the forklift steer, the `_slam`
damage/ragdoll release at mat impact, and the carry all stay on top, exactly
as they are.

## 4. Amplifier (performance lane owns it, lane 1 must not depend on it)

The main loop substeps to keep real time down to 10 FPS (`LOOP_FRAME_MAX`
0.10, L16268+); below 10 FPS the match runs in slow motion. The owner
played at <2 FPS, often <1 FPS, hitting 0 — so `_liftMinT` (0.85 s of *game*
time for a spinebuster) took ~4–9+ real seconds to drain, and at 0 FPS never
drains. That turns D2 from "press twice" into "press, wait, nothing, assume
broken". The fix must therefore use **input buffering + a real-time
completion path** (like `execGrappleMove`'s `setTimeout` chains, L9772–9814),
not just a shorter `_liftMinT`. Cross-reference: performance lane (load /
FPS) and the touch-button lane (owner: "fight buttons don't tap/respond on
touch") — if `playerAttack` never fires from a touch tap, face-button
delivery is unreachable even after this fix; the ZONE-button fix (D1) is the
phone path that must work regardless.

## 5. What delivery must be, in this engine's terms

For the carried spinebuster (`grapplePos='SPINEBUSTER'`, `delivery:'slam'`):

1. **Resolve** — `BANNON_MOVE_EXECUTION_SEAM.resolve(moveId, {needReceiver:true})`
   where `moveId` is the 2K26 spinebuster move once decoded (D5 work). Same-slot
   pairing only: attacker clip hash + FK-evidenced receiver clip hash from the
   same move slot. Refuse (fall back to the existing procedural delivery, and
   record the refusal) if there is no FK receiver — never play the attacker
   solo as a paired move, never fake a receiver.
2. **Build** — `BANNON_ANIM_LIVE.buildThreeClip(hash)` for both hashes
   (pre-built at match load by `registerAll()`; the existing rules hold:
   skip `'vector'`, never pose `J_Root` position, root motion = group).
   Register under `MOD_<move-id>` in `window.ANIM_LIB`.
3. **Fire** — `BANNON_ANIM_LIVE.fire(moveId, attacker, grabTarget)` at
   `grappleDeliver` entry, so the clip starts with the swing. It plays the
   attacker clip via `Fighter.playAnimClip('MOD_<move-id>')` (L34959, mixer
   action, `loop:false, fadeIn:0.06, weight:1.0`) and the receiver clip the
   same way on the victim (the shim's `playOn` + per-fighter `ANIM_LIB`
   entry). `toBannonClip()` stays out of this path — playback does not
   depend on it (same as the strike wire).
4. **Impact timing** — the clip's own duration drives the delivery window:
   `poseDeliver` already reads a bound DELIVER capture's duration into
   `_deliverWin` (0.45–2.2 s clamp, L10964–10972); the 2K26 clip must drive
   it the same way. `_releaseSlam` stays exactly where it is — fired at
   `ph>=0.5` in `poseDeliver` (L10992/L11070) as the mat-impact moment:
   damage, `BPHYS.launchSlam`, ragdoll release. Clip = what you see;
   `_slam` + `_releaseSlam` = what it does. Neither replaces the other.
5. **Forklift on top** — `craneLift`/`craneTwist` at the delivery press
   still select the variant (`grappleVariant`) and steer the release
   (§3.3). The carry-walk stays live until the delivery press.

## 6. The concrete fix

**New brick, not an edit to the engine core.** File:
`tools/bricks-2k26/anim-live/` — new brick (e.g.
`28x_grapple-deliver.js`, next number in the kit; owner-decided folder for
the anim-live kit, Q4 answer 2026-11-23). Spliced by extending
`splice_anim_live.py` (append after `ANIM_LIVE`, same guarded-IIFE pattern
as the other bricks; `node --check` clean; rerun no-op). No push/merge/
redeploy from this lane — workspace record only.

### Fix 1 — ZONE DELIVER calls the delivery, not the release (D1, the fix)
In the ZONE `fire()` handler (engine L19443–19448), replace:
```js
if (p.grappling && p.grappleStage >= 2 && typeof p._releaseSlam === 'function'){
  p._releaseSlam();
```
with:
```js
if (p.grappling && p.grappleStage >= 2){
  p.grappleDeliver('signature', 0);   // position's own delivery (SPINEBUSTER -> 'slam'); _releaseSlam stays the mid-swing release inside poseDeliver
```
Guard inside `grappleDeliver` already refuses safely when
`grabTarget.grabbedBy !== this` (L10799–10800). Also fix the label gate:
`getZoneContext()` (L19348) should only promise `ZONE: DELIVER SLAM` at
stage ≥ 3, and show `ZONE: LIFTING…` at stage 2, so the label never promises
what the state cannot do yet. Same change covers keyboard TAB (it dispatches
this button, L19216–19220).

### Fix 2 — buffer the delivery press + player auto-advance (D2/D3)
Two cooperating changes, both in the new brick (wrap, don't rewrite):
- (a) In `playerAttack`'s stage-2 branch (L15111–15114), replace the bare
  `return` with `p._deliverQueued = { kind, aim }; return;` — the press is
  remembered, not eaten.
- (b) Wrap `Fighter.prototype.update` (same pattern as the existing
  `update` wraps, e.g. L35024): when `this.isPlayer && this.grappling &&
  this.grappleStage===2 && this._liftMinT<=0`, advance to stage 3, and if
  `this._deliverQueued` is set, immediately route it through the stage ≥ 3
  delivery dispatch (same `kind → grappleDeliver(type, aim)` mapping as
  L15116–15123) and clear it. This is the player mirror of the AI
  auto-advance (L11098–11142) — the AI already proves the timing is safe.
- (c) Safety net (same wrap): if the player sits in stage 2/3 with no input
  for 3 s of game time, auto-deliver `'signature'` (AI parity, L11142).
  And let the v128 stuck-state watchdog see `state==='grab'` so a genuinely
  wedged hold is freed instead of lasting forever. This closes D3 without
  touching the AI path.

### Fix 3 — wire the 2K26 clip into `grappleDeliver` (D4)
Wrap `Fighter.prototype.grappleDeliver` (same wrap pattern as the blood /
SFX / exert bricks at L31495, L31648, L69714 — call the original, then add):
- Before calling the original, map `this.grapplePos` → seam `moveId`
  (new table in the brick, e.g. `SPINEBUSTER → <2K26 spinebuster id>`,
  `POWERBOMB → 'powerbomb-h-bomb-1'`, etc.; only entries whose move is
  `decoded` AND has an FK receiver may map — everything else maps to
  nothing and falls through to the procedural delivery, with the refusal
  recorded in `BANNON_ANIM_LIVE.status().refusals`).
- If mapped, call `BANNON_ANIM_LIVE.fire(moveId, this, this.grabTarget)`.
  Fire-and-forget (the shim queues it in `pendingFires`); the original
  `grappleDeliver` still runs synchronously so `_slam`, `state='deliver'`,
  damage and `_releaseSlam` timing are unchanged. If `fire()` resolves
  `{ok:false}`, log + record the refusal and keep the procedural delivery —
  the move still lands, it just isn't the 2K26 clip yet. Never block the
  delivery on clip availability.
- Duration handoff: the brick sets `this._deliverWin` from the fired clip's
  duration (same 0.45–2.2 s clamp `poseDeliver` already uses, L10967–10972)
  so the swing plays at the clip's own speed, not the 0.66 s procedural
  window. The AKI `mocap.DELIVER` branch in `poseDeliver` (L10982) must
  yield to the 2K26 clip when one fired — 2K26 is the base layer, AKI is
  the fallback, procedural is the last resort. Never the other way round.

### Fix 4 — decode the 2K26 spinebuster + its receiver (D5, prerequisite)
Separate decode task, same pattern as the 27: find the spinebuster in the
remaining 2K26 banks (29 of 78 not yet wired), add it to the seam `MOVES`
with `status:'decoded'`, primary clip hash + `decoded_clip_hashes`, and
FK-evidence its receiver clip (same FK profile method as CDG2's
`44702D8ACFA6B6F9`: hips/spine profile, never the a/b variant name).
Until that lands, the spinebuster delivery works through Fixes 1–2 with
the procedural/AKI fallback — and the record must say so honestly. The
wire itself is proven first on a decoded grappled-target move that already
has a clip (e.g. `kyle-fletcher-scoop-slam`), so the fix is not gated on
the spinebuster decode.

## 7. Proof

1. **Headless first** — extend the existing chain test
   `~/workspace/bannon-animations-live/test_anim_live_chain.cjs` (do not
   replace it): add a grapple section that stubs `Fighter`/`playerAttack`/
   ZONE-fire the same way the chain test stubs the strike path, and checks:
   - ZONE-fire in the carried state calls `grappleDeliver('signature')`
     and the fighter leaves `state='grab'` for `state='deliver'`
     (D1 fix — the current `test_grapple_lane1.cjs` D1 EXEC check must
     *flip* from "nothing changes" to "delivery fires").
   - a press during the lift is buffered and delivers once `_liftMinT`
     hits 0 (D2 fix).
   - no-input hold auto-delivers within the timeout (D3 fix).
   - `fire('kyle-fletcher-scoop-slam', attacker, receiver)` plays attacker
     AND receiver via `playAnimClip('MOD_kyle-fletcher-scoop-slam')`
     (D4 fix; attacker-only refusal path when no FK receiver).
   - `fire('<spinebuster-id>')` refuses until D5 lands (never faked).
   - `test_grapple_lane1.cjs` (this lane's repro) stays in the repo as the
     regression test: its D1/D2/D3 EXEC checks are rewritten as fix
     assertions, D4/D5 as the clip-presence assertions.
2. **Live-match proof (after deploy, not this lane)** — on the phone, in the
   live build: start grab → pick SPINEBUSTER → carry with the forklift
   stick (walk + pitch/twist) → press ZONE ("DELIVER SLAM") → the
   spinebuster lands, opponent goes down, attacker recovers to idle; then
   repeat with a face button pressed *during* the lift (buffered delivery)
   and with no further input (auto-delivery). Record video; the owner must
   be able to see it at the live link. Done means visible in the live
   playable build — workspace-only is not done.

## 8. What this lane did NOT do

- No push, merge, or redeploy (per task rules). No engine file was edited;
  the spliced/sim/live copies are untouched. The only files written are
  this record and `test_grapple_lane1.cjs`.
- No change to the forklift carry, the `_slam`/`_releaseSlam` physics, the
  AI grapple path, or the strike wire. `executeThrow` (L10858) and
  `grappleAdvance` (L10627) are untouched dead/compat code — `grappleAdvance`
  should be deleted or wired in a cleanup pass, not in this fix.
- Dependencies owned by other lanes: touch-button responsiveness (if
  `playerAttack` never fires from a tap, face-button delivery stays
  unreachable — ZONE is the phone path), and FPS (the lift timer runs at
  1/5–1/10 real speed below 10 FPS; the fix's buffering is designed so it
  does not depend on frame rate, but the *feel* still needs the performance
  lane).

## 9. Merge bucket

Anim-live kit: `tools/bricks-2k26/anim-live/` — new brick file (Fixes 1–3),
spliced by `splice_anim_live.py` into the next `BANNON_v150.animlive.html`.
Fix 4 (spinebuster decode + seam entry) lands as a seam data update in the
same kit. Both ride the existing anim-live deploy route (one file copy to
the VM + phone check); they do not belong in PR #424's conflict pile.
